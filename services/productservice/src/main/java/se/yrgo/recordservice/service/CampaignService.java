
package se.yrgo.recordservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.server.ResponseStatusException;
import se.yrgo.recordservice.domain.campaigns.Campaign;
import se.yrgo.recordservice.domain.campaigns.CampaignProduct;
import se.yrgo.recordservice.domain.campaigns.DiscountType;
import se.yrgo.recordservice.domain.music.product.MusicProduct;

import se.yrgo.recordservice.dto.campaign.*;

import se.yrgo.recordservice.repository.CampaignRepository;
import se.yrgo.recordservice.repository.CampaignProductRepository;
import se.yrgo.recordservice.repository.MusicProductRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignProductRepository campaignProductRepository;
    private final MusicProductRepository musicProductRepository;

    public CampaignService(
            CampaignRepository campaignRepository,
            CampaignProductRepository campaignProductRepository,
            MusicProductRepository musicProductRepository) {

        this.campaignRepository = campaignRepository;
        this.campaignProductRepository = campaignProductRepository;
        this.musicProductRepository = musicProductRepository;
    }

    @Transactional
    public CampaignResponse createCampaign(CreateCampaignRequest request) {

        // Validate campaign information
        validateCampaignRequest(request);

        // Create campaign
        Campaign campaign = new Campaign();
        campaign.setName(request.name());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());

        campaign = campaignRepository.save(campaign);

        // Create campaign products
        List<CampaignProduct> campaignProducts = new ArrayList<>();
        Set<Long> addedProductIds = new HashSet<>();

        for (CampaignProductRequest item : request.products()) {

            if (item == null || item.productId() == null) {
                throw new IllegalArgumentException("Product ID is required");
            }

            if (!addedProductIds.add(item.productId())) {
                throw new IllegalArgumentException(
                        "Product appears more than once in campaign");
            }

            validateDiscount(item);

            MusicProduct product = musicProductRepository
                    .findById(item.productId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Product not found: " + item.productId()));

            CampaignProduct campaignProduct = new CampaignProduct();
            campaignProduct.setCampaign(campaign);
            campaignProduct.setProduct(product);
            campaignProduct.setDiscountType(item.discountType());
            campaignProduct.setDiscountValue(item.discountValue());

            campaignProducts.add(campaignProduct);
        }

        campaignProductRepository.saveAll(campaignProducts);

        return toResponse(campaign);
    }


    @Transactional(readOnly = true)
    public CampaignResponse getCampaign(Long id) {

        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found"
                ));

        return toResponse(campaign);
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> getAllCampaigns() {

        return campaignRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CampaignResponse> getActiveCampaigns() {

        LocalDate today = LocalDate.now(ZoneId.of("Europe/Zurich"));

        return campaignRepository
                .findByStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        today, today
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CampaignResponse updateCampaign(Long campaignId, CreateCampaignRequest request) {

        // Find campaign
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found"
                ));
        // Validate campaign information
        validateCampaignRequest(request);

        // Add campaign products

        Set<Long> addedProductIds = new HashSet<>();

        for (CampaignProductRequest item : request.products()) {

            if (item == null || item.productId() == null) {
                throw new IllegalArgumentException("Product ID is required");
            }

            if (!addedProductIds.add(item.productId())) {
                throw new IllegalArgumentException(
                        "Product appears more than once in campaign");
            }

            validateDiscount(item);

        }

        List<CampaignProduct> existingProducts = campaignProductRepository.findByCampaignId(campaignId);

        Map<Long, CampaignProduct> existingByProductId =
                existingProducts.stream()
                        .collect(Collectors.toMap(
                                cp -> cp.getProduct().getId(),
                                Function.identity()
                        ));

        // Update existing connections or add new ones
        for (CampaignProductRequest item : request.products()) {

            CampaignProduct existing =
                    existingByProductId.get(item.productId());

            if (existing != null) {

                // Product is already in campaign: update discount
                existing.setDiscountType(item.discountType());
                existing.setDiscountValue(item.discountValue());

            } else {

                // Product is new to campaign
                MusicProduct product = musicProductRepository
                        .findById(item.productId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found: " + item.productId()
                        ));

                CampaignProduct campaignProduct = new CampaignProduct();
                campaignProduct.setCampaign(campaign);
                campaignProduct.setProduct(product);
                campaignProduct.setDiscountType(item.discountType());
                campaignProduct.setDiscountValue(item.discountValue());

                campaignProductRepository.save(campaignProduct);
            }
        }

        // Remove products that are no longer in the campaign
        for (CampaignProduct existing : existingProducts) {

            if (!addedProductIds.contains(existing.getProduct().getId())) {
                campaignProductRepository.delete(existing);
            }
        }

        campaign.setName(request.name());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());

        campaignProductRepository.flush();

        return toResponse(campaign);
    }

    // HELPER METHODS

    private CampaignResponse toResponse(Campaign campaign) {

        List<CampaignProductResponse> products =
                campaignProductRepository.findByCampaignId(campaign.getId())
                        .stream()
                        .map(cp -> new CampaignProductResponse(
                                cp.getProduct().getId(),
                                cp.getDiscountType(),
                                cp.getDiscountValue()
                        ))
                        .toList();

        return new CampaignResponse(
                campaign.getId(),
                campaign.getName(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                products
        );
    }

    private void validateDiscount(CampaignProductRequest item) {

        if (item.discountType() == null) {
            throw new IllegalArgumentException("Discount type is required");
        }

        int value = item.discountValue();

        if (value < 0) {
            throw new IllegalArgumentException(
                    "Discount value cannot be negative");
        }

        if (item.discountType() == DiscountType.PERCENTAGE && value > 100) {
            throw new IllegalArgumentException(
                    "Percentage cannot exceed 100");
        }
    }

    private void validateCampaignRequest(CreateCampaignRequest request) {

        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("Campaign name is required");
        }

        if (request.startDate() == null || request.endDate() == null) {
            throw new IllegalArgumentException("Start and end dates are required");
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (request.products() == null || request.products().isEmpty()) {
            throw new IllegalArgumentException(
                    "Campaign must contain at least one product");
        }
    }
}
