package com.mycompany.aem.core.servlets;

import com.mycompany.aem.core.services.PracticeOCDService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Reference;
import javax.annotation.Resource;

import java.io.IOException;

public class SlingServletByPathForOCD extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;

    @Reference
    PracticeOCDService practiceOCDService;

    @Resource(name="BundleContext")
    private BundleContext context;

    @Override
    protected void doGet(final SlingHttpServletRequest req,
                         final SlingHttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain");

        resp.getWriter().write("Hello World, " + practiceOCDService.getName() +
                ", Country at index 1 = "+practiceOCDService.getCountries()[1]);
    }
}
