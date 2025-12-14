package by.hlushakova.asteroid.service.impl;

import by.hlushakova.asteroid.dto.AsteroidResponse;
import by.hlushakova.asteroid.entity.AsteroidEntity;
import by.hlushakova.asteroid.exception.EntityNotFoundException;
import by.hlushakova.asteroid.exception.NasaApiException;
import by.hlushakova.asteroid.repository.AsteroidRepository;
import by.hlushakova.asteroid.service.NasaAsteroidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NasaAsteroidServiceImpl implements NasaAsteroidService {
    
    private final RestTemplate restTemplate;
    private final AsteroidRepository asteroidRepository;
    
    @Value("${nasa.api.key}")
    private String apiKey;
    
    @Value("${nasa.api.neo.url}")
    private String neoBaseUrl;
    
    @Override
    public List<AsteroidEntity> fetchAndSaveAsteroids(LocalDate startDate, LocalDate endDate) {
        String startDateStr = startDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String endDateStr = endDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String url = neoBaseUrl + "?start_date=" + startDateStr + "&end_date=" + endDateStr + "&api_key=" + apiKey;
        
        log.info("Запрос к NASA Asteroid API за период {} - {}: {}", startDate, endDate, url);
        try {
            AsteroidResponse response = restTemplate.getForObject(url, AsteroidResponse.class);
            
            if (response == null || response.getNearEarthObjects() == null) {
                log.error("Не удалось получить данные об астероидах от NASA API");
                throw new NasaApiException("Не удалось получить данные об астероидах от NASA API");
            }
            
            log.debug("Получен ответ от NASA API, количество дат: {}", response.getNearEarthObjects().size());
            List<AsteroidEntity> savedAsteroids = new ArrayList<>();
            
            for (Map.Entry<String, AsteroidResponse.NearEarthObject[]> entry : response.getNearEarthObjects().entrySet()) {
                log.debug("Обработка астероидов за дату: {}, количество: {}", entry.getKey(), entry.getValue().length);
                for (AsteroidResponse.NearEarthObject neo : entry.getValue()) {
                    AsteroidEntity asteroidEntity = convertToEntity(neo, entry.getKey());
                    savedAsteroids.add(asteroidRepository.save(asteroidEntity));
                }
            }
            
            log.info("Сохранено {} астероидов в БД", savedAsteroids.size());
            return savedAsteroids;
        } catch (RestClientException e) {
            log.error("Ошибка при выполнении запроса к NASA API", e);
            throw new NasaApiException("Ошибка при подключении к NASA API: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<AsteroidEntity> getAllAsteroids() {
        log.debug("Получение всех астероидов из БД");
        List<AsteroidEntity> asteroids = asteroidRepository.findAll();
        log.debug("Найдено {} астероидов в БД", asteroids.size());
        return asteroids;
    }
    
    @Override
    public AsteroidEntity getAsteroidById(Long id) {
        log.debug("Поиск астероида по ID: {}", id);
        AsteroidEntity asteroid = asteroidRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Астероид с ID {} не найден", id);
                    return new EntityNotFoundException("Астероид с ID " + id + " не найден");
                });
        log.debug("Астероид найден: {}", asteroid.getName());
        return asteroid;
    }
    
    private AsteroidEntity convertToEntity(AsteroidResponse.NearEarthObject neo, String dateStr) {
        // Check if asteroid with this NASA ID already exists
        AsteroidEntity existingAsteroid = asteroidRepository.findByNasaId(neo.getId())
                .orElse(null);
        
        AsteroidEntity asteroidEntity;
        if (existingAsteroid != null) {
            log.trace("Астероид с NASA ID {} уже существует, обновление записи", neo.getId());
            asteroidEntity = existingAsteroid;
        } else {
            log.trace("Создание новой записи астероида: {}", neo.getName());
            asteroidEntity = new AsteroidEntity();
            asteroidEntity.setNasaId(neo.getId());
        }
        
        asteroidEntity.setName(neo.getName());
        asteroidEntity.setNasaJplUrl(neo.getNasaJplUrl());
        asteroidEntity.setAbsoluteMagnitudeH(neo.getAbsoluteMagnitudeH());
        
        if (neo.getEstimatedDiameter() != null && neo.getEstimatedDiameter().getKilometers() != null) {
            asteroidEntity.setEstimatedDiameterMinKm(neo.getEstimatedDiameter().getKilometers().getEstimatedDiameterMin());
            asteroidEntity.setEstimatedDiameterMaxKm(neo.getEstimatedDiameter().getKilometers().getEstimatedDiameterMax());
        }
        
        asteroidEntity.setIsPotentiallyHazardous(neo.getIsPotentiallyHazardousAsteroid());
        
        if (neo.getCloseApproachData() != null && neo.getCloseApproachData().length > 0) {
            AsteroidResponse.CloseApproachData cad = neo.getCloseApproachData()[0];
            asteroidEntity.setCloseApproachDate(LocalDate.parse(cad.getCloseApproachDate(), DateTimeFormatter.ISO_LOCAL_DATE));
            
            if (cad.getMissDistance() != null) {
                asteroidEntity.setMissDistanceAstronomical(cad.getMissDistance().getAstronomical());
            }
            
            if (cad.getRelativeVelocity() != null) {
                asteroidEntity.setRelativeVelocityKmPerSec(cad.getRelativeVelocity().getKilometersPerSecond());
            }
            
            asteroidEntity.setOrbitingBody(cad.getOrbitingBody());
        }
        
        return asteroidEntity;
    }
}

