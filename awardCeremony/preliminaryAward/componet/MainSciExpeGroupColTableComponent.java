package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;

/**
 * 初评 主方向专家组长
 * @author lsl
 */
public class MainSciExpeGroupColTableComponent implements UserDefinedFieldAction {

    private final ExpertGroupAssignService expertGroupAssignService = Constants.WEB_APPLICATION_CONTEXT.getBean(ExpertGroupAssignService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return expertGroupAssignService.getData(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null && "专家组长任务分配".equals(processInfo.getTaskName()) && "主方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName())) {
            expertGroupAssignService.saveMaterial(processInfo.getId(), (String) value);
        }
        return "";
    }
}
