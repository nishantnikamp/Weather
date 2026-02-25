package com.securin.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="weather_data")
@Data
@NoArgsConstructor 
@AllArgsConstructor 
public class Weather {
	
	@Id
	 @GeneratedValue(strategy = GenerationType.AUTO)
	 private Long id;

    @Column(name="datetime_utc")
    private LocalDateTime datetimeUtc;


    private String conds;


    private Double dewptm;


    private Integer fog;


    private Integer hail;


    private Double heatindexm;


    private Double hum;


    private Double precipm;


    private Double pressurem;


    private Integer rain;


    private Integer snow;


    private Double tempm;


    private Integer thunder;


    private Integer tornado;


    private Double vism;


    private Double wdird;


    private String wdire;


    private Double wgustm;


    private Double windchillm;


    private Double wspdm;
	 
}

