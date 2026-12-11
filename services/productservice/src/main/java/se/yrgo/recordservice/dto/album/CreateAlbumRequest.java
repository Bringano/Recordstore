package se.yrgo.recordservice.dto.album;

import se.yrgo.recordservice.domain.music.albums.Department;

import java.util.Set;

public record CreateAlbumRequest(
        String name,
        Set<Long> artistsIds,
        Set<Department> departments,
        Set<Long> genreIds,
        String info
) {
}
