package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.OrgInnovateTableService;

/**
 * 组织创新奖组件
 */
public class InnovateProMesTableComponent implements UserDefinedFieldAction {

    private final OrgInnovateTableService service = Constants.WEB_APPLICATION_CONTEXT.getBean(OrgInnovateTableService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return service.getOrganizationProjectMessageJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            service.addOrganizationProjectMessage(processInfo.getId(),(String) value);
        }
        return "";
    }
}
