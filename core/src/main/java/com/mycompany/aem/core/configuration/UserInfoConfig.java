package com.mycompany.aem.core.configuration;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.AttributeType;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(
        name = "User Information ",
        description = "used to display user details"
)
public @interface UserInfoConfig {
    @AttributeDefinition(name = "Default Username", description = "Enter default username",
            type = AttributeType.STRING
    )
    String defaultUsername() default "vinay";

    @AttributeDefinition(name = "Default Email",
            description = "Enter default email",
            type = AttributeType.STRING)
    String defaultEmail() default "john.doe@example.com";

    @AttributeDefinition(name = "Default Location", description = "Enter default location",
            type = AttributeType.STRING)
    String defaultLocation() default "New York";
}
