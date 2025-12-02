package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.OrgInnovateTableService;

/**
 * 组织创新奖组件-- 研发人员占比
 */
public class ProjecMessageListTableComponent implements UserDefinedFieldAction {

    private final OrgInnovateTableService service = Constants.WEB_APPLICATION_CONTEXT.getBean(OrgInnovateTableService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return service.getSProjectPeopleTableJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            service.addProjectPeopleTable(processInfo.getId(),(String) value);
        }
        return "";
    }
}
