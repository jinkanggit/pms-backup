package com.jinkang.blogservice.model;

import lombok.Data;

@Data
public class WeatherVO {
    private Double temperature;
    private Integer humidity;
    private Double windspeed;
    private Integer weathercode;
    private String location;
}
