package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AchieveApplyListFontDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveApplyListFontTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:06
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class AchieveApplyListFontService {

    @Autowired
    private AchieveApplyListFontDao achieveApplyListFontDao;

    public Object getMaterialByProcessId(Long processId) {
        List<AchieveApplyListFontTable> workloadInfos = achieveApplyListFontDao.getMaterialByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public void saveMaterial(Long processId, String value) {
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    achieveApplyListFontDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        AchieveApplyListFontTable achieveApplyListFontTable = new AchieveApplyListFontTable();
                        Object applicationUnit = values.get("applicationUnit");
                        Object title = values.get("title");
                        Object indexData = values.get("indexData");
                        Object explain = values.get("explain");

                        if (!"".equals(applicationUnit)){
                            achieveApplyListFontTable.setApplicationUnit(applicationUnit.toString());
                            flag=true;
                        }

                        if (!"".equals(title)){
                            achieveApplyListFontTable.setTitle(title.toString());
                            flag=true;
                        }

                        if (!"".equals(indexData)){
                            achieveApplyListFontTable.setApplicationUnitText(indexData.toString());
                            flag=true;
                        }

                        if (!"".equals(explain)){
                            achieveApplyListFontTable.setApplicationSituation(explain.toString());
                            flag=true;
                        }
                        achieveApplyListFontTable.setProcessId(processId);
                        achieveApplyListFontTable.setCreatTime(new Date());
                        if (flag){
                            achieveApplyListFontDao.save(achieveApplyListFontTable);
                        }

                    }
                }
            }
        }
    }
}
