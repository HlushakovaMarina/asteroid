package by.hlushakova.asteroid.service.impl;

import by.hlushakova.asteroid.dto.ApodResponse;
import by.hlushakova.asteroid.entity.ApodEntity;
import by.hlushakova.asteroid.exception.EntityNotFoundException;
import by.hlushakova.asteroid.exception.NasaApiException;
import by.hlushakova.asteroid.repository.ApodRepository;
import by.hlushakova.asteroid.service.NasaApodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NasaApodServiceImpl implements NasaApodService {
    
    private final RestTemplate restTemplate;
    private final ApodRepository apodRepository;
    
    @Value("${nasa.api.key}")
    private String apiKey;
    
    @Value("${nasa.api.apod.url}")
    private String apodBaseUrl;
    
    @Override
    public ApodEntity fetchAndSaveApod() {
        String url = apodBaseUrl + "?api_key=" + apiKey;
        log.info("Запрос к NASA APOD API: {}", url);
        try {
            ApodResponse response = restTemplate.getForObject(url, ApodResponse.class);
            
            if (response == null) {
                log.error("Не удалось получить данные APOD от NASA API");
                throw new NasaApiException("Не удалось получить данные APOD от NASA API");
            }
            
            log.debug("Получен ответ от NASA API: {}", response.getTitle());
            return saveApodResponse(response);
        } catch (RestClientException e) {
            log.error("Ошибка при выполнении запроса к NASA API", e);
            throw new NasaApiException("Ошибка при подключении к NASA API: " + e.getMessage(), e);
        }
    }
    
    @Override
    public ApodEntity fetchAndSaveApodByDate(LocalDate date) {
        String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        String url = apodBaseUrl + "?date=" + dateStr + "&api_key=" + apiKey;
        log.info("Запрос к NASA APOD API за дату {}: {}", date, url);
        try {
            ApodResponse response = restTemplate.getForObject(url, ApodResponse.class);
            
            if (response == null) {
                log.error("Не удалось получить данные APOD от NASA API за дату: {}", date);
                throw new NasaApiException("Не удалось получить данные APOD от NASA API за дату: " + date);
            }
            
            log.debug("Получен ответ от NASA API за дату {}: {}", date, response.getTitle());
            return saveApodResponse(response);
        } catch (RestClientException e) {
            log.error("Ошибка при выполнении запроса к NASA API за дату: {}", date, e);
            throw new NasaApiException("Ошибка при подключении к NASA API: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<ApodEntity> getAllApods() {
        log.debug("Получение всех APOD из БД");
        List<ApodEntity> apods = apodRepository.findAll();
        log.debug("Найдено {} APOD записей в БД", apods.size());
        return apods;
    }
    
    @Override
    public ApodEntity getApodById(Long id) {
        log.debug("Поиск APOD по ID: {}", id);
        ApodEntity apod = apodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("APOD с ID {} не найден", id);
                    return new EntityNotFoundException("APOD с ID " + id + " не найден");
                });
        log.debug("APOD найден: {}", apod.getTitle());
        return apod;
    }
    
    private ApodEntity saveApodResponse(ApodResponse response) {
        ApodEntity existingApod = apodRepository.findByDate(response.getDate())
                .orElse(null);
        
        ApodEntity apodEntity;
        if (existingApod != null) {
            log.debug("APOD за дату {} уже существует, обновление записи", response.getDate());
            apodEntity = existingApod;
        } else {
            log.debug("Создание новой записи APOD за дату {}", response.getDate());
            apodEntity = new ApodEntity();
        }
        
        apodEntity.setTitle(response.getTitle());
        apodEntity.setExplanation(response.getExplanation());
        apodEntity.setUrl(response.getUrl());
        apodEntity.setHdUrl(response.getHdUrl());
        apodEntity.setMediaType(response.getMediaType());
        apodEntity.setCopyright(response.getCopyright());
        apodEntity.setDate(response.getDate());
        apodEntity.setServiceVersion(response.getServiceVersion());
        
        ApodEntity saved = apodRepository.save(apodEntity);
        log.info("APOD сохранен в БД: {} (ID: {})", saved.getTitle(), saved.getId());
        return saved;
    }
}

