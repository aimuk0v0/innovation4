package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description:专家再次形式审查流程离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardExpertAgainOutHandler implements ActionHandler {

    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    private final FormalCollectService formalCollectService = (FormalCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalCollectService");
    private final FormalInterfaceService formalInterfaceService = (FormalInterfaceService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalInterfaceService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String deptLeaderResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "deptLeaderResult");
        String taskName=null;
        if (taskInstance!=null) {
             taskName = taskInstance.getName();
        }
       //将总部的专家状态修改为:专家形式审查完成

        List<HashMap<String, Object>> hashMaps = awardFormalService.expertCollectTableQuery(processInfo.getId().toString(), "3");

        //如果专家相同,需要判断是否所有专家都审批完成了,才进行修改
        boolean flag=true;
        if (hashMaps.size()>0){
            for (HashMap<String, Object> hashMap : hashMaps) {
                BigDecimal awardProcessId = (BigDecimal) hashMap.get("AWARD_PROCESS_ID");
                String expert = (String) hashMap.get("EXPERT_CODE");
                List<FormalCollectTable> data = awardFormalService.getData(Long.valueOf(awardProcessId.toString()), expert);
                if (data.size()>0){
                    for (FormalCollectTable datum : data) {
                        FormalCollectTable dataBy = awardFormalService.getDataBy(Long.valueOf(datum.getAwardProcessIdSon()));
                        ProcessInfo processInfo1 = processService.get(dataBy.getProcessId());
                        //专家再次审批流程和当前流程比较
                        if (!(processInfo.getId().equals(processInfo1.getId()))){
                            if (processInfo1.getTaskId()!=-1){
                                flag=false;
                                break;
                            }
                        }

                    }
                }
                if (flag){
                    FormalCollectTable collectTable = formalCollectService.findMainInfoByAwardProcessId(Long.valueOf(awardProcessId.toString()),expert);
                    collectTable.setAwardAuditStatus("专家形式审查完成");
                    formalCollectService.update(collectTable);
                }

            }
        }

    }
}
