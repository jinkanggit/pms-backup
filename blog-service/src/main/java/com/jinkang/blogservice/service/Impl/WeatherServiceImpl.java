package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.model.WeatherVO;
import com.jinkang.blogservice.service.WeatherService;
import com.jinkang.blogservice.util.ServletUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class WeatherServiceImpl implements WeatherService {
    private static final Logger log = LoggerFactory.getLogger(WeatherServiceImpl.class);

    @Resource
    private RestTemplate restTemplate;

    private static final String IP_GEOLOCATION_URL = "http://ip-api.com/json/%s?fields=status,country,city,lat,lon";
    private static final String WEATHER_API_URL_TEMPLATE = "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=Asia/Shanghai&forecast_days=3";

    private static final String DEFAULT_LOCATION = "西安市";
    private static final double DEFAULT_LAT = 34.3416;
    private static final double DEFAULT_LON = 108.9398;

    @Override
    public WeatherVO getCurrentWeather() {
        WeatherVO weatherVO = new WeatherVO();
        try {
            String clientIp = getClientIp();
            log.info("客户端IP: {}", clientIp);
            double[] coords = getCoordinatesFromIp(clientIp);
            log.info("坐标: {}, {}", coords[0], coords[1]);
            String location = getLocationFromIp(clientIp);

            String weatherUrl = String.format(WEATHER_API_URL_TEMPLATE, coords[0], coords[1]);
            log.info("请求天气API: {}", weatherUrl);
            String response = restTemplate.getForObject(weatherUrl, String.class);
            log.info("天气API响应: {}", response);

            if (response != null) {
                weatherVO = parseWeatherResponse(response);
            }
            weatherVO.setLocation(location);
        } catch (Exception e) {
            log.error("获取天气失败: {}", e.getMessage(), e);
            weatherVO.setTemperature(25.0);
            weatherVO.setHumidity(45);
            weatherVO.setWindspeed(12.0);
            weatherVO.setWeathercode(0);
            weatherVO.setLocation(DEFAULT_LOCATION);
            weatherVO.setForecast(new ArrayList<>());
        }
        log.info("返回天气数据: forecast size = {}", weatherVO.getForecast() != null ? weatherVO.getForecast().size() : 0);
        return weatherVO;
    }

    private String getClientIp() {
        try {
            return ServletUtils.getRequest().getRemoteAddr();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private double[] getCoordinatesFromIp(String ip) {
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "localhost".equals(ip)) {
            return new double[]{DEFAULT_LAT, DEFAULT_LON};
        }

        try {
            String url = String.format(IP_GEOLOCATION_URL, ip);
            String response = restTemplate.getForObject(url, String.class);

            if (response != null) {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSONObject.parseObject(response);
                if ("success".equals(json.getString("status"))) {
                    double lat = json.getDouble("lat");
                    double lon = json.getDouble("lon");
                    return new double[]{lat, lon};
                }
            }
        } catch (Exception e) {
            // fallback to default
        }
        return new double[]{DEFAULT_LAT, DEFAULT_LON};
    }

    private String getLocationFromIp(String ip) {
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || "localhost".equals(ip)) {
            return DEFAULT_LOCATION;
        }

        try {
            String url = String.format(IP_GEOLOCATION_URL, ip);
            String response = restTemplate.getForObject(url, String.class);

            if (response != null) {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSONObject.parseObject(response);
                if ("success".equals(json.getString("status"))) {
                    String country = json.getString("country");
                    String city = json.getString("city");
                    if (city != null && !city.isEmpty()) {
                        return city;
                    }
                    return country;
                }
            }
        } catch (Exception e) {
            // fallback to default
        }
        return DEFAULT_LOCATION;
    }

    private WeatherVO parseWeatherResponse(String response) {
        WeatherVO weatherVO = new WeatherVO();
        try {
            com.alibaba.fastjson.JSONObject jsonObject = com.alibaba.fastjson.JSONObject.parseObject(response);
            com.alibaba.fastjson.JSONObject current = jsonObject.getJSONObject("current");
            if (current != null) {
                weatherVO.setTemperature(current.getDouble("temperature_2m"));
                weatherVO.setHumidity(current.getInteger("relative_humidity_2m"));
                weatherVO.setWindspeed(current.getDouble("wind_speed_10m"));
                weatherVO.setWeathercode(current.getInteger("weather_code"));
            }

            // 解析每日预报
            com.alibaba.fastjson.JSONObject daily = jsonObject.getJSONObject("daily");
            if (daily != null) {
                List<String> dates = daily.getJSONArray("time").toJavaList(String.class);
                List<Integer> weatherCodes = daily.getJSONArray("weather_code").toJavaList(Integer.class);
                List<Double> tempMax = daily.getJSONArray("temperature_2m_max").toJavaList(Double.class);
                List<Double> tempMin = daily.getJSONArray("temperature_2m_min").toJavaList(Double.class);

                List<WeatherVO.DailyForecast> forecastList = new ArrayList<>();
                for (int i = 0; i < dates.size(); i++) {
                    WeatherVO.DailyForecast forecast = new WeatherVO.DailyForecast();
                    forecast.setDate(dates.get(i));
                    forecast.setWeathercode(weatherCodes.get(i));
                    forecast.setTemperatureMax(tempMax.get(i));
                    forecast.setTemperatureMin(tempMin.get(i));
                    forecastList.add(forecast);
                }
                weatherVO.setForecast(forecastList);
            }

            weatherVO.setLocation(DEFAULT_LOCATION);
        } catch (Exception e) {
            weatherVO.setTemperature(25.0);
            weatherVO.setHumidity(45);
            weatherVO.setWindspeed(12.0);
            weatherVO.setWeathercode(0);
            weatherVO.setLocation(DEFAULT_LOCATION);
            weatherVO.setForecast(new ArrayList<>());
        }
        return weatherVO;
    }
}
