package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.dto.album.AlbumResponse;
import se.yrgo.recordservice.dto.album.CreateAlbumRequest;
import se.yrgo.recordservice.dto.album.UpdateAlbumInfoRequest;
import se.yrgo.recordservice.service.AlbumService;

@RestController
@RequestMapping("/api/albums")
public class AlbumController {

    private final AlbumService albumService;

    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumResponse createAlbum(@RequestBody CreateAlbumRequest request) {
        return albumService.createAlbum(request);
    }

    @PatchMapping("/{albumId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateAlbumInfo(
            @PathVariable Long albumId,
            @RequestBody UpdateAlbumInfoRequest request) {

        albumService.updateAlbumInfo(albumId, request);
    }
}
