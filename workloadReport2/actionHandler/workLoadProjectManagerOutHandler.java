/*
 * FileName: InnovateCityKnotEndActionHandler.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.workloadReport2.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description:工作量上报项目经理提交离开事件
 * </p>
 *
 * @author liusl
 * @version 4.1
 *
 * <p>
 * History:
 * <p>
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2023-5-12 上午10:32:55          liusl        4.1         To create
 * </p>
 * @see
 * @since
 */
public class workLoadProjectManagerOutHandler implements ActionHandler {

    private static final long serialVersionUID = 1L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final WorkloadChildService workloadChildService = (WorkloadChildService) Constants.WEB_APPLICATION_CONTEXT.getBean("workloadChildService");
    private final InnovateWorkloadReportService innovateWorkloadReportService = (InnovateWorkloadReportService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateWorkloadReportService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        Long processId = processInfo.getId();
        //解决组件查询页面不出来问题
        formDataService.setProcessFieldValue(processId,"historyWorkLoad","1");

    }
}
