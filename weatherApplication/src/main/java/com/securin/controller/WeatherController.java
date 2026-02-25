package com.securin.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.securin.dto.WeatherDTO;
import com.securin.dto.WeatherStatsDTO;
import com.securin.service.WeatherService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/weather")
@Tag(name = "Weather", description = "Weather Data Operations")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/monthly")
    @Operation(summary = "Get weather by month", description = "Retrieve weather details for a particular month and year.")
    public ResponseEntity<List<WeatherDTO>> getWeatherByMonth(
            @RequestParam("year") int year,
            @RequestParam("month") int month) {
        return ResponseEntity.ok(weatherService.getWeatherByMonth(year, month));
    }

    @GetMapping("/daily")
    @Operation(summary = "Get weather by date", description = "Retrieve weather details for a specific date (format: yyyy-MM-dd).")
    public ResponseEntity<List<WeatherDTO>> getWeatherByDate(
            @RequestParam("date") String dateStr) {
        LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return ResponseEntity.ok(weatherService.getWeatherByDate(date.atStartOfDay()));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get temperature stats by year", description = "Extract high, median, and minimum temperature details for each month of a given year.")
    public ResponseEntity<List<WeatherStatsDTO>> getTemperatureStatsByYear(
            @RequestParam("year") int year) {
        return ResponseEntity.ok(weatherService.getMonthlyTemperatureStatsByYear(year));
    }

    @org.springframework.web.bind.annotation.PostMapping(value = "/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload weather CSV", description = "Upload a CSV file with weather data (max 1000 records).")
    public ResponseEntity<String> uploadCSV(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            weatherService.uploadWeatherCSV(file);
            return ResponseEntity.ok("File uploaded successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error processing file: " + e.getMessage());
        }
    }
}
