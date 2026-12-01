package se.yrgo.recordservice.dto.album;

import java.util.Set;

public record CreateAlbumRequest(
        String name,
        Set<Long> artistsIds,
        Set<Long> genreIds,
        String info
) {
}
