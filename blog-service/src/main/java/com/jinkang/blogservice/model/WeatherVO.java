package com.jinkang.blogservice.model;

import lombok.Data;
import java.util.List;

@Data
public class WeatherVO {
    private Double temperature;
    private Integer humidity;
    private Double windspeed;
    private Integer weathercode;
    private String location;
    private List<DailyForecast> forecast;

    @Data
    public static class DailyForecast {
        private String date;
        private Double temperatureMax;
        private Double temperatureMin;
        private Integer weathercode;
    }
}
