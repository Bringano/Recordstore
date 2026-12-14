package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.product.Media;
import se.yrgo.recordservice.domain.music.product.Packaging;
import se.yrgo.recordservice.domain.music.product.PackagingProperty;

import java.util.List;

public record MusicProductResponse(

        // Produkt
        Long id,
        String articleNumber,

        // Album
        Long albumId,
        String albumTitle,
        Long discogsMasterId,
        String albumInfo,
        List<String> artists,
        List<Department> departments,
        List<String> genres,

        // Utgåva
        Long discogsReleaseId,
        Integer releaseYear,
        Media media,
        Packaging packaging,
        PackagingProperty packagingProperty,
        String pressing,
        String coverImageUrl,
        List<String> recordLabels,

        // Låtlista
        List<TrackResponse> tracklist

) {}