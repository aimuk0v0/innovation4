package com.ultra.uflow.extend.innovatev4.innovateproject.domainValue;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.List;

public class InnovativeProjectNameDomainValue implements IFilterDomainValuesNew {

    private final Innovatev4Projectservice innovatev4Projectservice = Constants.WEB_APPLICATION_CONTEXT.getBean(Innovatev4Projectservice.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);

    @Override
    public List<DomainValue> filter(long processId, String value) {
        List<DomainValue> results = new ArrayList<DomainValue>();
        ProcessInfo processInfo = processService.get(processId);

        List<Innovatev4Project> list = innovatev4Projectservice.getProjectNameSelect();

        if (processInfo != null) {
            InnovativeInfo innovateMainInfo = innovateBudgetInfoService.findMainInfoByProcessId(processId);
            if (innovateMainInfo != null) {
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(innovateMainInfo.getProjectname());
                domainValue.setValueMeaning(innovateMainInfo.getProjectname());
                domainValue.setWay(innovateMainInfo.getProjectname());
                results.add(domainValue);
            }

        }
        for (Innovatev4Project obj:list) {
            String projectName = obj.getProjectName();
            DomainValue domainValue = new DomainValue();
            domainValue.setValue(projectName);
            domainValue.setValueMeaning(projectName);
            results.add(domainValue);
        }
        return results;
    }
}
