package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceConfirmService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.Map;

/**
 * <p>
 * Description:总工信息维护确认流程-结束事件
 * </p>
 *
 * @author liZhiRong
 */
public class MessageConfirmActionHandler implements ActionHandler {

    private final MessageMaintenanceConfirmService messageMaintenanceConfirmService = Constants.WEB_APPLICATION_CONTEXT.getBean(MessageMaintenanceConfirmService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Map<String, Object> formMap = formDataService.getProcessData(processInfo.getId());
        String cxProcessId = (String) formMap.get("processId");//创新项目processId
        //当处理人点击提交后，需校验项目负责人账号下是否存在“在途总工信息维护工单”，若存在则不给项目负责人派发待办；若不存在则给研发项目“项目负责人”发送【总工信息维护任务】待办。
        //科创部确认提交时，需校验项目负责人账号下是否存在“在途总工信息维护工单”，若存在则不给项目负责人/子课题负责人派发待办；若不存在则给研发项目“项目负责人/子课题负责人”发送总工信息维护待办
        String s = messageMaintenanceConfirmService.systemCreateMessageFlow(Long.valueOf(cxProcessId));
    }
}
