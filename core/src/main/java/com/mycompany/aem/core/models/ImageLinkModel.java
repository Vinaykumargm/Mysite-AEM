package com.mycompany.aem.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import javax.annotation.PostConstruct;
import java.util.*;
@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ImageLinkModel {
    @SlingObject
    private Resource resource;
    public static class ImageItem {
        private final String path;
        private final String link;
        private final String target;
        public ImageItem(String path, String link, String target) {
            this.path = path;
            this.link = link + ".html";
            this.target = target != null && target.equals("new") ? "_blank" : "_self";
        }
        public String getPath() { return path; }
        public String getLink() { return link; }
        public String getTarget() { return target; }
    }
    private List<ImageItem> images = new ArrayList<>();
    @PostConstruct
    protected void init() {
        for (int i = 1; i <= 3; i++) {
            String path = resource.getValueMap().get("image" + i, String.class);
            String link = resource.getValueMap().get("link" + i, String.class);
            String target = resource.getValueMap().get("target" + i, String.class);
            if (path != null && !path.isEmpty()) {
                images.add(new ImageItem(path, link, target));
            }
        }
    }
    public List<ImageItem> getImages() {
        return images;
    }
}
