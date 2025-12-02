/*
 * FileName: OrgInnovateLeaderChoose.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.innovateproject.domainValue;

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
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Description:创新项目组织管理岗审批人
 * </p>
 *
 * @author lsl
 * @version 4.1

 * <p>
 * History:
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2022-6-9 下午06:12:09          lsl        4.1         To create
 * </p>
 *
 * @since
 * @see
 *
 */
@SuppressWarnings({ "squid:S1068", "squid:S3027", "squid:S3776", "squid:S2293" })
public class OrgInnovateByProvinceleaderChoose implements IFilterDomainValuesNew {

    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);

    @Override
    public List<DomainValue> filter(long processId, String value) throws NotLoginException {
        List<DomainValue> result = new ArrayList<DomainValue>();
        if (result.isEmpty() && StringUtils.isNotBlank(value)) {
                DomainValue domainValue = new DomainValue();
                Staff staff = userCenterService.getStaff(value);
                if (staff != null) {
                    domainValue.setValue(value);
                    domainValue.setWay(staff.getName() + "(" + value + ")");
                    domainValue.setValueMeaning(staff.getName() + "(" + value + ")");
                    result.add(domainValue);
                }
        } else {
            String province =null;
            ProcessInfo processInfo = processService.get(processId);
            if (processInfo==null){
                String creator = processInfo.getCreator();
                //调用接口获取部门领导
                List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, province, "", "创新项目部门审批人");
                for (InnovateConfigRole list : innovateConfigRoleList) {
                    DomainValue domainValue = new DomainValue();
                    if (list != null) {
                        domainValue.setValue(creator);
                        domainValue.setWay(creator );
                        domainValue.setValueMeaning(creator);
                        result.add(domainValue);
                    }
                }
            }else {
                Staff staff = userCenterService.getCurrentStaff();
                province=staff.getProvince();
                //调用接口获取部门领导
                List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, province, "", "组织科技管理审批人");
                for (InnovateConfigRole list : innovateConfigRoleList) {
                    DomainValue domainValue = new DomainValue();
                    if (list != null) {
                        String accountName = list.getAccountName();
                        String account = list.getAccount();
                        domainValue.setValue(account);
                        domainValue.setWay(accountName );
                        domainValue.setValueMeaning(accountName);
                        result.add(domainValue);
                    }
                }
            }
        }
        return result;
    }
}
