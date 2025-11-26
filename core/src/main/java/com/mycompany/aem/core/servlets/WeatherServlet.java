package com.mycompany.aem.core.servlets;

import com.mycompany.aem.core.services.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;

@Slf4j
@Component(
        service = Servlet.class,
        immediate = true,
        property = {
                "sling.servlet.paths=/bin/weather",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "service.description=Weather Test Servlet"
        }
)
public class WeatherServlet extends SlingAllMethodsServlet {
    private static final long serialVersionUID = 1L;

    @Reference
    private WeatherService weatherService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        String city = request.getParameter("city");
        String action = request.getParameter("action");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            if ("config".equals(action)) {
                // Return configuration info
                response.getWriter().write(weatherService.getEnvironmentInfo());
            } else {
                // Return weather info
                String cityName = (city != null) ? city : "London";
                response.getWriter().write(weatherService.getWeatherInfo(cityName));
            }
        } catch (Exception e) {
            log.error("Error in weather servlet", e);
            response.getWriter().write("{\"error\":\"Service unavailable\"}");
        }
    }
}
