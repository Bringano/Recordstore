package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.music.RecordLabel;

import java.util.Optional;

public interface RecordLabelRepository extends JpaRepository<RecordLabel, Long> {

    Optional<RecordLabel> findByDiscogsId(Long discogsId);

    Optional<RecordLabel> findByNameIgnoreCase(String name);
}
