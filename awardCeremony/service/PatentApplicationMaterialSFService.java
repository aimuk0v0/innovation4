package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PatentApplicationMaterialSFDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialSF;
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
 * @date 2024 11 04 上午 10:06
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class PatentApplicationMaterialSFService {

    @Autowired
    PatentApplicationMaterialSFDao patentApplicationMaterialSFDao;

    public Object getMaterialByProcessId(Long processId) {
        List<PatentApplicationMaterialSF> workloadInfos = patentApplicationMaterialSFDao.getMaterialByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;

    }

    public void saveMaterial(Long processId, String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    patentApplicationMaterialSFDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        Object applicationUnit =  values.get("applicationUnit");
                        Object indexData =  values.get("indexData");
                        Object explain =  values.get("explain");
                        PatentApplicationMaterialSF patentApplicationMaterial = new PatentApplicationMaterialSF();
                        if (!"".equals(applicationUnit)){
                            patentApplicationMaterial.setApplicationUnit(applicationUnit.toString());
                            flag=true;
                        }
                        if (!"".equals(indexData)){
                            patentApplicationMaterial.setApplicationUnitText(indexData.toString());
                            flag=true;
                        }
                        if (!"".equals(explain)){
                            patentApplicationMaterial.setApplicationSituation(explain.toString());
                            flag=true;
                        }

                        patentApplicationMaterial.setProcessId(processId);
                        patentApplicationMaterial.setCreatTime(new Date());
                        if (flag){
                            patentApplicationMaterialSFDao.save(patentApplicationMaterial);
                        }

                    }
                }
            }
        }
    }
}
