package com.ultra.uflow.extend.innovatev4.innovateproject.domainValue;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesTree;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 研发单位下拉框
 * author : lsl
 * time: 2022-12-13
 */
public class ResearchAndDeUnitDomainValue implements IFilterDomainValuesTree {

    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);

    @Override
    public List<DomainValue> filter(long processId, long taskId, Map<String, Object> formDataMap, String id) {
//        String researchAndDeUnit = (String) formDataService.getProcessFieldValue(processId, "researchAndDeUnit");
//        String ifcomeFinance = (String) formDataService.getProcessFieldValue(processId, "ifcomeFinance");
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<String> sysList = innovateBudgetSearchservice.getUnit();
        System.out.println("研发单位数据=================================== " + sysList);
        try {
            if (sysList != null) {
                for (int i = 0; i < sysList.size(); i++) {
                    DomainValue domainValue = new DomainValue();
                    domainValue.setValue(sysList.get(i));
                    domainValue.setValueMeaning(sysList.get(i));
                    domainValue.setWay(sysList.get(i));
                    result.add(domainValue);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    @Override
    public List<DomainValue> search(long processId, long taskId, Map<String, Object> formDataMap, String searchStr) {
        List<DomainValue> users = new ArrayList<DomainValue>();
        List<String> sysListById = innovateBudgetSearchservice.getUnitByOrgName(searchStr);
        if (sysListById != null) {
            for (int i = 0; i < sysListById.size(); i++) {
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(sysListById.get(i));
                domainValue.setValueMeaning(sysListById.get(i));
                domainValue.setWay(sysListById.get(i));
                users.add(domainValue);
            }
        }
        return users;
    }

    @Override
    public List<DomainValue> find(long processId, long taskId, Map<String, Object> formDataMap, String selectId) {
        List<DomainValue> users = new ArrayList<DomainValue>();
        DomainValue domainValue = new DomainValue();
        domainValue.setValue(selectId);
        domainValue.setValueMeaning(selectId);
        domainValue.setWay(selectId);
        users.add(domainValue);
        return users;
    }
}
