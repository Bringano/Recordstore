package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.music.product.MusicProduct;

public interface MusicProductRepository extends JpaRepository<MusicProduct, Long> {

    boolean existsByDiscogsReleaseId(Long discogsReleaseId);
}
