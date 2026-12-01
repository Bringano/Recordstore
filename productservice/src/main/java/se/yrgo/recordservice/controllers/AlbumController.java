package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.dto.album.AlbumResponse;
import se.yrgo.recordservice.dto.album.CreateAlbumRequest;
import se.yrgo.recordservice.service.AlbumService;

@RestController
@RequestMapping("/albums")
public class AlbumController {

    private final AlbumService albumService;


    public AlbumController(AlbumService albumService) {
        this.albumService = albumService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumResponse createAlbum(
            @RequestBody CreateAlbumRequest request
            ) {
        return albumService.createAlbum(request);
    }
}
