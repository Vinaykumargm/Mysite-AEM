//package com.mycompany.aem.core.servlets;
//import com.google.gson.Gson;
//import com.google.gson.JsonObject;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.sling.api.SlingHttpServletRequest;
//import org.apache.sling.api.SlingHttpServletResponse;
//import org.apache.sling.api.servlets.SlingAllMethodsServlet;
//import org.osgi.service.component.annotations.Component;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import javax.servlet.Servlet;
//import javax.servlet.ServletException;
//import java.io.IOException;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//@Component(
//        service = Servlet.class,
//        immediate = true,
//        property = {
//                "sling.servlet.paths=/bin/mysite/login",
//                "sling.servlet.methods=POST",
//                "sling.servlet.methods=GET",
//                "service.description=LH Simple Login Servlet"
//        }
//)
//public class LoginServlet extends SlingAllMethodsServlet {
//
//    private static final long serialVersionUID = 1L;
//    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);
//
//    private final Gson gson = new Gson();
//    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//
//    @Override
//    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
//            throws ServletException, IOException {
//
//        response.setContentType("text/html");
//        response.setCharacterEncoding("UTF-8");
//
//        StringBuilder html = new StringBuilder();
//        html.append("<!DOCTYPE html>");
//        html.append("<html><head><title>Login Servlet</title></head><body>");
//        html.append("<h1>Login Servlet is Active</h1>");
//        html.append("<p>Servlet Path: /bin/mysite/login</p>");
//        html.append("<p>Current Time: ").append(dateFormat.format(new Date())).append("</p>");
//        html.append("<p>Send POST requests with username and password to test login.</p>");
//        html.append("</body></html>");
//
//        response.getWriter().write(html.toString());
//    }
//
//    @Override
//    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
//            throws ServletException, IOException {
//
//        response.setContentType("application/json");
//        response.setCharacterEncoding("UTF-8");
//
//        String username = StringUtils.trim(request.getParameter("username"));
//        String password = request.getParameter("password");
//        String timestamp = request.getParameter("timestamp");
//        String ipAddress = request.getRemoteAddr();
//        String userAgent = request.getHeader("User-Agent");
//
//        // Print all received values to console
//        printReceivedValues(username, password, timestamp, ipAddress, userAgent);
//
//        // Simple validation
//        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
//            sendErrorResponse(response, 400, "Username and password are required");
//            return;
//        }
//
//        // Simple authentication
//        boolean isAuthenticated = authenticateUser(username, password);
//
//        // Create response
//        JsonObject jsonResponse = new JsonObject();
//        jsonResponse.addProperty("success", isAuthenticated);
//        jsonResponse.addProperty("username", username);
//        jsonResponse.addProperty("timestamp", System.currentTimeMillis());
//
//        if (isAuthenticated) {
//            jsonResponse.addProperty("message", "Login successful! Welcome " + username);
//            response.setStatus(200);
//        } else {
//            jsonResponse.addProperty("message", "Invalid credentials. Please try again.");
//            response.setStatus(401);
//        }
//
//        response.getWriter().write(gson.toJson(jsonResponse));
//    }
//
//    private void printReceivedValues(String username, String password, String timestamp,
//                                     String ipAddress, String userAgent) {
//
//        LOG.info("=================================================");
//        LOG.info("LOGIN SERVLET - RECEIVED VALUES");
//        LOG.info("=================================================");
//        LOG.info("Username: {}", username != null ? username : "NULL");
//        LOG.info("Password: {}", password != null ? "[HIDDEN - Length: " + password.length() + "]" : "NULL");
//        LOG.info("Timestamp: {}", timestamp != null ? timestamp : "NULL");
//        LOG.info("IP Address: {}", ipAddress != null ? ipAddress : "NULL");
//        LOG.info("User Agent: {}", userAgent != null ? userAgent : "NULL");
//        LOG.info("Server Time: {}", dateFormat.format(new Date()));
//        LOG.info("=================================================");
//
//        LOG.info("Login attempt - Username: {}, IP: {}", username, ipAddress);
//    }
//    private boolean authenticateUser(String username, String password) {
//        // Simple hardcoded authentication for demo
//        boolean isValid = false;
//
//        if ("admin".equals(username) && "password123".equals(password)) {
//            isValid = true;
//            System.out.println("Authentication SUCCESS for admin user");
//        } else if ("user".equals(username) && "userpass".equals(password)) {
//            isValid = true;
//            System.out.println("Authentication SUCCESS for regular user");
//        } else {
//            System.out.println("Authentication FAILED for username: " + username);
//        }
//
//        return isValid;
//    }
//
//    private void sendErrorResponse(SlingHttpServletResponse response, int statusCode, String message)
//            throws IOException {
//
//        JsonObject errorResponse = new JsonObject();
//        errorResponse.addProperty("success", false);
//        errorResponse.addProperty("message", message);
//        errorResponse.addProperty("timestamp", System.currentTimeMillis());
//
//        response.setStatus(statusCode);
//        response.getWriter().write(gson.toJson(errorResponse));
//
//        LOG.info("Error response sent - Status: {}, Message: {}", statusCode, message);
//    }
//}
//
//
//
//
//
package com.mycompany.aem.core.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component(
        service = Servlet.class,
        immediate = true,
        property = {
                "sling.servlet.paths=/bin/mysite/login",
                "sling.servlet.methods=POST",
                "sling.servlet.methods=GET",
                "service.description=LH Simple Login Servlet"
        }
)
public class LoginServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LoginServlet.class);

    private final Gson gson = new Gson();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        LOG.info("LoginServlet GET request received from IP: {}", request.getRemoteAddr());

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><title>Login Servlet</title></head><body>");
        html.append("<h1>Login Servlet is Active</h1>");
        html.append("<p>Servlet Path: /bin/mysite/login</p>");
        html.append("<p>Current Time: ").append(dateFormat.format(new Date())).append("</p>");
        html.append("<p>Send POST requests with username and password to test login.</p>");
        html.append("</body></html>");

        response.getWriter().write(html.toString());
    }

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String username = StringUtils.trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String timestamp = request.getParameter("timestamp");
        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");

        printReceivedValues(username, password, timestamp, ipAddress, userAgent);

        if (StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            sendErrorResponse(response, 400, "Username and password are required");
            return;
        }

        boolean isAuthenticated = authenticateUser(username, password);

        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("success", isAuthenticated);
        jsonResponse.addProperty("username", username);
        jsonResponse.addProperty("timestamp", System.currentTimeMillis());

        if (isAuthenticated) {
            jsonResponse.addProperty("message", "Login successful! Welcome " + username);
            response.setStatus(200);
        } else {
            jsonResponse.addProperty("message", "Invalid credentials. Please try again.");
            response.setStatus(401);
        }
