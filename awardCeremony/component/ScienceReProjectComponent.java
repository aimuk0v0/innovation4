package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectCostService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ScienceAwardSituationTableService;

/**
 * <p>
 * Description:科技几部奖自主性 研发项目费用
 * </p>
 *
 * @author lsl
 */
public class ScienceReProjectComponent implements UserDefinedFieldAction {


    private final ReserchProjectCostService awardSituationTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(ReserchProjectCostService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardSituationTableService.getAwardSituationTableJsons(processInfo.getId(),"1");
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null) {
            awardSituationTableService.addAwardSituation(processInfo.getId(), (String) value,"1");
        }
        return "";
    }
}
