package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.actionHandler;

import com.ultra.uflow.core.process.model.ProcessInfo;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

/**
 * <p>
 * Description:各流程发起入库以及发起日志
 * </p>
 *
 * @author liZhiRong
 */
public class ProjectScheduleManagementActionHandler implements ActionHandler {
    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String pdName = processInfo.getPdName();//获取流程名，判断属于哪类流程，存入对应表中
    }
}
