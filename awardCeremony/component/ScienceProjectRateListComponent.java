package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ScienceProjectRateService;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 03:41
 */
public class ScienceProjectRateListComponent implements UserDefinedFieldAction {

    private final ScienceProjectRateService scienceProjectRateService = Constants.WEB_APPLICATION_CONTEXT.getBean(ScienceProjectRateService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return scienceProjectRateService.getMaterialByProcessId(processInfo.getId(),fieldName);
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            scienceProjectRateService.saveMaterial(processInfo.getId(),(String) value,fieldName);
        }
        return null;
    }

}
