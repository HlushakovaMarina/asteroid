package by.hlushakova.asteroid.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.web.servlet.view.RedirectView;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(NasaApiException.class)
    public Object handleNasaApiException(NasaApiException e, HttpServletRequest request) {
        log.error("Ошибка при работе с NASA API: {}", e.getMessage(), e);
        
        // Проверяем, является ли это REST API запросом
        if (request.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ErrorResponse("Ошибка при работе с NASA API", e.getMessage()));
        }
        
        // Для веб-запросов перенаправляем с сообщением об ошибке через FlashMap
        String redirectUrl = request.getRequestURI().contains("/asteroids") ? "/asteroids" : "/";
        FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
        if (flashMap != null) {
            flashMap.put("error", "Ошибка при загрузке данных из NASA API: " + e.getMessage());
        }
        return new RedirectView(redirectUrl, true);
    }
    
    @ExceptionHandler(EntityNotFoundException.class)
    public Object handleEntityNotFoundException(EntityNotFoundException e, HttpServletRequest request) {
        log.error("Сущность не найдена: {}", e.getMessage(), e);
        
        if (request.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Сущность не найдена", e.getMessage()));
        }
        
        String redirectUrl = request.getRequestURI().contains("/asteroids") ? "/asteroids" : "/";
        FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
        if (flashMap != null) {
            flashMap.put("error", "Данные не найдены: " + e.getMessage());
        }
        return new RedirectView(redirectUrl, true);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.error("Некорректные параметры запроса: {}", e.getMessage(), e);
        
        if (request.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Некорректные параметры запроса", e.getMessage()));
        }
        
        FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
        if (flashMap != null) {
            flashMap.put("error", "Некорректные параметры: " + e.getMessage());
        }
        return new RedirectView("/", true);
    }
    
    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception e, HttpServletRequest request) {
        log.error("Неожиданная ошибка: {}", e.getMessage(), e);
        
        if (request.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Внутренняя ошибка сервера", e.getMessage()));
        }
        
        String redirectUrl = request.getRequestURI().contains("/asteroids") ? "/asteroids" : "/";
        FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
        if (flashMap != null) {
            flashMap.put("error", "Произошла ошибка: " + e.getMessage());
        }
        return new RedirectView(redirectUrl, true);
    }
    
    // Класс для JSON ответов об ошибках
    @Setter
    @Getter
    @AllArgsConstructor
    public static class ErrorResponse {
        private String error;
        private String message;
    }
}

