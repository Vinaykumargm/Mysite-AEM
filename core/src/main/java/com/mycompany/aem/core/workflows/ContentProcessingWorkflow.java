package com.mycompany.aem.core.workflows;
import com.adobe.granite.workflow.WorkflowException;
import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Collections;
import java.util.Date;
@Component(
        service = WorkflowProcess.class,
        immediate = true,
        property = {
                Constants.SERVICE_DESCRIPTION + "=LH Content Processing Workflow Step",
                "process.label=LH Content Processing Step",
                "description=Processes content and adds custom properties"
        }
)
public class ContentProcessingWorkflow implements WorkflowProcess{
    private static final Logger LOG = LoggerFactory.getLogger(ContentProcessingWorkflow.class);

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap)
            throws WorkflowException {

        LOG.info("=== SIMPLE TEST STEP EXECUTING ===");

        String payloadPath = workItem.getWorkflowData().getPayload().toString();
        LOG.info("Payload: {}", payloadPath);

        try {
            ResourceResolver resolver = workflowSession.adaptTo(ResourceResolver.class);
            Resource resource = resolver.getResource(payloadPath);

            if (resource != null) {
                Resource jcrContent = resource.getChild("jcr:content");
                if (jcrContent != null) {
                    ModifiableValueMap map = jcrContent.adaptTo(ModifiableValueMap.class);
                    if (map != null) {
                        map.put("simpleTest", "SUCCESS " + new Date());
                        resolver.commit();
                        LOG.info("SUCCESS: Property added to {}/jcr:content", payloadPath);
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("Error in simple test", e);
        }

        LOG.info("=== SIMPLE TEST STEP COMPLETED ===");
    }
}