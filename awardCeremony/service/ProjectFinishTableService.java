package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.ProjectFinishTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.ReserchProjectListDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeptSelect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ProjectFinishTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectList;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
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
public class ProjectFinishTableService extends BaseService<ProjectFinishTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");


    @Autowired
    private ProjectFinishTableDao awardSituationTableDao;
    @Override
    protected BaseDao<ProjectFinishTable> getDao() {
        return awardSituationTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardDeptSelectJsons(Long processId) {
        List<ProjectFinishTable> workloadInfos = awardSituationTableDao.getDataByProcessId(processId);
        if (workloadInfos .size()>0) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }


    public void addAwardSituation(Long processId, String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    awardSituationTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        String staffAccount =  values.get("staffCode").toString();
                        String dept =  values.get("deptName").toString();
                        String projectName =  values.get("projectName").toString();
                        ProjectFinishTable projectFinishTable = new ProjectFinishTable();
                        projectFinishTable.setProcessId(processId);
                        if (StringUtils.isNotEmpty(projectName)){
                            projectFinishTable.setProjectName(projectName);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(staffAccount)){
                            projectFinishTable.setStaffCode(staffAccount);
                            flag=true;
                        }
                        if (StringUtils.isNotEmpty(dept)){
                            projectFinishTable.setDeptName(dept);
                            flag=true;
                        }
                        if (flag){
                            awardSituationTableDao.save(projectFinishTable);
                        }

                    }
                }
            }
        }


    }






}
