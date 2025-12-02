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
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovationUpdateFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description: 创新项目变更流程
 *    附件校验
 *    是否修改校验
 * </p>
 *
 */
@SuppressWarnings({ "squid:S3776", "squid:S1854", "squid:S1481", "squid:S1066", "squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776" })
public class InnovateDeclareBeforeSubmit implements IBeforeSubmit {

    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final InnovateUpdateService innovateUpdateService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateUpdateFileService innovateUpdateFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateFileService.class);
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    private final InnovateChildInfoService innovateChildInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateChildInfoService.class);
    private static final Logger log = Logger.getLogger(InnovateDeclareBeforeSubmit.class);
    
    @SuppressWarnings("unchecked")
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String result=null;
        List<ProcessAttach> processAttach = innovateChildInfoService.getProcessAttach(pi.getId());
        int number=0;
        for (ProcessAttach attach : processAttach) {
            if ("发起".equals(attach.getTaskName())||"重新申报".equals(attach.getTaskName())){
                number++;
            }
        }
        if (number==0){
            result="请上传附件!!!!!!";
            return result;
        }
        return result;
    }

}
