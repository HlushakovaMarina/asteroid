package by.hlushakova.asteroid.controller;

import by.hlushakova.asteroid.entity.ApodEntity;
import by.hlushakova.asteroid.service.NasaApodService;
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
public class ApodWebController {
    
    private final NasaApodService nasaApodService;
    
    @GetMapping("/")
    public String index(Model model) {
        log.info("Запрос главной страницы APOD");
        if (!model.containsAttribute("apod")) {
            List<ApodEntity> apods = nasaApodService.getAllApods();
            ApodEntity latestApod = apods.isEmpty() ? null : apods.get(apods.size() - 1);
            model.addAttribute("apod", latestApod);
            model.addAttribute("apods", apods);
            log.debug("Загружено {} APOD записей из БД", apods.size());
        }
        return "index";
    }
    
    @PostMapping("/apod/fetch")
    public String fetchApod(RedirectAttributes redirectAttributes) {
        log.info("Запрос на загрузку текущего APOD");
        ApodEntity apod = nasaApodService.fetchAndSaveApod();
        log.info("APOD успешно загружен: {}", apod.getTitle());
        redirectAttributes.addFlashAttribute("success", "APOD успешно загружен!");
        redirectAttributes.addFlashAttribute("apod", apod);
        return "redirect:/";
    }
    
    @PostMapping("/apod/fetch-by-date")
    public String fetchApodByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            RedirectAttributes redirectAttributes) {
        log.info("Запрос на загрузку APOD за дату: {}", date);
        ApodEntity apod = nasaApodService.fetchAndSaveApodByDate(date);
        log.info("APOD за {} успешно загружен: {}", date, apod.getTitle());
        redirectAttributes.addFlashAttribute("success", "APOD за " + date + " успешно загружен!");
        redirectAttributes.addFlashAttribute("apod", apod);
        return "redirect:/";
    }
}

