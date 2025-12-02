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
 * Description:专利质量评价材料-* 数据对比说明组件
 * </p>
 *
 * @author lsl
 */
public class PatentQualityDataCompareComponent implements UserDefinedFieldAction {

    private final AwardFileService awardFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFileService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return awardFileService.getAwardDataCompareTableJsons(processInfo.getId(),1L);
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            awardFileService.addDataCompare(processInfo.getId(), 1L, (String) value);
        }
        return "";
    }
}
