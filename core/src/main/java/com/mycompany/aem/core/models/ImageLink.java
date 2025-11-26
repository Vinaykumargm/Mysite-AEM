package com.mycompany.aem.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ValueMap;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Model(
        adaptables = Resource.class,
        adapters = ImageLinkComponent.class, // Expose this model via the interface
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ImageLink implements ImageLinkComponent {

    // Inner class implementing ImageItem interface
    public static class ImageItemImpl implements ImageItem {
        private final String fileReference;
        private final String linkURL;
        private final String linkTarget;

        public ImageItemImpl(String fileReference, String linkURL, String linkTarget) {
            this.fileReference = fileReference;
            this.linkURL = linkURL;
            this.linkTarget = linkTarget != null ? linkTarget : "_self";
        }

        @Override
        public String getFileReference() {
            return fileReference;
        }

        @Override
        public String getLinkURL() {
            return linkURL;
        }

        @Override
        public String getLinkTarget() {
            return linkTarget;
        }
    }

    // Use ChildResource to get the multifield children
    @ChildResource(name = "imageLinkItems") // matches name="./imageLinkItems" in dialog
    private Resource imageLinkItemsResource;

    @Override
    public List<ImageItem> getImageItems() {
        if (imageLinkItemsResource == null) {
            return Collections.emptyList();
        }

        List<ImageItem> items = new ArrayList<>();
        for (Resource child : imageLinkItemsResource.getChildren()) {
            ValueMap vm = child.getValueMap();
            String fileReference = vm.get("fileReference", String.class);
            String linkURL = vm.get("linkURL", String.class);
            String linkTarget = vm.get("linkTarget", "_self");

            if (fileReference != null && !fileReference.isEmpty()) {
                items.add(new ImageItemImpl(fileReference, linkURL, linkTarget));
            }
        }
        return items;
    }
}