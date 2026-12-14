
package se.yrgo.recordservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.recordservice.domain.campaigns.CampaignProduct;
import se.yrgo.recordservice.domain.music.stockitem.MusicProductStockItem;
import se.yrgo.recordservice.repository.CampaignProductRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class CampaignPricingService {

    private final CampaignProductRepository campaignProductRepository;

    public CampaignPricingService(
            CampaignProductRepository campaignProductRepository) {
        this.campaignProductRepository = campaignProductRepository;
    }

    @Transactional(readOnly = true)
    public PriceResult calculatePrice(MusicProductStockItem stockItem) {

        BigDecimal originalPrice = stockItem.getPrice();
        BigDecimal lowestPrice = originalPrice;
        Long campaignId = null;

        LocalDate today = LocalDate.now(
                ZoneId.of("Europe/Stockholm")
        );

        List<CampaignProduct> activeCampaigns =
                campaignProductRepository.findActiveByProductId(
                        stockItem.getMusicProduct().getId(),
                        today
                );

        for (CampaignProduct campaignProduct : activeCampaigns) {

            BigDecimal campaignPrice =
                    applyDiscount(originalPrice, campaignProduct);

            if (campaignPrice.compareTo(lowestPrice) < 0) {
                lowestPrice = campaignPrice;
                campaignId = campaignProduct.getCampaign().getId();
            }
        }

        return new PriceResult(
                originalPrice,
                lowestPrice,
                campaignId
        );
    }

    private BigDecimal applyDiscount(
            BigDecimal originalPrice,
            CampaignProduct campaignProduct) {

        BigDecimal value = BigDecimal.valueOf(
                campaignProduct.getDiscountValue()
        );

        BigDecimal result = switch (campaignProduct.getDiscountType()) {

            case PERCENTAGE -> originalPrice
                    .multiply(
                            BigDecimal.valueOf(100)
                                    .subtract(value)
                    )
                    .divide(
                            BigDecimal.valueOf(100),
                            0,
                            RoundingMode.CEILING
                    );

            case FIXED_AMOUNT -> originalPrice.subtract(value);

            case FIXED_PRICE -> value;
        };

        return result.max(BigDecimal.ZERO);
    }

    public record PriceResult(
            BigDecimal price,
            BigDecimal effectivePrice,
            Long campaignId
    ) {}
}
