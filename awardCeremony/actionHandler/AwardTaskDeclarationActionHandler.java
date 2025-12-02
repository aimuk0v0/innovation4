package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardDeclarePersonService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclaraInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:离开事件-任务申报流程离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardTaskDeclarationActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AwardFileService awardFileService = (AwardFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFileService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //申报内容录入、地市/省分/总部部门领导审批、地市分管领导审批、已完成、撤销，
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String taskName = taskInstance.getName();
        ProcessLog processLog=null;
        StringBuffer log = new StringBuffer();
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        //部门领导人
        String chooseDeptLeader = (String) formDataService.getProcessFieldValue(processInfo, "chooseDeptLeader");
        Staff deptLeaderStaff = userCenterService.getStaff(chooseDeptLeader);
        //部门领导人审批结果
        String provinceResult = (String) formDataService.getProcessFieldValue(processInfo, "provinceResult");
        //分管领导
        String provinceInChargeLeader = (String) formDataService.getProcessFieldValue(processInfo, "provinceInChargeLeader");
        Staff provinceInChargeLeaderStaff = userCenterService.getStaff(provinceInChargeLeader);
        //分管领导判断
        String inChargeResult = (String) formDataService.getProcessFieldValue(processInfo, "inChargeResult");
        String winningSituation=null;
        if ("优秀专利奖申报流程".equals(processInfo.getPdName())){
            //不涉诉#已胜诉
             winningSituation = (String) formDataService.getProcessFieldValue(processInfo, "winningSituation");
        }
        List<AuditSummary> auditSummaryList = auditSummaryService.getAuditSummaryByProcessId(processInfo.getId());
        //当前登录人
        Staff currentStaff = userCenterService.getCurrentStaff();

        String province=null;
        if ("总部".equals(currentStaff.getProvince())){
            province="总部";
        }else {
            String region = currentStaff.getRegion();
            if(StringUtils.isNotEmpty(currentStaff.getRegion())){
                province="地市";
            }else {
                province="省分";
            }
        }

        if (logList.size() > 0) {
            processLog = logList.get(logList.size() - 1);
        }

        if ("申报内容录入".equals(taskName)){
            //日志处理
            if (deptLeaderStaff!=null){
                log.append("同时给"+deptLeaderStaff.getName()+"发起【"+province+"部门领导审批】任务");
            }
            //申报流程表格状态更新
            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setStatus(province+"部门领导审批");
                    auditSummaryService.update(auditSummary);
                }
            }
            //如果是已胜诉,附件保留,不涉诉删除附件
            if ("不涉诉".equals(winningSituation)){
                awardFileService.deleteToProcessAttach(processInfo.getId().toString(), "judicialJudgmentFile");
            }

        }
        if ("部门领导审批".equals(taskName)){
            //日志处理
            //日志处理
            if (province=="地市"){
                //地市
                if ("通过".equals(provinceResult)){
                    log.append("同时给"+provinceInChargeLeaderStaff.getName()+"发起【"+province+"分管领导审批】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus(province+"分管领导审批");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }else {
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    log.append("同时给"+currentStaff.getName()+"发起【申报内容录入】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("申报内容录入");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }
            }else {
                if ("不通过".equals(provinceResult)){
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    log.append("同时给"+currentStaff.getName()+"发起【申报内容录入】任务");
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("申报内容录入");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }else {
                    if (auditSummaryList.size()>0){
                        for (AuditSummary auditSummary : auditSummaryList) {
                            auditSummary.setStatus("已完成");
                            auditSummaryService.update(auditSummary);
                        }
                    }
                }
            }
        }

        if ("分管领导审批".equals(taskName)){
            //日志处理
            if ("不通过".equals(inChargeResult)){
                processLog.setOpt(ProcessOperation.BACK_PROCESS);
                log.append("同时给"+currentStaff.getName()+"发起【申报内容录入】任务");
                if (auditSummaryList.size()>0){
                    for (AuditSummary auditSummary : auditSummaryList) {
                        auditSummary.setStatus("申报内容录入");
                        auditSummaryService.update(auditSummary);
                    }
                }
            }else{
                if (auditSummaryList.size()>0){
                    for (AuditSummary auditSummary : auditSummaryList) {
                        auditSummary.setStatus("已完成");
                        auditSummaryService.update(auditSummary);
                    }
                }
            }
        }
        processLog.setOptMsg(log.toString());
        processLogService.update(processLog);



    }
}
