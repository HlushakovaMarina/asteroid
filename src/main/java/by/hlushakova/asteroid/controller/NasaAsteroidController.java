package by.hlushakova.asteroid.controller;

import by.hlushakova.asteroid.entity.AsteroidEntity;
import by.hlushakova.asteroid.service.NasaAsteroidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/nasa/asteroids")
@RequiredArgsConstructor
public class NasaAsteroidController {
    
    private final NasaAsteroidService nasaAsteroidService;
    
    @GetMapping("/fetch")
    public ResponseEntity<List<AsteroidEntity>> fetchAsteroids(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("REST API: запрос на загрузку астероидов за период: {} - {}", startDate, endDate);
        List<AsteroidEntity> asteroids = nasaAsteroidService.fetchAndSaveAsteroids(startDate, endDate);
        log.info("REST API: успешно загружено {} астероидов", asteroids.size());
        return ResponseEntity.ok(asteroids);
    }
    
    @GetMapping
    public ResponseEntity<List<AsteroidEntity>> getAllAsteroids() {
        log.info("REST API: запрос на получение всех астероидов");
        List<AsteroidEntity> asteroids = nasaAsteroidService.getAllAsteroids();
        log.debug("REST API: возвращено {} астероидов", asteroids.size());
        return ResponseEntity.ok(asteroids);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AsteroidEntity> getAsteroidById(@PathVariable Long id) {
        log.info("REST API: запрос на получение астероида по ID: {}", id);
        AsteroidEntity asteroid = nasaAsteroidService.getAsteroidById(id);
        log.debug("REST API: астероид найден: {}", asteroid.getName());
        return ResponseEntity.ok(asteroid);
    }
}