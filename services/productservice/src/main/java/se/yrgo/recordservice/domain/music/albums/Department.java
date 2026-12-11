package se.yrgo.recordservice.domain.music.albums;

public enum Department {
    BLUES,
    BRASS_AND_MILITARY,
    CHILDRENS,
    CLASSICAL,
    ELECTRONIC,
    FOLK_WORLD_AND_COUNTRY,
    FUNK_AND_SOUL,
    HIP_HOP,
    JAZZ,
    LATIN,
    NON_MUSIC,
    POP,
    REGGAE,
    ROCK,
    STAGE_AND_SCREEN;

    public static Department fromDiscogs(String genre) {
        return switch (genre) {
            case "Blues" -> BLUES;
            case "Brass & Military" -> BRASS_AND_MILITARY;
            case "Children's" -> CHILDRENS;
            case "Classical" -> CLASSICAL;
            case "Electronic" -> ELECTRONIC;
            case "Folk, World, & Country" -> FOLK_WORLD_AND_COUNTRY;
            case "Funk / Soul" -> FUNK_AND_SOUL;
            case "Hip Hop" -> HIP_HOP;
            case "Jazz" -> JAZZ;
            case "Latin" -> LATIN;
            case "Non-Music" -> NON_MUSIC;
            case "Pop" -> POP;
            case "Reggae" -> REGGAE;
            case "Rock" -> ROCK;
            case "Stage & Screen" -> STAGE_AND_SCREEN;
            default -> throw new IllegalArgumentException(
                    "Unknown Discogs genre: " + genre
            );
        };
    }
}
