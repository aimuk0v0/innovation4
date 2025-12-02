package com.ultra.uflow.extend.innovatev4.achievementBase.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;

/**
 * <p>
 * Description:成果推广部门领导确认判断结果
 * 如果通过,判断其他流程是否通过,如果还有没有审批的流程,主流程回到填报人确认
 * 如果不通过,将其他子流关闭,主流程回到填报人处理环节
 * </p>
 *
 * @author lsl
 */
public class AchievePromoteLeaderResultHandler implements ActionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveBaseMessageInfoService.class);

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //预发起流程
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        Long parentId=null;
        List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());

        String vgbmldrResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "vgbmldrResult");
        String vgbmldrOp = (String) formDataService.getProcessFieldValue(processInfo.getId(), "vgbmldrOp");
        if ("不通过".equals(vgbmldrResult)){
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

            if (logList.size()>0){
                ProcessLog processLog = logList.get(logList.size() - 1);
                processLog.setOptMsg("审批结果:"+vgbmldrResult+",审批意见:"+vgbmldrOp);
            }
        }else {
            List<AchievementStatistics> infoList = achievementStatisticsService.findAllAchieveData(processInfo.getId().toString());
            boolean flag=true;//判断子流程是否都处理完成
            if (infoList.size()>0){
                parentId=infoList.get(0).getProcessId();
                for (AchievementStatistics info : infoList) {
                    //当前流程跳过
                    if (processInfo.getId().equals(info.getAchieveProcessId())){
                        continue;
                    }else {
                        ProcessInfo processInfo1 = processService.get(info.getAchieveProcessId());
                        if (processInfo1.getTaskId()!=-1){
                            //其他子流程没有关单,改标志
                            flag=false;
                        }

                    }

                }
            }
            //所有的子流程都已经关单,将主流程推送下去
            if (flag){
                processService.signal(parentId,"提交至任务节点0");
            }
            if (logList.size()>0){
                ProcessLog processLog = logList.get(logList.size() - 1);
                processLog.setOptMsg("审批结果:"+vgbmldrResult+",审批意见:"+vgbmldrOp);
            }
        }

    }
}
