package se.yrgo.recordservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.recordservice.domain.music.albums.Album;
import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.albums.Genre;
import se.yrgo.recordservice.domain.music.artists.Artist;
import se.yrgo.recordservice.dto.album.AlbumResponse;
import se.yrgo.recordservice.dto.album.CreateAlbumRequest;
import se.yrgo.recordservice.dto.album.UpdateAlbumInfoRequest;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsArtistDto;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsReleaseDto;
import se.yrgo.recordservice.repository.AlbumRepository;
import se.yrgo.recordservice.repository.ArtistRepository;
import se.yrgo.recordservice.repository.GenreRepository;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final GenreRepository genreRepository;

    public AlbumService(
            AlbumRepository albumRepository,
            ArtistRepository artistRepository,
            GenreRepository genreRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.genreRepository = genreRepository;
    }

    @Transactional
    public Album findOrCreateFromDiscogs(DiscogsReleaseDto releaseDto) {

        Long masterId = releaseDto.masterId();

        if (masterId != null && masterId > 0) {
            Optional<Album> existing =
                    albumRepository.findByDiscogsMasterId(masterId);

            if (existing.isPresent()) {
                return existing.get();
            }
        }

        Album album = new Album();

        album.setName(releaseDto.title());
        album.setDiscogsMasterId( masterId != null && masterId > 0 ? masterId : null);

        if (releaseDto.genres() != null) {
            album.setDepartments(
                    releaseDto.genres().stream()
                            .map(Department::fromDiscogs)
                            .collect(Collectors.toSet())
            );
        }

        if (releaseDto.styles() != null) {
            for (String style : releaseDto.styles()) {

                Genre genre = genreRepository.findByName(style)
                        .orElseGet(() -> {
                            Genre newGenre = new Genre();
                            newGenre.setName(style);
                            return genreRepository.save(newGenre);
                        });

                album.getGenres().add(genre);
            }
        }

        if (releaseDto.artists() != null) {
            for (DiscogsArtistDto artistDto : releaseDto.artists()) {

                Artist artist = artistRepository
                        .findByDiscogsId(artistDto.id())
                        .orElseGet(() -> {
                            Artist newArtist = new Artist();
                            newArtist.setName(artistDto.name());
                            newArtist.setDiscogsId(artistDto.id());

                            return artistRepository.save(newArtist);
                        });

                album.getArtists().add(artist);
            }
        }

        return albumRepository.save(album);
    }

    @Transactional
    public AlbumResponse createAlbum(CreateAlbumRequest request) {

        Album album = new Album();
        album.setName(request.name());

        if (request.artistsIds() != null) {
            for (Long artistId : request.artistsIds()) {

                Artist artist = artistRepository.findById(artistId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Artist not found: " + artistId
                                ));

                album.getArtists().add(artist);
            }
        }

        if (request.info() != null) {
            album.setInfo(request.info());
        }

        if (request.departments() != null) {
            album.setDepartments(request.departments());
        }

        if (request.genreIds() != null) {
            for (Long genreId : request.genreIds()) {

                Genre genre = genreRepository.findById(genreId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Genre not found: " + genreId
                                ));

                album.getGenres().add(genre);
            }
        }

        Album saved = albumRepository.save(album);

        return new AlbumResponse(
                saved.getId(),
                saved.getName(),
                saved.getDiscogsMasterId()
        );
    }

    @Transactional
    public void updateAlbumInfo(Long albumId, UpdateAlbumInfoRequest request) {

        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Album not found"
                ));

        if (request.info() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Album info is required"
            );
        }

        album.setInfo(request.info());
    }
}
