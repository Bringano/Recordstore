package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.product.Media;
import se.yrgo.recordservice.domain.music.product.Packaging;
import se.yrgo.recordservice.domain.music.product.PackagingProperty;

import java.util.List;
import java.util.Set;

public record CreateManualMusicProductRequest(
        // Album
        Long albumId,
        String albumTitle,
        String albumInfo,
        List<String> artists,
        Set<Department> departments,
        List<String> genres,

        // Specific release
        Integer releaseYear,
        Media media,
        Packaging packaging,
        PackagingProperty packagingProperty,
        String pressing,
        String coverImageUrl,
        List<String> recordLabels,

        // Tracklist
        List<TrackResponse> tracklist
) {
}
