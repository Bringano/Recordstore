package se.yrgo.recordservice.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.yrgo.recordservice.integration.discogs.DiscogsClient;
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
}
