package com.mycompany.aem.core.services.serviceImpl;


import com.mycompany.aem.core.configuration.BannerImageServiceConfig;
import com.mycompany.aem.core.services.BannerImageService;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.NodeIterator;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.query.Query;
import javax.jcr.query.QueryManager;
import javax.jcr.query.QueryResult;
import java.util.HashMap;
import java.util.Map;

@Component(
        service = BannerImageService.class,
        immediate = true,
        property = {
                "service.description=LH Banner Image Service Implementation"
        }
)
@Designate(ocd = BannerImageServiceConfig.class)
public class BannerImageServiceImpl implements BannerImageService {

    private static final Logger LOG = LoggerFactory.getLogger(BannerImageServiceImpl.class);

   // private static final String SEARCH_PATH = "/content/dam/projects/gifts";
   // private static final String SERVICE_USER = "PracticeService";
    private static final String[] IMAGE_MIME_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/svg+xml", "image/webp"
    };

    @Reference
    private ResourceResolverFactory resolverFactory;

    private String searchPath;
    private String damPath;

    /*
    this is for the second task
     */
//    @Activate
//    protected void activate() {
//        LOG.info("activate: BannerImageService activated");
//    }
    @Activate
    @Modified
    protected void activate(BannerImageServiceConfig config) {
//        this.searchPath = config.damPath();
        this.damPath = config.damPath();
        LOG.info("BannerImageService activated with DAM path: {}", damPath);
    }

    /*
    2nd
     */

//    @Override
//    public String getBannerHeaderImage(String title) {
//        LOG.debug("getBannerHeaderImage: Searching for image with title: {}", title);
//
//        if (StringUtils.isBlank(title)) {
//            LOG.warn("getBannerHeaderImage: Title is null or empty");
//            return null;
//        }
//
//        Map<String, Object> authInfo = new HashMap<>();
//        authInfo.put(ResourceResolverFactory.SUBSERVICE, SERVICE_USER);
//
//        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {
//            Session session = resolver.adaptTo(Session.class);
//            if (session == null) {
//                LOG.error("getBannerHeaderImage: Could not adapt ResourceResolver to Session");
//                return null;
//            }
//
//            String imagePath = searchImageByTitle(session, title);
//            if (StringUtils.isNotBlank(imagePath)) {
//                LOG.info("getBannerHeaderImage: Found matching image: {}", imagePath);
//                return imagePath;
//            } else {
//                LOG.warn("getBannerHeaderImage: No matching image found for title: {}", title);
//            }
//
//        } catch (LoginException e) {
//            LOG.error("getBannerHeaderImage: Failed to get service ResourceResolver", e);
//        } catch (RepositoryException e) {
//            LOG.error("getBannerHeaderImage: JCR query failed", e);
//        }
//
//        return null;
//    }

    @Override
    public String getBannerHeaderImage(String title) {
        LOG.debug("Searching for image with title: {}", title);

        if (StringUtils.isBlank(title)) {
            LOG.warn("Title is null or empty");
            return null;
        }

        Map<String, Object> authInfo = new HashMap<>();
        authInfo.put(ResourceResolverFactory.SUBSERVICE, "PracticeService");

        try (ResourceResolver resolver = resolverFactory.getServiceResourceResolver(authInfo)) {
            Session session = resolver.adaptTo(Session.class);
            if (session == null) {
                LOG.error("Could not adapt ResourceResolver to Session");
                return null;
            }

            String imagePath = searchImageByTitle(session, title);
            if (StringUtils.isNotBlank(imagePath)) {
                LOG.info("Found matching image: {}", imagePath);
                return imagePath;
            } else {
                LOG.warn("No matching image found for title: {}", title);
            }

        } catch (LoginException e) {
            LOG.error("Failed to get service ResourceResolver", e);
        } catch (RepositoryException e) {
            LOG.error("JCR query failed", e);
        }

        return null;
    }

    /*
    2nd
     */
//    private String searchImageByTitle(Session session, String title) throws RepositoryException {
//        // Build the query safely
//        String escapedTitle = title.replace("'", "''"); // escape single quotes for SQL2
//
//        String sql2 = "SELECT * FROM [dam:Asset] AS asset " +
//                "WHERE ISDESCENDANTNODE(asset, '" + SEARCH_PATH + "') " +
//                "AND asset.[jcr:content/metadata/dc:title] = '" + escapedTitle + "' " +
//                "AND asset.[jcr:content/metadata/dam:MIMEtype] LIKE 'image/%'";
//
//        LOG.debug("Executing query: {}", sql2);
//
//        QueryManager queryManager = session.getWorkspace().getQueryManager();
//        Query query = queryManager.createQuery(sql2, Query.JCR_SQL2);
//        query.setLimit(1);
//
//        QueryResult result = query.execute();
//        NodeIterator nodes = result.getNodes();
//
//        if (nodes.hasNext()) {
//            Node assetNode = nodes.nextNode();
//            if (isImageAsset(assetNode)) {
//                return assetNode.getPath();
//            }
//        }
//        return null;
//    }
    private String searchImageByTitle(Session session, String title) throws RepositoryException {
        LOG.debug("searchImageByTitle: Searching for title: '{}' in path: {}", title, damPath);

        // Fixed SQL2 query - Use direct property path without binding the search path
        String sql2 = "SELECT * FROM [dam:Asset] AS asset " +
                "WHERE ISDESCENDANTNODE(asset, '" + damPath + "') " +
                "AND [jcr:content/metadata/dc:title] = $title " +
                "AND [jcr:content/metadata/dam:MIMEtype] LIKE 'image/%'";
        LOG.debug("searchImageByTitle: Executing query: {}", sql2);
        QueryManager queryManager = session.getWorkspace().getQueryManager();
        Query query = queryManager.createQuery(sql2, Query.JCR_SQL2);

        // Only bind the title parameter
        query.bindValue("title", session.getValueFactory().createValue(title));
        query.setLimit(1);
        QueryResult result = query.execute();
        NodeIterator nodes = result.getNodes();
        if (nodes.hasNext()) {
            Node assetNode = nodes.nextNode();
            LOG.debug("searchImageByTitle: Found asset node: {}", assetNode.getPath());

            if (isImageAsset(assetNode)) {
                LOG.info("searchImageByTitle: Validated image asset: {}", assetNode.getPath());
                return assetNode.getPath();
            } else {
                LOG.warn("searchImageByTitle: Asset is not a valid image: {}", assetNode.getPath());
            }
        } else {
            LOG.warn("searchImageByTitle: No assets found for title: '{}'", title);
        }
        return null;
    }

    private boolean isImageAsset(Node assetNode) throws RepositoryException {
        try {
            if (assetNode.hasNode("jcr:content/metadata")) {
                Node metadataNode = assetNode.getNode("jcr:content/metadata");
                if (metadataNode.hasProperty("dam:MIMEtype")) {
                    String mimeType = metadataNode.getProperty("dam:MIMEtype").getString();
                    for (String imageMimeType : IMAGE_MIME_TYPES) {
                        if (imageMimeType.equals(mimeType)) {
                            return true;
                        }
                    }
                }
            }
        } catch (RepositoryException e) {
            LOG.warn("isImageAsset: Error checking if asset is image: {}", e.getMessage());
        }
        return false;
    }
}
