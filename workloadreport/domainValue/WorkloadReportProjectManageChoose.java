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
 * 工作量上报，获取科技创新管理岗
 * @author huangchunmiao
 *
 */
public class WorkloadReportProjectManageChoose implements IFilterDomainValuesNew {

	private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");

	@Override
	public List<DomainValue> filter(long processId, String value)  {
		List<DomainValue> result = new ArrayList<DomainValue>();


        	List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept("总部", "总部", "", "科技创新管理岗");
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
        return result;
	}

}
