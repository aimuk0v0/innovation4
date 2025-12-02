package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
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
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护流程-科创部审核、总工信息重新录入-任务结束事件
 * </p>
 *
 * @author liZhiRong
 */
public class MessageMaintenanceActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessSelectedExpertService processSelectedExpertService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessSelectedExpertService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final MessageMaintenanceService messageMaintenanceService = Constants.WEB_APPLICATION_CONTEXT.getBean(MessageMaintenanceService.class);
    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final ResearchDeUnitService researchDeUnitService = (ResearchDeUnitService) Constants.WEB_APPLICATION_CONTEXT.getBean("researchDeUnitService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final ModificationRecordLogService modificationRecordLogService = (ModificationRecordLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("modificationRecordLogService");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Map<String, Object> formMap = formDataService.getProcessData(processInfo.getId());
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String taskName = taskInstance.getName();
        if ("总工信息重新录入".equals(taskName)){
            String selectedExperts = (String) formMap.get("selectedExperts");
            String researchAndDeUnit = (String) formDataService.getProcessFieldValue(processInfo.getId(),"researchAndDeUnit");
            String systemCreate = (String) formDataService.getProcessFieldValue(processInfo.getId(),"systemCreate");
            ResearchDeUnit researchDeUnit=null;
            if (StringUtils.isNotBlank(researchAndDeUnit)){
                researchDeUnit = researchDeUnitService.getResearchDeUnit(researchAndDeUnit);
            }
            String processTitle=processInfo.getTitle();
            if (StringUtils.isEmpty(systemCreate)){
                String reviewResult = (String) formDataService.getProcessFieldValue(processInfo.getId(),"reviewResult");
                if (StringUtils.isEmpty(reviewResult)){
                    processTitle=processTitle+"-自主发起";
                }
            }else{
                processTitle=processTitle+"-系统推送";
            }
            if (researchDeUnit!=null){
                processTitle= modifyString(processTitle,researchDeUnit.getUnitName());
                processInfo.setTitle(processTitle);
                processService.update(processInfo);
            }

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
        }else if ("科创部审核".equals(taskName)){
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());

            ProcessLog processLog=null;
            if (logList.size() > 0) {
                processLog = logList.get(logList.size() - 1);
            }
            //科创部审核通过的时候，把数据沉淀进对应的数据沉淀表
            String reviewResult = (String) formMap.get("reviewResult");
            String reviewOpinion = (String) formMap.get("reviewOpinion");
            StringBuffer log = new StringBuffer();
            String employeeAccount = (String) formDataService.getProcessFieldValue(processInfo.getId(), "staffAccount");//员工账号
            Staff staff = userCenterService.getStaff(employeeAccount);
            log.append("给");
            log.append(staff.getName());
            log.append("("+staff.getCode()+")");
            if (reviewResult.equals("通过")){
                messageMaintenanceService.sedimentData(formMap,processInfo.getId(),employeeAccount,staff.getName());
                modificationRecordLogService.updateInStock(processInfo.getId());
                log.append("发起了【发起人确认】任务 ");
            }else {
                log.append("发起了【总工信息重新录入】任务 ");
                processLog.setOpt(ProcessOperation.BACK_PROCESS);
            }
            log.append("(审批意见: " + reviewOpinion+")");
            processLog.setOptMsg(log.toString());
            logService.update(processLog);
        }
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
            // 情况2：2个"-"，在"自主发起"前加"平台中心-"
            String[] parts = input.split("-", 3);
            if (parts.length >= 2) {
                return parts[0] + "-" + parts[1] + "-"+unit+"-" + parts[2];
            }
        }

        // 其他情况不做修改
        return input;
    }
}
