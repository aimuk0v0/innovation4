package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveOutput;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class AchieveOutputService extends BaseService<AchieveOutput> {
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
    private AchieveOutputDao achieveOutputDao;
    @Autowired
    private PromotionStatusTechnologicalAchievementsDao promotionStatusTechnologicalAchievementsDao;
    @Override
    protected BaseDao<AchieveOutput> getDao() {
        return achieveOutputDao;
    }


    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardSituationTableJsons(Long processId) {
        List<AchieveOutput> workloadInfos = achieveOutputDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value) {
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    achieveOutputDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {

                            String projectName = (String) values.get("projectName");
                            String achieveName = (String) values.get("achieveName");
                            String achieveBig = (String) values.get("achieveBig");
                            String achieveSmall = (String) values.get("achieveSmall");
                            String listInputOut = (String) values.get("listInputOut");
                            String putStatus = (String) values.get("putStatus");
                            String achieveScore = (String) values.get("achieveScore");
                            String cxProcessId = (String) values.get("cxProcessId");
                            String fileLinKId = values.get("fileLinKId").toString();
                            AchieveOutput achieveOutput = new AchieveOutput();
                            achieveOutput.setProcessId(processId);
                            if (StringUtils.isNotEmpty(fileLinKId)){
                                achieveOutput.setFileLinkId(fileLinKId);
                            }
                            if (StringUtils.isNotEmpty(achieveBig)){
                                achieveOutput.setAchieveBig(achieveBig);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(achieveSmall)){
                                achieveOutput.setAchieveSmall(achieveSmall);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(listInputOut)){
                                achieveOutput.setListInputOut(listInputOut);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(projectName)){
                                achieveOutput.setProjectName(projectName);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(achieveScore)){
                                achieveOutput.setAchieveScore(achieveScore);
                                flag=true;
                            }
                            achieveOutput.setCxProcessId(cxProcessId);
                            if (StringUtils.isNotEmpty(putStatus)){
                                achieveOutput.setPutStatus(putStatus);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(achieveName)){
                                achieveOutput.setAchieveName(achieveName);
                                flag=true;
                            }
                        if (flag) {
                            achieveOutputDao.save(achieveOutput);
                        }
                    }
                }
            }
        }


    }


    public HashMap<String,Object> awardProjectName(Long processId, String name) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("flag",false);
        List<ScienceProjectRateListTable> list = promotionStatusTechnologicalAchievementsDao.awardProjectName(processId, name);
        if (list.size()==0){
            list = promotionStatusTechnologicalAchievementsDao.awardProjectNameByAwardProcessId(processId, name);
        }
        if (list.size()>0){
            hashMap.put("flag",true);
            hashMap.put("data",list.get(0));
        }
        return hashMap;
    }
}
