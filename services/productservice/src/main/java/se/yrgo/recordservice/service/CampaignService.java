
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

        validateDefaultDiscount(
                request.defaultDiscountType(),
                request.defaultDiscountValue()
        );

        // Create campaign
        Campaign campaign = new Campaign();
        campaign.setName(request.name());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setDefaultDiscountType(request.defaultDiscountType());
        campaign.setDefaultDiscountValue(request.defaultDiscountValue());

        campaign = campaignRepository.save(campaign);

        // Create campaign products (optional)
        if (request.products() != null && !request.products().isEmpty()) {

            List<CampaignProduct> campaignProducts = new ArrayList<>();
            Set<Long> addedProductIds = new HashSet<>();

            for (CampaignProductRequest item : request.products()) {

                // Validate product ID
                if (item == null || item.productId() == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Product ID is required"
                    );
                }

                // Prevent duplicate products
                if (!addedProductIds.add(item.productId())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Product appears more than once in campaign"
                    );
                }

                // Validate discount
                try {
                    validateDiscount(item);
                } catch (IllegalArgumentException ex) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            ex.getMessage(),
                            ex
                    );
                }

                // Find product
                MusicProduct product = musicProductRepository
                        .findById(item.productId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found: " + item.productId()
                        ));

                // Create campaign-product connection
                CampaignProduct campaignProduct = new CampaignProduct();
                campaignProduct.setCampaign(campaign);
                campaignProduct.setProduct(product);
                campaignProduct.setDiscountType(item.discountType());
                campaignProduct.setDiscountValue(item.discountValue());

                campaignProducts.add(campaignProduct);
            }

            // Save all campaign-product connections
            campaignProductRepository.saveAll(campaignProducts);
        }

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
    public CampaignResponse updateCampaign(
            Long campaignId,
            UpdateCampaignRequest request) {

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found"
                ));

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request is required"
            );
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Campaign name is required"
            );
        }

        if (request.startDate() == null || request.endDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start and end dates are required"
            );
        }

        if (request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End date cannot be before start date"
            );
        }

        validateDefaultDiscount(
                request.defaultDiscountType(),
                request.defaultDiscountValue()
        );


        campaign.setName(request.name());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setDefaultDiscountType(request.defaultDiscountType());
        campaign.setDefaultDiscountValue(request.defaultDiscountValue());


        return toResponse(campaign);
    }

    @Transactional
    public CampaignResponse addCampaignProducts(Long campaignId, AddCampaignProductsRequest request) {

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campaign not found"
                ));

        LocalDate today = LocalDate.now(ZoneId.of("Europe/Stockholm"));

        if (today.isBefore(campaign.getStartDate())
                || today.isAfter(campaign.getEndDate())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Campaign is not active"
            );
        }

        if (request == null
                || request.products() == null
                || request.products().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one product is required"
            );
        }

        Set<Long> existingProductIds =
                campaignProductRepository.findByCampaignId(campaignId)
                        .stream()
                        .map(cp -> cp.getProduct().getId())
                        .collect(Collectors.toSet());

        Set<Long> incomingProductIds = new HashSet<>();
        List<CampaignProduct> newProducts = new ArrayList<>();

        for (CampaignProductRequest item : request.products()) {

            if (item == null || item.productId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Product ID is required"
                );
            }

            if (!incomingProductIds.add(item.productId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate product in request: " + item.productId()
                );
            }

            if (existingProductIds.contains(item.productId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Product is already in campaign: " + item.productId()
                );
            }

            try {
                validateDiscount(item);
            } catch (IllegalArgumentException ex) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        ex.getMessage(),
                        ex
                );
            }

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

            newProducts.add(campaignProduct);
        }

        campaignProductRepository.saveAllAndFlush(newProducts);

        return toResponse(campaign);
    }


    @Transactional
    public CampaignProductResponse updateCampaignProduct(
            Long campaignId,
            Long productId,
            UpdateCampaignProductRequest request) {

        // Check that the campaign exists
        if (!campaignRepository.existsById(campaignId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Campaign not found"
            );
        }

        // Find existing campaign-product connection
        CampaignProduct campaignProduct = campaignProductRepository
                .findByCampaign_IdAndProduct_Id(campaignId, productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product is not part of this campaign"
                ));

        if (request == null || request.discountValue() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount type and value are required"
            );
        }

        // Reuse existing discount validation
        CampaignProductRequest discountRequest = new CampaignProductRequest(
                productId,
                request.discountType(),
                request.discountValue()
        );

        try {
            validateDiscount(discountRequest);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    ex.getMessage(),
                    ex
            );
        }

        // Update only the discount
        campaignProduct.setDiscountType(request.discountType());
        campaignProduct.setDiscountValue(request.discountValue());

        return new CampaignProductResponse(
                productId,
                campaignProduct.getDiscountType(),
                campaignProduct.getDiscountValue()
        );
    }

    @Transactional
    public void removeCampaignProduct(Long campaignId, Long productId) {

        // Check that the campaign exists
        if (!campaignRepository.existsById(campaignId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Campaign not found"
            );
        }

        // Find and delete the connection if it exists
        campaignProductRepository
                .findByCampaign_IdAndProduct_Id(campaignId, productId)
                .ifPresent(campaignProductRepository::delete);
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
                campaign.getDefaultDiscountType(),
                campaign.getDefaultDiscountValue(),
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
    }

    private void validateDefaultDiscount(DiscountType type, Integer value) {

        if ((type == null) != (value == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount type and value must both be provided or null"
            );
        }

        if (type != null) {
            if (type != DiscountType.PERCENTAGE
                    && type != DiscountType.FIXED_AMOUNT) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid default discount type"
                );
            }

            if (value < 0 ||
                    (type == DiscountType.PERCENTAGE && value > 100)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid default discount value"
                );
            }
        }
    }
}
