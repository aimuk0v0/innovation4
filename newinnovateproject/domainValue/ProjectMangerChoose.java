/*
 * FileName: OrgInnovateLeaderChoose.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Description:创新项目项目经理审批人下拉框
 * </p>
 *
 * @author lsl
 * @version 4.1
 *
 * <p>
 * History:
 * <p>
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2023-4-11 下午06:12:09          lsl        4.1         To create
 * </p>
 * @see
 * @since
 */
@SuppressWarnings({"squid:S1068", "squid:S3027", "squid:S3776", "squid:S2293"})
public class ProjectMangerChoose implements IFilterDomainValuesNew {

    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    @Override
    public List<DomainValue> filter(long processId, String value) {
        ProcessInfo pi = processService.get(processId);
        Staff currentStaff=null;
        if(pi == null){
            try {
                currentStaff = userCenterService.getCurrentStaff();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
        }else{
            currentStaff = userCenterService.getStaff(pi.getCreator());
        }
        String province = currentStaff.getProvince();
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(staffCodeSum[i]);
                domainValue.setWay(staffCodeName[i]);
                domainValue.setValueMeaning(staffCodeName[i]);
                result.add(domainValue);
            }
            return result;
        }else {
            return result;
        }
    }
}
