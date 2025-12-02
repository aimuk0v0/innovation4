package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

/**
 * 组织创新项目组件服务
 */
@Service
@Transactional
public class OrgInnovateTableService extends BaseService<Serializable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");

    @Autowired
    private LastAchieveScienceListDao lastAchieveScienceListDao;

    @Autowired
    private LastYearScienceSituationDao lastYearScienceSituationDao;

    @Autowired
    private OrganizationProjectMessageDao organizationProjectMessageDao;

    @Autowired
    private OrgPatentListDao orgPatentListDao;

    @Autowired
    private ProjectPeopleTableDao projectPeopleTableDao;

    @Autowired
    private ProvinceTaskListDao provinceTaskListDao;

    @Autowired
    private ScienceContactTableDao scienceContactTableDao;


    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }


    /**
     * 查询数据
     * 本单位上年科技创新专人专岗设置情况
     * @param processId
     * @return
     */
    public Object getLastYearScienceSituationJsons(Long processId) {
        List<LastYearScienceSituation> workloadInfos = lastYearScienceSituationDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 本单位上年科技创新专人专岗设置情况
     * @param processId
     
     * @param value
     */
    public void addLastYearScienceSituation(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    lastYearScienceSituationDao.deleteOldData(processId);
                    if (StringUtils.contains(value, "postName")){
                        for (Map<String, Object> values : valueList) {
                            LastYearScienceSituation lastYearScienceSituation = new LastYearScienceSituation();
                            Object postName = values.get("postName");
                            Object postPrincipalName = values.get("postPrincipalName");
                            Object positionName = values.get("positionName");
                            Object duty = values.get("duty");
                            if (!"".equals(postName)){
                                lastYearScienceSituation.setPostName(postName.toString());
                                flag=true;
                            }
                            if (!"".equals(positionName)){
                                lastYearScienceSituation.setPositionName(positionName.toString());
                                flag=true;
                            }
                            if (!"".equals(postPrincipalName)){
                                lastYearScienceSituation.setPostPrincipalName(postPrincipalName.toString());
                                flag=true;
                            }
                            if (!"".equals(duty)){
                                lastYearScienceSituation.setDuty(duty.toString());
                                flag=true;
                            }
                            lastYearScienceSituation.setProcessId(processId);
                            if(flag){
                                lastYearScienceSituationDao.save(lastYearScienceSituation);
                            }

                        }
                    }

                }
            }
        }


    }



    /**
     * 查询数据
     * 项目信息
     * @param processId
     * @return
     */
    public Object getOrganizationProjectMessageJsons(Long processId) {
        List<OrganizationProjectMessage> workloadInfos = organizationProjectMessageDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 项目信息
     * @param processId
     
     * @param value
     */
    public void addOrganizationProjectMessage(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    organizationProjectMessageDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        OrganizationProjectMessage lastYearScienceSituation = new OrganizationProjectMessage();
                        Object projectName = values.get("projectName");
                        Object projectType = values.get("projectType");
                        Object isZbCreate = values.get("isZbCreate");
                        Object chooseProject = values.get("chooseProject");
                        Object projectRelTime = values.get("projectRelTime");
                        Object lastYearRealCost = values.get("lastYearRealCost");
                        Object cxProcessId = values.get("cxProcessId");
                        String fileLinkIdSB =  values.get("fileLinkIdSB").toString();
                        String fileLinkIdLX =  values.get("fileLinkIdLX").toString();
                        String fileLinkIdJX =  values.get("fileLinkIdJX").toString();
                        if (!"".equals(projectName)){
                            lastYearScienceSituation.setProjectName(projectName.toString());
                            flag=true;
                        }
                        if (!"".equals(isZbCreate)){
                            lastYearScienceSituation.setIsZbCreate(isZbCreate.toString());
                            flag=true;
                        }
                        if (!"".equals(projectType)){
                            lastYearScienceSituation.setProjectType(projectType.toString());
                            flag=true;
                        }
                        if (!"".equals(chooseProject)){
                            lastYearScienceSituation.setChooseProject(chooseProject.toString());
                            flag=true;
                        }
                        if (!"".equals(cxProcessId)){
                            lastYearScienceSituation.setCxProcessId(Long.valueOf(cxProcessId.toString()));
                            flag=true;
                        }
                        if (!"".equals(lastYearRealCost) && lastYearRealCost!=null){
                            BigDecimal bigDecimal = new BigDecimal(lastYearRealCost.toString());
                            lastYearScienceSituation.setLastYearRealCost(bigDecimal);
                            flag=true;
                        }

                        if (!"".equals(projectRelTime) && projectRelTime!=null){
                            try {
                                lastYearScienceSituation.setProjectRelTime(sdfNew.parse(projectRelTime.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                        lastYearScienceSituation.setProcessId(processId);
                        lastYearScienceSituation.setFileLinkIdSB(fileLinkIdSB);
                        lastYearScienceSituation.setFileLinkIdLX(fileLinkIdLX);
                        lastYearScienceSituation.setFileLinkIdJX(fileLinkIdJX);
                        if (flag){
                            organizationProjectMessageDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }
    }


    /**
     * 查询数据
     * 本单位上年省部级课题清单：
     * @param processId
     * @return
     */
    public Object getProvinceTaskListJsons(Long processId) {
        List<ProvinceTaskList> workloadInfos = provinceTaskListDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 本单位上年省部级课题清单：
     * @param processId
     
     * @param value
     */
    public void addProvinceTaskList(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    provinceTaskListDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        ProvinceTaskList lastYearScienceSituation = new ProvinceTaskList();
                        Object taskName = values.get("taskName");
                        Object createTime = values.get("createTime");
                        Object taskType = values.get("taskType");
                        Object taskDept = values.get("taskDept");
                        if (!"".equals(taskName)){
                            lastYearScienceSituation.setTaskName(taskName.toString());
                            flag=true;
                        }
                        if (!"".equals(taskType)){
                            lastYearScienceSituation.setTaskType(taskType.toString());
                            flag=true;
                        }
                        if (!"".equals(taskDept)){
                            lastYearScienceSituation.setTaskDept(taskDept.toString());
                            flag=true;
                        }

                        if (!"".equals(createTime)){
                            try {
                                lastYearScienceSituation.setCreateTime(sdfNew.parse(createTime.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }

                        lastYearScienceSituation.setProcessId(processId);
                        if (flag){
                            provinceTaskListDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }


    }


    /**
     * 查询数据
     * 合同信息：
     * @param processId
     * @return
     */
    public List<ScienceContactTable> getScienceContactTableJsons(Long processId) {
        List<ScienceContactTable> workloadInfos = scienceContactTableDao.getDataByProcessId(processId);
        return workloadInfos;
    }

    /**
     * 合同信息：
     * @param processId

     * @param value
     */
    public void addScienceContactTable(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    scienceContactTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        ScienceContactTable lastYearScienceSituation = new ScienceContactTable();
                        Object contractId = values.get("contractId");
                        Object fileLinkId = values.get("fileLinkId");
                        Object recordFinish = values.get("recordFinish");
                        if (!"".equals(contractId)){
                            lastYearScienceSituation.setContractId(contractId.toString());
                            flag=true;
                        }
                        if (!"".equals(recordFinish)){
                            lastYearScienceSituation.setRecordFinish(recordFinish.toString());
                            flag=true;
                        }
                        lastYearScienceSituation.setFileLinkId(fileLinkId.toString());
                        lastYearScienceSituation.setProcessId(processId);
                        if (flag){
                            scienceContactTableDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }


    }



    /**
     * 查询数据
     * *专利清单：
     * @param processId
     * @return
     */
    public Object getOrgPatentListJsons(Long processId) {
        List<OrgPatentList> workloadInfos = orgPatentListDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * *专利清单：
     * @param processId

     * @param value
     */
    public void addOrgPatentListTable(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    orgPatentListDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        OrgPatentList lastYearScienceSituation = new OrgPatentList();
                        Object applyNumber = values.get("applyNumber");
                        Object title= values.get("title");
                        Object patentApplyTime = values.get("patentApplyTime");
                        Object applyPeople = values.get("applyPeople");
                        Object patentType = values.get("patentType");
                        Object inventor = values.get("inventor");
                        Object grantDate = values.get("grantDate");
                        Object lawStatus = values.get("lawStatus");
                        Object firstStaff = values.get("firstStaff");
                        Object firstStaffDept = values.get("firstStaffDept");
                        Object provinceName = values.get("provinceName");
                        Object applyWay = values.get("applyWay");
                        if (!"".equals(applyNumber)){
                            lastYearScienceSituation.setApplyNumber(applyNumber.toString());
                            flag=true;
                        }
                        if (!"".equals(title)){
                            lastYearScienceSituation.setTitle(title.toString());
                            flag=true;
                        }
                        if (!"".equals(applyPeople)){
                            lastYearScienceSituation.setApplyPeople(applyPeople.toString());
                            flag=true;
                        }
                        if (!"".equals(patentType)){
                            lastYearScienceSituation.setPatentType(patentType.toString());
                            flag=true;
                        }
                        if (!"".equals(inventor)){
                            lastYearScienceSituation.setInventor(inventor.toString());
                            flag=true;
                        }
                        if (!"".equals(lawStatus)){
                            lastYearScienceSituation.setLawStatus(lawStatus.toString());
                            flag=true;
                        }
                        if (!"".equals(firstStaff)){
                            lastYearScienceSituation.setFirstStaff(firstStaff.toString());
                            flag=true;
                        }
                        if (!"".equals(firstStaffDept)){
                            lastYearScienceSituation.setFirstStaffDept(firstStaffDept.toString());
                            flag=true;
                        }
                        if (!"".equals(provinceName)){
                            lastYearScienceSituation.setProvinceName(provinceName.toString());
                            flag=true;
                        }
                        if (!"".equals(applyWay)){
                            lastYearScienceSituation.setApplyWay(applyWay.toString());
                            flag=true;
                        }

                        if (!"".equals(patentApplyTime)){
                            try {
                                lastYearScienceSituation.setPatentApplyTime(sdfNew.parse(patentApplyTime.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                        if (!"".equals(grantDate)){
                            try {
                                lastYearScienceSituation.setGrantDate(sdfNew.parse(grantDate.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }

                        lastYearScienceSituation.setProcessId(processId);
                        if (flag){
                            orgPatentListDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }
    }


    /**
     * 查询数据
     * 本单位上年获得国
     *
     *  本单位上年科技成果产出清单及得分：
     * @param processId
     * @return
     */
    public Object getSLastAchieveScienceListJsons(Long processId) {
        List<LastAchieveScienceList> workloadInfos = lastAchieveScienceListDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 本单位上年获得国
     *
     *  本单位上年科技成果产出清单及得分：
     * @param processId

     * @param value
     */
    public void addLastAchieveScienceList(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    lastAchieveScienceListDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        LastAchieveScienceList lastYearScienceSituation = new LastAchieveScienceList();
                        Object achieveBig = values.get("achieveBig");
                        Object achieveSmall = values.get("achieveSmall");
                        Object achieveName = values.get("achieveName");
                        Object achieveScore = values.get("achieveScore");
                        if (!"".equals(achieveBig)){
                            lastYearScienceSituation.setAchieveBig(achieveBig.toString());
                            flag=true;
                        }
                        if (!"".equals(achieveSmall)){
                            lastYearScienceSituation.setAchieveSmall(achieveSmall.toString());
                            flag=true;
                        }
                        if (!"".equals(achieveName)){
                            lastYearScienceSituation.setAchieveName(achieveName.toString());
                            flag=true;
                        }
                        if (!"".equals(achieveScore)){
                            lastYearScienceSituation.setAchieveScore(achieveScore.toString());
                            flag=true;
                        }

                        lastYearScienceSituation.setProcessId(processId);
                        if (flag){
                            lastAchieveScienceListDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }


    }



    /**
     * 查询数据
     * 本单位上年获得国
     *
     *  项目人员信息：
     * @param processId
     * @return
     */
    public Object getSProjectPeopleTableJsons(Long processId) {
        List<ProjectPeopleTable> workloadInfos = projectPeopleTableDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    /**
     * 本单位上年获得国
     *
     *  项目人员信息：
     * @param processId

     * @param value
     */
    public void addProjectPeopleTable(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    projectPeopleTableDao.deleteOldData(processId);
                    for (Map<String, Object> values : valueList) {
                        ProjectPeopleTable lastYearScienceSituation = new ProjectPeopleTable();
                        Object staffDate = values.get("staffDate");
                        Object staffAccount = values.get("staffAccount");
                        Object staffSex = values.get("staffSex");
                        Object staffPost = values.get("staffPost");
                        Object marks = values.get("marks");
                        if (!"".equals(staffDate)){
                            try {
                                lastYearScienceSituation.setStaffDate(sdfNew.parse(staffDate.toString()));
                                flag=true;
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                        if (!"".equals(staffAccount)){
                            lastYearScienceSituation.setStaffAccount(staffAccount.toString());
                            flag=true;
                        }
                        if (!"".equals(staffSex)){
                            lastYearScienceSituation.setStaffSex(staffSex.toString());
                            flag=true;
                        }
                        if (!"".equals(staffPost)){
                            lastYearScienceSituation.setStaffPost(staffPost.toString());
                            flag=true;
                        }
                        if (!"".equals(marks)){
                            lastYearScienceSituation.setMarks(marks.toString());
                            flag=true;
                        }

                        lastYearScienceSituation.setProcessId(processId);
                        if (flag){
                            projectPeopleTableDao.save(lastYearScienceSituation);
                        }

                    }
                }
            }
        }


    }
}
