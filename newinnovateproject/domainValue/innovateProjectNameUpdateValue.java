/*
 * FileName: SelectSystemValue.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.domainValue;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesTree;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 项目名称
 * </p>
 *
 * @author lsl
 * @version 4.1
 *
 * <p>
 * History:
 * <p>
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 203年4月27日 下午7:42:12          lsl       4.1         To create
 * </p>
 * @see
 * @since
 */
public class innovateProjectNameUpdateValue implements IFilterDomainValuesTree {
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final InnovateUpdateService innovateUpdateService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateService.class);

    @Override
    public List<DomainValue> filter(long processId, long taskId, Map<String, Object> formDataMap, String id) {
        List<DomainValue> result = new ArrayList<DomainValue>();


        List<HashMap<String, Object>> list = innovateUpdateService.getInnovateUpdate();
        try {
            if (list != null) {
                for (HashMap<String, Object> hashMap : list) {
                    String projectName = hashMap.get("PROJECTNAME").toString();
                    DomainValue domainValue = new DomainValue();
                    domainValue.setValue(projectName);
                    domainValue.setValueMeaning(projectName);
                    domainValue.setWay(projectName);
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
        List<DomainValue> result = new ArrayList<DomainValue>();
        ProcessInfo processInfo = processService.get(processId);
        List<HashMap<String, Object>> list = innovateUpdateService.getInnovateUpdate(searchStr);
        if (list != null) {
            for (HashMap<String, Object> hashMap : list) {
                String projectName = hashMap.get("PROJECTNAME").toString();
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(projectName);
                domainValue.setValueMeaning(projectName);
                domainValue.setWay(projectName);
                result.add(domainValue);
            }
        }
        return result;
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
