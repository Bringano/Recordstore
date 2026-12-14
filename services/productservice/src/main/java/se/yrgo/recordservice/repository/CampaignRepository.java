package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.campaigns.Campaign;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
}
