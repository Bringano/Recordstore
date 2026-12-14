package se.yrgo.recordservice.dto.campaign;

import java.time.LocalDate;
import java.util.List;

public record CampaignResponse(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        List<CampaignProductResponse> products
) {
}
