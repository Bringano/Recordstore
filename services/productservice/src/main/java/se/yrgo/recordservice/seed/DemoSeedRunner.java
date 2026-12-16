package se.yrgo.recordservice.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import se.yrgo.recordservice.domain.campaigns.DiscountType;
import se.yrgo.recordservice.domain.music.product.Media;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.dto.album.UpdateAlbumInfoRequest;
import se.yrgo.recordservice.dto.campaign.CampaignProductRequest;
import se.yrgo.recordservice.dto.campaign.CampaignResponse;
import se.yrgo.recordservice.dto.campaign.CreateCampaignRequest;
import se.yrgo.recordservice.dto.product.AddMusicStockRequest;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.dto.product.MusicStockResponse;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsReleaseDto;
import se.yrgo.recordservice.service.AlbumService;
import se.yrgo.recordservice.service.CampaignService;
import se.yrgo.recordservice.service.MusicProductService;
import se.yrgo.recordservice.service.StockService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
@Profile("demo-seed")
class DemoSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoSeedRunner.class);
    private static final LocalDate START = LocalDate.of(2026, 12, 15);
    private static final LocalDate END = LocalDate.of(2026, 12, 31);
    private static final String ALBUM_INFO =
            "Albuminformation kommer snart. Denna text är tillfälligt skapad för Recordstore-demo.";
    private static final int MAX_ATTEMPTS = 3;

    private final String databaseUrl;
    private final Duration discogsDelay;
    private final DiscogsClient discogs;
    private final MusicProductService products;
    private final AlbumService albums;
    private final StockService stock;
    private final CampaignService campaigns;
    private final TransactionTemplate transactions;

    DemoSeedRunner(
            @Value("${spring.datasource.url}") String databaseUrl,
            @Value("${recordstore.demo-seed.discogs-delay:PT1.2S}") String discogsDelay,
            DiscogsClient discogs,
            MusicProductService products,
            AlbumService albums,
            StockService stock,
            CampaignService campaigns,
            TransactionTemplate transactions) {
        this.databaseUrl = databaseUrl;
        this.discogsDelay = Duration.parse(discogsDelay);
        this.discogs = discogs;
        this.products = products;
        this.albums = albums;
        this.stock = stock;
        this.campaigns = campaigns;
        this.transactions = transactions;
    }

    @Override
    public void run(ApplicationArguments arguments) throws IOException, InterruptedException {
        requireDemoDatabase();
        List<Long> releaseIds = readReleaseIds();
        Collections.shuffle(releaseIds, new Random(20261215L));

        Map<Long, MusicProductResponse> existing = products.getAllMusicProducts().stream()
                .collect(Collectors.toMap(MusicProductResponse::discogsReleaseId, Function.identity()));
        List<MusicProductResponse> ready = new ArrayList<>();
        List<Long> failed = new ArrayList<>();
        int imported = 0;

        for (int index = 0; index < releaseIds.size(); index++) {
            Long releaseId = releaseIds.get(index);
            MusicProductResponse product = existing.get(releaseId);
            if (product != null) {
                ready.add(product);
                continue;
            }

            try {
                DiscogsReleaseDto release = fetchRelease(releaseId);
                if (release == null) {
                    throw new IllegalStateException("Discogs returnerade en tom utgåva");
                }

                DemoStock.ProductDetails details = DemoStock.details(release);
                List<AddMusicStockRequest> rows = DemoStock.rows(index, releaseIds.size(), details.price());
                ready.add(transactions.execute(status -> importProduct(releaseId, release, details, rows)));
                imported++;

                if (details.fallbackPackaging() || details.property() == null) {
                    log.info("Discogs {}: förpackning={} (standardval={}), verifierad egenskap={}",
                            releaseId, details.packaging(), details.fallbackPackaging(), details.property());
                }
            } catch (RestClientResponseException failure) {
                int statusCode = failure.getStatusCode().value();
                if (statusCode == 401 || statusCode == 403) {
                    throw new IllegalStateException("Discogs nekade åtkomst vid utgåva " + releaseId
                            + ". Kontrollera DISCOGS_TOKEN. Slutförda importer finns kvar.");
                }
                failed.add(releaseId);
                log.error("Discogs {} kunde inte importeras: HTTP {}", releaseId, statusCode);
            } catch (RuntimeException failure) {
                failed.add(releaseId);
                log.error("Discogs {} kunde inte importeras: {}", releaseId, failure.getMessage());
            }
        }

        log.info("Demo-seed: {} nya produkter, {} befintliga, {} misslyckade",
                imported, ready.size() - imported, failed.size());
        if (!failed.isEmpty()) {
            throw new IllegalStateException("Importera kvarvarande ID genom att köra igen: " + failed
                    + ". Kampanjerna skapas när hela katalogen finns.");
        }

        transactions.executeWithoutResult(status -> seedCampaigns(ready));
        report(ready);
    }

    private void requireDemoDatabase() {
        boolean localMysql = databaseUrl.matches(
                "jdbc:mysql://(?:127\\.0\\.0\\.1|localhost|product-db)(?::[0-9]+)?/recordservice_demo(?:\\?.*)?");
        boolean testDatabase = databaseUrl.matches(
                "jdbc:h2:(?:mem:|file:[^;]*/)recordservice_demo(?:;.*)?");
        if (!localMysql && !testDatabase) {
            throw new IllegalStateException("Demo-seed kräver den separata lokala databasen recordservice_demo.");
        }
    }

    private List<Long> readReleaseIds() throws IOException {
        Set<Long> unique = new LinkedHashSet<>();
        ClassPathResource file = new ClassPathResource("demo-seed/discogs-ids.txt");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            for (String line : reader.lines().map(String::strip).filter(value -> !value.isEmpty()).toList()) {
                if (!line.matches("[1-9][0-9]*")) {
                    throw new IllegalStateException("Ogiltigt release-ID i demo-seeden: " + line);
                }
                unique.add(Long.valueOf(line));
            }
        }
        if (unique.size() < 20) {
            throw new IllegalStateException("Demo-seeden behöver minst 20 olika utgåvor för kampanjerna.");
        }
        return new ArrayList<>(unique);
    }

    private DiscogsReleaseDto fetchRelease(Long releaseId) throws InterruptedException {
        for (int attempt = 1; ; attempt++) {
            Thread.sleep(discogsDelay);
            try {
                return discogs.getRelease(releaseId);
            } catch (RestClientResponseException failure) {
                int status = failure.getStatusCode().value();
                if (attempt == MAX_ATTEMPTS || (status != 429 && status != 408 && !failure.getStatusCode().is5xxServerError())) {
                    throw failure;
                }
                Duration fallback = Duration.ofSeconds(status == 429 ? 60 : 2L * attempt);
                Duration delay = retryDelay(failure.getResponseHeaders(), fallback);
                log.warn("Discogs {}: HTTP {}, nytt försök om {} sekunder", releaseId, status, delay.toSeconds());
                Thread.sleep(delay);
            } catch (ResourceAccessException failure) {
                if (attempt == MAX_ATTEMPTS) throw failure;
                log.warn("Nätverksfel för Discogs {}, gör ett nytt försök", releaseId);
                Thread.sleep(Duration.ofSeconds(2L * attempt));
            }
        }
    }

    private static Duration retryDelay(HttpHeaders headers, Duration fallback) {
        String retryAfter = headers == null ? null : headers.getFirst(HttpHeaders.RETRY_AFTER);
        if (retryAfter == null) return fallback;
        try {
            return Duration.ofSeconds(Math.max(0, Long.parseLong(retryAfter.trim())));
        } catch (NumberFormatException ignored) {
            try {
                Instant until = ZonedDateTime.parse(retryAfter, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
                Duration delay = Duration.between(Instant.now(), until);
                return delay.isNegative() ? Duration.ZERO : delay;
            } catch (DateTimeParseException invalidDate) {
                return fallback;
            }
        }
    }

    private MusicProductResponse importProduct(
            Long releaseId, DiscogsReleaseDto release, DemoStock.ProductDetails details, List<AddMusicStockRequest> rows) {
        CreateMusicProductRequest request =
                new CreateMusicProductRequest(releaseId, null, details.packaging(), details.property(), null);
        MusicProductResponse product = products.importDiscogsRelease(request, release);
        if (product.albumInfo() == null || product.albumInfo().isBlank()) {
            albums.updateAlbumInfo(product.albumId(), new UpdateAlbumInfoRequest(ALBUM_INFO));
        }
        rows.forEach(row -> stock.addMusicStock(product.id(), row));
        return product;
    }

    private void seedCampaigns(List<MusicProductResponse> ready) {
        List<Long> ids = ready.stream().map(MusicProductResponse::id).collect(Collectors.toCollection(ArrayList::new));
        List<CampaignResponse> existing = campaigns.getAllCampaigns();

        List<CampaignProductRequest> sale = IntStream.range(0, 10)
                .mapToObj(index -> new CampaignProductRequest(ids.get(index), DiscountType.PERCENTAGE,
                        index < 6 ? 10 : index < 9 ? 25 : 50))
                .toList();
        List<CampaignProductRequest> clearance = IntStream.range(0, 10)
                .mapToObj(index -> new CampaignProductRequest(ids.get(index + 10), DiscountType.FIXED_AMOUNT, 10 + index * 20 / 9))
                .toList();
        Collections.shuffle(ids, new Random(20261231L));
        List<CampaignProductRequest> favorites = ids.subList(0, 10).stream()
                .map(id -> new CampaignProductRequest(id, DiscountType.PERCENTAGE, 0))
                .toList();

        ensureCampaign(existing, "Mellandags REA", sale);
        ensureCampaign(existing, "Lagerrensning", clearance);
        ensureCampaign(existing, "Personalens favoriter", favorites);
    }

    private void ensureCampaign(List<CampaignResponse> existing, String name, List<CampaignProductRequest> members) {
        List<CampaignResponse> matches = existing.stream()
                .filter(campaign -> name.equals(campaign.name()) && START.equals(campaign.startDate()) && END.equals(campaign.endDate()))
                .toList();
        if (matches.isEmpty()) {
            campaigns.createCampaign(new CreateCampaignRequest(name, START, END, members, null, null));
        } else {
            Set<CampaignProductRequest> saved = matches.getFirst().products().stream()
                    .map(p -> new CampaignProductRequest(p.productId(), p.discountType(), p.discountValue()))
                    .collect(Collectors.toSet());
            if (matches.size() != 1 || !saved.equals(new HashSet<>(members))) {
                throw new IllegalStateException("Befintlig demokampanj har annat innehåll: " + name
                        + ". Återskapa den separata demodatabasen för en ren seed.");
            }
        }
        log.info("Demokampanj {} ({} till {}): {}", name, START, END, members);
    }

    private void report(List<MusicProductResponse> products) {
        Set<Long> albumIds = new HashSet<>();
        Map<Media, Integer> formats = new EnumMap<>(Media.class);
        int stockRows = 0;
        int newOnly = 0;
        int usedOnly = 0;
        int mixed = 0;
        for (MusicProductResponse product : products) {
            albumIds.add(product.albumId());
            formats.merge(product.media(), 1, Integer::sum);
            List<MusicStockResponse> rows = stock.getMusicStock(product.id());
            stockRows += rows.size();
            boolean fresh = rows.stream().anyMatch(row -> row.mediaCondition() == Condition.NEW);
            boolean used = rows.stream().anyMatch(row -> row.mediaCondition() != Condition.NEW);
            if (fresh && used) mixed++;
            else if (fresh) newOnly++;
            else if (used) usedOnly++;
        }
        log.info("Demolager: {} produkter, {} album, {} lagerposter, format={}",
                products.size(), albumIds.size(), stockRows, formats);
        log.info("Lagerfördelning: {} enbart nya, {} enbart begagnade, {} blandade", newOnly, usedOnly, mixed);
    }
}
