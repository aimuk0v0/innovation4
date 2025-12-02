package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardSituationTableService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ScienceAwardSituationTableService;

/**
 * <p>
 * Description:获奖情况组件
 * </p>
 *
 * @author lsl
 */
public class ScientAwardSituationComponent implements UserDefinedFieldAction {


    private final ScienceAwardSituationTableService awardSituationTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(ScienceAwardSituationTableService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardSituationTableService.getAwardSituationTableJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null) {
            awardSituationTableService.addAwardSituation(processInfo.getId(), (String) value);
        }
        return "";
    }
}
