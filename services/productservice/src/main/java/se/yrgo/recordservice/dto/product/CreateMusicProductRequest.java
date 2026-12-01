package se.yrgo.recordservice.dto.product;

import se.yrgo.recordservice.domain.music.product.Packaging;
import se.yrgo.recordservice.domain.music.product.PackagingProperty;

public record CreateMusicProductRequest(
        Long discogsReleasId,
        Long albumId,
        Packaging packagin,
        PackagingProperty packagingProperty,
        String pressing
) {
}
