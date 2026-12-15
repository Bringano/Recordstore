package se.yrgo.recordservice.seed;

import se.yrgo.recordservice.domain.music.product.Media;
import se.yrgo.recordservice.domain.music.product.Packaging;
import se.yrgo.recordservice.domain.music.product.PackagingProperty;
import se.yrgo.recordservice.domain.music.stockitem.Condition;
import se.yrgo.recordservice.domain.stockitem.ItemType;
import se.yrgo.recordservice.dto.product.AddMusicStockRequest;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsFormatDto;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsReleaseDto;
import se.yrgo.recordservice.service.MusicProductService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

final class DemoStock {

    private static final List<Condition> USED_CONDITIONS = List.of(
            Condition.MINT, Condition.NEAR_MINT, Condition.VERY_GOOD_PLUS, Condition.VERY_GOOD,
            Condition.GOOD_PLUS, Condition.GOOD, Condition.FAIR, Condition.POOR
    );

    static ProductDetails details(DiscogsReleaseDto release) {
        Media media = MusicProductService.resolveMedia(release);
        Set<String> descriptions = descriptions(release, media);
        Packaging identified = identifiedPackaging(descriptions);
        if (identified != null && !identified.isValidFor(media)) {
            identified = null;
        }
        Packaging packaging = identified != null ? identified : defaultPackaging(media);
        PackagingProperty property = property(descriptions, media);
        int price = switch (media) {
            case VINYL -> 250;
            case CASSETTE -> property == PackagingProperty.LIMITED_EDITION ? 300 : 180;
            case CD, OTHER -> 139;
        };
        return new ProductDetails(packaging, property, BigDecimal.valueOf(price), identified == null);
    }

    static List<AddMusicStockRequest> rows(int index, int total, BigDecimal newPrice) {
        int newOnly = Math.round(total * 0.60f);
        int usedOnly = Math.round(total * 0.25f);
        List<AddMusicStockRequest> rows = new ArrayList<>(2);
        if (index < newOnly || index >= newOnly + usedOnly) {
            rows.add(new AddMusicStockRequest(ItemType.NEW, 100, null, null, newPrice));
        }
        if (index >= newOnly) {
            int usedIndex = index - newOnly;
            int mediaRank = usedIndex % USED_CONDITIONS.size();
            int sleeveRank = (usedIndex + usedIndex / USED_CONDITIONS.size()) % USED_CONDITIONS.size();
            int percent = 95 - mediaRank * 5 - sleeveRank * 2;
            BigDecimal usedPrice = newPrice.multiply(BigDecimal.valueOf(percent))
                    .movePointLeft(2)
                    .setScale(0, RoundingMode.HALF_UP)
                    .max(BigDecimal.ONE);
            rows.add(new AddMusicStockRequest(ItemType.SECOND_HAND, 1,
                    USED_CONDITIONS.get(mediaRank), USED_CONDITIONS.get(sleeveRank), usedPrice));
        }
        return rows;
    }

    private static Set<String> descriptions(DiscogsReleaseDto release, Media media) {
        if (release.formats() == null) {
            return Set.of();
        }
        return release.formats().stream()
                .filter(Objects::nonNull)
                .filter(format -> normalize(format.name()).equals(normalize(media.name())))
                .map(DiscogsFormatDto::descriptions)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .map(DemoStock::normalize)
                .collect(Collectors.toSet());
    }

    private static Packaging identifiedPackaging(Set<String> descriptions) {
        if (descriptions.contains("trifold")) return Packaging.TRIFOLD;
        if (descriptions.contains("gatefold")) return Packaging.GATEFOLD;
        if (descriptions.contains("digipak")) return Packaging.DIGIPAK;
        if (descriptions.contains("digisleeve")) return Packaging.DIGISLEEVE;
        if (descriptions.contains("jewel case")) return Packaging.JEWEL_CASE;
        return null;
    }

    private static Packaging defaultPackaging(Media media) {
        return switch (media) {
            case VINYL -> Packaging.STANDARD_SLEEVE;
            case CD -> Packaging.JEWEL_CASE;
            case CASSETTE -> Packaging.CASSETTE_CASE;
            case OTHER -> null;
        };
    }

    private static PackagingProperty property(Set<String> descriptions, Media media) {
        if (descriptions.contains("picture disc") && PackagingProperty.PICTURE_DISC.isValidFor(media)) {
            return PackagingProperty.PICTURE_DISC;
        }
        if (descriptions.contains("limited edition") && PackagingProperty.LIMITED_EDITION.isValidFor(media)) {
            return PackagingProperty.LIMITED_EDITION;
        }
        return null;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    record ProductDetails(Packaging packaging, PackagingProperty property, BigDecimal price, boolean fallbackPackaging) {}
}
