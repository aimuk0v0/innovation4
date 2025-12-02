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
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceAwardSituationTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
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
@Transactional
public class ScienceAwardSituationTableService extends BaseService<ScienceAwardSituationTable> {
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
    private ScienceAwardSituationTableDao scienceAwardSituationTableDao;
    @Override
    protected BaseDao<ScienceAwardSituationTable> getDao() {
        return scienceAwardSituationTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardSituationTableJsons(Long processId) {
        List<ScienceAwardSituationTable> workloadInfos = scienceAwardSituationTableDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    scienceAwardSituationTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {

                        String awardTime = values.get("awardTime").toString();
                        String awardName = (String) values.get("awardName");
                        String awardDept = (String) values.get("awardDept");
                        String staffAccount = (String) values.get("staffAccount");
                        String awardLevel = (String) values.get("awardLevel");
                        String awardWhetherFirst = (String) values.get("awardWhetherFirst");
                        String awardScore =  values.get("awardScore").toString();
                        String fileLinKId = values.get("fileLinKId").toString();
                        ScienceAwardSituationTable awardDataCompareTable = new ScienceAwardSituationTable();
                        awardDataCompareTable.setProcessId(processId);
                        if (StringUtils.isNotEmpty(awardName)){
                            awardDataCompareTable.setAwardName(awardName);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(awardDept)){
                            awardDataCompareTable.setAwardDept(awardDept);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(awardLevel)){
                            awardDataCompareTable.setAwardLevel(awardLevel);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(awardScore)){
                            awardDataCompareTable.setAwardScore(Long.valueOf(awardScore));
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(awardWhetherFirst)){
                            awardDataCompareTable.setAwardWhetherFirst(awardWhetherFirst);
                            flag=true;
                        }
                        awardDataCompareTable.setCreateTime(new Date());
                        if (StringUtils.isNotEmpty(fileLinKId)){
                            awardDataCompareTable.setFileLinkId(fileLinKId);
                        }
                        if (StringUtils.isNotEmpty(staffAccount)){
                            awardDataCompareTable.setStaffAccount(staffAccount);
                            flag=true;
                        }
                        try {
                            if (StringUtils.isNotEmpty(awardTime)){
                                awardDataCompareTable.setAwardTime(sdf.parse(awardTime));
                                flag=true;
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        if (flag){
                            scienceAwardSituationTableDao.save(awardDataCompareTable);
                        }

                    }
                }
            }
        }


    }






}
