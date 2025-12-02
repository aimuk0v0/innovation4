package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclaraInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description:离开事件-主流程 评奖任务流程
 * </p>
 *
 * @author lsl
 */
public class MainProcessOutActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private ExecutionContext executionContext;
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AwardTaskDeclaraInfoService awardTaskDeclaraInfoService = (AwardTaskDeclaraInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclaraInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        //待阅人
        String reviewedRecipient = (String) formDataService.getProcessFieldValue(processInfo.getId(),"reviewedRecipient");
        if (StringUtils.isNotEmpty(reviewedRecipient)) {
            String[] proviceCopy = reviewedRecipient.split(",");
            processService.addAttention(processInfo.getId(), proviceCopy, "");
        }
        formDataService.setProcessFieldValue(processInfo.getId(),"awardDeclareCollect","1");
        formDataService.setProcessFieldValue(processInfo.getId(),"scienceCollect","1");
        formDataService.setProcessFieldValue(processInfo.getId(),"patentCollect","1");
        formDataService.setProcessFieldValue(processInfo.getId(),"innovateCollect","1");
    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }


}
