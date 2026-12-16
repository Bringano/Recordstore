package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;

import java.time.LocalDate;
import java.util.List;

public record CreateCampaignRequest(
        String name,
        LocalDate startDate,
        LocalDate endDate,
        List<CampaignProductRequest> products,
        DiscountType defaultDiscountType,
        Integer defaultDiscountValue
) {
}
