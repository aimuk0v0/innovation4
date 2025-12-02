package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:技术先进性评价材料-* 数据对比说明 组件
 * </p>
 *
 * @author lsl
 */
public class TechnologyDataCompareComponent implements UserDefinedFieldAction {

    private final AwardFileService awardFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFileService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardFileService.getAwardDataCompareTableJsons(processInfo.getId(),2L);
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            awardFileService.addDataCompare(processInfo.getId(), 2L, (String) value);
        }
        return "";
    }
}
