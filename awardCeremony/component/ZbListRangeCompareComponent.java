package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialService;

/**
 * <p>
 * Description:技术先进性评价材料-* 数据对比说明 组件
 * </p>
 *
 * @author lsl
 */
public class ZbListRangeCompareComponent implements UserDefinedFieldAction {

    private final PatentApplicationMaterialService patentApplicationMaterialService = Constants.WEB_APPLICATION_CONTEXT.getBean(PatentApplicationMaterialService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return patentApplicationMaterialService.getMaterialByProcessId(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            patentApplicationMaterialService.saveMaterial(processInfo.getId(),(String) value);
        }
        return "";
    }
}
