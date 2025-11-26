package com.mycompany.aem.core.configuration;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "weather report",
description = "testing weather report in different environments")
public @interface WeatherConfig {
    @AttributeDefinition(
            name = "API URL",
            description = "Weather API endpoint URL"
    )
    String apiUrl() default "https://api.weather.com/dev";

    @AttributeDefinition(
            name = "API Key",
            description = "API key for authentication"
    )
    String apiKey() default "dev-key-123";

    @AttributeDefinition(
            name = "Environment",
            description = "Current environment"
    )
    String environment() default "DEV";

    @AttributeDefinition(
            name = "Max Requests Per Hour",
            description = "API rate limit"
    )
    int maxRequestsPerHour() default 100;

    @AttributeDefinition(
            name = "Enable Debug Logging",
            description = "Enable detailed logs"
    )
    boolean enableDebugLogging() default true;
}
