package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.product.Packaging;

public record MusicProductResponse(
        Long id,
        Long albumId,
        Long discogsReleaseId,
        Packaging packaging
) {
}
