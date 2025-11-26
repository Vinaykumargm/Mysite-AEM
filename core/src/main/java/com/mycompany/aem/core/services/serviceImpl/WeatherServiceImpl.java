package com.mycompany.aem.core.services.serviceImpl;

import com.google.gson.JsonObject;
import com.mycompany.aem.core.configuration.WeatherConfig;
import com.mycompany.aem.core.services.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;

@Slf4j
@Component(
        service = WeatherService.class,
        immediate = true,
        property = {
                "service.description=Simple Weather Service",
                "service.vendor=Demo Company"
        }
)
@Designate(ocd = WeatherConfig.class)
public class WeatherServiceImpl implements WeatherService {
    private static final String METHOD_ACTIVATE = "activate - ";
    private static final String METHOD_GET_WEATHER = "getWeatherInfo - ";

    // Configuration properties
    private String apiUrl;
    private String apiKey;
    private String environment;
    private int maxRequestsPerHour;
    private boolean enableDebugLogging;

    @Activate
    protected void activate(WeatherConfig config) {
        log.info("{} Weather Service activated for environment: {}",
                METHOD_ACTIVATE, config.environment());
        updateConfiguration(config);
    }

    @Modified
    protected void modified(WeatherConfig config) {
        log.info("modified - Configuration updated for environment: {}", config.environment());
        updateConfiguration(config);
    }

    private void updateConfiguration(WeatherConfig config) {
        this.apiUrl = StringUtils.defaultIfBlank(config.apiUrl(), "https://api.weather.com/dev");
        this.apiKey = StringUtils.defaultIfBlank(config.apiKey(), "default-key");
        this.environment = StringUtils.defaultIfBlank(config.environment(), "DEV");
        this.maxRequestsPerHour = config.maxRequestsPerHour();
        this.enableDebugLogging = config.enableDebugLogging();

        if (enableDebugLogging) {
            log.debug("Configuration loaded - Environment: {}, URL: {}, Max Requests: {}",
                    environment, apiUrl, maxRequestsPerHour);
        }
    }

    @Override
    public String getWeatherInfo(String city) {
        log.info("{} Getting weather for city: {} in environment: {}",
                METHOD_GET_WEATHER, city, environment);

        try {
            if (StringUtils.isBlank(city)) {
                return createErrorJson("City name is required");
            }

            // Simulate different behavior based on environment
            JsonObject weatherData = new JsonObject();
            weatherData.addProperty("city", city);
            weatherData.addProperty("environment", environment);
            weatherData.addProperty("apiUrl", apiUrl);
            weatherData.addProperty("maxRequests", maxRequestsPerHour);

            // Environment-specific logic
            switch (environment.toUpperCase()) {
                case "DEV":
                    weatherData.addProperty("temperature", "22°C (Mock Data)");
                    weatherData.addProperty("source", "Development Mock");
                    break;
                case "STAGE":
                    weatherData.addProperty("temperature", "25°C (Test API)");
                    weatherData.addProperty("source", "Staging Test API");
                    break;
                case "PROD":
                    weatherData.addProperty("temperature", "28°C (Live API)");
                    weatherData.addProperty("source", "Production API");
                    break;
                default:
                    weatherData.addProperty("temperature", "20°C (Default)");
                    weatherData.addProperty("source", "Default");
            }

            if (enableDebugLogging) {
                log.debug("{} Weather data generated for {} in {}",
                        METHOD_GET_WEATHER, city, environment);
            }

            return weatherData.toString();

        } catch (Exception e) {
            log.error("{} Error getting weather for city: {}", METHOD_GET_WEATHER, city, e);
            return createErrorJson("Error retrieving weather  " + e.getMessage());
        }
    }

    @Override
    public String getEnvironmentInfo() {
        JsonObject envInfo = new JsonObject();
        envInfo.addProperty("environment", environment);
        envInfo.addProperty("apiUrl", apiUrl);
        envInfo.addProperty("maxRequestsPerHour", maxRequestsPerHour);
        envInfo.addProperty("debugLogging", enableDebugLogging);
        envInfo.addProperty("configuredApiKey", apiKey.substring(0, Math.min(apiKey.length(), 8)) + "...");

        return envInfo.toString();
    }

    private String createErrorJson(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        error.addProperty("environment", environment);
        return error.toString();
    }
}
