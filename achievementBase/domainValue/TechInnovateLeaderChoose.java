package com.ultra.uflow.extend.innovatev4.achievementBase.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.TecAchieveConfigTableService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * <p>
 * Description:科创部管理员下拉框
 * </p>
 *
 * @author lsl
 */
public class TechInnovateLeaderChoose implements IFilterDomainValuesNew {
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final TecAchieveConfigTableService tecAchieveConfigTableService = (TecAchieveConfigTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("tecAchieveConfigTableService");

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
            //调用接口获取部门领导
            TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPersonByType("科创管理员");
            if (tecAchieveConfigTable!=null){
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(tecAchieveConfigTable.getExpertCode());
                domainValue.setWay(tecAchieveConfigTable.getExpertName() );
                domainValue.setValueMeaning(tecAchieveConfigTable.getExpertName());
                result.add(domainValue);
            }
        }
        return result;
    }
}
