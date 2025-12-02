package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2025 04 14 上午 10:58
 * 专家组长创新组织奖初评流程  主方向专家组长科学技术进步奖初评流程 次方向专家组长科学技术进步奖初评流程  专家组长优秀专利初评流程
 * 专家组长核准确认  部门领导审批
 */
public class AwardExpertLeaderActionHandler implements ActionHandler {
    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        ProcessLog processLog = logList.get(logList.size() - 1);
        String pdName = processInfo.getPdName();
        String taskName = processInfo.getTaskName();
        StringBuffer log = new StringBuffer();
        if ("专家组长创新组织奖初评流程".equals(pdName) || "主方向专家组长科学技术进步奖初评流程".equals(pdName) || "次方向专家组长科学技术进步奖初评流程".equals(pdName) || "专家组长优秀专利初评流程".equals(pdName)){
            if("专家组长核准确认".equals(taskName)){
                String scienceDirectorPeople = (String) formDataService.getProcessFieldValue(processInfo, "deptLeader");
                Staff staff1 = userCenterService.getStaff(scienceDirectorPeople);
                log.append("给【"+staff1.getName()+"】发起【部门领导审批】任务");
            }else if ("部门领导审批".equals(taskName)){
                String dealResult = (String) formDataService.getProcessFieldValue(processInfo, "dealResult");
                String dealOption = (String) formDataService.getProcessFieldValue(processInfo, "dealOption");
                log.append("审批结果: " + dealResult+"，");
                log.append("(审批意见: " + dealOption+")");
                if ("不通过".equals(dealResult)){
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
            }
        }
        processLog.setOptMsg(log.toString());
        logService.update(processLog);
    }
}
