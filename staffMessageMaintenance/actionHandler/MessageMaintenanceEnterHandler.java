package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;

import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ProcessSelectedExpert;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ModificationRecordLogService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ProcessSelectedExpertService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护流程-发起入库-进入事件
 * </p>
 *
 * @author liZhiRong
 */
public class MessageMaintenanceEnterHandler implements ActionHandler {

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ResearchDeUnitService researchDeUnitService = (ResearchDeUnitService) Constants.WEB_APPLICATION_CONTEXT.getBean("researchDeUnitService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final MessageMaintenanceService messageMaintenanceService = (MessageMaintenanceService) Constants.WEB_APPLICATION_CONTEXT.getBean("messageMaintenanceService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessSelectedExpertService processSelectedExpertService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessSelectedExpertService.class);
    private final ProjectScheduleManagementService projectScheduleManagementService = (ProjectScheduleManagementService) Constants.WEB_APPLICATION_CONTEXT.getBean("projectScheduleManagementService");
    private final ModificationRecordLogService modificationRecordLogService = (ModificationRecordLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("modificationRecordLogService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Map<String, Object> formMap = formDataService.getProcessData(processInfo.getId());
        String systemCreate = (String) formMap.get("systemCreate");
        String researchAndDeUnit = (String) formMap.get("researchAndDeUnit");
        ResearchDeUnit researchDeUnit=null;
        if (StringUtils.isNotBlank(researchAndDeUnit)){
             researchDeUnit = researchDeUnitService.getResearchDeUnit(researchAndDeUnit);
        }
        if (StringUtils.isEmpty(systemCreate)){
            //说明是从发单入口发起的流程
            //生成工单编号
            String serial = messageMaintenanceService.nextSerial("ZG-");
            String format = dateFormat.format(new Date());//时间戳
            Staff currentStaff = userCenterService.getCurrentStaff();
            String processTitle=format+"总工信息维护-"+currentStaff.getName();
            if (researchDeUnit!=null){
                processTitle=processTitle+"-"+researchDeUnit.getUnitName();
            }
            processTitle=processTitle+"-自主发起";
            processInfo.setKey(serial);
            processInfo.setTitle(processTitle);
            processService.update(processInfo);
        }else {
            //说明是系统自动发起的流程
            System.out.println("systemCreate = " + systemCreate);
        }

        //查询数据库，给科创部审核人发送待办
        InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "科创部审核", "总工信息维护流程");
        if (innovateConfigRole != null){
            String account = innovateConfigRole.getAccount();
            formDataService.setProcessFieldValue(processInfo.getId(),"reviewer",account);
        }

        formDataService.setProcessFieldValue(processInfo.getId(),"field0","");

        //重新发起,修改标题
        String processTitle=processInfo.getTitle();
        if (researchDeUnit!=null){
            processTitle=modifyString(processTitle,researchDeUnit.getUnitName());
        }

        processInfo.setTitle(processTitle);
        processService.update(processInfo);

        String selectedExperts = (String) formMap.get("selectedExperts");
        processSelectedExpertService.deleteExpertByProcessId(processInfo.getId());
        if (StringUtils.isNotEmpty(selectedExperts)){
            String[] expertsSplit = selectedExperts.split(",");//入选专家
            for (int i = 0; i < expertsSplit.length; i++) {
                ProcessSelectedExpert pse = new ProcessSelectedExpert();
                pse.setProcessId(processInfo.getId());
                pse.setSelectedExpertId(Long.valueOf(expertsSplit[i]));
                pse.setNumOrder(Long.valueOf(i));
                processSelectedExpertService.save(pse);
            }
        }
        modificationRecordLogService.addModificationRecordLog(processInfo.getId());
    }

    public static String processString(String input) {
        if (input == null) {
            return null;
        }

        int firstDash = input.indexOf('-');
        if (firstDash == -1) {
            return input; // 没有"-"，直接返回
        }

        int secondDash = input.indexOf('-', firstDash + 1);
        if (secondDash == -1) {
            return input; // 只有一个"-"，直接返回
        }

        // 有两个或更多"-"，截取到第二个"-"之前的部分
        return input.substring(0, secondDash);
    }

    public static String modifyString(String input,String unit) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 统计 "-" 的数量
        int dashCount = input.split("-").length - 1;

        if (dashCount == 3) {
            // 情况1：3个"-"，修改"平台创新中心"部分
            String[] parts = input.split("-", 4); // 最多分割4部分
            if (parts.length >= 3) {
                // 替换"平台创新中心"为指定内容（这里假设修改为"平台中心"）
                parts[2] = unit; // 可以自定义修改逻辑
                return parts[0] + "-" + parts[1] + "-" + parts[2] + "-" + parts[3];
            }
        } else if (dashCount == 2) {
            // 情况2：2个"-"，在"系统推送"前加"平台中心-"
            String[] parts = input.split("-", 3);
            if (parts.length >= 2) {
                return parts[0] + "-" + parts[1] + "-"+unit+"-" + parts[2];
            }
        }

        // 其他情况不做修改
        return input;
    }
}
