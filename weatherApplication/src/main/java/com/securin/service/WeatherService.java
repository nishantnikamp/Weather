package com.securin.service;

import java.time.LocalDateTime;
import java.util.List;

import com.securin.dto.WeatherDTO;
import com.securin.dto.WeatherStatsDTO;

public interface WeatherService {
    List<WeatherDTO> getWeatherByMonth(int year, int month);

    List<WeatherDTO> getWeatherByDate(LocalDateTime date);

    List<WeatherStatsDTO> getMonthlyTemperatureStatsByYear(int year);

    void uploadWeatherCSV(org.springframework.web.multipart.MultipartFile file) throws java.io.IOException;
}
