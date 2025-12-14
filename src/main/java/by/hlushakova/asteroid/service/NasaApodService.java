package by.hlushakova.asteroid.service;

import by.hlushakova.asteroid.entity.ApodEntity;

import java.time.LocalDate;
import java.util.List;

public interface NasaApodService {
    ApodEntity fetchAndSaveApod();
    
    ApodEntity fetchAndSaveApodByDate(LocalDate date);
    
    List<ApodEntity> getAllApods();
    
    ApodEntity getApodById(Long id);
}

