package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDataCompareTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.DataCompareAttachDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDataCompareTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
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
public class AwardFileService extends BaseService<Serializable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AuditSummaryDao auditSummaryDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private AwardConfigurationCityNumDao awardConfigurationCityNumDao;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessAttachDao processAttachDao;
    @Autowired
    private AwardDataCompareTableDao awardDataCompareTableDao;
    @Autowired
    private DataCompareAttachDao dataCompareAttachDao;
    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }


    public void deleteToProcessAttach( String processId, String fileName) {
        if (processId != null && !processId.equals("") && fileName != null && !fileName.equals("")) {
            List<ProcessAttach> attachByProcess = processAttachDao.getAttachByProcess(Long.valueOf(processId), fileName);
            if(attachByProcess.size()>0){
                for (ProcessAttach processAttach : attachByProcess) {
                    processAttach.setStates("2");
                    processAttachDao.save(processAttach);
                }
            }
        }
    }

    public List<ProcessAttach> getAttachByProcess( String processId, String fileName) {
        if (processId != null && !processId.equals("") && fileName != null && !fileName.equals("")) {
            return processAttachDao.getAttachByProcess(Long.valueOf(processId), fileName);
        }else {
            return null;
        }
    }

    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardDataCompareTableJsons(Long processId,Long type) {
        List<AwardDataCompareTable> workloadInfos = awardDataCompareTableDao.getDataByProcessId(processId,type);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addDataCompare(Long processId, Long type, String value) {
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty() && valueList.get(0)!=null) {
                    //重新发起的时候删除之前添加的记录
                    awardDataCompareTableDao.deleteOldData(processId,type);
                    for (Map<String, Object> values : valueList) {

                        Object indexData =  values.get("indexData");
                        Object explain = values.get("explain");
                        String fileLinKId = values.get("fileLinKId").toString();
                        AwardDataCompareTable awardDataCompareTable = new AwardDataCompareTable();
                        if (!"".equals(indexData)){
                            awardDataCompareTable.setIndexData(indexData.toString());
                            flag=true;
                        }
                        if (!"".equals(explain)){
                            awardDataCompareTable.setExplain(explain.toString());
                            flag=true;
                        }
                        awardDataCompareTable.setProcessId(processId);
                        awardDataCompareTable.setType_(type);
                        awardDataCompareTable.setFileLinkId(fileLinKId);
                        if (flag){
                            awardDataCompareTableDao.save(awardDataCompareTable);
                        }

                    }
                }
            }
        }


    }

    public List<Attach> getAttachByProcessInfo(String fileName) {
        ArrayList<Attach> attachList = new ArrayList<Attach>();
        List<DataCompareAttach> dataCompareAttaches = dataCompareAttachDao.getFileByContractId(fileName);
        for (DataCompareAttach dataCompareAttach : dataCompareAttaches) {
            Long attachId = dataCompareAttach.getAttachId_();
            Attach attach = dataCompareAttachDao.getAttachByAttachId(attachId);
            attachList.add(attach);
        }
        return attachList;
    }

    public void addToExtProcessAttach(String fileId,  String fileName) {
        if (fileId != null && !fileId.equals("") && fileName != null && !fileName.equals("")) {
            DataCompareAttach dataCompareAttach = new DataCompareAttach();
            dataCompareAttach.setAttachId_(Long.valueOf(fileId));
            dataCompareAttach.setCreateTime_(new Date());
            dataCompareAttach.setFileName_(fileName);
            dataCompareAttach.setStates_("1");
            dataCompareAttachDao.save(dataCompareAttach);
        }
    }

    public void deleteContractFile(String attachId,String fileName) {
        if (StringUtils.isEmpty(attachId)) {
            return;
        }

        Long attachIdLong = Long.valueOf(attachId);
        DataCompareAttach attach = null;

        if (StringUtils.isNotEmpty(fileName)) {
            attach = dataCompareAttachDao.getFileByAttachIdFileName(attachIdLong, fileName);
        } else {
            attach = dataCompareAttachDao.getFileByAttachId(attachIdLong);
        }

        if (attach != null) {
            attach.setStates_("2");
            dataCompareAttachDao.update(attach);
        }
    }



}
