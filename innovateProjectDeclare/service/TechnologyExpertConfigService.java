package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.TechnologyExpertConfigDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.TechnologyExpert;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ResearchDeUnitDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class TechnologyExpertConfigService extends BaseService<TechnologyExpert> {

    @Autowired
    private TechnologyExpertConfigDao technologyExpertConfigDao;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;

    @Override
    protected BaseDao<TechnologyExpert> getDao() {
        return technologyExpertConfigDao;
    }


    public List<Map<String, Object>> getTechnologyExpertData(String state,String major) {
        List<Map<String, Object>> zgkRdUnitConfig = technologyExpertConfigDao.getTechnologyExpertData(state,major);
        ArrayList<String> provinces = new ArrayList<String>();
        provinces.add("移动通信");
        provinces.add("感知与智能计算");
        provinces.add("新能源");
        provinces.add("数字化及网络安全");
        for (Map<String, Object> stringObjectMap : zgkRdUnitConfig) {
            stringObjectMap.put("caozuo","1");
            stringObjectMap.put("cityList",provinces);
        }
        return zgkRdUnitConfig;
    }

    /**
     * 修改科技委专家配置
     * @param data
     * @param isChecked
     * @return
     */
    public Map<String, Object> updateTechnologyExpertData(String data,String isChecked){
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID").toString();
        String expertName = (String) da.get("EXPERT_NAME");
        String major = (String) da.get("MAJOR_");
        String expertCode = (String) da.get("EXPERT_CODE");
        String unitName = (String) da.get("UNIT_NAME");
        String type = (String) da.get("TYPE_");
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> unitNameList=new ArrayList<Map<String, Object>>();
        if ("外部".equals(type)){
            if (expertName.contains("(外部)")){
                expertName=expertName.replace("(外部)","");
            }
            unitNameList = technologyExpertConfigDao.getByUnitNameNew(expertName,major,unitName);
        }else {
            unitNameList = technologyExpertConfigDao.getByUnitName(expertCode,major,unitName);
        }
        if (unitNameList.size()>0){
            for (Map<String, Object> map : unitNameList) {
                String id_1 = map.get("ID").toString();
                if (!id_.equals(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","请勿录入重复数据!!");
                    return hashMap;
                }
            }
        }
        TechnologyExpert technologyExpert;
        if (isChecked.equals("true")){
            isChecked="生效";
        }else {
            isChecked="失效";
        }
        try {
            if (id_.contains("news")){
                technologyExpert = new TechnologyExpert();
                technologyExpert.setCreateTime(new Date());
                int i = technologyExpertConfigDao.maxSortOrder();
                technologyExpert.setSortOrder(Long.valueOf(i+1));
            }else {
                technologyExpert= technologyExpertConfigDao.get(Long.valueOf(id_));
            }

            technologyExpert.setExpertCode(expertCode);
            technologyExpert.setExpertName(expertName);
            technologyExpert.setMajor_(major);
            technologyExpert.setUnitName(unitName);
            technologyExpert.setType(type);
            technologyExpert.setStates(isChecked);
            technologyExpertConfigDao.saveOrUpdate(technologyExpert);
            Long id = technologyExpert.getId_();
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

    /**
     * 查询专家下拉框
     * @param major
     * @return
     */
    public List<Map<String, String>> getExpertBYMajor(String major) {
        List<TechnologyExpert> expertBYMajor = technologyExpertConfigDao.getExpertBYMajor(major);
        List<Map<String, String>> list = new ArrayList<Map<String, String>>();
        if (expertBYMajor.size()>0){
            for (TechnologyExpert technologyExpert : expertBYMajor) {
                Map<String, String> map = new HashMap<String, String>();
                    map.put("id", technologyExpert.getExpertCode());
                    if ("外部".equals(technologyExpert.getType())){
                        map.put("id", technologyExpert.getExpertName()+"(外部)");
                        map.put("name",  technologyExpert.getExpertName()+"(外部)");
                    }else {
                        map.put("name",  technologyExpert.getExpertName());
                    }

                    list.add(map);
            }
        }
        return list;
    }

    public TechnologyExpert getExpertByMajorAndCode(String code,String major,String type){
        if ("外部".equals(type)){
            if (code.contains("(外部)")){
                code=code.replace("(外部)","");
            }
            return technologyExpertConfigDao.getExpertByMajorAndName(code, major);
        }else {
            return technologyExpertConfigDao.getExpertByMajorAndCode(code, major);
        }

    }

}
