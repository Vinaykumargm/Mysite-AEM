package com.mycompany.aem.core.services;

import org.json.JSONException;
import org.json.JSONObject;

public interface UserInfoService {
    //JSONObject getUserInfo() throws JSONException;
    String getUserInfoAsJson();
    String getDefaultUsername();
    String getDefaultEmail();
    String getDefaultLocation();
}
