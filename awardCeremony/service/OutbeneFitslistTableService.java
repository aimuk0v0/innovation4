package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.OutbeneFitslistTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialSF;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:附件相关业务处理
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class OutbeneFitslistTableService extends BaseService<OutbeneFitslistTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private ContractMessageService contractMessageService;
    @Autowired
    private OutbeneFitslistTableDao outbeneFitslistTableDao;

    @Override
    protected BaseDao<OutbeneFitslistTable> getDao() {
        return outbeneFitslistTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getOutbeneFitslistTableJsons(Long processId) {
        List<OutbeneFitslistTable> workloadInfos = outbeneFitslistTableDao.getDataByProcessId(processId);

        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        if (workloadInfos != null) {
            for (OutbeneFitslistTable workloadInfo : workloadInfos) {
                HashMap<String, Object> hashMap = new HashMap<String, Object>();
                hashMap.put("id",workloadInfo.getId_());
                hashMap.put("transformationType",workloadInfo.getTransformationType());
                hashMap.put("fileLinkId",workloadInfo.getFileLinkId());
                ContractMessage contractMessage = contractMessageService.findContractMessageByContractId(workloadInfo.getContractId());
                if (contractMessage!=null){
                    hashMap.put("contractId",contractMessage.getContractId());
                    hashMap.put("contractNumber",contractMessage.getContractNumber());
                    hashMap.put("cooperator",contractMessage.getOtherMainBody());
                    hashMap.put("contractName",contractMessage.getContractName());
                    hashMap.put("economicEarnings",contractMessage.getContractMoneyTax());
                }
                list.add(hashMap);
            }

            return JSON.toJSONString(list);
        }
        return null;
    }


    public void addOutbeneFitslist(Long processId, String value) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    outbeneFitslistTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        Object contractId =  values.get("contractId");
                        Object transformationType =  values.get("transformationType");
                        OutbeneFitslistTable outbeneFitslistTable = new OutbeneFitslistTable();
                        if (!"".equals(contractId)){
                            outbeneFitslistTable.setContractId(contractId.toString());
                            flag=true;
                        }
                        if (!"".equals(transformationType)){
                            outbeneFitslistTable.setTransformationType(transformationType.toString());
                            flag=true;
                        }

                        String fileLinKId = values.get("fileLinKId").toString();
                        outbeneFitslistTable.setProcessId(processId);
                        outbeneFitslistTable.setCreateTime(new Date());
                        outbeneFitslistTable.setFileLinkId(fileLinKId);
                        if (flag){
                            outbeneFitslistTableDao.save(outbeneFitslistTable);
                        }

                    }
                }
            }
        }


    }






}
