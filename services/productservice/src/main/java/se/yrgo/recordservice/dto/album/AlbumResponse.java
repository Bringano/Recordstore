package se.yrgo.recordservice.dto.album;

public record AlbumResponse(
        Long id,
        String name,
        Long discogsMasterId
) {
}
