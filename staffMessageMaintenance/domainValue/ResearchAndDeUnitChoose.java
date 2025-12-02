package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.domainValue;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护-所属研发单位
 * </p>
 *
 * @author liZhiRong
 */
public class ResearchAndDeUnitChoose implements IFilterDomainValuesNew {

    private final ResearchDeUnitService researchDeUnitService = (ResearchDeUnitService) Constants.WEB_APPLICATION_CONTEXT.getBean("researchDeUnitService");

    @Override
    public List<DomainValue> filter(long processId, String value) {
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<Map<String, String>> list = researchDeUnitService.getSxResearchAndDeUnit();
        if (list.size()>0){
            for (Map<String, String> map : list) {
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(map.get("UNITID"));
                domainValue.setValueMeaning(map.get("UNIT_NAME"));
                result.add(domainValue);
            }
            return result;
        }else {
            return result;
        }

    }
}
