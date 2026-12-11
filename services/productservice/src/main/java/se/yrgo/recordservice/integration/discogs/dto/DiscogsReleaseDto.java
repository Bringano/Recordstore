package se.yrgo.recordservice.integration.discogs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.albums.Genre;

import java.util.List;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiscogsReleaseDto(
        Long id,
        @JsonProperty("master_id") Long masterId,
        String title,
        Integer year,
        List<DiscogsArtistDto> artists,
        List<DiscogsFormatDto> formats,

        @JsonProperty("labels")
        List<DiscogsRecordLabelDto> recordLabels,
        Set<String> genres,
        Set<String> styles,
        List<DiscogsImageDto> images,
        List<DiscogsTrackDto> tracklist
) {
}
