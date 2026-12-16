package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;

import java.time.LocalDate;
import java.util.List;

public record CampaignResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        DiscountType defaultDiscountType,
        Integer defaultDiscountValue,
        List<CampaignProductResponse> products
) {
}
