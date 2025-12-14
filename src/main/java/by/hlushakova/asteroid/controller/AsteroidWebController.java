package by.hlushakova.asteroid.controller;

import by.hlushakova.asteroid.entity.AsteroidEntity;
import by.hlushakova.asteroid.service.NasaAsteroidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AsteroidWebController {
    
    private final NasaAsteroidService nasaAsteroidService;
    
    @GetMapping("/asteroids")
    public String asteroids(Model model) {
        log.info("Запрос страницы астероидов");
        List<AsteroidEntity> asteroids = nasaAsteroidService.getAllAsteroids();
        log.debug("Загружено {} астероидов из БД", asteroids.size());
        model.addAttribute("asteroids", asteroids);
        return "asteroids";
    }
    
    @PostMapping("/asteroids/fetch")
    public String fetchAsteroids(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            RedirectAttributes redirectAttributes) {
        log.info("Запрос на загрузку астероидов за период: {} - {}", startDate, endDate);
        List<AsteroidEntity> asteroids = nasaAsteroidService.fetchAndSaveAsteroids(startDate, endDate);
        log.info("Успешно загружено {} астероидов за период с {} по {}", asteroids.size(), startDate, endDate);
        redirectAttributes.addFlashAttribute("success", 
            "Загружено " + asteroids.size() + " астероидов за период с " + startDate + " по " + endDate);
        return "redirect:/asteroids";
    }
}

