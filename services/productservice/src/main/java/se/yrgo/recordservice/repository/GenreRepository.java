package se.yrgo.recordservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.recordservice.domain.music.albums.Genre;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    Optional<Genre> findByDiscogsId(Long discogsId);
}
