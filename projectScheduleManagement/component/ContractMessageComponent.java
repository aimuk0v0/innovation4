package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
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
 * Description:合同签订进度填报任务流程-项目负责人进度填报环节-增加合同信息组件
 * </p>
 *
 * @author liZhiRong
 */
public class ContractMessageComponent implements UserDefinedFieldAction {

    private final ContractInfoService contractInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractInfoService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Long id = processInfo.getId();
        List<ContractInfo> list = contractInfoService.getContractInfoByProcessId(id);

        if (list != null) {
            List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
            for (ContractInfo contractInfo : list) {
                HashMap<String, Object> map = new HashMap<String, Object>();
                Long contractInfoId = contractInfo.getId_();
                String contractId = contractInfo.getContractId();
                ContractMessage cm = contractMessageService.findContractMessageByContractId(contractId);
                if (cm != null){
                    map.put("contractInfoId",contractInfoId);
                    map.put("contractName",cm.getContractName());
                    map.put("contractNumber",cm.getContractNumber());
                    map.put("contractType",cm.getContractType());
                    map.put("contractDate",cm.getSigningDate());
                    map.put("otherMainBody",cm.getOtherMainBody());
                    map.put("ourMainBody",cm.getOurMainBody());
                    map.put("contractMoneyTax",cm.getContractMoneyTax());
                    map.put("contractMoney",cm.getContractMoney());
                    result.add(map);
                }
            }
            if (result != null){
                return JSON.toJSONString(result);
            }else {
                return null;
            }
        }else {
            return null;
        }

    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return null;
    }
}
