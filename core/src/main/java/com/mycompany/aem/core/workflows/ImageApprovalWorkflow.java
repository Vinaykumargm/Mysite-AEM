package com.mycompany.aem.core.workflows;

import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component(
        service = WorkflowProcess.class,
        property = {
                "process.label=Image Approval Workflow"
        }
)
public class ImageApprovalWorkflow implements WorkflowProcess {

    private static final Logger LOG = LoggerFactory.getLogger(ImageApprovalWorkflow.class);

    /** Subservice name defined in OSGi user.mapping config */
    private static final String SERVICE_USER = "PracticeService";

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap)
            throws WorkflowException {

        LOG.info("=== [ImageApprovalWorkflow] Starting execution ===");

        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        if (payloadPath == null || payloadPath.isEmpty()) {
            throw new WorkflowException("Payload path is null or empty.");
        }

        LOG.info("Payload received: {}", payloadPath);

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, SERVICE_USER);

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {

            Resource assetResource = resolver.getResource(payloadPath + "/jcr:content/metadata");
            if (assetResource == null) {
                throw new WorkflowException("Metadata node not found at path: " + payloadPath);
            }

            // Format current date/time as dd.MM.yyyy-HH:mm
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy-HH:mm");
            String approvedOn = sdf.format(new Date());

            // Set approvedOn property
            ModifiableValueMap props = assetResource.adaptTo(ModifiableValueMap.class);
            if (props == null) {
                throw new WorkflowException("Could not adapt metadata node to ModifiableValueMap for: " + payloadPath);
            }

            props.put("approvedOn", approvedOn);
            resolver.commit();

            LOG.info("✅ Successfully set 'approvedOn' = '{}' for asset: {}", approvedOn, payloadPath);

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

        LOG.info("=== [ImageApprovalWorkflow] Completed successfully ===");
    }
}