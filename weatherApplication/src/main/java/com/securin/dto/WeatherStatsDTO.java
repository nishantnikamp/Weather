package com.securin.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherStatsDTO {
    private int month;
    private Double highTemp;
    private Double medianTemp;
    private Double minTemp;
}
