package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskActionService;

/**
 * <p>
 * Description:评奖任务申报流程中的主子流程通用
 * </p>
 *
 * @author liZhiRong
 */
public class AwardTaskAction implements UserDefinedFieldAction {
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
        if (processInfo != null && value != null && "评奖任务申报流程".equals(processInfo.getPdName())) {
            awardTaskActionService.saveMaterial(processInfo.getId(),(String) value);
        }
        return null;
    }
}
