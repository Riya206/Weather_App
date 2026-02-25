package com.kce.weather;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface WeatherRepository extends JpaRepository<WeatherEntity, Long> {

    List<WeatherEntity> findByDate(LocalDate date);

    @Query("SELECT w FROM WeatherEntity w WHERE YEAR(w.date) = :year AND MONTH(w.date) = :month")
    List<WeatherEntity> findByMonthAndYear(@Param("year") int year,
            @Param("month") int month);

    @Query("SELECT MAX(w.temperature) FROM WeatherEntity w WHERE YEAR(w.date) = :year AND MONTH(w.date) = :month")
    Double findMaxTemperature(@Param("year") int year,
            @Param("month") int month);

    @Query("SELECT MIN(w.temperature) FROM WeatherEntity w WHERE YEAR(w.date) = :year AND MONTH(w.date) = :month")
    Double findMinTemperature(@Param("year") int year,
            @Param("month") int month);
}