package com.mycompany.aem.core.models;

import java.util.List;

public interface ImageLinkComponent {

    /**
     * Inner interface representing a single image item
     */
    interface ImageItem {
        String getFileReference(); // Path to the image
        String getLinkURL();       // URL the image points to
        String getLinkTarget();    // _self or _blank
    }

    /**
     * Returns a list of all image items for this component
     */
    List<ImageItem> getImageItems();
}