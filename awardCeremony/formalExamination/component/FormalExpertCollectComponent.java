package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardSituationTableService;

/**
 * 形式审查 总的专家明细
 * @author lsl
 */
public class FormalExpertCollectComponent implements UserDefinedFieldAction {

    private final AwardFormalService awardFormalService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFormalService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        return 1;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null) {
            awardFormalService.addAwardFormal(processInfo.getId(), (String) value);
        }
        return "";
    }
}
