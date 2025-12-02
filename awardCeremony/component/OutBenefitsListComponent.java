package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardSituationTableService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.OutbeneFitslistTableService;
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
 * Description:专利运用情况评价材料-*  对外转化取得的经济收益一览表 组件
 * </p>
 *
 * @author lsl
 */
public class OutBenefitsListComponent implements UserDefinedFieldAction {


    private final OutbeneFitslistTableService outbeneFitslistTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(OutbeneFitslistTableService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return outbeneFitslistTableService.getOutbeneFitslistTableJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        if (processInfo != null && value != null) {
            outbeneFitslistTableService.addOutbeneFitslist(processInfo.getId(), (String) value);
        }
        return "";
    }
}
