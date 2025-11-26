package com.mycompany.aem.core.servlets;

import com.mycompany.aem.core.services.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.json.JSONException;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Slf4j
@Component(
        service = Servlet.class,
        immediate = true,
        property = {
                "sling.servlet.paths=/bin/userinfo",
                "sling.servlet.methods=" + HttpConstants.METHOD_GET,
                "sling.servlet.methods=" + HttpConstants.METHOD_POST,
                "service.description=User Info Servlet",
                "service.vendor=Example Corp"
        }
)
public class UserInfoServlet extends SlingAllMethodsServlet {
    private static final long serialVersionUID = 1L;
    private static final String METHOD_DO_GET = "doGet - ";
    private static final String METHOD_DO_POST = "doPost - ";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String CHARSET_UTF8 = "UTF-8";

    @Reference
    private UserInfoService userInfoService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        log.debug("{} Processing GET request", METHOD_DO_GET);
        processRequest(request, response);
    }

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        log.debug("{} Processing POST request", METHOD_DO_POST);
        processRequest(request, response);
    }

    private void processRequest(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {

        try {
            if (userInfoService == null) {
                log.error("processRequest - UserInfoService is not available");
                sendErrorResponse(response, "UserInfoService is not available");
                return;
            }

            String userInfoJson = userInfoService.getUserInfoAsJson();

            if (StringUtils.isBlank(userInfoJson)) {
                log.error("processRequest - Retrieved empty JSON from service");
                sendErrorResponse(response, "No user information available");
                return;
            }

            response.setContentType(CONTENT_TYPE_JSON);
            response.setCharacterEncoding(CHARSET_UTF8);
            response.getWriter().write(userInfoJson);

            log.info("processRequest - Successfully returned user info JSON");

        } catch (Exception e) {
            log.error("processRequest - Error processing request", e);
            sendErrorResponse(response, "Internal server error");
        }
    }

    private void sendErrorResponse(SlingHttpServletResponse response, String message) throws IOException {
        response.setContentType(CONTENT_TYPE_JSON);
        response.setCharacterEncoding(CHARSET_UTF8);
        response.setStatus(SlingHttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
