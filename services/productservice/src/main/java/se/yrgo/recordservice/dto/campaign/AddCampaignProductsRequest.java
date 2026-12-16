package se.yrgo.recordservice.dto.campaign;

import java.util.List;

public record AddCampaignProductsRequest(
        List<CampaignProductRequest> products
) {
}
