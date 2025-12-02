package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.TechnicalDemandNumber;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.TechnicalDemandNumberService;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:技术规范书进度填报任务流程-项目负责人进度填报环节-采购需求编号组件
 * </p>
 *
 * @author liZhiRong
 */
public class RequirementNumberComponent implements UserDefinedFieldAction {

    private final TechnicalDemandNumberService technicalDemandNumberService = Constants.WEB_APPLICATION_CONTEXT.getBean(TechnicalDemandNumberService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            List<TechnicalDemandNumber> list = technicalDemandNumberService.findTechnicalDemandByProcess(processInfo.getId());
            if (list != null) {
                return JSON.toJSONString(list);
            }
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        Long processId = processInfo.getId();
        technicalDemandNumberService.deleteTechnicalDemand(processId);
        Map<String, Object> valueMap = com.alibaba.fastjson.JSONArray.parseObject((String)value, Map.class);
        List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
        for (Map<String, Object> values : valueList) {
            String demandNumber = (String) values.get("demandNumber");
            String isItCompleted = (String) values.get("isItCompleted");
            if (isItCompleted.equals("是") && StringUtils.isNotEmpty(demandNumber)){
                TechnicalDemandNumber td = new TechnicalDemandNumber();
                td.setProcessId(processId);
                td.setDemandNumber(demandNumber);
                technicalDemandNumberService.save(td);
            }else {
                break;
            }
        }
        return null;
    }
}
