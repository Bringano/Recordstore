package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.music.artists.Artist;

import java.util.Optional;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    Optional<Artist> findByDiscogsId(Long discogsId);

    Optional<Artist> findByNameIgnoreCase(String name);
}