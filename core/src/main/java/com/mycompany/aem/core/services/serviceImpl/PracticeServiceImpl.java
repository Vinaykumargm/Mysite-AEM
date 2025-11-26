package com.mycompany.aem.core.services.serviceImpl;

import com.mycompany.aem.core.services.PracticeService;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.LoggerFactory;
//import java.util.logging.Logger;

@Component(service = PracticeService.class)
public class PracticeServiceImpl implements PracticeService {
//    @Reference
//    ResourceResolverFactory resolverFactory;
//
//    @Override
//    public ResourceResolver getResourceResolver() {
//        ResourceResolver resolver = null;
//        Map<String, Object> param = getServiceParams();
//        try {
//            resolver = resolverFactory.getServiceResourceResolver(param);
//        } catch (LoginException e) {
//            e.printStackTrace();
//        }
//        return resolver;
//    }
//    /**
//     * Create map and pull service name.
//     */
//    private static Map<String, Object> getServiceParams(){
//        Map<String,Object> param = new HashMap<>();
//        param.put (ResourceResolverFactory.SUBSERVICE, "PracticeService");
//        return param;
//    }

    private static final Logger logger = LoggerFactory.getLogger(PracticeServiceImpl.class);

    @Reference
    private ResourceResolverFactory resolverFactory;

    @Override
    public ResourceResolver getResourceResolver() {
        ResourceResolver resolver = null;
        Map<String, Object> param = getServiceParams();
        try {
            resolver = resolverFactory.getServiceResourceResolver(param);
        } catch (Exception e) {
            logger.error("Unable to get service resolver", e);
        }
        return resolver;
    }

//    @Override
//    public boolean updateBylineTitle(String newTitle) {
//        ResourceResolver resolver = null;
//        boolean success = false;
//        try {
//            resolver = getResourceResolver();
//            if (resolver != null) {
//                Resource bylineRes = resolver.getResource("/apps/mysite/components/byline");
//                if (bylineRes != null) {
//                    Node bylineNode = bylineRes.adaptTo(Node.class);
//                    if (bylineNode != null) {
//                        bylineNode.setProperty("jcr:title", newTitle);
//
//                        Session session = resolver.adaptTo(Session.class);
//                        if (session != null) {
//                            session.save();
//                            success = true;
//                            logger.info("Updated jcr:title to '{}'", newTitle);
//                        }
//                    } else {
//                        logger.warn("Node not found for /apps/mysite/components/byline");
//                    }
//                } else {
//                    logger.warn("Resource not found: /apps/mysite/components/byline");
//                }
//            }
//        } catch (RepositoryException e) {
//            logger.error("Error updating jcr:title", e);
//        } finally {
//            if (resolver != null && resolver.isLive()) {
//                resolver.close();
//            }
//        }
//        return success;
//    }
@Override
public boolean updateBylineTitle(String newTitle) {
    ResourceResolver resolver = null;
    boolean success = false;

    try {
        resolver = getResourceResolver();
        if (resolver != null) {
            Resource bylineRes = resolver.getResource("/content/mysite/us/en/page-2/jcr:content");
            if (bylineRes != null) {
                // Use ValueMap to update property
                bylineRes.adaptTo(org.apache.sling.api.resource.ModifiableValueMap.class)
                        .put("jcr:title", newTitle);

                // Commit changes using resolver only
                resolver.commit();
                success = true;
                logger.info("Updated jcr:title to '{}'", newTitle);
            } else {
                logger.warn("Resource not found: /apps/mysite/components/byline");
            }
        }
    } catch (Exception e) {
        logger.error("Error updating jcr:title", e);
    } finally {
        if (resolver != null && resolver.isLive()) {
            resolver.close();
        }
    }

    return success;
}


    private static Map<String, Object> getServiceParams() {
        Map<String, Object> param = new HashMap<>();
        param.put(ResourceResolverFactory.SUBSERVICE, "PracticeService");
        return param;
    }
}
