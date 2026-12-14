package se.yrgo.recordservice.integration.discogs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsSearchResultDto;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DiscogsSearchResponse(
        Pagination pagination,
        List<DiscogsSearchResultDto> results
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Pagination(
            int page,
            int pages,
            @JsonProperty("per_page")
            int perPage,
            int items
    ) {}
}
