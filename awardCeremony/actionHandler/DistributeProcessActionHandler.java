package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclaraInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;

/**
 * <p>
 * Description:离开事件-任务派发离开事件
 * </p>
 *
 * @author lsl
 */
public class DistributeProcessActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AwardTaskDeclaraInfoService awardTaskDeclaraInfoService = (AwardTaskDeclaraInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclaraInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String taskName = taskInstance.getName();
        ProcessLog processLog=null;
        StringBuffer log = new StringBuffer();
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        //部门领导人
        String deptLeader = (String) formDataService.getProcessFieldValue(processInfo, "deptLeader");
        Staff deptLeaderStaff = userCenterService.getStaff(deptLeader);
        //部门领导人审批结果
        String provinceResult = (String) formDataService.getProcessFieldValue(processInfo, "provinceResult");
        //分管领导
        String provinceInChargeLeader = (String) formDataService.getProcessFieldValue(processInfo, "provinceInChargeLeader");
        Staff provinceInChargeLeaderStaff = userCenterService.getStaff(provinceInChargeLeader);
        //分管领导判断
        String inChargeResult = (String) formDataService.getProcessFieldValue(processInfo, "inChargeResult");
        //接口人
        String interfaceName = (String) formDataService.getProcessFieldValue(processInfo, "interfaceName");
        Staff interfaceNameStaff = userCenterService.getStaff(interfaceName);
        //对应状态数据
        //接口人任务派发、评奖申报中、部门领导确认、分管领导确认、确认完成
        List<AuditSummary> auditSummaryList = auditSummaryService.getAuditSummaryByProcessId(processInfo.getId());
        String province=null;
        if (interfaceNameStaff!=null){
            if ("总部".equals(interfaceNameStaff.getProvince())){
                province="总部";
            }
        }
        if (logList.size() > 0) {
            processLog = logList.get(logList.size() - 1);
        }
        if ("接口人任务处理".equals(taskName)){
            //日志处理
            if (deptLeaderStaff!=null){
                log.append("同时给"+deptLeaderStaff.getName()+"发起【部门领导审批】任务");
            }
            //申报流程表格状态更新
            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setStatus("部门领导审批");
                    auditSummaryService.update(auditSummary);
                }
            }
        }
        if ("部门领导确认".equals(taskName)){
            //日志处理
            if (province==null){
                //省份
                if ("通过".equals(provinceResult)){
                    log.append("同时给"+provinceInChargeLeaderStaff.getName()+"发起【分管领导确认】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("分管领导确认");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }else {
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    log.append("同时给"+interfaceNameStaff.getName()+"发起【接口人任务派发】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("接口人任务派发");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }
            }else {
                if ("不通过".equals(provinceResult)){
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    log.append("同时给"+interfaceNameStaff.getName()+"发起【接口人任务派发】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("接口人任务派发");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }else {
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("确认完成");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }
            }
            //申报流程表格状态更新

        }
        if ("分管领导确认".equals(taskName)){
            //日志处理
            if ("不通过".equals(inChargeResult)){
                processLog.setOpt(ProcessOperation.BACK_PROCESS);
                log.append("同时给"+interfaceNameStaff.getName()+"发起【接口人任务派发】任务");
                if (auditSummaryList.size()>0){
                    for (AuditSummary auditSummary : auditSummaryList) {
                        auditSummary.setStatus("接口人任务派发");
                        auditSummaryService.update(auditSummary);
                    }
                }
            }else{
                if (auditSummaryList.size()>0){
                    for (AuditSummary auditSummary : auditSummaryList) {
                        auditSummary.setStatus("确认完成");
                        auditSummaryService.update(auditSummary);
                    }
                }
            }
            //申报流程表格状态更新
        }

        processLog.setOptMsg(log.toString());
        processLogService.update(processLog);
    }

}
