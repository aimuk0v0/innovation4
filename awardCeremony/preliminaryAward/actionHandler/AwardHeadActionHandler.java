package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.ultra.uflow.constants.Constants;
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
 * @date 2025 04 08 下午 03:20
 * 评奖初评流程任务结束日志记录
 */
public class AwardHeadActionHandler implements ActionHandler {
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
        if ("评奖初评流程".equals(pdName)){
            if ("总部科创部评奖管理员确认".equals(taskName)){
                String scienceDirectorPeople = (String) formDataService.getProcessFieldValue(processInfo, "scienceDirector");
                Staff staff1 = userCenterService.getStaff(scienceDirectorPeople);
                log.append("给【"+staff1.getName()+"】发起【科创部总监确认】任务");
            }else if ("总部科创部总监确认".equals(taskName)){
                String scienceLeader = (String) formDataService.getProcessFieldValue(processInfo, "scienceLeaderChoose");
                String scienceDirectorOpinion = (String) formDataService.getProcessFieldValue(processInfo, "scienceDirectorOpinion");
                Staff staff2 = userCenterService.getStaff(scienceLeader);
                log.append("给【"+staff2.getName()+"】发起【科创部部门领导确认】任务，(确认意见: "+scienceDirectorOpinion+")");
            }else if ("总部科创部部门领导确认".equals(taskName)){
                String scienceLeaderOpinion = (String) formDataService.getProcessFieldValue(processInfo, "scienceLeaderOpinion");
                log.append("(确认意见: " + scienceLeaderOpinion+")");
            }
        }
        processLog.setOptMsg(log.toString());
        logService.update(processLog);
    }
}
