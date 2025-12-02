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
 * Description:总部业务部门二次审核判断节点
 *  *
 *  * 如果通过,成果入库--修改状态为已完成
 *   不通过,--填报人修改总部业务归口部门
 * </p>
 *
 * @author lsl
 */
public class LeaderWorkDeptSecondResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveBaseMessageInfoService.class);
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        //审批结果
        String HeadquaPersonResultSecond = (String) formDataService.getProcessFieldValue(processInfo.getId(), "HeadquaPersonResultSecond");
        String projectKey = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectKey");
        String writePeople = (String) formDataService.getProcessFieldValue(processInfo.getId(), "writePeople");
        Staff staff = userCenterService.getStaff(writePeople);
        String path = "";
        if("不通过".equals(HeadquaPersonResultSecond)){
            path="提交至填报人修改总部业务归口部门";
            List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
            if (logList.size()>0){
                ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                processLog.setOptMsg("给"+staff.getName()+"("+staff.getCode()+")发起【填报人修改总部业务归口部门】任务");
                processLogService.update(processLog);
            }
        }else {
            path="成果基础信息入库";
            //将成果数据修改为已完成
            AchievementStatistics achievementStatistics = achievementStatisticsService.findMainInfoByDejiProcessId(processInfo.getId().toString());
            if (achievementStatistics!=null){
                achievementStatistics.setAchieveStatus("已完成");
                achievementStatisticsService.update(achievementStatistics);
            }
            //需要将创新项目改状态--登记完成
            //判断是否所有的成果都填写完成,如果都填写完成,才登记为登记完成
            List<AchievementStatistics> mainInfoByCxkey = achievementStatisticsService.findMainInfoByCxkey(projectKey);
            boolean flag=true;
            if (mainInfoByCxkey.size()>0){
                for (AchievementStatistics statistics : mainInfoByCxkey) {
                    if(processInfo.getId().equals(statistics.getAchieveLeaderProcessId())){
                        //当前流程跳过
                        continue;
                    }
                    if("未完成".equals(statistics.getAchieveStatus())){
                        flag=false;
                    }
                }
            }
            if (flag){
                InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(projectKey);
                if (innovateAchieveTable!=null){
                    innovateAchieveTable.setStatus("登记完成");
                    innovateAchieveTableService.update(innovateAchieveTable);
                }
            }
        }

        return path;
    }
}
