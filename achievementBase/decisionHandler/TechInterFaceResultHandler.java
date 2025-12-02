package com.ultra.uflow.extend.innovatev4.achievementBase.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.List;

/**
 * <p>
 * Description:科技创新接口人审核判断
 *  * 如果有一个不通过,需要到填报人
 *  如果都通过,到科创管理员审核

 * </p>
 *
 * @author lsl
 */
public class TechInterFaceResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveBaseMessageInfoService.class);
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String path="";
        List<AchievementStatistics> list = achievementStatisticsService.findMainInfoByTb(processInfo.getId().toString());
        List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
        //technicalLeader
        String technicalLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeader");
        String writePeople = (String) formDataService.getProcessFieldValue(processInfo.getId(), "writePeople");
        Staff staff = userCenterService.getStaff(technicalLeader);
        Staff staffwritePeople = userCenterService.getStaff(writePeople);

        int i=0;
        if (list.size()>0){
            for (AchievementStatistics achievementStatistics : list) {
                if ("不通过".equals(achievementStatistics.getTechInterfaceResult())){
                    i++;
                }
            }
        }
        if (i==0){
            //没有不通过的,直接提交到科创管理员审核
            path="提交至科创管理员审核";
            //日志
            if (logList.size()>0){
                ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                processLog.setOptMsg("给"+staff.getName()+"("+staff.getCode()+")发起【科创部管理员审核】任务");
                processLogService.update(processLog);
            }
        }else {
            //有不通过的,回去到填报人
            path="提交至填报人处理";
            //日志
            if (logList.size()>0){
                ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                processLog.setOptMsg("给"+staffwritePeople.getName()+"("+staffwritePeople.getCode()+")发起【填报人处理】任务");
                processLogService.update(processLog);
            }
        }

        return path;
    }
}
