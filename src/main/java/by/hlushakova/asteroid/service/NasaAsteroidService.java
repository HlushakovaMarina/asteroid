package by.hlushakova.asteroid.service;

import by.hlushakova.asteroid.entity.AsteroidEntity;

import java.time.LocalDate;
import java.util.List;

public interface NasaAsteroidService {
    List<AsteroidEntity> fetchAndSaveAsteroids(LocalDate startDate, LocalDate endDate);
    
    List<AsteroidEntity> getAllAsteroids();
    
    AsteroidEntity getAsteroidById(Long id);
}

