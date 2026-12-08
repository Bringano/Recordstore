package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.product.Packaging;

import java.util.List;

public record MusicProductResponse(
        Long id,
        Long albumId,
        String albumTitle,
        List<String> artists,
        Long discogsReleaseId,
        Packaging packaging
) {
}
