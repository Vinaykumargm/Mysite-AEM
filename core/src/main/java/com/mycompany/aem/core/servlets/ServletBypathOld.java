package com.mycompany.aem.core.servlets;

import org.apache.commons.lang.ArrayUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = {Servlet.class},
        property = {
        "sling.servlet.paths=/back/practice",
                "sling.servlet.method=GET",
                "sling.servlet.selectors=one,two",
                "sling.servlet.extensions=txt"
        }
)
public class ServletBypathOld extends SlingSafeMethodsServlet {
    private static final long serialVersionUID=1L;

    @Override
    protected void doGet(final SlingHttpServletRequest req, final SlingHttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain");
     String[] selectors = req.getRequestPathInfo().getSelectors();
        if (ArrayUtils.isNotEmpty(selectors) && selectors.length > 1) {
            resp.getWriter().write("Selector Size ="+ selectors.length + ", Selector value "+selectors[0]);
    } else {
        resp.getWriter().write("HII Bhaii");
    }
}
}
