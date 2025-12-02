package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.InnovateProjectAchieveDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PatentInventorTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveApplyListFontTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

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
public class InnovateProjectAchieveService extends BaseService<InnovateProjectAchieve> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");


    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateProjectAchieveDao innovateProjectAchieveDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private AwardConfigurationCityNumDao awardConfigurationCityNumDao;
    @Autowired
    private TecAchieveConfigTableService tecAchieveConfigTableService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private InnovateBudgetInfodao innovateBudgetInfodao;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Override
    protected BaseDao<InnovateProjectAchieve> getDao() {
        return innovateProjectAchieveDao;
    }


    public List<Map<String, String>> getProjectName() {
        return innovateProjectAchieveDao.getProjectName();
    }

    public List<Map<String, String>> getProjectNameByName(String name) {
        return innovateProjectAchieveDao.getProjectNameByName(name);
    }

    public List<Map<String, String>> getNameTreeAchieve() {
        return innovateProjectAchieveDao.getNameTreeAchieveByName(null);
    }

    public List<Map<String, String>> getNameTreeAchieveByName(String name) {
        return innovateProjectAchieveDao.getNameTreeAchieveByName(name);
    }

    public Page query(int pageNo, int pageSize, Map<String, String> params) {
        String province = params.get("province") ;
        if(StringUtils.isNotEmpty(province)){
            String[] provinceArray = province.split(",");
            List<String> childOrgIdList = new ArrayList<String>();
            for (String item : provinceArray) {
                List<String> childOrgId = innovateBudgetInfodao.queryChildOrgId(item);
                if(childOrgId != null && childOrgId.size()>0){
                    childOrgIdList.addAll(childOrgId);
                }
            }

            if(childOrgIdList != null){
                province = GetWhereInValuesSql("info.RESEARCHANDDEUNIT", childOrgIdList, 1000);
            }
            params.put("province", province);
        }
        Page<HashMap<String, Object>> workloadReport = innovateProjectAchieveDao.query(params, pageNo, pageSize);
        List<HashMap<String, Object>> data = workloadReport.getData();
        String researchAndDeUnit=null;
        if (data.size()>0){
            for (Map<String, Object> map : data) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                if (pattern.matcher(researchanddeunitData).matches()) {
                    List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunitData);
                    if (unit.size() > 0) {
                        researchAndDeUnit = unit.get(0);
                    }
                } else {
                    List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunitData);
                    if (unit.size() > 0) {
                        researchAndDeUnit = unit.get(0);
                    }
                }
                map.put("UNITNAME",researchAndDeUnit);
                TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPerson(researchanddeunitData);
                if (tecAchieveConfigTable != null) {
                    map.put("EXPERT_CODE", tecAchieveConfigTable.getExpertCode());
                    map.put("EXPERT_NAME", tecAchieveConfigTable.getExpertName());
                } else {
                    map.put("EXPERT_CODE", "");
                    map.put("EXPERT_NAME", "");
                }
            }

        }
        return workloadReport;
    }
    public String GetWhereInValuesSql(String column, List<String> values,int num) {
        // sql语句
        String sql = "(";
        // 值的个数
        int valueSize = values.size();
        // 批次数
        int batchSize = valueSize / num + (valueSize % num == 0 ? 0 : 1);
        for (int i = 0; i < batchSize; i++) {
            if (i > 0) {
                sql += ") or ";
            }
            sql += column + " in (";
            for (int j = i * num; (j < (i + 1) * num) && j < valueSize; j++) {
                if (j > i * num) {
                    sql += ",";
                }
                sql += "'" + values.get(j) + "'";
            }
        }
        sql += "))";
        return sql;
    }

    public InnovateProjectAchieve getDataOneOrder(String key) {
        return innovateProjectAchieveDao.getDataOneOrder(key);
    }

    /**
     * 通过接口人处理流程ID查询项目
     * @param processId
     * @return
     */
    public List<InnovateProjectAchieve> getInnovate(Long processId) {
        return innovateProjectAchieveDao.getInnovate(processId);
    }

    public Map<String, Object> getBudgetLeader(String processId) {
        List<Map<String, Object>> maps = innovateProjectAchieveDao.getBudgetLeader(processId);
        if (maps.size()>0){
            return maps.get(0);
        }
        return null;
    }


}
