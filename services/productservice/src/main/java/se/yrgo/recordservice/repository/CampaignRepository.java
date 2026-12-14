package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.campaigns.Campaign;

import java.time.LocalDate;
import java.util.List;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    List<Campaign> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(
            LocalDate startDate,
            LocalDate endDate
    );
}
