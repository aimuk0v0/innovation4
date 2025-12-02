package com.ultra.uflow.extend.innovatev4.achievementBase.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateProjectAchieveService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:填报人发起流程
 * </p>
 *
 * @author lsl
 */
public class AchieveWriteDealActionHandler implements ActionHandler {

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
        //填报人将创新项目表中的数据补充完成
        String projectForm = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectForm");
        String projectInvestment = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectInvestment");
        String projectResponsible = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectResponsible");
        String projectKey = (String) formDataService.getProcessFieldValue(processInfo.getId(), "projectKey");

        InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(projectKey);
        if (innovateAchieveTable!=null){
            innovateAchieveTable.setProjectform(projectForm);
            innovateAchieveTable.setTotalInvest(new BigDecimal(projectInvestment));
            innovateAchieveTable.setProjectmanager(projectResponsible);
            innovateAchieveTableService.update(innovateAchieveTable);
        }
        //删除最后一条日志

        List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
        if (logList.size()>0){
            processLogService.delete(logList.get(logList.size()-1).getId());
        }

    }
}
