package se.yrgo.recordservice.integration.discogs.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiscogsSearchResultDto(
        Long id,
        String title,
        Integer year,
        String country,
        String thumb,
        List<String> format,
        List<String> label,
        String catno
) {
}