//        String responseJson = gson.toJson(jsonResponse);
//        LOG.info("LoginServlet Response: {}", responseJson);
//        response.getWriter().write(responseJson);
        response.getWriter().write(gson.toJson(jsonResponse));
        LOG.info(gson.toJson(jsonResponse));
    }

    private void printReceivedValues(String username, String password, String timestamp,
                                     String ipAddress, String userAgent) {

        LOG.info("=================================================");
        LOG.info("LOGIN SERVLET - RECEIVED VALUES");
        LOG.info("=================================================");
        LOG.info("Username: {}", username != null ? username : "NULL");
        LOG.info("Password: {}", password != null ? "[HIDDEN - Length: " + password.length() + "]" : "NULL");
        LOG.info("Timestamp: {}", timestamp != null ? timestamp : "NULL");
        LOG.info("IP Address: {}", ipAddress != null ? ipAddress : "NULL");
        LOG.info("User Agent: {}", userAgent != null ? userAgent : "NULL");
        LOG.info("Server Time: {}", dateFormat.format(new Date()));
        LOG.info("=================================================");
    }

    private boolean authenticateUser(String username, String password) {
        if ("admin".equals(username) && "password123".equals(password)) {
            LOG.info("Authentication SUCCESS for admin user");
            return true;
        } else if ("user".equals(username) && "userpass".equals(password)) {
            LOG.info("Authentication SUCCESS for regular user");
            return true;
        } else {
            LOG.warn("Authentication FAILED for username: {}", username);
            return false;
        }
    }

    private void sendErrorResponse(SlingHttpServletResponse response, int statusCode, String message)
            throws IOException {

        JsonObject errorResponse = new JsonObject();
        errorResponse.addProperty("success", false);
        errorResponse.addProperty("message", message);
        errorResponse.addProperty("timestamp", System.currentTimeMillis());

        response.setStatus(statusCode);
        response.getWriter().write(gson.toJson(errorResponse));

        LOG.error("Error response sent - Status: {}, Message: {}", statusCode, message);
    }
}
