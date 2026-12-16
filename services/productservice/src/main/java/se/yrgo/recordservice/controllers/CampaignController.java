package se.yrgo.recordservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.recordservice.dto.campaign.*;
import se.yrgo.recordservice.service.CampaignService;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse createCampaign(@RequestBody CreateCampaignRequest request) {
        return campaignService.createCampaign(request);
    }

    @PutMapping("/{id}")
    public CampaignResponse updateCampaign(
            @PathVariable Long id,
            @RequestBody UpdateCampaignRequest request) {

        return campaignService.updateCampaign(id, request);
    }

    @PostMapping("/{campaignId}/products")
    public CampaignResponse addCampaignProducts(
            @PathVariable Long campaignId,
            @RequestBody AddCampaignProductsRequest request) {

        return campaignService.addCampaignProducts(campaignId, request);
    }

    @PutMapping("/{campaignId}/products/{productId}")
    public CampaignProductResponse updateCampaignProduct(
            @PathVariable Long campaignId,
            @PathVariable Long productId,
            @RequestBody UpdateCampaignProductRequest request) {

        return campaignService.updateCampaignProduct(
                campaignId,
                productId,
                request
        );
    }

    @GetMapping
    public List<CampaignResponse> getActiveCampaigns() {
        return campaignService.getActiveCampaigns();
    }

    @GetMapping("/{id}")
    public CampaignResponse getCampaign(@PathVariable Long id) {
        return campaignService.getCampaign(id);
    }

    @GetMapping("/all")
    public List<CampaignResponse> getAllCampaigns() {
        return campaignService.getAllCampaigns();
    }

    @DeleteMapping("/{campaignId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCampaignProduct(
            @PathVariable Long campaignId,
            @PathVariable Long productId) {

        campaignService.removeCampaignProduct(campaignId, productId);
    }
}
