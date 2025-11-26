package com.mycompany.aem.core.servlets;
import com.mycompany.aem.core.services.PracticeService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.framework.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
@Component(
        service = {Servlet.class},
        property = {
                "sling.servlet.paths=/bin/practice",
                "sling.servlet.methods=GET"
        }
)
public class SlingServletByPath extends SlingAllMethodsServlet {
//    @Reference
//    PracticeService practiceService;
//    private static final long serialVersionUID = 1L;
//    private final Logger logger = LoggerFactory.getLogger(getClass());
//    @Override
//    protected void doGet(final SlingHttpServletRequest req, final SlingHttpServletResponse resp)
//            throws ServletException, IOException {
//        ResourceResolver resourceResolver = practiceService.getResourceResolver();
//        logger.error(">>>>>>>>>> User ID = '{}'", resourceResolver.getUserID());
//        // Access content node and its properties using created resourceResolver instance
//        Resource contentPageResource = resourceResolver.getResource("/content/mysite/us/en/page-2");
//        ValueMap vm = contentPageResource.getValueMap();
//        Iterator<Map.Entry<String, Object>> properties = vm.entrySet().iterator();
//        while (properties.hasNext()) {
//            Map.Entry<String, Object> entry = properties.next();
//            logger.error(">>>>>>>>>> Key = '{}' & Value = '{}'", entry.getKey(), entry.getValue());
//        }
//        resp.setStatus(SlingHttpServletResponse.SC_OK);
//        resp.setContentType("application/json;charset=UTF-8");
//        resp.getWriter().print("{\"response message\" : \"Service Called\"}");
//    }
@Reference
private PracticeService practiceService; // :white_check_mark: inject service
    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        response.setContentType("text/plain");
        boolean updated = practiceService.updateBylineTitle("PAGE 2");
        if (updated) {
            response.getWriter().write("Write operation successful ✅ jcr:title updated");
        } else {
            response.getWriter().write("Write operation failed ❌");
        }

        //response.getWriter().write("Servlet working! Service user mapping successful :white_check_mark:");
    }
}






