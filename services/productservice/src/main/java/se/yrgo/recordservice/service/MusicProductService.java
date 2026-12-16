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
import se.yrgo.recordservice.dto.product.CreateManualMusicProductRequest;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.dto.product.TrackResponse;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
import se.yrgo.recordservice.integration.discogs.dto.*;
import se.yrgo.recordservice.repository.*;

import java.util.*;

@Service
public class MusicProductService {

    private final DiscogsClient discogsClient;
    private final AlbumService albumService;
    private final AlbumRepository albumRepository;
    private final RecordLabelRepository recordLabelRepository;
    private final MusicProductRepository musicProductRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;

    public MusicProductService(
            DiscogsClient discogsClient,
            AlbumService albumService,
            AlbumRepository albumRepository,
            RecordLabelRepository recordLabelRepository,
            MusicProductRepository musicProductRepository, ArtistRepository artistRepository, GenreRepository genreRepository) {

        this.discogsClient = discogsClient;
        this.albumService = albumService;
        this.albumRepository = albumRepository;
        this.recordLabelRepository = recordLabelRepository;
        this.musicProductRepository = musicProductRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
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


    @Transactional
    public MusicProductResponse createManualMusicProduct(
            CreateManualMusicProductRequest request) {

        // Validate request
        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request is required"
            );
        }

        if (request.media() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Media is required"
            );
        }

        if (request.releaseYear() != null
                && (request.releaseYear() < 1877
                || request.releaseYear() > 2100)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid release year"
            );
        }

        if (request.packaging() != null
                && !request.packaging().isValidFor(request.media())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Packaging is not valid for media"
            );
        }

        if (request.packagingProperty() != null
                && !request.packagingProperty().isValidFor(request.media())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Packaging property is not valid for media"
            );
        }

        // Find or create album
        Album album;

        if (request.albumId() != null) {
            album = albumRepository.findById(request.albumId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Album not found"
                    ));
        } else {
            album = createManualAlbum(request);
        }

        // Create product
        MusicProduct product = new MusicProduct();

        product.setArticleNumber(
                "MUS-MAN-" + UUID.randomUUID()
        );

        product.setAlbum(album);
        product.setDiscogsReleaseId(null);
        product.setReleaseYear(request.releaseYear());
        product.setMedia(request.media());
        product.setPackaging(request.packaging());
        product.setPackagingProperty(request.packagingProperty());
        product.setPressing(request.pressing());
        product.setCoverImageUrl(request.coverImageUrl());

        // Add record labels
        if (request.recordLabels() != null) {
            for (String name : request.recordLabels()) {

                String labelName = requireName(name, "Record label");

                RecordLabel label = recordLabelRepository
                        .findByNameIgnoreCase(labelName)
                        .orElseGet(() -> {
                            RecordLabel newLabel = new RecordLabel();
                            newLabel.setName(labelName);
                            return recordLabelRepository.save(newLabel);
                        });

                product.getRecordLabels().add(label);
            }
        }

        // Add tracklist
        if (request.tracklist() != null) {
            for (TrackResponse track : request.tracklist()) {

                if (track == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid track"
                    );
                }

                String title = requireName(track.title(), "Track title");

                product.getTracklist().add(new Track(
                        track.position(),
                        title,
                        track.duration(),
                        track.type()
                ));
            }
        }

        // Save and return product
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

    private String requireName(String value, String field) {

        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " is required"
            );
        }

        return value.trim();
    }

    private Album createManualAlbum(
            CreateManualMusicProductRequest request) {

        String title = requireName(request.albumTitle(), "Album title");

        if (request.artists() == null || request.artists().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one artist is required"
            );
        }

        Album album = new Album();
        album.setName(title);
        album.setInfo(request.albumInfo());
        album.setDiscogsMasterId(null);

        if (request.departments() != null) {
            album.setDepartments(request.departments());
        } else {
            album.setDepartments(new HashSet<>());
        }

        // Find or create artists
        for (String name : request.artists()) {

            String artistName = requireName(name, "Artist");

            Artist artist = artistRepository
                    .findByNameIgnoreCase(artistName)
                    .orElseGet(() -> {
                        Artist newArtist = new Artist();
                        newArtist.setName(artistName);
                        return artistRepository.save(newArtist);
                    });

            album.getArtists().add(artist);
        }

        // Find or create genres
        if (request.genres() != null) {
            for (String name : request.genres()) {

                String genreName = requireName(name, "Genre");

                Genre genre = genreRepository
                        .findByName(genreName)
                        .orElseGet(() -> {
                            Genre newGenre = new Genre();
                            newGenre.setName(genreName);
                            return genreRepository.save(newGenre);
                        });

                album.getGenres().add(genre);
            }
        }

        return albumRepository.save(album);
    }
}
