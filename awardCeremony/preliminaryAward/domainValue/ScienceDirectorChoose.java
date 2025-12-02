package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * <p>
 * Description:总部科创部总监下拉框
 * </p>
 *
 * @author lsl
 */
public class ScienceDirectorChoose implements IFilterDomainValuesNew {
    private final ProjectScheduleManagementService projectScheduleManagementService = (ProjectScheduleManagementService) Constants.WEB_APPLICATION_CONTEXT.getBean("projectScheduleManagementService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");

    @Override
    public List<DomainValue> filter(long processId, String value) {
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
            //总部科创部总监下拉框
            InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "总部科创部总监", "评奖初评流程");
            if(innovateConfigRole!=null){
                String[] staffCodeSum = innovateConfigRole.getAccount().split(",");
                String[] staffCodeName = innovateConfigRole.getAccountName().split(",");
                for(int i=0;i<staffCodeSum.length;i++){
                    Staff staff = userCenterService.getStaff(staffCodeSum[i]);
                    if (staff!=null) {
                        DomainValue domainValue = new DomainValue();
                        domainValue.setValue(staffCodeSum[i]);
                        domainValue.setWay(staffCodeName[i]);
                        domainValue.setValueMeaning(staffCodeName[i]);
                        result.add(domainValue);
                    }
                }
            }

        }
        return result;
    }
}
