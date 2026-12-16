package se.yrgo.recordservice.dto.campaign;

import java.time.LocalDate;
import java.util.List;

public record CreateCampaignRequest(
        String name,
        LocalDate startDate,
        LocalDate endDate,
        List<CampaignProductRequest> products
) {
}
