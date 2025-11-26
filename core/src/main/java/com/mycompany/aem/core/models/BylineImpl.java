package com.mycompany.aem.core.models;

import org.apache.sling.api.adapter.Adaptable;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Required;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.List;
@Model(adaptables = Resource.class,adapters = Byline.class,defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class BylineImpl implements Byline{

    @ValueMapValue
    private  String name;

    @ValueMapValue
    private List<String> occupations;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<String> getOccupations() {
        return occupations;
    }
}
