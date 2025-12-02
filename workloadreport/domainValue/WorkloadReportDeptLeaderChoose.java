package com.ultra.uflow.extend.innovatev4.workloadreport.domainValue;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;

/**
 * 工作量上报，获取省分部门领导
 * @author huangchunmiao
 *
 */
public class WorkloadReportDeptLeaderChoose implements IFilterDomainValuesNew {

	private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");

	@Override
	public List<DomainValue> filter(long processId, String value)  {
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
            //调用接口获取部门领导
        	Staff staff =null;
        	try {
				staff = userCenterService.getCurrentStaff();
			} catch (NotLoginException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	
            List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(staff.getProvince(), "省分", "", "领导审批");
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
        return result;
	}

}
