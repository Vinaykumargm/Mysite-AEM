package com.mycompany.aem.core.models;

//import javax.annotation.PostConstruct;
//import javax.inject.Inject;
//
//import com.mycompany.aem.core.services.BannerImageService;
//import org.apache.sling.api.resource.Resource;
//import org.apache.sling.api.resource.ResourceResolver;
//import org.apache.sling.models.annotations.DefaultInjectionStrategy;
//import org.apache.sling.models.annotations.Model;
//import org.apache.sling.models.annotations.injectorspecific.OSGiService;
//import org.apache.sling.models.annotations.injectorspecific.SlingObject;
//import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
//
//import com.mycompany.aem.core.models.BannerModel;
//
//@Model(
//        adaptables = Resource.class,
//        adapters = BannerModel.class,
//        resourceType = "mycompany/components/banner",
//        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
//)
//public class BannerModelImpl implements BannerModel {
//
//    @ValueMapValue
//    private String bannerImage;
//
//    @ValueMapValue
//    private String title;
//
//    @ValueMapValue
//    private String description;
//
//    @ValueMapValue
//    private String ctaText;
//
//    @ValueMapValue
//    private String ctaLink;
//
//    @ValueMapValue
//    private String ctaTarget;
//
//    @SlingObject
//    private ResourceResolver resourceResolver;
//
//    @OSGiService
//    private BannerImageService bannerImageService;
//    private String computedBannerImage;
//
//    @PostConstruct
//    protected void init() {
//        // Optional: handle default values or validation
//        if (ctaTarget == null || ctaTarget.isEmpty()) {
//            ctaTarget = "_self";
//        }
//        // Call service to get banner image based on title
//        if (bannerImageService != null && title != null && !title.isEmpty()) {
//            computedBannerImage = bannerImageService.getBannerHeaderImage(title);
//        }
//    }
//
//    @Override
//    public String getBannerImage() {
//        return computedBannerImage != null ? computedBannerImage : bannerImage;
//    }
//
//    @Override
//    public String getTitle() {
//        return title;
//    }
//
//    @Override
//    public String getDescription() {
//        return description;
//    }
//
//    @Override
//    public String getCtaText() {
//        return ctaText;
//    }
//
//    @Override
//    public String getCtaLink() {
//        return ctaLink;
//    }
//
//    @Override
//    public String getCtaTarget() {
//        return ctaTarget;
//    }
////    /**
////     * Call OSGi service to get matching DAM image path
////     */
////    public String getBannerHeaderImage() {
////        if (bannerImageService != null) {
////            return bannerImageService.getBannerHeaderImage(title);
////        }
////        return null;
////    }
//    /**
//     * Expose to HTL for data attribute
//     */
//    public String getBannerHeaderImage() {
//        return getBannerImage();
//    }
//}


import com.adobe.cq.export.json.ComponentExporter;
import com.adobe.cq.export.json.ExporterConstants;
import com.mycompany.aem.core.models.BannerModel;
import com.mycompany.aem.core.services.BannerImageService;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.annotation.PostConstruct;
@Model(
        adaptables = Resource.class,
        adapters = {BannerModel.class, ComponentExporter.class},
        resourceType = BannerModelImpl.RESOURCE_TYPE,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
@Exporter(
        name = ExporterConstants.SLING_MODEL_EXPORTER_NAME,
        extensions = ExporterConstants.SLING_MODEL_EXTENSION
)
@Getter
public class BannerModelImpl implements BannerModel, ComponentExporter {
    protected static final String RESOURCE_TYPE = "mysite/components/banner";
    private static final Logger LOG = LoggerFactory.getLogger(BannerModelImpl.class);
    @ValueMapValue
    private String bannerImage;
    @ValueMapValue
    private String title;
    @ValueMapValue
    private String description;
    @ValueMapValue
    private String ctaText;
    @ValueMapValue
    private String ctaLink;
    @ValueMapValue
    @Default(values = "_self")
    private String ctaTarget;
    @OSGiService
    private BannerImageService bannerImageService;
    private String computedBannerImage;
    private String bannerHeaderImagePath;
    @PostConstruct
    protected void init() {
        LOG.debug("init: Initializing BannerModel for title: {}", title);

        // Get image from service if title is provided
        if (bannerImageService != null && StringUtils.isNotBlank(title)) {
            computedBannerImage = bannerImageService.getBannerHeaderImage(title);

            if (StringUtils.isNotBlank(computedBannerImage)) {
                bannerHeaderImagePath = computedBannerImage;
                LOG.info("init: Found matching image for title '{}': {}", title, computedBannerImage);
            } else {
                LOG.debug("init: No matching image found for title: {}", title);
            }
        }
    }
    @Override
    public String getBannerImage() {
        // Return computed image if available, otherwise fall back to authored image
        return StringUtils.isNotBlank(computedBannerImage) ? computedBannerImage : bannerImage;
    }
    /**
     * Get the image path for HTL data attribute
     * @return Image path for data-banner-header-image attribute
     */
    public String getBannerHeaderImage() {
        return bannerHeaderImagePath;
    }
    @Override
    public String getExportedType() {
        return RESOURCE_TYPE;
    }
}