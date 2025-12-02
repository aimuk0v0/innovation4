package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeptSelect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:研发单位
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardDeptSelectService extends BaseService<AwardDeptSelect> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");


    @Autowired
    private AwardDeptSelectDao awardSituationTableDao;
    @Override
    protected BaseDao<AwardDeptSelect> getDao() {
        return awardSituationTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardDeptSelectJsons(Long processId) {
        List<AwardDeptSelect> workloadInfos = awardSituationTableDao.getDataByProcessId(processId);
        if (workloadInfos .size()>0) {
            return JSON.toJSONString(workloadInfos.get(0));
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value) {
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "values");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("values");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    awardSituationTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        String org =  values.get("org").toString();
                        String orgId =  values.get("orgId").toString();
                        AwardDeptSelect awardDeptSelect = new AwardDeptSelect();
                        awardDeptSelect.setProcessId(processId);
                        if (StringUtils.isNotEmpty(org)){
                            awardDeptSelect.setOrg(org);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(orgId)){
                            awardDeptSelect.setOrgId(orgId);
                            flag=true;
                        }
                        if (flag){
                            awardSituationTableDao.save(awardDeptSelect);
                        }

                    }
                }
            }
        }


    }






}
