package se.yrgo.recordservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.recordservice.domain.music.RecordLabel;
import se.yrgo.recordservice.domain.music.albums.Album;
import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.albums.Genre;
import se.yrgo.recordservice.domain.music.artists.Artist;
import se.yrgo.recordservice.domain.music.product.Media;
import se.yrgo.recordservice.domain.music.product.MusicProduct;
import se.yrgo.recordservice.domain.music.product.Track;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.dto.product.TrackResponse;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
import se.yrgo.recordservice.integration.discogs.dto.*;
import se.yrgo.recordservice.repository.AlbumRepository;
import se.yrgo.recordservice.repository.MusicProductRepository;
import se.yrgo.recordservice.repository.RecordLabelRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class MusicProductService {

    private final DiscogsClient discogsClient;
    private final AlbumService albumService;
    private final AlbumRepository albumRepository;
    private final RecordLabelRepository recordLabelRepository;
    private final MusicProductRepository musicProductRepository;

    public MusicProductService(
            DiscogsClient discogsClient,
            AlbumService albumService,
            AlbumRepository albumRepository,
            RecordLabelRepository recordLabelRepository,
            MusicProductRepository musicProductRepository) {

        this.discogsClient = discogsClient;
        this.albumService = albumService;
        this.albumRepository = albumRepository;
        this.recordLabelRepository = recordLabelRepository;
        this.musicProductRepository = musicProductRepository;
    }

    @Transactional
    public MusicProductResponse createMusicProduct(CreateMusicProductRequest request) {
        requireNewRelease(request.discogsReleaseId());
        return createFromRelease(request, discogsClient.getRelease(request.discogsReleaseId()));
    }

    @Transactional
    public MusicProductResponse importDiscogsRelease(CreateMusicProductRequest request, DiscogsReleaseDto release) {
        if (release == null || !Objects.equals(request.discogsReleaseId(), release.id())) {
            throw new IllegalArgumentException("Discogs release does not match the request");
        }
        requireNewRelease(request.discogsReleaseId());
        return createFromRelease(request, release);
    }

    private void requireNewRelease(Long releaseId) {
        if (musicProductRepository.existsByDiscogsReleaseId(releaseId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This release already exists"
            );
        }
    }

    private MusicProductResponse createFromRelease(CreateMusicProductRequest request, DiscogsReleaseDto releaseDto) {
        Album album;

        if (request.albumId() == null) {
            album = albumService.findOrCreateFromDiscogs(releaseDto);
        } else {
            album = albumRepository.findById(request.albumId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Album not found!"
                            ));
        }

        MusicProduct product = new MusicProduct();

        product.setArticleNumber("MUS-" + releaseDto.id());
        product.setAlbum(album);
        product.setDiscogsReleaseId(releaseDto.id());
        Media media = resolveMedia(releaseDto);

        if (request.packaging() != null
                && !request.packaging().isValidFor(media)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Packaging is not valid for media: " + media
            );
        }

        if (request.packagingProperty() != null
                && !request.packagingProperty().isValidFor(media)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Packaging property is not valid for media: " + media
            );
        }

        product.setMedia(media);
        product.setPackaging(request.packaging());
        product.setPackagingProperty(request.packagingProperty());
        product.setPressing(request.pressing());

        String coverImageUrl = null;

        if (releaseDto.images() != null) {
            for (DiscogsImageDto image : releaseDto.images()) {
                String url = image.url();

                if (url == null || url.isBlank()) {
                    continue;
                }

                if (coverImageUrl == null) {
                    coverImageUrl = url;
                }

                if ("primary".equals(image.type())) {
                    coverImageUrl = url;
                    break;
                }
            }
        }

        if (releaseDto.tracklist() != null) {
            for (DiscogsTrackDto trackDto : releaseDto.tracklist()) {

                Track track = new Track(
                        trackDto.position(),
                        trackDto.title(),
                        trackDto.duration(),
                        trackDto.type()
                );

                product.getTracklist().add(track);
            }
        }

        product.setCoverImageUrl(coverImageUrl);

        product.setReleaseYear(releaseDto.year());

        if (releaseDto.recordLabels() != null) {

            for (DiscogsRecordLabelDto recordLabelDto : releaseDto.recordLabels()) {
                RecordLabel recordLabel = recordLabelRepository
                        .findByDiscogsId(recordLabelDto.id())
                        .orElseGet(() -> {

                            RecordLabel newRecordLabel = new RecordLabel();
                            newRecordLabel.setName(recordLabelDto.name());
                            newRecordLabel.setDiscogsId(recordLabelDto.id());

                            return recordLabelRepository.save(newRecordLabel);
                        });

                product.getRecordLabels().add(recordLabel);
            }
        }

        MusicProduct saved = musicProductRepository.save(product);



        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public MusicProductResponse getMusicProduct(Long id) {

        MusicProduct product = musicProductRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Music product not found"
                        ));

        return toResponse(product);

    }

    @Transactional(readOnly = true)
    public List<MusicProductResponse> getAllMusicProducts() {

        return musicProductRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MusicProductResponse> getMusicProductsByDepartment(
            Department department) {

        return musicProductRepository.findByDepartment(department)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // HELPER METHODS

    private MusicProductResponse toResponse(MusicProduct product) {

        Album album = product.getAlbum();

        List<String> artists = album.getArtists()
                .stream()
                .map(Artist::getName)
                .toList();

        List<Department> departments = album.getDepartments()
                .stream()
                .toList();

        List<String> genres = album.getGenres()
                .stream()
                .map(Genre::getName)
                .toList();

        List<String> recordLabels = product.getRecordLabels()
                .stream()
                .map(RecordLabel::getName)
                .toList();

        List<TrackResponse> tracklist = product.getTracklist()
                .stream()
                .map(track -> new TrackResponse(
                        track.getPosition(),
                        track.getTitle(),
                        track.getDuration(),
                        track.getType()
                ))
                .toList();

        return new MusicProductResponse(
                product.getId(),
                product.getArticleNumber(),

                album.getId(),
                album.getName(),
                album.getDiscogsMasterId(),
                album.getInfo(),
                artists,
                departments,
                genres,

                product.getDiscogsReleaseId(),
                product.getReleaseYear(),
                product.getMedia(),
                product.getPackaging(),
                product.getPackagingProperty(),
                product.getPressing(),
                product.getCoverImageUrl(),
                recordLabels,

                tracklist
        );
    }

    public static Media resolveMedia(DiscogsReleaseDto releaseDto) {

        if (releaseDto.formats() == null || releaseDto.formats().isEmpty()) {
            return Media.OTHER;
        }

        for (DiscogsFormatDto format : releaseDto.formats()) {

            if (format == null || format.name() == null) {
                continue;
            }

            switch (format.name().trim().toLowerCase(Locale.ROOT)) {
                case "vinyl":
                    return Media.VINYL;
                case "cd":
                    return Media.CD;
                case "cassette":
                    return Media.CASSETTE;
            }

        }

        return Media.OTHER;
    }
}
