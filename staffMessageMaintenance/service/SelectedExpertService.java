package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SelectedExpertDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SelectedExpert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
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
public class SelectedExpertService extends BaseService<SelectedExpert> {

    @Autowired
    private SelectedExpertDao selectedExpertDao;

    @Override
    protected BaseDao<SelectedExpert> getDao() {
        return selectedExpertDao;
    }

    public List<Map<String, Object>> getEffectiveExperts() {
        List<Map<String, Object>> mapList = selectedExpertDao.getEffectiveExperts();
        return mapList;
    }

    public List<Map<String, Object>> getSelectedExpertsConfig(String state) {
        List<Map<String, Object>> zgkSelectedExpertsConfig = selectedExpertDao.getSelectedExpertsConfig(state);
        for (Map<String, Object> stringObjectMap : zgkSelectedExpertsConfig) {
            stringObjectMap.put("caozuo","1");
        }
        return zgkSelectedExpertsConfig;
    }

    /**
     * 修改总工库入选专家
     * @param data
     * @return
     */
    public Map<String, Object> updateSelectedExpertsConfig(String data,String isChecked){
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID").toString();
        String expertName = (String) da.get("EXPERT_NAME");
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> expertNameList = selectedExpertDao.getByExpertName(expertName);
        if (expertNameList.size()>0){
            for (Map<String, Object> map : expertNameList) {
                String id_1 = map.get("ID_").toString();
                if (!id_.equals(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","入选专家["+expertName+"]已经存在,请确认!!");
                    return hashMap;
                }
            }
        }
        SelectedExpert selectedExpert;
        if (isChecked.equals("true")){
            isChecked="生效";
        }else {
            isChecked="失效";
        }
        try {
            if (id_.contains("news")){
                selectedExpert = new SelectedExpert();
                int i = selectedExpertDao.maxSortOrder();
                selectedExpert.setSortOrder(Long.valueOf(i+1));
            }else {
                selectedExpert= selectedExpertDao.get(Long.valueOf(id_));
            }
            selectedExpert.setExpertName(expertName);
            selectedExpert.setStates(isChecked);
            selectedExpertDao.saveOrUpdate(selectedExpert);
            Long id = selectedExpert.getId_();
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
}
