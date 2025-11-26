package com.mycompany.aem.core.services;
import org.osgi.annotation.versioning.ProviderType;

@ProviderType
public interface BannerImageService {
    /**
     * Returns the path of the first DAM asset under /content/dam/project
     * whose jcr:title matches the provided banner title.
     *
     * @param title Banner title authored in AEM
     * @return DAM path of matching image, or null if not found
     */
    String getBannerHeaderImage(String title);
}