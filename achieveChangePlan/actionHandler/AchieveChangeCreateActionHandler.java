package com.ultra.uflow.extend.innovatev4.achieveChangePlan.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateProjectAchieveService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:成果转化发起
 * </p>
 *
 * @author lsl
 */
public class AchieveChangeCreateActionHandler implements ActionHandler {

    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateProjectAchieveService innovateProjectAchieveService = (InnovateProjectAchieveService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateProjectAchieveService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = (AchieveBaseMessageInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("achieveBaseMessageInfoService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //预发起流程
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String achieveProject = (String) formDataService.getProcessFieldValue(processInfo.getId(), "achieveChange");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        List<Map> values = (List) map.get("datas");

        String processName = "成果转化计划登记流程";
        int i = 1;
        //成果联系人
        StringBuffer stringBuffer = new StringBuffer();
        HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());
        HashSet<String> codeSet = new HashSet<String>();
        Staff currentStaff = userCenterService.getCurrentStaff();

        for (Map value : values) {
            String ID_ = value.get("ID_") + "";
            String linkUser = (String) value.get("PROMOTION_CONTACT");
            codeSet.add(linkUser);
        }
        for (String user : codeSet) {
            //去重数据,发流程
            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
            //成果派发流程Id
            formData.put("contactPerson", user);
            formData.put("selectUser", currentStaff.getCode());
            formData.put("selectDepartment", currentStaff.getUserOrgs());
            formData.put("phoneNumber", currentStaff.getMobilePhone());
            formData.put("contactEmail", currentStaff.getEmail());
            formData.put("taskStartTime", new Date());
            //发起派发流程
            Long processIdNew = processService.create(flowId, null, formData, currentStaff.getCode());

            ProcessInfo processInfoPf = processService.get(processIdNew);
            //数据入库

            String distributeKey = achieveBaseMessageInfoService.createDistributeKey(userCenterService.getCurrentStaffAccount());
            //修改编号
            processInfoPf.setKey(distributeKey);
            processService.update(processInfoPf);

            //日志
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processIdNew);
            if (logList.size()>0){
                ProcessLog processLog = logList.get(0);
                processLog.setOptMsg("发起成果转化计划登记流程,工单编号: "+distributeKey);
                processLogService.update(processLog);
            }
            for (Map value : values) {
                String ID_ = value.get("ID_") + "";
                String linkUser = (String) value.get("PROMOTION_CONTACT");
                if (user.equals(linkUser)) {
                    //项目数据入库
                    
                }
            }
        }



    }
}
