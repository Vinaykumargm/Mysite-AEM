package com.mycompany.aem.core.services;

import org.apache.sling.api.resource.ResourceResolver;

public interface PracticeService {

    public ResourceResolver getResourceResolver();
    boolean updateBylineTitle(String newTitle);
}
