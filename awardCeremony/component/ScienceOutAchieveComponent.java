package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AchieveOutputService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ScienceAwardSituationTableService;

/**
 * <p>
 * Description:科技进步--- 成果产出组件
 * </p>
 *
 * @author lsl
 */
public class ScienceOutAchieveComponent implements UserDefinedFieldAction {


    private final AchieveOutputService awardSituationTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveOutputService.class);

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
