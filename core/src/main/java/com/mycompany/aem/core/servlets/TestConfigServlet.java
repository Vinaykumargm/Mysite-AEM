package com.mycompany.aem.core.servlets;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import java.io.IOException;
import java.util.Dictionary;

import javax.servlet.Servlet;
import javax.servlet.ServletException;


import org.osgi.service.cm.Configuration;
import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;


@Component(
        service = { Servlet.class },
        property = {
                "sling.servlet.paths=/bin/testconfig",
                "sling.servlet.methods=GET"
        }
)
public class TestConfigServlet extends SlingSafeMethodsServlet {

    @Reference
    private ConfigurationAdmin configAdmin;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        try {
            // PID must match your OSGi config interface’s fully qualified name
            String pid = "PracticeConfig";
            Configuration config = configAdmin.getConfiguration(pid, null);
            Dictionary<String, Object> props = config.getProperties();

            if (props != null) {
                String name = (String) props.get("name");
                String[] supportedCountries = (String[]) props.get("supported_countries");

                response.getWriter().println("Name: " + name);
                response.getWriter().println("Supported Countries:");
                if (supportedCountries != null) {
                    for (String country : supportedCountries) {
                        response.getWriter().println("- " + country);
                    }
                }
            } else {
                response.getWriter().println("No configuration found for PID: " + pid);
            }

        } catch (Exception e) {
            response.getWriter().println("Error: " + e.getMessage());
        }
    }
}