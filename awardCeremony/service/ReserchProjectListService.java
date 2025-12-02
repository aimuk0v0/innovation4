package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDeptSelectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.ReserchProjectListDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeptSelect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectList;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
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
public class ReserchProjectListService extends BaseService<ReserchProjectList> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");


    @Autowired
    private ReserchProjectListDao awardSituationTableDao;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Override
    protected BaseDao<ReserchProjectList> getDao() {
        return awardSituationTableDao;
    }




    /**
     * 查询数据
     * @param processId
     * @return
     */
    public Object getAwardDeptSelectJsons(Long processId) {
        List<ReserchProjectList> workloadInfos = awardSituationTableDao.getDataByProcessId(processId);
        if (workloadInfos .size()>0) {
            for (ReserchProjectList workloadInfo : workloadInfos) {
                if (workloadInfo.getCxProcessId()!=null){
                    InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(workloadInfo.getCxProcessId());
                    workloadInfo.setProjectName(innovativeInfo.getProjectname());
                    workloadInfo.setBudgetcoding(innovativeInfo.getBudgetcoding());
                }
            }
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public List<HashMap<String,Object>> getSelect(Long processId){
        List<HashMap<String, Object>> List = new ArrayList<HashMap<String, Object>>();
        List<String> list = awardSituationTableDao.queryWorkLoadData(processId);
        if (list.size()>0){
            for (String s : list) {
                HashMap<String, Object> hashMap = new HashMap<String, Object>();
                hashMap.put("id",s);
                hashMap.put("name",s);
                List.add(hashMap);
            }
        }
        return List;
    }


    public void addAwardSituation(Long processId, String value) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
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
                        String cxProcessId =  values.get("cxProcessId").toString();
                        String projectName =  values.get("projectName").toString();
                        String budgetcoding =  values.get("budgetcoding").toString();
                        String createUnit =  values.get("createUnit").toString();
                        String listOutIn =  (String)values.get("listOutIn");
                        String approvalTime =  values.get("approvalTime").toString();
                        String createUnitId =  values.get("createUnitId").toString();
                        String projectRealFinishTime =  values.get("projectRealFinishTime").toString();
                        String fileLinkIdSB =  values.get("fileLinkIdSB").toString();
                        String fileLinkIdLX =  values.get("fileLinkIdLX").toString();
                        String fileLinkIdJX =  values.get("fileLinkIdJX").toString();
                        ReserchProjectList reserchProjectList = new ReserchProjectList();
                        if (StringUtils.isNotEmpty(cxProcessId)){
                            //创新项目添加的
                            reserchProjectList.setCxProcessId(Long.valueOf(cxProcessId));
                            reserchProjectList.setProcessId(processId);
                            if (StringUtils.isNotEmpty(createUnitId)){
                                reserchProjectList.setCreateUnitId(createUnitId);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(createUnit)){
                                reserchProjectList.setCreateUnit(createUnit);
                                flag=true;
                            }
                        }else {
                            //手动填写的
                            reserchProjectList.setProcessId(processId);
                            if (StringUtils.isNotEmpty(createUnitId)){
                                reserchProjectList.setCreateUnitId(createUnitId);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(createUnit)){
                                reserchProjectList.setCreateUnit(createUnit);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(projectName)){
                                reserchProjectList.setProjectName(projectName);
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(budgetcoding)){
                                reserchProjectList.setBudgetcoding(budgetcoding);
                                flag=true;
                            }

                        }
                        try {
                            if (StringUtils.isNotEmpty(projectRealFinishTime)){
                                reserchProjectList.setProjectRealFinishTime(sdf.parse(projectRealFinishTime));
                                flag=true;
                            }
                            if (StringUtils.isNotEmpty(approvalTime)){
                                reserchProjectList.setApprovalTime(sdf.parse(approvalTime));
                                flag=true;
                            }
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                        if (StringUtils.isNotEmpty(listOutIn)){
                            reserchProjectList.setListOutIn(listOutIn);
                            flag=true;
                        }
                        reserchProjectList.setFileLinkIdSB(fileLinkIdSB);
                        reserchProjectList.setFileLinkIdLX(fileLinkIdLX);
                        reserchProjectList.setFileLinkIdJX(fileLinkIdJX);
                        flag=true;
                        if (flag){
                            awardSituationTableDao.save(reserchProjectList);
                        }

                    }
                }
            }
        }


    }






}
