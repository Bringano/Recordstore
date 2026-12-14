package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
import se.yrgo.recordservice.integration.discogs.DiscogsSearchResponse;
import se.yrgo.recordservice.integration.discogs.dto.DiscogsReleaseDto;

@RestController
@RequestMapping("/api/discogs")
public class DiscogsController {

    private final DiscogsClient discogsClient;

    public DiscogsController(DiscogsClient discogsClient) {
        this.discogsClient = discogsClient;
    }

    @GetMapping("/releases/{releaseId}")
    public DiscogsReleaseDto getRelease(@PathVariable Long releaseId) {
        return discogsClient.getRelease(releaseId);
    }

    @GetMapping("/releases")
    public DiscogsSearchResponse searchReleases(
            @RequestParam(required = false) String artist,
            @RequestParam(required = false) String album,
            @RequestParam(required = false) String format,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "1") int page) {

        if ((artist == null || artist.isBlank())
                && (album == null || album.isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Artist or album is required"
            );
        }

        if (page < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be greater than zero"
            );
        }

        return discogsClient.searchReleases(
                artist, album, format, country, year, page
        );
    }
}
