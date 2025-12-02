package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖补充流程离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardReplenishOutHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final FormalCollectService formalCollectService = (FormalCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalCollectService");
    private final FormalInterfaceService formalInterfaceService = (FormalInterfaceService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalInterfaceService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        FormalInterfaceTable formalInterfaceTable = formalInterfaceService.findMainInfoByAddProcessId(processInfo.getId());
        formalInterfaceTable.setSupplementStatus("已完成");
        formalInterfaceService.update(formalInterfaceTable);
        //
        String taskName = null;
        if (taskInstance != null) {
            taskName = taskInstance.getName();
        }
        if ("申报人信息补充".equals(taskName)) {
            List<FormalCollectTable> tableList = formalCollectService.findMainInfoByAwardSonProcessId(formalInterfaceTable.getAwardProcessIdSon());
            if (tableList.size() > 0) {
                for (FormalCollectTable formalCollectTable : tableList) {
                    formalCollectTable.setAwardAuditStatus("接口人处理");
                    formalCollectService.update(formalCollectTable);
                }
            }


        }

    }
}
