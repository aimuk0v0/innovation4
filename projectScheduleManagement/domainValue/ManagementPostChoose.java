package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Description:科技创新管理岗下拉框
 * </p>
 *
 * @author liZhiRong
 */
public class ManagementPostChoose implements IFilterDomainValuesNew {

    private final ProjectScheduleManagementService projectScheduleManagementService = (ProjectScheduleManagementService) Constants.WEB_APPLICATION_CONTEXT.getBean("projectScheduleManagementService");
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);

    @Override
    public List<DomainValue> filter(long processId, String value) throws NotLoginException {
        ProcessInfo processInfo = processService.get(processId);
        String pdName = processInfo.getPdName();
        List<DomainValue> result = new ArrayList<DomainValue>();
        InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "科技创新管理岗-项目进度", pdName);
        if (innovateConfigRole != null){
            String account = innovateConfigRole.getAccount();
            String accountName = innovateConfigRole.getAccountName();
            String[] nameSplit = accountName.split(",");
            String[] accountSplit = account.split(",");
            for (int i = 0; i < accountSplit.length; i++) {
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(accountSplit[i]);
                domainValue.setWay(nameSplit[i]);
                domainValue.setValueMeaning(nameSplit[i]);
                result.add(domainValue);
            }
        }
        return result;
    }
}
