package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PromotionStatusTechnologicalAchievementsDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PromotionStatusTechnologicalAchievementsTable;
import net.sf.json.JSONArray;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:56
 */
@Service
@Transactional
public class PromotionStatusTechnologicalAchievementsService extends BaseService<Serializable> {

    @Autowired
    private PromotionStatusTechnologicalAchievementsDao promotionStatusTechnologicalAchievementsDao;
    @Autowired
    private AuditSummaryDao auditSummaryDao;

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public JSONArray saveAwardData(List<Map<String, Object>> list, String processId) {
        int num = promotionStatusTechnologicalAchievementsDao.queryData(processId);
        if (num > 0){
            promotionStatusTechnologicalAchievementsDao.deleteOldData(processId);
        }
        for (Map<String, Object> objectMap : list) {
            PromotionStatusTechnologicalAchievementsTable promotionStatusTechnologicalAchievementsTable = new PromotionStatusTechnologicalAchievementsTable();
            promotionStatusTechnologicalAchievementsTable.setProcessInfo_(Long.parseLong(processId));
            promotionStatusTechnologicalAchievementsTable.setYear(objectMap.get("year").toString());
            promotionStatusTechnologicalAchievementsTable.setRdUnit(objectMap.get("rdUnit").toString());
            promotionStatusTechnologicalAchievementsTable.setRdProjectName(objectMap.get("rdProjectName").toString());
            promotionStatusTechnologicalAchievementsTable.setAchievementCategory(objectMap.get("achievementCategory").toString());
            promotionStatusTechnologicalAchievementsTable.setAchievementSubcategory(objectMap.get("achievementSubcategory").toString());
            promotionStatusTechnologicalAchievementsTable.setAchievementName(objectMap.get("achievementName").toString());
            promotionStatusTechnologicalAchievementsTable.setRdProjectDomain(objectMap.get("rdProjectDomain").toString());
            promotionStatusTechnologicalAchievementsTable.setAchievementIntroduction(objectMap.get("achievementIntroduction").toString());
            promotionStatusTechnologicalAchievementsTable.setPromotionStatus(objectMap.get("promotionStatus").toString());
            promotionStatusTechnologicalAchievementsTable.setContact(objectMap.get("contact").toString());
            promotionStatusTechnologicalAchievementsDao.save(promotionStatusTechnologicalAchievementsTable);
        }
        return null;
    }

    public Map<String, Object> promotionInnovativeAchievements(String processId) {
        Map<String,Object> map = new HashMap<String, Object>();
        String text = pProcessIdByProcessId(Long.valueOf(processId));
        //1）本单位近两年的研发成果推广数量（个）:取总部科创评奖管理员在奖项申报时上传的附件12中推广状态为“规模推广中”及“试点示范中”成果的数量
        double num = promotionStatusTechnologicalAchievementsDao.queryDataByStatus(text);
        //近两年全部研发项目产出成果数量
        double total = promotionStatusTechnologicalAchievementsDao.queryData(text);
        DecimalFormat decimalFormat = new DecimalFormat("#0.00");
        if (total != 0){
            double i = ((num / total) * 100);
            String nearTwoYearRate = decimalFormat.format(i);
            map.put("nearTwoYearNum",num);
            map.put("nearTwoYearRate",nearTwoYearRate + "%");
        }
        return map;
    }


    public String pProcessIdByProcessId(Long processId){
        List<AuditSummary> auditSummaryByProcessId = auditSummaryDao.getAuditSummaryByProcessId(processId);
        if (CollectionUtils.isNotEmpty(auditSummaryByProcessId)){
            return pProcessIdByProcessId(auditSummaryByProcessId.get(0).getpProcessId());
        }else {
            return String.valueOf(processId);
        }
    }
}
