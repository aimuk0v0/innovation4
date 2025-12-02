package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovationUpdateFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateFileService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description: 创新项目附件提交
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2025年 06 月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class SaveInnovateUpdateFileActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateUpdateService innovateUpdateService = (InnovateUpdateService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final InnovateUpdateFileService innovateUpdateFileService = (InnovateUpdateFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateFileService");

    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String cxProcessId = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxProcessId");
        //附件进行修改
        List<InnovationUpdateFile> attachByUpdateList = innovateUpdateFileService.getAttachByUpdateList(cxProcessId,processInfo.getId());
        if (attachByUpdateList != null) {
            for (InnovationUpdateFile innovationUpdateFile : attachByUpdateList) {
                innovationUpdateFile.setProcessId(processInfo.getId());
                innovationUpdateFile.setStatus("2");
            }
            innovateUpdateFileService.batchUpdate(attachByUpdateList);
        }

    }
    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
