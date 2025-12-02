package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectCost;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceAwardSituationTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:附件相关业务处理
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class ReserchProjectCostService extends BaseService<ReserchProjectCost> {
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
    private ReserchProjectCostDao reserchProjectCostDao;
    @Override
    protected BaseDao<ReserchProjectCost> getDao() {
        return reserchProjectCostDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardSituationTableJsons(Long processId,String type) {
        List<ReserchProjectCost> workloadInfos = reserchProjectCostDao.getDataByProcessId(processId,type);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value,String type) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        boolean flag=false;
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    reserchProjectCostDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        Object projectName =  values.get("projectName");
                        Object cxProcessId =  values.get("cxProcessId");
                        Object realSearchCost =  values.get("realSearchCost");
                        Object entrustSearchCost =  values.get("entrustSearchCost");
                        Object dataCome =  values.get("dataCome");
                        String fileLinKId = values.get("fileLinKId").toString();
                        ReserchProjectCost reserchProjectCost = new ReserchProjectCost();
                        reserchProjectCost.setProcessId(processId);
                        if (StringUtils.isNotEmpty(fileLinKId)){
                            reserchProjectCost.setFileLinkId(fileLinKId);
                        }
                        if (!"".equals(dataCome)){
                            reserchProjectCost.setDataCome(dataCome.toString());
                            flag=true;
                        }
                        if (!"".equals(projectName)){
                            reserchProjectCost.setProjectName(projectName.toString());
                            flag=true;
                        }
                        if (!"".equals(realSearchCost)){
                            BigDecimal bigDecimal = new BigDecimal(realSearchCost.toString());
                            reserchProjectCost.setRealSearchCost(bigDecimal);
                            flag=true;
                        }
                        if (!"".equals(entrustSearchCost)){
                            BigDecimal bigDecimal = new BigDecimal(entrustSearchCost.toString());
                            reserchProjectCost.setEntrustSearchCost(bigDecimal);
                            flag=true;
                        }
                        if (!"".equals(cxProcessId)){
                            reserchProjectCost.setCxProcessId(cxProcessId.toString());
                            flag=true;
                        }
                        reserchProjectCost.setType_(type);
                        if (flag){
                            reserchProjectCostDao.save(reserchProjectCost);
                        }

                    }
                }
            }
        }


    }






}
