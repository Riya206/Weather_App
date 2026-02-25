package com.kce.weather;

import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.opencsv.CSVReader;

@Service
public class WeatherService {

    @Autowired
    private WeatherRepository repo;

    public String uploadCSV(MultipartFile file) {
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {

            List<String[]> rows = reader.readAll();

            for (int i = 1; i < rows.size(); i++) {

                String[] row = rows.get(i);

                // Convert 19961101-11:00 → LocalDate
                String datePart = row[0].split("-")[0];

                LocalDate date = LocalDate.of(
                        Integer.parseInt(datePart.substring(0, 4)),
                        Integer.parseInt(datePart.substring(4, 6)),
                        Integer.parseInt(datePart.substring(6, 8)));

                Double temp = parseDouble(row[11]);
                Double humidity = parseDouble(row[6]);
                Double pressure = parseDouble(row[8]);

                WeatherEntity entity = new WeatherEntity(date, temp, humidity, pressure);

                repo.save(entity);
            }

            return "CSV Uploaded Successfully ✅";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    private Double parseDouble(String value) {
        if (value == null || value.isEmpty() || value.equals("-9999"))
            return null;
        return Double.parseDouble(value);
    }

    public List<WeatherEntity> getByDate(LocalDate date) {
        return repo.findByDate(date);
    }

    public List<WeatherEntity> getByMonth(int year, int month) {
        return repo.findByMonthAndYear(year, month);
    }

    public Map<String, Double> getTemperatureStats(int year, int month) {

        List<WeatherEntity> data = repo.findByMonthAndYear(year, month);

        List<Double> temps = data.stream()
                .map(WeatherEntity::getTemperature)
                .filter(Objects::nonNull)
                .sorted()
                .toList();

        if (temps.isEmpty())
            return null;

        Double max = Collections.max(temps);
        Double min = Collections.min(temps);

        Double median;
        int size = temps.size();

        if (size % 2 == 0) {
            median = (temps.get(size / 2 - 1) + temps.get(size / 2)) / 2.0;
        } else {
            median = temps.get(size / 2);
        }

        Map<String, Double> result = new HashMap<>();
        result.put("Max", max);
        result.put("Median", median);
        result.put("Min", min);

        return result;
    }
}