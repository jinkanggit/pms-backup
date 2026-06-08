package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.SystemConfig;
import com.jinkang.blogservice.model.WeatherVO;
import com.jinkang.blogservice.service.SystemConfigService;
import com.jinkang.blogservice.service.WeatherService;
import com.jinkang.blogservice.util.ServletUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WeatherServiceImpl implements WeatherService {
    private static final Logger log = LoggerFactory.getLogger(WeatherServiceImpl.class);

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private SystemConfigService systemConfigService;

    private static final String IP_GEOLOCATION_URL = "http://ip-api.com/json/%s?fields=status,country,city,lat,lon";
    private static final String SENIVERSE_WEATHER_NOW_URL_SUFFIX = "/v3/weather/now.json?key=%s&location=%s&language=zh-Hans&unit=c";
    private static final String SENIVERSE_WEATHER_DAILY_URL_SUFFIX = "/v3/weather/daily.json?key=%s&location=%s&language=zh-Hans&unit=c&start=0&days=3";

    private static final String DEFAULT_LOCATION = "西安市";
    private static final double DEFAULT_LAT = 34.3416;
    private static final double DEFAULT_LON = 108.9398;

    private static final String CONFIG_KEY_WEATHER_API_URL = "weather.seniverse.apiUrl";
    private static final String CONFIG_KEY_WEATHER_API_KEY = "weather.seniverse.apiKey";
    private static final String CONFIG_KEY_WEATHER_CITY = "weather.seniverse.city";

    @Override
    public WeatherVO getCurrentWeather() {
        WeatherVO weatherVO = new WeatherVO();
        try {
            String apiUrl = getWeatherApiUrl();
            String apiKey = getWeatherApiKey();
            String location = getWeatherCity();

            // 获取实时天气
            String nowUrl = apiUrl + String.format(SENIVERSE_WEATHER_NOW_URL_SUFFIX, apiKey, location);
            log.info("请求心知天气实况API: {}", nowUrl);
            String nowResponse = restTemplate.getForObject(nowUrl, String.class);
            log.info("心知天气实况响应: {}", nowResponse);

            // 获取每日预报
            String dailyUrl = apiUrl + String.format(SENIVERSE_WEATHER_DAILY_URL_SUFFIX, apiKey, location);
            log.info("请求心知天气预报API: {}", dailyUrl);
            String dailyResponse = restTemplate.getForObject(dailyUrl, String.class);
            log.info("心知天气预报响应: {}", dailyResponse);

            if (nowResponse != null && dailyResponse != null) {
                weatherVO = parseSeniverseWeatherResponse(nowResponse, dailyResponse);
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

    private String getWeatherApiKey() {
        Optional<String> apiKey = systemConfigService.getConfigByKey(CONFIG_KEY_WEATHER_API_KEY)
                .map(SystemConfig::getConfigValue);
        if (apiKey.isPresent() && !apiKey.get().isEmpty()) {
            return apiKey.get();
        }
        // 如果没有配置，使用私钥作为默认值
        return "Swsf3zTzGJqk26hSc";
    }

    private String getWeatherApiUrl() {
        Optional<String> apiUrl = systemConfigService.getConfigByKey(CONFIG_KEY_WEATHER_API_URL)
                .map(SystemConfig::getConfigValue);
        if (apiUrl.isPresent() && !apiUrl.get().isEmpty()) {
            return apiUrl.get();
        }
        // 如果没有配置，使用默认地址
        return "https://api.seniverse.com";
    }

    private String getWeatherCity() {
        Optional<String> city = systemConfigService.getConfigByKey(CONFIG_KEY_WEATHER_CITY)
                .map(SystemConfig::getConfigValue);
        if (city.isPresent() && !city.get().isEmpty()) {
            return city.get();
        }
        return DEFAULT_LOCATION;
    }

    private String getClientIp() {
        try {
            return ServletUtils.getRequest().getRemoteAddr();
        } catch (Exception e) {
            return "127.0.0.1";
        }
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

    private WeatherVO parseSeniverseWeatherResponse(String nowResponse, String dailyResponse) {
        WeatherVO weatherVO = new WeatherVO();
        try {
            // 解析实时天气
            com.alibaba.fastjson.JSONObject nowJson = com.alibaba.fastjson.JSONObject.parseObject(nowResponse);
            com.alibaba.fastjson.JSONArray results = nowJson.getJSONArray("results");
            if (results != null && !results.isEmpty()) {
                com.alibaba.fastjson.JSONObject nowData = results.getJSONObject(0).getJSONObject("now");
                if (nowData != null) {
                    weatherVO.setTemperature(nowData.getDouble("temperature"));
                    weatherVO.setHumidity(nowData.getInteger("humidity"));
                    weatherVO.setWindspeed(nowData.getDouble("wind_speed"));
                    weatherVO.setWeathercode(convertSeniverseCode(nowData.getString("code")));
                }
            }

            // 解析每日预报
            com.alibaba.fastjson.JSONObject dailyJson = com.alibaba.fastjson.JSONObject.parseObject(dailyResponse);
            com.alibaba.fastjson.JSONArray dailyResults = dailyJson.getJSONArray("results");
            if (dailyResults != null && !dailyResults.isEmpty()) {
                com.alibaba.fastjson.JSONArray dailyData = dailyResults.getJSONObject(0).getJSONArray("daily");
                if (dailyData != null) {
                    List<WeatherVO.DailyForecast> forecastList = new ArrayList<>();
                    for (int i = 0; i < dailyData.size(); i++) {
                        com.alibaba.fastjson.JSONObject day = dailyData.getJSONObject(i);
                        WeatherVO.DailyForecast forecast = new WeatherVO.DailyForecast();
                        forecast.setDate(day.getString("date"));
                        forecast.setWeathercode(convertSeniverseCode(day.getString("code_day")));
                        forecast.setTemperatureMax(Double.parseDouble(day.getString("high")));
                        forecast.setTemperatureMin(Double.parseDouble(day.getString("low")));
                        forecastList.add(forecast);
                    }
                    weatherVO.setForecast(forecastList);
                }
            }

            weatherVO.setLocation(getWeatherCity());
        } catch (Exception e) {
            log.error("解析心知天气响应失败: {}", e.getMessage(), e);
            weatherVO.setTemperature(25.0);
            weatherVO.setHumidity(45);
            weatherVO.setWindspeed(12.0);
            weatherVO.setWeathercode(0);
            weatherVO.setLocation(getWeatherCity());
            weatherVO.setForecast(new ArrayList<>());
        }
        return weatherVO;
    }

    /**
     * 将心知天气代码转换为open-meteo代码
     * 心知天气代码参考: https://www.seniverse.com/docs
     * open-meteo代码参考: https://open-meteo.com/en/docs (WMO Weather Codes)
     */
    private int convertSeniverseCode(String seniverseCode) {
        if (seniverseCode == null) return 0;
        switch (seniverseCode) {
            case "0": return 0;   // 晴 -> 晴
            case "1": return 0;   // 晴 -> 晴
            case "2": return 2;   // 多云 -> 多云
            case "3": return 3;   // 阴 -> 阴天
            case "4": return 45;  // 雾 -> 雾
            case "5": return 48;  // 冻雾 -> 雾凇
            case "6": return 51;  // 小雨 -> 小毛毛雨
            case "7": return 61;  // 中雨 -> 小雨
            case "8": return 65;  // 大雨 -> 大雨
            case "9": return 3;   // 阴 -> 阴天
            case "10": return 51; // 毛毛雨 -> 毛毛雨
            case "11": return 45; // 雾 -> 雾
            case "12": return 63; // 雷阵雨 -> 中雨
            case "13": return 61; // 阵雨 -> 小雨
            case "14": return 63; // 雷阵雨 -> 中雨
            case "15": return 65; // 大雨 -> 大雨
            case "16": return 95; // 雷雨 -> 雷暴
            case "17": return 99; // 龙卷风 -> 雷暴伴冰雹
            case "18": return 71; // 风沙 -> 小雪
            case "19": return 71; // 火山灰 -> 小雪
            case "20": return 45; // 雾 -> 雾
            case "21": return 73; // 中雪 -> 中雪
            case "22": return 75; // 大雪 -> 大雪
            case "23": return 75; // 吹雪 -> 大雪
            case "24": return 66; // 冻雨 -> 冻雨
            case "25": return 66; // 雨夹雪 -> 冻雨
            case "26": return 66; // 冻雨 -> 冻雨
            case "27": return 66; // 冻雨 -> 冻雨
            case "28": return 45; // 雾 -> 雾
            case "29": return 0;  // 晴 -> 晴
            case "30": return 2;  // 多云 -> 多云
            case "31": return 3;  // 阴 -> 阴天
            case "32": return 99; // 龙卷风 -> 雷暴伴冰雹
            case "33": return 80; // 强风 -> 阵雨
            case "34": return 80; // 飓风 -> 阵雨
            case "35": return 96; // 冰雹 -> 雷暴伴冰雹
            case "36": return 45; // 霾 -> 雾
            case "37": return 95; // 雷暴 -> 雷暴
            default: return 0;
        }
    }
}
