package com.mycompany.aem.core.servlets;

import java.io.IOException;
import java.util.Iterator;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
@Component(service = Servlet.class,
        property = {
                "sling.servlet.paths=/bin/getAssets",
                "sling.servlet.methods=GET"
        })
public class GetAllAssetsServlet extends SlingAllMethodsServlet {
    private static final long serialVersionUID = 1L;
    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/plain");
        ResourceResolver resolver = request.getResourceResolver();
        String damPath = "/content/dam/projects";
        Resource damRoot = resolver.getResource(damPath);
        if (damRoot != null) {
            printAssets(damRoot, response, "");
        } else {
            response.getWriter().println("No assets found at: " + damPath);
        }
    }
    private void printAssets(Resource resource, SlingHttpServletResponse response, String indent) throws IOException {
        Iterator<Resource> children = resource.listChildren();
        while (children.hasNext()) {
            Resource child = children.next();
            String resourceType = child.getResourceType();
            if ("sling:OrderedFolder".equals(resourceType) || "sling:Folder".equals(resourceType)) {
                response.getWriter().println(indent + child.getPath());
                printAssets(child, response, indent + "    ");
            } else if ("dam:Asset".equals(child.getResourceType())) {
                response.getWriter().println(indent + child.getPath());
                // Print renditions under jcr:content/renditions
                Resource renditions = child.getChild("jcr:content/renditions");
                if (renditions != null) {
                    Iterator<Resource> renditionChildren = renditions.listChildren();
                    while (renditionChildren.hasNext()) {
                        Resource rendition = renditionChildren.next();
                        response.getWriter().println(indent + "    " + rendition.getPath());
                    }
                }
            }
        }
    }
}