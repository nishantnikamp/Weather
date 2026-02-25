package com.securin.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.securin.dto.WeatherDTO;
import com.securin.dto.WeatherStatsDTO;
import com.securin.service.WeatherService;
import com.securin.entity.Weather;
import com.securin.repository.WeatherRepository;

@Service
public class WeatherServiceImpl implements WeatherService {

    @Autowired
    private WeatherRepository weatherRepository;

    @Override
    public List<WeatherDTO> getWeatherByMonth(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

        List<Weather> weathers = weatherRepository.findByDatetimeUtcBetween(start, end);
        return weathers.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<WeatherDTO> getWeatherByDate(LocalDateTime date) {
        LocalDate localDate = date.toLocalDate();
        LocalDateTime start = localDate.atStartOfDay();
        LocalDateTime end = localDate.atTime(LocalTime.MAX);

        List<Weather> weathers = weatherRepository.findByDatetimeUtcBetween(start, end);
        return weathers.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public List<WeatherStatsDTO> getMonthlyTemperatureStatsByYear(int year) {
        LocalDateTime start = LocalDateTime.of(year, 1, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(year, 12, 31, 23, 59, 59);

        // Fetch all data for the year using Between query to avoid DB specific native
        // functions
        List<Weather> weathers = weatherRepository.findByDatetimeUtcBetween(start, end)
                .stream()
                .filter(w -> w.getTempm() != null)
                .collect(Collectors.toList());

        Map<Integer, List<Weather>> weathersByMonth = weathers.stream()
                .collect(Collectors.groupingBy(w -> w.getDatetimeUtc().getMonthValue()));

        List<WeatherStatsDTO> stats = new ArrayList<>();
        for (Map.Entry<Integer, List<Weather>> entry : weathersByMonth.entrySet()) {
            int month = entry.getKey();
            List<Weather> monthWeathers = entry.getValue();

            List<Double> temps = monthWeathers.stream()
                    .map(Weather::getTempm)
                    .sorted()
                    .collect(Collectors.toList());

            if (!temps.isEmpty()) {
                Double minTemp = temps.get(0);
                Double maxTemp = temps.get(temps.size() - 1);

                Double medianTemp;
                int size = temps.size();
                if (size % 2 == 0) {
                    medianTemp = (temps.get(size / 2 - 1) + temps.get(size / 2)) / 2.0;
                } else {
                    medianTemp = temps.get(size / 2);
                }

                stats.add(new WeatherStatsDTO(month, maxTemp, medianTemp, minTemp));
            }
        }

        return stats.stream().sorted(Comparator.comparingInt(WeatherStatsDTO::getMonth)).collect(Collectors.toList());
    }

    private WeatherDTO mapToDTO(Weather weather) {
        WeatherDTO dto = new WeatherDTO();
        dto.setDatetimeUtc(weather.getDatetimeUtc());
        dto.setConds(weather.getConds());
        dto.setTempm(weather.getTempm());
        dto.setHum(weather.getHum());
        dto.setPressurem(weather.getPressurem());
        return dto;
    }

    @Override
    public void uploadWeatherCSV(org.springframework.web.multipart.MultipartFile file) throws java.io.IOException {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter
                    .ofPattern("yyyyMMdd-HH:mm");
            List<Weather> weathers = new ArrayList<>();
            int count = 0;

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }

                String[] data = line.split(",", -1);
                if (data.length < 20)
                    continue;

                Weather w = new Weather();
                try {
                    w.setDatetimeUtc(LocalDateTime.parse(data[0].trim(), formatter));
                } catch (Exception e) {
                    continue;
                }

                w.setConds(data[1].trim());
                w.setDewptm(parseDouble(data[2]));
                w.setFog(parseInt(data[3]));
                w.setHail(parseInt(data[4]));
                w.setHeatindexm(parseDouble(data[5]));
                w.setHum(parseDouble(data[6]));
                w.setPrecipm(parseDouble(data[7]));
                w.setPressurem(parseDouble(data[8]));
                w.setRain(parseInt(data[9]));
                w.setSnow(parseInt(data[10]));
                w.setTempm(parseDouble(data[11]));
                w.setThunder(parseInt(data[12]));
                w.setTornado(parseInt(data[13]));
                w.setVism(parseDouble(data[14]));
                w.setWdird(parseDouble(data[15]));
                w.setWdire(data[16].trim());
                w.setWgustm(parseDouble(data[17]));
                w.setWindchillm(parseDouble(data[18]));
                w.setWspdm(parseDouble(data[19]));

                weathers.add(w);
                count++;
                if (count > 1000) {
                    throw new IllegalArgumentException("File contains more than 1000 records limit.");
                }
            }
            weatherRepository.saveAll(weathers);
        }
    }

    private Double parseDouble(String val) {
        if (val == null || val.trim().isEmpty())
            return null;
        try {
            return Double.parseDouble(val.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseInt(String val) {
        if (val == null || val.trim().isEmpty())
            return null;
        try {
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
