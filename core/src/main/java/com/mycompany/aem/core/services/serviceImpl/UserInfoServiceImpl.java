package com.mycompany.aem.core.services.serviceImpl;

import com.mycompany.aem.core.configuration.UserInfoConfig;
import com.mycompany.aem.core.services.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import com.google.gson.JsonObject;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.metatype.annotations.Designate;

//import javax.json.JsonObject;
@Slf4j
@Component(
        service = UserInfoService.class,
        immediate = true,
        property = {
                "service.description=User Info Service Implementation",
                "service.vendor=Example Corp"
        }
)
@Designate(ocd = UserInfoConfig.class)
public class UserInfoServiceImpl implements UserInfoService {
    private String defaultUsername;
    private String defaultEmail;
    private String defaultLocation;
    private static final String METHOD_ACTIVATE = "activate - ";
    private static final String METHOD_MODIFIED = "modified - ";
    private static final String METHOD_GET_USER_INFO_JSON = "getUserInfoAsJson - ";
    private static final String DEFAULT_USERNAME_KEY = "username";
    private static final String DEFAULT_EMAIL_KEY = "email";
    private static final String DEFAULT_LOCATION_KEY = "location";

    @Activate
    protected void activate(UserInfoConfig config) {
        log.info("{} UserInfoService activated", METHOD_ACTIVATE);
        updateConfiguration(config);
    }

    @Modified
    protected void modified(UserInfoConfig config) {
        log.info("{} UserInfoService configuration modified", METHOD_MODIFIED);
        updateConfiguration(config);
    }

    private void updateConfiguration(UserInfoConfig config) {
        this.defaultUsername = StringUtils.defaultIfBlank(config.defaultUsername(), "john.doe");
        this.defaultEmail = StringUtils.defaultIfBlank(config.defaultEmail(), "john.doe@example.com");
        this.defaultLocation = StringUtils.defaultIfBlank(config.defaultLocation(), "New York, USA");

        log.debug("Configuration updated - Username: {}, Email: {}, Location: {}",
                defaultUsername, defaultEmail, defaultLocation);
    }

    @Override
    public String getUserInfoAsJson() {
        log.debug("{} Generating user info JSON", METHOD_GET_USER_INFO_JSON);

        try {
            JsonObject userInfo = new JsonObject();
            userInfo.addProperty(DEFAULT_USERNAME_KEY, defaultUsername);
            userInfo.addProperty(DEFAULT_EMAIL_KEY, defaultEmail);
            userInfo.addProperty(DEFAULT_LOCATION_KEY, defaultLocation);

            String jsonResult = userInfo.toString();
            log.debug("{} Generated JSON: {}", METHOD_GET_USER_INFO_JSON, jsonResult);

            return jsonResult;
        } catch (Exception e) {
            log.error("{} Error generating JSON", METHOD_GET_USER_INFO_JSON, e);
            return createErrorJson("Error generating user info JSON");
        }
    }

    @Override
    public String getDefaultUsername() {
        return defaultUsername;
    }

    @Override
    public String getDefaultEmail() {
        return defaultEmail;
    }

    @Override
    public String getDefaultLocation() {
        return defaultLocation;
    }

    private String createErrorJson(String message) {
        JsonObject errorJson = new JsonObject();
        errorJson.addProperty("error", message);
        return errorJson.toString();
    }
}
