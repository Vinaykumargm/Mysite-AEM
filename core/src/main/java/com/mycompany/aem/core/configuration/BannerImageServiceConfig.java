package com.mycompany.aem.core.configuration;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "Banner Image Service Configuration",
        description = "Configuration for BannerImageService - DAM path"
)
public @interface BannerImageServiceConfig {

    @AttributeDefinition(
            name = "DAM Path",
            description = "Root path in DAM to search for banner images"
    )
    String damPath() default "/content/dam/projects/gifts";
}