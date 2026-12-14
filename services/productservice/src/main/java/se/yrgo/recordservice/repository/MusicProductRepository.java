package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.recordservice.domain.music.albums.Department;
import se.yrgo.recordservice.domain.music.product.MusicProduct;

import java.util.List;

public interface MusicProductRepository extends JpaRepository<MusicProduct, Long> {

    boolean existsByDiscogsReleaseId(Long discogsReleaseId);

    @Query("""
        SELECT DISTINCT p
        FROM MusicProduct p
        JOIN p.album a
        JOIN a.departments d
        WHERE d = :department
        """)
    List<MusicProduct> findByDepartment(
            @Param("department") Department department
    );
}
