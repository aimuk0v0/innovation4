package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskActionService;

/**
 * @author lizhancheng
 * @date 2024 11 18 下午 06:02
 */
public class AwardTaskDeclareExcellentFile implements UserDefinedFieldAction {
    private final AwardTaskActionService awardTaskActionService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardTaskActionService.class);
    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardTaskActionService.getMaterialByProcessId(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            awardTaskActionService.saveMaterial(processInfo.getId(),(String) value);
        }
        return null;
    }
}
