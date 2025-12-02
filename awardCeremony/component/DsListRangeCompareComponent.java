package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialDSService;

/**
 * <p>
 * Description: 优秀专利奖地市
 * </p>
 *
 * @author lsl
 */
public class DsListRangeCompareComponent implements UserDefinedFieldAction {

    private final PatentApplicationMaterialDSService patentApplicationMaterialDSService = Constants.WEB_APPLICATION_CONTEXT.getBean(PatentApplicationMaterialDSService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return patentApplicationMaterialDSService.getMaterialByProcessId(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            patentApplicationMaterialDSService.saveMaterial(processInfo.getId(),(String) value);
        }
        return "";
    }
}
