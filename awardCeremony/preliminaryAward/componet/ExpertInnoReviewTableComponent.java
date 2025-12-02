package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;

/**
 * 初评 专家创新组织奖评审流程  专家评审汇总表
 * @author lsl
 */
public class ExpertInnoReviewTableComponent implements UserDefinedFieldAction {

    private final ExpertReviewCollectService expertReviewCollectService = Constants.WEB_APPLICATION_CONTEXT.getBean(ExpertReviewCollectService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return expertReviewCollectService.getJsonData(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        return "";
    }
}
