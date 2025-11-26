package com.mycompany.aem.core.models;

import org.osgi.annotation.versioning.ConsumerType;

@ConsumerType
public interface BannerModel {

    /**
     * @return the path of the banner image selected by the author
     */
    String getBannerImage();

    /**
     * @return the banner title text
     */
    String getTitle();

    /**
     * @return the banner description text
     */
    String getDescription();

    /**
     * @return the CTA button text
     */
    String getCtaText();

    /**
     * @return the CTA link (URL or path)
     */
    String getCtaLink();

    /**
     * @return the CTA target (_self or _blank)
     */
    String getCtaTarget();
}