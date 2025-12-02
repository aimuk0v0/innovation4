package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PatentInventorTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 *
 */
@Service
@Transactional
public class PatentInventorTableService extends BaseService<PatentInventorTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private PatentInventorTableDao patentInventorTableDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private AwardConfigurationCityNumDao awardConfigurationCityNumDao;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService processLogService;
    @Override
    protected BaseDao<PatentInventorTable> getDao() {
        return patentInventorTableDao;
    }

    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getPatentInventorTableJsons(Long processId) {
        List<PatentInventorTable> workloadInfos = patentInventorTableDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 添加发明人
     * @param processId
     * @param fieldName
     * @param value
     */
    public void addPatentInventor(Long processId, String fieldName, String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    patentInventorTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        PatentInventorTable patentInventorTable = new PatentInventorTable();
                        Object staffAccount =  values.get("staffAccount");
                        if (!"".equals(staffAccount)){
                            patentInventorTable.setStaffAccount(staffAccount.toString());
                            String  staffName="";
                            Staff staff = userCenterService.getStaff(staffAccount.toString());
                            if (staff != null) {
                                staffName = staff.getName();
                            }
                            patentInventorTable.setStaffName(staffName);
                            flag=true;
                        }

                        Object dept =  values.get("dept");
                        Object contribution =  values.get("contribution");
                        
                        patentInventorTable.setProcessId(processId);
                        if (!"".equals(dept)){
                            flag=true;
                            patentInventorTable.setDept_(dept.toString());
                        }
                        if (!"".equals(contribution)){
                            patentInventorTable.setContribution(contribution.toString());
                            flag=true;
                        }
                        if (flag){
                            patentInventorTableDao.save(patentInventorTable);
                        }

                    }
                }
            }
        }


    }
}
