/*
 * FileName: CjBeforeSubmit.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.beforeSubmit;

import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import com.ultra.uflow.module.file.service.FileService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目新 附件校验
 * </p>
 *
 */
@SuppressWarnings({ "squid:S3776", "squid:S1854", "squid:S1481", "squid:S1066", "squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776" })
public class NewInnovateFileBeforeSubmit implements IBeforeSubmit {

    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final FileService fileService = Constants.WEB_APPLICATION_CONTEXT.getBean(FileService.class);
    private final InnovateChildInfoService innovateChildInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateChildInfoService.class);
    private final InnovateWorkloadReportService innovateWorkloadReportService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateWorkloadReportService.class);
    private static final Logger log = Logger.getLogger(NewInnovateFileBeforeSubmit.class);
    
    @SuppressWarnings("unchecked")
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        List<Attach> attachByProcessInfo = fileService.getAttachByProcessInfo(pi.getId());
        String result=null;
        List<ProcessAttach> processAttach = innovateChildInfoService.getProcessAttach(pi.getId());
        if (pi!=null){
            //旧单子不需要上传
            String technicalGeneralManagerResult = (String) formDataService.getProcessFieldValue(pi.getId(), "technicalGeneralManagerResult");
            if ("发起人结题".equals(pi.getTaskName())&& StringUtils.isNotEmpty(technicalGeneralManagerResult)){
                int num=0;
                for (ProcessAttach attach : processAttach) {
                    if ("发起人结题".equals(attach.getTaskName())){
                        num++;
                    }
                }
                if (num==0){
                    result="本环节需上传结项材料才可提交!!!!!!";
                }
            }

        }
        return result;
    }

}
