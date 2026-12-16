package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.recordservice.domain.campaigns.CampaignProduct;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CampaignProductRepository extends JpaRepository<CampaignProduct, Long> {
    List<CampaignProduct> findByCampaignId(Long campaignId);

    @Query("""
        SELECT cp
        FROM CampaignProduct cp
        WHERE cp.product.id = :productId
          AND cp.campaign.startDate <= :today
          AND cp.campaign.endDate >= :today
        """)
    List<CampaignProduct> findActiveByProductId(
            @Param("productId") Long productId,
            @Param("today") LocalDate today
    );

    Optional<CampaignProduct> findByCampaign_IdAndProduct_Id(
            Long campaignId,
            Long productId
    );
}
