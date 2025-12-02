package com.ultra.uflow.extend.innovatev4.achievementBase.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.List;

/**
 * <p>
 * Description:成果联系人确认判断
 *  *
 *  * 如果不通过,将其他子流关闭,主流程回到填报人处理环节
 * </p>
 *
 * @author lsl
 */
public class LinkPeopleHeaderResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveBaseMessageInfoService.class);
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        //审批结果
        String confirmResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "confirmResult");
        String confirmOption = (String) formDataService.getProcessFieldValue(processInfo.getId(), "confirmOption");
        String deptLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "deptLeader");
        List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
        Long parentId;
        String path = "";
        if ("通过".equals(confirmResult)){
            path="领导审批";
            //添加通过的日志

            if (logList.size()>0){
                ProcessLog processLog = logList.get(logList.size() - 1);
                Staff staff = userCenterService.getStaff(deptLeader);
                processLog.setOptMsg("给"+staff.getName()+"（"+staff.getCode()+"）发起【成果推广部门领导审核】任务,"+"审批结果:"+confirmResult+",审批意见:"+confirmOption);
            }
        }else {
            //需要将其他所有的子流程关闭
            List<AchievementStatistics> infoList = achievementStatisticsService.findAllAchieveData(processInfo.getId().toString());
            if (infoList.size()>0){
                parentId=infoList.get(0).getProcessId();
                for (AchievementStatistics info : infoList) {
                    //当前流程跳过
                    if (processInfo.getId().equals(info.getAchieveProcessId())){
                        continue;
                    }else {
                        ProcessInfo processInfo1 = processService.get(info.getAchieveProcessId());
                        if (processInfo1.getTaskId()!=-1){
                            //其他子流程没有关单
                            processService.closeProcess(processInfo1.getId());
                        }

                    }

                }
                processService.signal(parentId,"提交至填报人处理");
            }
            path="结束";
            //添加不通过的体质
            if (logList.size()>0){
                ProcessLog processLog = logList.get(logList.size() - 1);
                processLog.setOptMsg("审批结果:"+confirmResult+",审批意见:"+confirmOption);
            }
        }

        return path;
    }
}
