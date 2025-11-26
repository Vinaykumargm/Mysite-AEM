package com.mycompany.aem.core.servlets;

import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;

import javax.jcr.RepositoryException;
import javax.jcr.Session;
//import javax.naming.directory.SearchResult;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component(
        service = Servlet.class,
        immediate = true,
        property = {
                "sling.servlet.paths=/bin/findallassets",
                "sling.servlet.methods=GET",
                "service.description=Query Tester Servlet"
        }
)
public class QueryTester extends SlingSafeMethodsServlet {
//    private static final Logger LOG = LoggerFactory.getLogger(QueryTester.class);
//    @Reference
//    private QueryBuilder queryBuilder;
//    @Override
//    protected void doGet(final SlingHttpServletRequest req, final SlingHttpServletResponse resp) throws IOException {
//        Map<String,String> testmap= new HashMap<>();
//        testmap.put ("path", "/content/we-retail");
//        testmap.put("type","cq:PageContent");
//        testmap.put("fulltext","cq:template");
//        testmap.put("p.limit","-1");
//        ResourceResolver resolver = req.getResourceResolver();
//        Session session = resolver.adaptTo(Session.class);
//        Query query = queryBuilder.createQuery(PredicateGroup.create(testmap), session);
//        SearchResult sr = (SearchResult) query.getResult();
//        for(Hit hits: sr.getHits()){
//            try{
//                hits.getPath();
//            } catch (RepositoryException e) {
//                throw new RuntimeException(e);
//
//            }
//        }
//        resp.getWriter().write("Total number of hits is "+ ", "+ sr);
//    }
//
//}
private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(QueryTester.class);

    @Reference
    private QueryBuilder queryBuilder;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        String methodName = "doGet";
        LOG.info("{} - Processing query request", methodName);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            // Create query parameters
            Map<String, String> queryMap = new HashMap<>();
            queryMap.put("path", "/content/mysite");
            queryMap.put("type", "cq:Page");
//            queryMap.put("fulltext", "cq:template");
            queryMap.put("p.limit", "-1");
            queryMap.put("p.guessTotal", "true");

            // Get resource resolver and session
            ResourceResolver resolver = request.getResourceResolver();
            Session session = resolver.adaptTo(Session.class);

            if (session == null) {
                LOG.error("{} - Unable to get JCR session", methodName);
                response.setStatus(500);
                response.getWriter().write("{\"error\": \"Unable to get JCR session\"}");
                return;
            }

            // Execute query
            Query query = queryBuilder.createQuery(PredicateGroup.create(queryMap), session);
            SearchResult searchResult = query.getResult();

            // Process results
            StringBuilder jsonResponse = new StringBuilder();
            jsonResponse.append("{");
            jsonResponse.append("\"totalHits\": ").append(searchResult.getTotalMatches()).append(",");
            jsonResponse.append("\"results\": [");

            boolean first = true;
            for (Hit hit : searchResult.getHits()) {
                try {
                    if (!first) {
                        jsonResponse.append(",");
                    }
                    jsonResponse.append("{");
                    jsonResponse.append("\"path\": \"").append(hit.getPath()).append("\",");
                    jsonResponse.append("\"title\": \"").append(hit.getTitle() != null ? hit.getTitle() : "").append("\"");
                    jsonResponse.append("}");
                    first = false;

                    LOG.debug("{} - Found hit: {}", methodName, hit.getPath());

                } catch (RepositoryException e) {
                    LOG.error("{} - Error processing hit", methodName, e);
                }
            }

            jsonResponse.append("]");
            jsonResponse.append("}");

            // Send response
            response.getWriter().write(jsonResponse.toString());

            LOG.info("{} - Query completed successfully. Total hits: {}",
                    methodName, searchResult.getTotalMatches());

        } catch (Exception e) {
            LOG.error("{} - Error executing query", methodName, e);
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"Query execution failed: " + e.getMessage() + "\"}");
        }
    }
}
