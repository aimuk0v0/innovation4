package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialSFService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialService;

/**
 * <p>
 * Description:省份
 * </p>
 *
 * @author lsl
 */
public class SfListRangeCompareComponent implements UserDefinedFieldAction {

    private final PatentApplicationMaterialSFService patentApplicationMaterialSFService = Constants.WEB_APPLICATION_CONTEXT.getBean(PatentApplicationMaterialSFService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return patentApplicationMaterialSFService.getMaterialByProcessId(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            patentApplicationMaterialSFService.saveMaterial(processInfo.getId(),(String) value);
        }
        return "";
    }
}
