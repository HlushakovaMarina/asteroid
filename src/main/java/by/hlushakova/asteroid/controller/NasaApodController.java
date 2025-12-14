package by.hlushakova.asteroid.controller;

import by.hlushakova.asteroid.entity.ApodEntity;
import by.hlushakova.asteroid.service.NasaApodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/nasa/apod")
@RequiredArgsConstructor
public class NasaApodController {
    
    private final NasaApodService nasaApodService;
    
    @GetMapping("/fetch")
    public ResponseEntity<ApodEntity> fetchApod() {
        log.info("REST API: запрос на загрузку текущего APOD");
        ApodEntity apod = nasaApodService.fetchAndSaveApod();
        log.info("REST API: APOD успешно загружен: {}", apod.getTitle());
        return ResponseEntity.ok(apod);
    }
    
    @GetMapping("/fetch/{date}")
    public ResponseEntity<ApodEntity> fetchApodByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        log.info("REST API: запрос на загрузку APOD за дату: {}", date);
        ApodEntity apod = nasaApodService.fetchAndSaveApodByDate(date);
        log.info("REST API: APOD за {} успешно загружен: {}", date, apod.getTitle());
        return ResponseEntity.ok(apod);
    }
    
    @GetMapping
    public ResponseEntity<List<ApodEntity>> getAllApods() {
        log.info("REST API: запрос на получение всех APOD");
        List<ApodEntity> apods = nasaApodService.getAllApods();
        log.debug("REST API: возвращено {} APOD записей", apods.size());
        return ResponseEntity.ok(apods);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApodEntity> getApodById(@PathVariable Long id) {
        log.info("REST API: запрос на получение APOD по ID: {}", id);
        ApodEntity apod = nasaApodService.getApodById(id);
        log.debug("REST API: APOD найден: {}", apod.getTitle());
        return ResponseEntity.ok(apod);
    }
}