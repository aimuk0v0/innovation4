package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceContactTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.OrgInnovateTableService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 组织创新奖组件
 */
public class ContractMessageTableComponent implements UserDefinedFieldAction {

    private final OrgInnovateTableService service = Constants.WEB_APPLICATION_CONTEXT.getBean(OrgInnovateTableService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<ScienceContactTable> list = service.getScienceContactTableJsons(processInfo.getId());

        if (list.size()>0) {
            List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
            for (ScienceContactTable contractInfo : list) {
                HashMap<String, Object> map = new HashMap<String, Object>();

                String contractId = contractInfo.getContractId();
                ContractMessage cm = contractMessageService.findContractMessageByContractId(contractId);
                if (cm != null){
                    map.put("contractName",cm.getContractName());
                    map.put("contractNumber",cm.getContractNumber());
                    map.put("contractType",cm.getContractType());
                    map.put("contractDate",cm.getSigningDate());
                    map.put("otherMainBody",cm.getOtherMainBody());
                    map.put("contractMoneyTax",cm.getContractMoneyTax());
                    map.put("contractId",contractId);
                    map.put("recordFinish",contractInfo.getRecordFinish());
                    map.put("fileLinkId",contractInfo.getFileLinkId());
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
        if (processInfo != null && value != null) {
            service.addScienceContactTable(processInfo.getId(),(String) value);
        }
        return "";
    }
}
