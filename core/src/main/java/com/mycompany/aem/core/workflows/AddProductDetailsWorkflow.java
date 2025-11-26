package com.mycompany.aem.core.workflows;

import com.adobe.granite.workflow.exec.WorkflowProcess;
import org.apache.commons.lang3.StringUtils;
import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component(
        service = WorkflowProcess.class,
        property = {
                "process.label=Add Product Details Property"
        }
)
public class AddProductDetailsWorkflow implements WorkflowProcess {

    private static final Logger LOG = LoggerFactory.getLogger(AddProductDetailsWorkflow.class);

    /** Subservice name defined in OSGi user.mapping config */
    private static final String SERVICE_USER = "PracticeService";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap)
            throws WorkflowException {

        LOG.info("=== [AddProductDetailsWorkflow] Starting execution ===");

        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        if (StringUtils.isBlank(payloadPath)) {
            throw new WorkflowException("Payload path is null or empty.");
        }

        LOG.info("Payload received: {}", payloadPath);

        // Get service user resolver
        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, SERVICE_USER);

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {

            Resource pageResource = resolver.getResource(payloadPath);
            if (pageResource == null) {
                throw new WorkflowException("Resource not found at path: " + payloadPath);
            }

            // Handle both cases: page or jcr:content payload
            Resource jcrContent;
            if ("cq:Page".equals(pageResource.getResourceType())) {
                jcrContent = pageResource.getChild("jcr:content");
            } else if ("cq:PageContent".equals(pageResource.getResourceType())
                    || payloadPath.endsWith("/jcr:content")) {
                jcrContent = pageResource;
                pageResource = pageResource.getParent(); // get parent cq:Page
            } else {
                throw new WorkflowException("Payload is not a valid CQ Page or Page Content node.");
            }

            if (jcrContent == null || pageResource == null) {
                throw new WorkflowException("Invalid page structure for: " + payloadPath);
            }

            // Get parent page
            Resource parentPage = pageResource.getParent();
            if (parentPage == null) {
                throw new WorkflowException("Parent page not found for: " + payloadPath);
            }

            // Create property value (e.g., "material-rubber")
            String parentName = parentPage.getName();
            String currentName = pageResource.getName();
            String productDetailsValue = parentName + "-" + currentName;

            LOG.info("Computed productDetails value: {}", productDetailsValue);

            // Add property
            ModifiableValueMap props = jcrContent.adaptTo(ModifiableValueMap.class);
            if (props == null) {
                throw new WorkflowException("Could not adapt jcr:content to ModifiableValueMap for: " + payloadPath);
            }

            props.put("productDetails", productDetailsValue);
            resolver.commit();

            LOG.info("✅ Successfully added property 'productDetails' = '{}' under: {}", productDetailsValue, jcrContent.getPath());

        } catch (LoginException e) {
            LOG.error("Failed to get service resolver", e);
            throw new WorkflowException("Login failed for service user", e);
        } catch (PersistenceException e) {
            LOG.error("Persistence exception during commit", e);
            throw new WorkflowException("Could not commit property changes", e);
        } catch (Exception e) {
            LOG.error("Unexpected error in workflow execution", e);
            throw new WorkflowException("Unexpected error", e);
        }

        LOG.info("=== [AddProductDetailsWorkflow] Completed successfully ===");
    }
}