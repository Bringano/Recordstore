package se.yrgo.recordservice.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import se.yrgo.recordservice.domain.music.RecordLabel;
import se.yrgo.recordservice.domain.music.albums.Album;
import se.yrgo.recordservice.domain.music.artists.Artist;
import se.yrgo.recordservice.domain.music.product.MusicProduct;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsRecordLabelDto;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsReleaseDto;
import se.yrgo.recordservice.repository.AlbumRepository;
import se.yrgo.recordservice.repository.MusicProductRepository;
import se.yrgo.recordservice.repository.RecordLabelRepository;

import java.awt.*;
import java.util.List;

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

        if (musicProductRepository.existsByDiscogsReleaseId(request.discogsReleasId())) {
            throw new IllegalArgumentException(
                    "This release already exists"
            );
        }

        DiscogsReleaseDto releaseDto = discogsClient.getRelease(request.discogsReleasId());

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


        // f.f. pictures, genre osv

        MusicProduct product = new MusicProduct();

        product.setArticleNumber("MUS-" + releaseDto.id());
        product.setAlbum(album);
        product.setDiscogsReleaseId(releaseDto.id());
        product.setPackaging(request.packagin());
        product.setPackagingProperty(request.packagingProperty());
        product.setPressing(request.pressing());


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
                        new IllegalArgumentException(
                                "Music product not found"
                        ));

        return toResponse(product);

    }

    private MusicProductResponse toResponse(MusicProduct product) {

        List<String> artistNames = product.getAlbum()
                .getArtists()
                .stream()
                .map(Artist::getName)
                .toList();

        return new MusicProductResponse(
                product.getId(),
                product.getAlbum().getId(),
                product.getAlbum().getName(),
                artistNames,
                product.getDiscogsReleaseId(),
                product.getPackaging()
        );
    }
}
