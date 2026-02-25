package com.securin.dto;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherDTO {
    private LocalDateTime datetimeUtc;
    private String conds;
    private Double tempm;
    private Double hum;
    private Double pressurem;
}
