/*
 * FileName: OrgInnovThreeGroupMemeberCompoent.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.workloadreport.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateStudyPerson;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateStudyPersonService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 工作量上报发起环节自定义组件扩展类
 * </p>
 * @since 
 * @see     
 */
public class InnovateWorkloadReportComponent implements UserDefinedFieldAction {

    private final InnovateWorkloadReportService workloadReportService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateWorkloadReportService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final InnovateStudyPersonService innovateStudyPersonService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateStudyPersonService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            Object object = workloadReportService.getWorkloadInfoJsons(processInfo.getId());
            if(object == null){
                Object projectProcssIdObject = formDataService.getProcessFieldValue(processInfo.getId(), "projectProcssId");
                if(projectProcssIdObject != null){
                    String projectProcssId = projectProcssIdObject.toString();
                    if(StringUtils.isNotEmpty(projectProcssId)){
                        List<InnovateStudyPerson> list = innovateStudyPersonService.getByprocessId(Long.parseLong(projectProcssId));
                        if (list.size() == 0) {
                            return null;
                        }else {
                            List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
                            for (InnovateStudyPerson innovateStudyPerson : list) {
                                Map<String, Object> map = new HashMap<String, Object>();
                                map.put("staffName", innovateStudyPerson.getStaffAccount());
                                map.put("staffAccount",innovateStudyPerson.getStaffAccount());
                                map.put("projectLevel",innovateStudyPerson.getProvince());
                                map.put("major",innovateStudyPerson.getMajor());
                                resultList.add(map);
                            }
                            return JSON.toJSONString(resultList);
                        }
                    }
                }
            }
            return object;
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
        	workloadReportService.addWorkloadInfo(processInfo.getId(), fieldName, (String) value);
        }
        return "";
    }

}
