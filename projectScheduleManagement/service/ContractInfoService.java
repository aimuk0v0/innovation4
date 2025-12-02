package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ContractFileDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ContractInfoDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ContractMessageDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import net.sf.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author lsl
 */
@Service
public class ContractInfoService extends BaseService<ContractInfo> {

    @Autowired
    private ContractInfoDao contractInfoDao;
    @Autowired
    private ContractFileDao contractFileDao;
    @Autowired
    private ContractMessageDao contractMessageDao;
    @Override
    protected BaseDao<ContractInfo> getDao() {
        return contractInfoDao;
    }

    public List<ContractInfo> getContractInfoByProcessId(Long processId) {
        List<ContractInfo> list = contractInfoDao.getContractInfoByProcessId(processId);
        return list;
    }

    /**
     *
     * @param processId
     * @param contractInfoMap
     * @return
     */
    public HashMap<String, Object> saveContractInfo(String processId, String contractInfoMap){
        HashMap<String, Object> message =new HashMap<String, Object>();
        JSONObject jsonObject = JSONObject.fromObject(contractInfoMap);
        String contractId = jsonObject.get("contractId").toString();
        ContractInfo cc = contractInfoDao.getContractInfo(Long.valueOf(processId),contractId);
        if (cc != null){
            message.put("code","fail");
            message.put("message","此条合同信息已在列表中");
        }else {
            String contractNumber = jsonObject.get("contractNumber").toString();
            ContractInfo contractInfo = new ContractInfo();
            contractInfo.setProcessId(Long.valueOf(processId));
            contractInfo.setContractNumber(contractNumber);
            contractInfo.setCreateTime(new Date());
            contractInfo.setContractId(contractId);
            contractInfoDao.save(contractInfo);
            Long id_ = contractInfo.getId_();
            message.put("code","success");
            message.put("message",id_);
        }
        return message;
    }

    public void deleteContractInfoById(String contractInfoId){
        ContractInfo contractInfo = contractInfoDao.getById(Long.valueOf(contractInfoId));
        List<ContractFile> contractFileList = contractFileDao.getContractFileByContractId(contractInfo.getId_());
        if (contractFileList.size()>0){
            for (ContractFile contractFile : contractFileList) {
                contractFile.setStates("2");
                contractFileDao.update(contractFile);
            }
        }
        contractInfoDao.delete(Long.valueOf(contractInfoId));
    }

    public List<HashMap<String, Object>> getExportDatas(Map<String, String> condition, Integer pageNo, Integer pageSize) {
        Object processId = condition.get("processId");
        List<ContractInfo> list = contractInfoDao.getContractInfoByProcessId(Long.valueOf(processId.toString()));
        StringBuffer sb = new StringBuffer();
        for (ContractInfo contractInfo : list) {
            String contractId = contractInfo.getContractId();
            sb.append(contractId+",");
        }

        String sbL="";
        if (sb.toString().length()>0) {
            sbL = sb.toString().substring(0, sb.toString().length() - 1);
        }

            List<HashMap<String, Object>> exportContractMessage = contractMessageDao.getExportContractMessage(1, 3000, sbL.toString());
        return exportContractMessage;
    }
}
