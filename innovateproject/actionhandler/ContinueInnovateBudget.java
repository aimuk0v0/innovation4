package com.ultra.uflow.extend.innovatev4.innovateproject.actionhandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目承接环节添加日志流转
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 10月 07日   13:44         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class ContinueInnovateBudget implements ActionHandler {
    private ExecutionContext executionContext;
    private static final long serialVersionUID = -5301952420982007401L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateChildInfoService innovateChildInfoService = (InnovateChildInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateChildInfoService");
    private final Innovatev4Projectservice innovatev4Projectservice = (Innovatev4Projectservice) Constants.WEB_APPLICATION_CONTEXT.getBean("innovatev4Projectservice");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        this.executionContext = executionContext;
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();//承接流程
        Map<String, Object> formData = formDataService.getProcessData(processInfo.getId());
        InnovateChildInfo innovateInfoByProcessId = innovateChildInfoService.findInnovateInfoByProcessId(processInfo.getId());//子流程业务数据
        //主流程所有日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(innovateInfoByProcessId.getPrimaryProcessId());
        ProcessInfo processInfo1 = new ProcessInfo();
        processInfo1.setId(innovateInfoByProcessId.getPrimaryProcessId());
        ProcessLog log = new ProcessLog();
        log.setProcessInfo(processInfo1);
        log.setTime(new Date());
        //当前处理人
        Staff currentStaff = userCenterService.getCurrentStaff();
        if (currentStaff!=null){
            log.setOperator(currentStaff.getCode());
        }
        log.setOpt(logList.get(1).getOpt());
        log.setTaskName("创新项目承接流程承接");
        logService.save(log);
    }
}
