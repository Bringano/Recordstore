package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.dto.product.AddMusicStockRequest;
import se.yrgo.recordservice.dto.product.CreateMusicProductRequest;
import se.yrgo.recordservice.dto.product.MusicProductResponse;
import se.yrgo.recordservice.dto.product.MusicStockResponse;
import se.yrgo.recordservice.service.MusicProductService;
import se.yrgo.recordservice.service.StockService;

import java.util.List;

@RestController
@RequestMapping("/api/music-products")
public class MusicProductController {

    private final MusicProductService musicProductService;
    private final StockService stockService;

    public MusicProductController(MusicProductService musicProductService, StockService stockService) {
        this.musicProductService = musicProductService;
        this.stockService = stockService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MusicProductResponse createMusicProduct(@RequestBody CreateMusicProductRequest request) {
        return musicProductService.createMusicProduct(request);
    }

    @GetMapping("/{id}")
    public MusicProductResponse getMusicProduct(
            @PathVariable Long id) {

        return musicProductService.getMusicProduct(id);
    }

    @GetMapping("/{id}/stock")
    public List<MusicStockResponse> getMusicStock(
            @PathVariable Long id) {

        return stockService.getMusicStock(id);
    }

    @GetMapping
    public List<MusicProductResponse> getAllMusicProducts() {
        return musicProductService.getAllMusicProducts();
    }

    @GetMapping("/stock/available")
    public List<MusicStockResponse> getAllAvailableStock() {
        return stockService.getAllAvailableStock();
    }

    @GetMapping("/department/{department}")
    public List<MusicProductResponse> getMusicProductsByDepartment(
            @PathVariable Department department) {

        return musicProductService.getMusicProductsByDepartment(department);
    }

    @PostMapping("{productId}/stock")
    @ResponseStatus(HttpStatus.CREATED)
    public void addMusicStock(
            @PathVariable Long productId,
            @RequestBody AddMusicStockRequest request
            ) {
        stockService.addMusicStock(productId, request);
    }
}
