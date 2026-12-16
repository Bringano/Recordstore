package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;

public record UpdateCampaignProductRequest(
        DiscountType discountType,
        Integer discountValue
) {
}
