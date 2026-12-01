package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.service.MusicProductService;

@RestController
@RequestMapping("/music-products")
public class MusicProductController {

    private final MusicProductService musicProductService;

    public MusicProductController(MusicProductService musicProductService) {
        this.musicProductService = musicProductService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MusicProductResponse createMusicProduct(@RequestBody CreateMusicProductRequest request) {
        return musicProductService.createMusicProduct(request);
    }
}
