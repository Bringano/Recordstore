package se.yrgo.recordservice.domain.music.product;

import java.util.Set;

public enum PackagingProperty {

    COLORED_JEWEL_CASE(Media.CD),
    COLORED_VINYL(Media.VINYL),
    PICTURE_DISC(Media.VINYL),

    LIMITED_EDITION(Media.VINYL, Media.CD, Media.CASSETTE),
    SHRINK_WRAPPED(Media.VINYL, Media.CD, Media.CASSETTE),
    OBI_STRIP(Media.VINYL, Media.CD, Media.CASSETTE);

    private final Set<Media> allowedFormats;

    PackagingProperty(Media... formats) {
        this.allowedFormats = Set.of(formats);
    }

    public boolean isValidFor(Media media) {
        return allowedFormats.contains(media);
    }
}

