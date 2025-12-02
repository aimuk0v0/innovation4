package com.ultra.uflow.extend.innovatev4.awardCeremony.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.TaskCheckTableService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.List;

/**
 * <p>
 * Description:优秀评奖申报流程-接口人审批
 * </p>
 *
 * @author lsl
 */
public class TaskPeopleResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final TaskCheckTableService taskCheckTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(TaskCheckTableService.class);
    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String path = "";
        List<TaskCheckTable> taskCheckTable = taskCheckTableService.getTaskCheckTable(processInfo.getId(), "1");
        List<TaskCheckTable> list =  taskCheckTableService.getTaskCheckTableByResult(processInfo.getId(),"不完备");
        List<TaskCheckTable> listTwo =  taskCheckTableService.getTaskCheckTableByResult(processInfo.getId(),"未通过");
        List<AuditSummary> auditSummaryList = auditSummaryService.getAuditSummaryByProcessId(processInfo.getId());
        if (list.size()>0||listTwo.size()>0){

            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setStatus("申报内容录入");
                    auditSummary.setShResult("不通过");
                    auditSummary.setShStatus("审核完成");
                    auditSummaryService.update(auditSummary);
                }
            }
            return "提交至申报内容录入";
        }else {
            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setShResult("通过");
                    auditSummary.setShStatus("审核完成");
                    auditSummaryService.update(auditSummary);
                }
            }
            return "提交至结束节点";
        }
    }
}
