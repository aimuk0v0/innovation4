package com.ultra.uflow.extend.innovatev4.achievementBase.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateProjectAchieveService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * <p>
 * Description:日志
 * </p>
 *
 * @author lsl
 */
public class AchieveLogActionHandler implements ActionHandler {

    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateProjectAchieveService innovateProjectAchieveService = (InnovateProjectAchieveService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateProjectAchieveService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = (AchieveBaseMessageInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("achieveBaseMessageInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //预发起流程
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();

        if ("成果基础信息登记填报流程".equals(processInfo.getPdName())){
            String contactPerson = (String) formDataService.getProcessFieldValue(processInfo.getId(), "contactPerson");
            Staff staff = userCenterService.getStaff(contactPerson);
            //删除最后一条日志
            List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
            if (logList.size()>0){
                ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                processLog.setOptMsg("给"+staff.getName()+"("+staff.getCode()+")发起【科技创新接口人审核】任务");
                processLogService.update(processLog);
            }
        }


        if ("成果基础信息登记总部业务部门审核流程".equals(processInfo.getPdName())){
            String isUptate = (String) formDataService.getProcessFieldValue(processInfo.getId(), "isUptate");
            String HeadquaPerson = (String) formDataService.getProcessFieldValue(processInfo.getId(), "HeadquaPerson");//总部业务部门审核人
            String headPerson = (String) formDataService.getProcessFieldValue(processInfo.getId(), "headPerson");//二次审核人
            Staff staff = userCenterService.getStaff(HeadquaPerson);
            Staff staffSecond = userCenterService.getStaff(headPerson);
            if ("是".equals(isUptate)){
                List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
                if (logList.size()>0){
                    ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                    processLog.setOptMsg("给"+staffSecond.getName()+"("+staffSecond.getCode()+")发起【总部业务部门二次审核】任务");
                    processLogService.update(processLog);
                }
            }else {
                List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
                if (logList.size()>0){
                    ProcessLog processLog = processLogService.get(logList.get(logList.size() - 1).getId());
                    processLog.setOptMsg("给"+staff.getName()+"("+staff.getCode()+")发起【总部业务部门审核】任务");
                    processLogService.update(processLog);
                }
            }
        }

    }
}
