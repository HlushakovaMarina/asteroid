package by.hlushakova.asteroid.repository;

import by.hlushakova.asteroid.entity.AsteroidEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AsteroidRepository extends JpaRepository<AsteroidEntity, Long> {
    Optional<AsteroidEntity> findByNasaId(String nasaId);
}

