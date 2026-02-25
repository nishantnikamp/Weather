package com.securin.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.securin.entity.Weather;
import com.securin.repository.WeatherRepository;

@Component
public class WeatherDataInitializer implements CommandLineRunner {

    @Autowired
    private WeatherRepository weatherRepository;

    @Override
    public void run(String... args) throws Exception {
        if (weatherRepository.count() == 0) {
            loadCSVData();
        }
    }

    private void loadCSVData() {
        try {
            ClassPathResource resource = new ClassPathResource("weather_data.csv");
            if (!resource.exists()) {
                System.out.println("No weather_data.csv found in classpath. Skipping initialization.");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
            String line;
            boolean isFirstLine = true;

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm");
            List<Weather> weathers = new ArrayList<>();

            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }

                String[] data = line.split(",", -1);
                if (data.length < 20)
                    continue;

                Weather w = new Weather();

                // Parse datetime_utc: "19961101-11:00"
                try {
                    w.setDatetimeUtc(LocalDateTime.parse(data[0].trim(), formatter));
                } catch (Exception e) {
                    continue; // Skip invalid date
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

                // Batch save
                if (weathers.size() >= 1000) {
                    weatherRepository.saveAll(weathers);
                    weathers.clear();
                }
            }

            if (!weathers.isEmpty()) {
                weatherRepository.saveAll(weathers);
            }

            System.out.println("CSV Data Initialization Complete.");
            reader.close();

        } catch (Exception e) {
            System.err.println("Error loading CSV: " + e.getMessage());
            e.printStackTrace();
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
