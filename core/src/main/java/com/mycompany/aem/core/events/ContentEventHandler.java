package com.mycompany.aem.core.events;

import org.apache.sling.api.SlingConstants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(
        service = EventHandler.class,
        immediate = true,
        property = {
                EventConstants.EVENT_TOPIC + "=" + SlingConstants.TOPIC_RESOURCE_ADDED,
                EventConstants.EVENT_TOPIC + "=" + SlingConstants.TOPIC_RESOURCE_CHANGED,
                EventConstants.EVENT_FILTER + "=(path=/content/mysite/*)"
        }
)
public class ContentEventHandler implements EventHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ContentEventHandler.class);

    @Override
    public void handleEvent(Event event) {
        String methodName = "handleEvent";
        LOG.debug("{} - Processing event: {}", methodName, event.getTopic());

        String path = (String) event.getProperty(SlingConstants.PROPERTY_PATH);
        String resourceType = (String) event.getProperty(SlingConstants.PROPERTY_RESOURCE_TYPE);

        if (path != null && path.contains("/content/mysite")) {
            LOG.info("{} - Content event detected at path: {} with type: {}",
                    methodName, path, resourceType);

            // Trigger additional processing
            processContentEvent(path, event.getTopic());
        }
    }

    private void processContentEvent(String path, String topic) {
        String methodName = "processContentEvent";
        LOG.debug("{} - Processing content at path: {} for topic: {}",
                methodName, path, topic);

        // Additional logic for content processing
        if (SlingConstants.TOPIC_RESOURCE_ADDED.equals(topic)) {
            LOG.info("{} - New content added at: {}", methodName, path);
        } else if (SlingConstants.TOPIC_RESOURCE_CHANGED.equals(topic)) {
            LOG.info("{} - Content modified at: {}", methodName, path);
        }
    }
}
