package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.integration.pasm.model.Organise4Sv;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Description:研发单位接口人下拉框
 * </p>
 *
 * @author liZhiRong
 */
public class UnitInterfacePersonChoose implements IFilterDomainValuesNew {

    private final ProjectScheduleManagementService projectScheduleManagementService = (ProjectScheduleManagementService) Constants.WEB_APPLICATION_CONTEXT.getBean("projectScheduleManagementService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");

    @Override
    public List<DomainValue> filter(long processId, String value) throws NotLoginException {
        ProjectScheduleManage psm = projectScheduleManagementService.findByProcessId(processId);
        String cxProcessId = psm.getCxProcessId();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
        String researchanddeunit = innovativeInfo.getResearchanddeunit();//研发单位编码
        Organise4Sv organise4Sv = projectScheduleManagementService.getOrganise4Sv(researchanddeunit);
        List<DomainValue> result = new ArrayList<DomainValue>();
        InnovateConfigRole innovateConfigRole = null;
        if (organise4Sv != null){
            String dnName = organise4Sv.getDnName();
            if (dnName.contains("铁塔能源有限公司")){
                innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleYfdw("总部", "总部", "研发单位接口人", "能源公司", "项目进度管理权限");
            }else if (dnName.contains("铁塔智联技术有限公司")){
                innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleYfdw("总部", "总部", "研发单位接口人", "智联公司", "项目进度管理权限");
            }else {
                String name = organise4Sv.getName();
                innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleYfdw("总部", "总部", "研发单位接口人", name, "项目进度管理权限");
            }
        }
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
