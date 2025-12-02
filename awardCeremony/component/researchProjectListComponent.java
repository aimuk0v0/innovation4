/*
 * FileName: OrgInnovThreeGroupMemeberCompoent.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentInventorTableService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectListService;

/**
 * <p>
 * Description: 研发项目清单-组件
 * </p>
 * @since 
 * @see     
 */
public class researchProjectListComponent implements UserDefinedFieldAction {

    private final ReserchProjectListService patentInventorTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(ReserchProjectListService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return patentInventorTableService.getAwardDeptSelectJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            patentInventorTableService.addAwardSituation(processInfo.getId(), (String) value);
        }
        return "";
    }

}
