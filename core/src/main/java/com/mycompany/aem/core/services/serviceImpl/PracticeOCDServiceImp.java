package com.mycompany.aem.core.services.serviceImpl;



import com.mycompany.aem.core.configuration.PracticeConfig1;
import com.mycompany.aem.core.services.PracticeOCDService;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.Designate;


@Component(service = PracticeOCDService.class, immediate = true)
@Designate(ocd = PracticeConfig1.class)
public class PracticeOCDServiceImp implements PracticeOCDService{
    private String name;
    private String[] supportedCountries;
    @Override
    public String getName() {
        return name;
    }

    @Override
    public String[] getCountries() {
        return supportedCountries;
    }
}
