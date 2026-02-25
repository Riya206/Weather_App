package com.kce.weather;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService service;

    // Upload CSV
    @PostMapping("/upload")
    public String uploadCSV(@RequestParam("file") MultipartFile file) {
        return service.uploadCSV(file);
    }

    // Get weather by Date
    @GetMapping("/date/{date}")
    public List<WeatherEntity> getByDate(@PathVariable String date) {
        return service.getByDate(LocalDate.parse(date));
    }

    // Get weather by Month + Year
    @GetMapping("/month/{year}/{month}")
    public List<WeatherEntity> getByMonth(@PathVariable int year,
            @PathVariable int month) {
        return service.getByMonth(year, month);
    }

    // Temperature Stats
    @GetMapping("/stats/{year}/{month}")
    public Map<String, Double> getStats(@PathVariable int year,
            @PathVariable int month) {
        return service.getTemperatureStats(year, month);
    }
}