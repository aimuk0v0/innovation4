package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDataCompareTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardSituationTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:附件相关业务处理
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardSituationTableService extends BaseService<AwardSituationTable> {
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
    private AwardSituationTableDao awardSituationTableDao;
    @Override
    protected BaseDao<AwardSituationTable> getDao() {
        return awardSituationTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardSituationTableJsons(Long processId,String type) {
        List<AwardSituationTable> workloadInfos = awardSituationTableDao.getDataByProcessId(processId,type);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value,String type) {
        boolean flag=false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-,dd");
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    awardSituationTableDao.deleteOldData(processId,type);
                    for (Map<String, Object> values : valueList) {

                        Object awardTime = values.get("awardTime");
                        Object awardName =  values.get("awardName");
                        Object awardDept =  values.get("awardDept");
                        Object awardLevel =  values.get("awardLevel");
                        Object awardWhetherFirst =  values.get("awardWhetherFirst");
                        Object awardScore =  values.get("awardScore");
                        Object fileLinKId = values.get("fileLinKId");
                        AwardSituationTable awardDataCompareTable = new AwardSituationTable();
                        awardDataCompareTable.setProcessId(processId);

                        if (!"".equals(awardName)){
                            awardDataCompareTable.setAwardName(awardName.toString());
                            flag=true;
                        }

                        if (!"".equals(awardDept)&& !"3".equals(type)){
                            awardDataCompareTable.setAwardDept(awardDept.toString());
                            flag=true;
                        }

                        if (!"".equals(awardLevel)){
                            awardDataCompareTable.setAwardLevel(awardLevel.toString());
                            flag=true;
                        }

                        if (!"".equals(awardScore)){
                            awardDataCompareTable.setAwardScore(new BigDecimal(awardScore.toString()));
                            flag=true;
                        }

                        if (!"".equals(awardWhetherFirst)){
                            awardDataCompareTable.setAwardWhetherFirst(awardWhetherFirst.toString());
                            flag=true;
                        }
                        awardDataCompareTable.setCreateTime(new Date());
                        awardDataCompareTable.setFileLinkId(fileLinKId.toString());
                        awardDataCompareTable.setType(type);

                        if (!"".equals(awardTime)){
                            try {
                                awardDataCompareTable.setAwardTime(sdfNew.parse(awardTime.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                        if (flag){
                            awardSituationTableDao.save(awardDataCompareTable);
                        }

                    }
                }
            }
        }


    }






}
