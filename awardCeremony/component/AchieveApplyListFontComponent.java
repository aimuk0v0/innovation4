package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AchieveApplyListFontService;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 03:41
 */
public class AchieveApplyListFontComponent implements UserDefinedFieldAction {

    private final AchieveApplyListFontService achieveApplyListFontService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchieveApplyListFontService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return achieveApplyListFontService.getMaterialByProcessId(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            achieveApplyListFontService.saveMaterial(processInfo.getId(),(String) value);
        }
        return null;
    }

}
