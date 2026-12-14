package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;

public record CampaignProductRequest(
        Long productId,
        DiscountType discountType,
        int discountValue
) {
}
