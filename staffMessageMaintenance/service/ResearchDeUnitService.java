package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ResearchDeUnitDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class ResearchDeUnitService extends BaseService<ResearchDeUnit> {

    @Autowired
    private ResearchDeUnitDao researchDeUnitDao;

    @Override
    protected BaseDao<ResearchDeUnit> getDao() {
        return researchDeUnitDao;
    }

    public List<ResearchDeUnit> getResearchDeUnitList() {
        return researchDeUnitDao.getResearchDeUnitList();
    }

    public List<Map<String, String>> getSxResearchAndDeUnit() {
        return researchDeUnitDao.getSxResearchAndDeUnit();
    }

    public List<Map<String, String>> getResearchAndDeUnit() {
        return researchDeUnitDao.getResearchAndDeUnit();
    }

    public List<Map<String, Object>> getZgkRdUnitConfig(String state) {
        List<Map<String, Object>> zgkRdUnitConfig = researchDeUnitDao.getZgkRdUnitConfig(state);
        for (Map<String, Object> stringObjectMap : zgkRdUnitConfig) {
            stringObjectMap.put("caozuo","1");
        }
        return zgkRdUnitConfig;
    }

    /**
     * 修改总工库研发单位
     * @param data
     * @return
     */
    public Map<String, Object> updateResearchDeUnitConfig(String data,String isChecked){
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID").toString();
        String unitName = (String) da.get("UNIT_NAME");
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> unitNameList = researchDeUnitDao.getByUnitName(unitName);
        if (unitNameList.size()>0){
            for (Map<String, Object> map : unitNameList) {
                String id_1 = map.get("ID_").toString();
                if (!id_.equals(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","研发单位["+unitName+"]已经存在,请确认!!");
                    return hashMap;
                }
            }
        }
        ResearchDeUnit researchDeUnit;
        if (isChecked.equals("true")){
            isChecked="生效";
        }else {
            isChecked="失效";
        }
        try {
            if (id_.contains("news")){
                researchDeUnit = new ResearchDeUnit();
                researchDeUnit.setCreateTime(new Date());
                int i = researchDeUnitDao.maxSortOrder();
                researchDeUnit.setSortOrder(Long.valueOf(i+1));
            }else {
                researchDeUnit= researchDeUnitDao.get(Long.valueOf(id_));
            }
            researchDeUnit.setUnitName(unitName);
            researchDeUnit.setStates(isChecked);
            researchDeUnitDao.saveOrUpdate(researchDeUnit);
            Long id = researchDeUnit.getId();
            hashMap.put("researchDeUnitId",id);
            hashMap.put("code","200");
            hashMap.put("message","保存成功!!");
        } catch (NumberFormatException e) {
            hashMap.put("code","500");
            hashMap.put("message","保存失败,请联系管理员!!");
            e.printStackTrace();
        }
        return hashMap;
    }

    public ResearchDeUnit getResearchDeUnit(String id) {
        return researchDeUnitDao.getResearchDeUnit(id);
    }
}
