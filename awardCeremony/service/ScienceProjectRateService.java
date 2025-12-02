package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.ScienceProjectRateListDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:06
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ScienceProjectRateService {

    @Autowired
    private ScienceProjectRateListDao scienceProjectRateListDao;

    public Object getMaterialByProcessId(Long processId, String fieldName) {
        String type = type(fieldName);
        List<ScienceProjectRateListTable> data = scienceProjectRateListDao.getMaterialByProcessId(processId, type);
        if (data != null) {
            return JSON.toJSONString(data);
        }
        return null;
    }

    public void saveMaterial(Long processId, String value,String fieldName) {
        String type = type(fieldName);
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty() && valueList.get(0)!=null) {
                    //重新发起的时候删除之前添加的记录
                    scienceProjectRateListDao.deleteOldData(processId,type);
                    for (Map<String, Object> values : valueList) {
                        ScienceProjectRateListTable scienceProjectRateListTable = new ScienceProjectRateListTable();
                        scienceProjectRateListTable.setProcessId(processId);
                        if (StringUtils.isNotEmpty(values.get("applicationUnit").toString())){
                            scienceProjectRateListTable.setApplicationUnit(values.get("applicationUnit").toString());
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(values.get("indexData").toString())){
                            scienceProjectRateListTable.setApplicationUnitText(values.get("indexData").toString());
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(values.get("title").toString())){
                            scienceProjectRateListTable.setTitle(values.get("title").toString());
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(values.get("explain").toString())){
                            scienceProjectRateListTable.setApplicationSituation(values.get("explain").toString());
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(values.get("fileLinKId").toString())){
                            scienceProjectRateListTable.setFileLinKId(values.get("fileLinKId").toString());
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(values.get("type").toString())){
                            scienceProjectRateListTable.setType(values.get("type").toString());
                            flag=true;
                        }
                        scienceProjectRateListTable.setCreatTime(new Date());
                        if (flag){
                            scienceProjectRateListDao.save(scienceProjectRateListTable);
                        }

                    }
                }
            }
        }
    }


    public String type(String fieldName) {
        String type = "";
        if ("sfProjectRateList".equals(fieldName)) {
            type = "ds";
        } else if ("sfProjectRateListProvince".equals(fieldName)) {
            type = "sf";
        } else if ("zbProjectRateList".equals(fieldName)) {
            type = "zb";
        }
        return type;
    }
}
