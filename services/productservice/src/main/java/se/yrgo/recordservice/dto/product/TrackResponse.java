package se.yrgo.recordservice.dto.product;

public record TrackResponse(
        String position,
        String title,
        String duration,
        String type
) {
}
