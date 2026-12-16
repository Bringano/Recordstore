package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;

public record CampaignProductResponse(
        Long productId,
        DiscountType discountType,
        int discountValue
) {
}