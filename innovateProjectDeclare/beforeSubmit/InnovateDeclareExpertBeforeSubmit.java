/*
 * FileName: CjBeforeSubmit.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.log4j.Logger;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目变更流程
 *    附件校验
 *    是否修改校验
 * </p>
 *
 */
@SuppressWarnings({ "squid:S3776", "squid:S1854", "squid:S1481", "squid:S1066", "squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776" })
public class InnovateDeclareExpertBeforeSubmit implements IBeforeSubmit {

    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final InnovateUpdateService innovateUpdateService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateUpdateFileService innovateUpdateFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateFileService.class);
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    private final InnovateChildInfoService innovateChildInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateChildInfoService.class);
    private static final Logger log = Logger.getLogger(InnovateDeclareExpertBeforeSubmit.class);
    
    @SuppressWarnings("unchecked")
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String result=null;
        String interfacePerson = (String) formData.get("reviewExpert");
        Map<String, Object> map = JSON.parseObject(interfacePerson, Map.class);
        String processName = "创新项目申报评审流程";
        int year = Calendar.getInstance().get(Calendar.YEAR);
        List<Map> values =(List) map.get("values");
        HashSet<String> strings = new HashSet<String>();
        for (Map value : values) {
            String major = value.get("major") + "";//专业
            String expert = value.get("expert") + "";//专家
            String expertId = (String) value.get("expertId");//专家Id
            String processIds = (String) value.get("processIds");//项目流程ID
            strings.add(major+expertId);
        }
        if (values.size()!=strings.size()){
            result="请勿添加重复数据";
        }
        return result;
    }

}
