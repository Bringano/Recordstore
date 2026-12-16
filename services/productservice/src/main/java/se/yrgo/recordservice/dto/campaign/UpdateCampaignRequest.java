package se.yrgo.recordservice.dto.campaign;

import se.yrgo.recordservice.domain.campaigns.DiscountType;
import java.time.LocalDate;

public record UpdateCampaignRequest(
        String name,
        LocalDate startDate,
        LocalDate endDate,
        DiscountType defaultDiscountType,
        Integer defaultDiscountValue
) {
}