package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PatentApplicationMaterialDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterial;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lizhancheng
 * @date 2024 11 04 上午 10:06
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class PatentApplicationMaterialService {

    @Autowired
    PatentApplicationMaterialDao patentApplicationMaterialDao;
    @Autowired
    private UserCenterService userCenterService;
    public Object getMaterialByProcessId(Long processId) {
        List<PatentApplicationMaterial> workloadInfos = patentApplicationMaterialDao.getMaterialByProcessId(processId);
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
                    patentApplicationMaterialDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        Object applicationUnit =  values.get("applicationUnit");
                        Object indexData =  values.get("indexData");
                        Object explain =  values.get("explain");
                        PatentApplicationMaterial patentApplicationMaterial = new PatentApplicationMaterial();
                        patentApplicationMaterial.setProcessId(processId);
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

                        patentApplicationMaterial.setCreatTime(new Date());
                        if (flag){
                            patentApplicationMaterialDao.save(patentApplicationMaterial);
                        }

                    }
                }
            }
        }
    }

    public Map<String, String> selectUserCity() {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        Map<String,String> map =new HashMap<String, String>();
        System.out.println("当前用户："+staff);
        if (staff!=null) {
            if (StringUtils.isNotEmpty(staff.getProvince())) {
                if(StringUtils.isNotEmpty(staff.getRegion())){
                    map.put("data",staff.getRegion());
                    map.put("dataa",staff.getProvince());
                }else{
                    map.put("dataa","");
                    map.put("data",staff.getProvince());
                }
                //省分用户

            } else {
                map.put("dataa","");
                map.put("data","总部");
            }
        }
        return null;
    }

    public Map<String,Object> selectNum(String deptId) {
        Map<String,Object> map = new HashMap<String, Object>();
        //查询省份下地市数量
        int num = patentApplicationMaterialDao.selectNum(deptId);
        map.put("data",num);
        return map;
    }


    public List<Map<String, Object>> queryOrgSFById(String id) {
        return patentApplicationMaterialDao.queryOrgSFById(id);
    }

    public List<Map<String, Object>> queryOrgDSById(String id) {
        return patentApplicationMaterialDao.queryOrgDSById(id);
    }

    public Map<String, Object> getAwardConfigurationCity(String deptId) {
        Map<String,Object> map = new HashMap<String, Object>();
        String province =patentApplicationMaterialDao.getProvinceByCity(deptId);
        int num =  patentApplicationMaterialDao.getAwardConfigurationCity(province);
        map.put("data",num);
        return map;
    }
    public List<String> getCreatUnitCodeById(String deptId) {
        return patentApplicationMaterialDao.getCreatUnitCodeById(deptId);
    }
}
