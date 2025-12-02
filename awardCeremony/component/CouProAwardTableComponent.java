package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardSituationTableService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.OrgInnovateTableService;

/**
 * 组织创新奖组件     本单位上年获得国家及省部级奖项的情况
 */
public class CouProAwardTableComponent implements UserDefinedFieldAction {

    private final AwardSituationTableService awardSituationTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardSituationTableService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardSituationTableService.getAwardSituationTableJsons(processInfo.getId(),"2");
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null) {
            awardSituationTableService.addAwardSituation(processInfo.getId(), (String) value,"2");
        }
        return "";
    }
}
