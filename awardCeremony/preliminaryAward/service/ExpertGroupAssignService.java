package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service;

import com.adobe.xfa.Obj;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.AwardFormalDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.ExpertGroupAssignDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import com.ultra.uflow.module.file.model.ProcessAttach;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:专家组长汇总查询
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ExpertGroupAssignService extends BaseService<ExpertGroupAssign> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");


    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormalCollectDao formalCollectDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private EligibilityReviewSituationDao eligibilityReviewSituationDao;
    @Autowired
    private ExpertGroupAssignDao expertGroupAssignDao;
    @Autowired
    private AwardFormalDao awardFormalDao;
    @Autowired
    private AwardDeclarePersonDao awardDeclarePersonDao;

    @Autowired
    private ReserchProjectListDao reserchProjectListDao;
    @Autowired
    private ProjectFinishTableDao projectFinishTableDao;
    @Autowired
    private ReserchProjectCostDao reserchProjectCostDao;
    @Autowired
    private AchieveOutputDao achieveOutputDao;
    @Autowired
    private ScienceProjectRateListDao scienceProjectRateListDao;
    @Autowired
    private AwardTaskActionDao awardTaskActionDao;
    @Autowired
    private TaskCheckTableDao taskCheckTableDao;
    @Autowired
    private ScienceAwardSituationTableDao scienceAwardSituationTableDao;
    @Autowired
    private LastYearScienceSituationDao lastYearScienceSituationDao;
    @Autowired
    private OrganizationProjectMessageDao organizationProjectMessageDao;
    @Autowired
    private ProvinceTaskListDao provinceTaskListDao;
    @Autowired
    private ScienceContactTableDao scienceContactTableDao;
    @Autowired
    private OrgPatentListDao orgPatentListDao;
    @Autowired
    private AwardSituationTableDao awardSituationTableDao;
    @Autowired
    private LastAchieveScienceListDao lastAchieveScienceListDao;
    @Autowired
    private AchieveApplyListFontDao achieveApplyListFontDao;
    @Autowired
    private ProjectPeopleTableDao projectPeopleTableDao;
    @Autowired
    private AwardDataCompareTableDao awardDataCompareTableDao;
    @Autowired
    private PatentApplicationMaterialDao patentApplicationMaterialDao;
    @Autowired
    private PatentApplicationMaterialSFDao patentApplicationMaterialSFDao;
    @Autowired
    private PatentApplicationMaterialDSDao patentApplicationMaterialDSDao;
    @Autowired
    private OutbeneFitslistTableDao outbeneFitslistTableDao;
    @Autowired
    private PatentInventorTableDao patentInventorTableDao;
    @Autowired
    private FormalInterfaceService formalInterfaceService;
    @Autowired
    private ProcessAttachDao processAttachDao;
    @Autowired
    private AwardDeptSelectDao awardDeptSelectDao;
    @Autowired
    private ExpertReviewCollectService expertReviewCollectService;
    @Override
    protected BaseDao<ExpertGroupAssign> getDao() {
        return expertGroupAssignDao;
    }

    /**
     * 生产评奖初评流程
     * @param processKey
     * @return
     */
    public String nextSerial(String processKey) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("CP-");
        nextSerial.append(dateFormat.format(new Date()));
        nextSerial.append("-");

        String sixNumber="";
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo("评奖初评流程",processKey);
        if (newProcessInfo == null){
            sixNumber="000001";
        }else {
            String key = newProcessInfo.getKey();
            sixNumber = key.substring(key.length() - 6);
            sixNumber = String.valueOf(Integer.parseInt(sixNumber)+1);

            int prefixLength = 6 - sixNumber.length();
            if (prefixLength > 0) {
                for (int i = 0; i < prefixLength; i++) {
                    nextSerial.append("0");
                }
            }
        }
        nextSerial.append(sixNumber);
        logger.info("自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }

    /**
     * 创建专家分配任务编号
     * @param processKey
     * @param
     * @return
     */
    public String createDistributeKey(String processKey,int i) {
        int lastIndex = processKey.lastIndexOf('-');
        String firstPart = processKey.substring(0, lastIndex);
        String secondPart = processKey.substring(lastIndex + 1);

        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(firstPart);
        nextSerial.append("-"+i+"-");
        nextSerial.append(secondPart);

        return nextSerial.toString();
    }

    /**
     * 次方向组长任务编号
     * @param
     * @param
     * @return
     */
    public String createDistributeKeyNext() {
        String one="";
        StringBuilder nextSerial = new StringBuilder();
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo("1","主方向专家组长科学技术进步奖初评流程','专家组长优秀专利初评流程','专家组长创新组织奖初评流程");
        if (newProcessInfo == null){

        }else {
            String key = newProcessInfo.getKey();
            String first = key.substring(0,12);
            String two = key.substring(12,13);
            String three = key.substring(13,20);
            one = String.valueOf(Integer.parseInt(two)+1);
            nextSerial.append(first);
            nextSerial.append(one);
            nextSerial.append(three);
        }
        return nextSerial.toString();
    }

    /**
     * 创建专家审查流程
     * @param processKey
     * @param
     * @return
     */
    public String createExpertReviewKey(String processKey,String processName) {
        StringBuilder nextSerial = new StringBuilder();
        String ThreeNumber="";
        nextSerial.append(processKey);
        nextSerial.append("-");
        ProcessInfo newProcessInfo = awardFormalDao.findProcessInfoin(processName,processKey);
        if (newProcessInfo == null){
            ThreeNumber="001";
        }else {
            String key = newProcessInfo.getKey();
            ThreeNumber = key.substring(key.length() - 3);
            ThreeNumber =  String.format("%03d", Integer.valueOf(ThreeNumber) + 1);
        }
        nextSerial.append(ThreeNumber);
        return nextSerial.toString();
    }

    /**
     * 专家打分流程编号
     * @param processKey
     * @param
     * @return
     */
    public String createExpertReviewDetailKey(String processKey,int i) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(processKey);
        nextSerial.append("-"+i+"");
        return nextSerial.toString();
    }



    public  List<ExpertGroupAssign>  getExpertGroupAssignData(Long processId,String main) {
        List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,main);
        return workloadInfos;
    }

    public Object getData(Long processId) {
        List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,null);
        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        if (workloadInfos != null) {
            for (ExpertGroupAssign workloadInfo : workloadInfos) {
                HashMap<String, Object> map = new HashMap<String, Object>();
                map.put("id",workloadInfo.getId_().toString());
                map.put("awardProcessIdSon",workloadInfo.getAwardProcessIdSon());
                ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                map.put("processKey",processInfo.getKey());
                Object declareProjectName = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareProjectName");
                Object dominicalDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "dominicalDirection");
                Object subalternDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "subalternDirection");
                map.put("declareProjectName",declareProjectName != null ? declareProjectName.toString() : null);
                map.put("dominicalDirection",dominicalDirection != null ? dominicalDirection.toString() : null);
                map.put("subalternDirection",subalternDirection != null? subalternDirection.toString() : null);
                map.put("applicationArea", workloadInfo.getApplicationArea());
                map.put("subArea",workloadInfo.getSubArea());
                map.put("title",processInfo.getTitle());
                list.add(map);
            }
            String s = JSON.toJSONString(list);
            return s;
        }
        return null;
    }

    public Object getData(Long processId,String type) {
        if (StringUtils.isBlank(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,null);
            ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id",workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon",workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey",processInfo.getKey());
                    map.put("newProcessId",workloadInfo.getNewProcessId());
                    map.put("avgScore",workloadInfo.getAvgScore());
                    map.put("expertStatus",workloadInfo.getExpertReviewStatus());
                    map.put("isAward",workloadInfo.getIsAward());
                    map.put("awardName",workloadInfo.getAwardName());
                    map.put("awardReason",workloadInfo.getAwardReason());
                    List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(workloadInfo.getNewProcessId()));
                    if (pointData!=null){
                        for (HashMap<String, Object> pointDatum : pointData) {
                            String pProcessId = pointDatum.get("P_PROCESS_ID")+"";
                            String countersignStatus = pointDatum.get("COUNTERSIGN_STATUS")+"";
                            ProcessInfo processInfo1 = processService.get(Long.valueOf(pProcessId));
                            if (StringUtils.isEmpty(processInfo1.getTaskName()) || processInfo1.getTaskId()==-1 ){
                                map.put("expertStatus","已完成");
                            }else{
                                map.put("expertStatus","评审中");
                                break;
                            }
                            //会签
                            if ("处理中".equals(countersignStatus)){
                                map.put("expertStatus","评审中");
                                break;
                            }
                        }
                    }

                    list.add(map);
                }
                String s = JSON.toJSONString(list);
                return s;
            }
        }else {
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,type);
            ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id",workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon",workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey",processInfo.getKey());
                    map.put("newProcessId",workloadInfo.getNewProcessId());
                    map.put("avgScore",workloadInfo.getAvgScore());
                    map.put("expertStatus",workloadInfo.getExpertReviewStatus());
                    map.put("isAward",workloadInfo.getIsAward());
                    map.put("awardName",workloadInfo.getAwardName());
                    map.put("awardReason",workloadInfo.getAwardReason());
                    List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(workloadInfo.getNewProcessId()));
                    if (pointData!=null){
                        for (HashMap<String, Object> pointDatum : pointData) {
                            String pProcessId = pointDatum.get("P_PROCESS_ID")+"";
                            String countersignStatus = pointDatum.get("COUNTERSIGN_STATUS")+"";
                            ProcessInfo processInfo1 = processService.get(Long.valueOf(pProcessId));
                            if (StringUtils.isEmpty(processInfo1.getTaskName()) || processInfo1.getTaskId()==-1){
                                map.put("expertStatus","已完成");
                            }else{
                                map.put("expertStatus","评审中");
                            }
                            if ("处理中".equals(countersignStatus)){
                                map.put("expertStatus","评审中");
                            }

                        }
                    }
                    list.add(map);
                }
                String s = JSON.toJSONString(list);
                return s;
            }
        }



        return null;
    }

    public void saveMaterial(Long processId, String value) {
        boolean datas = StringUtils.contains(value, "values");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("values");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    for (Map<String, Object> values : valueList) {

                        Object dominicalDirection = values.get("dominicalDirection");
                        Object subalternDirection = values.get("subalternDirection");
                        Object awardProcessIdSon = values.get("awardProcessIdSon");
                        Object applicationArea = values.get("applicationArea");
                        Object subArea = values.get("subArea");
                        String id = (String) values.get("id");
                        ExpertGroupAssign expertGroupAssign = this.get(Long.valueOf(id));
                        if (expertGroupAssign!=null){
                            if (!"".equals(applicationArea)){
                                expertGroupAssign.setApplicationArea(applicationArea.toString());
                            }
                            if (!"".equals(subArea)) {
                                expertGroupAssign.setSubArea(subArea.toString());

                            }
                            this.update(expertGroupAssign);
                        }

                    }
                }
            }
        }
    }

    //专家组长核准保存
    public void saveApprove(Long processId, String value) {
        boolean datas = StringUtils.contains(value, "values");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("values");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    for (Map<String, Object> values : valueList) {

                        Object isAward = values.get("isAward");
                        Object awardName = values.get("awardName");
                        Object awardReason = values.get("awardReason");
                        String id = (String) values.get("id");
                        ExpertGroupAssign expertGroupAssign = this.get(Long.valueOf(id));
                        if (expertGroupAssign!=null){
                            if (!"".equals(isAward)){
                                expertGroupAssign.setIsAward(isAward.toString());
                            }
                            if (!"".equals(awardName)) {
                                expertGroupAssign.setAwardName(awardName.toString());
                            }
                            if (!"".equals(awardReason)) {
                                expertGroupAssign.setAwardReason(awardReason.toString());
                            }
                            this.update(expertGroupAssign);
                        }

                    }
                }
            }
        }
    }



    public List<ExpertGroupAssign> getDataByCondition(String  expertCode,String domain,String year,String type) {
        return expertGroupAssignDao.getDataByCondition(expertCode, domain,year,type);
    }

    public List<AwardsExpert> getAwardsExpert(String  year, String type, String domain) {
        return expertGroupAssignDao.getAwardsExpert(year, type,domain);
    }

    public void syncData(Long newProcessId,Long oldProcessId){
                logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
                //本单位上年科技创新专人专岗设置情况
                List<LastYearScienceSituation> data1 = lastYearScienceSituationDao.getDataByProcessId(oldProcessId);
                if (data1.size() > 0) {
                    for (LastYearScienceSituation lastYearScienceSituationOld : data1) {
                        LastYearScienceSituation lastYearScienceSituationNew = new LastYearScienceSituation();
                        BeanUtils.copyProperties(lastYearScienceSituationOld, lastYearScienceSituationNew);
                        lastYearScienceSituationNew.setId_(null);
                        lastYearScienceSituationNew.setProcessId(newProcessId);
                        lastYearScienceSituationDao.save(lastYearScienceSituationNew);
                    }
                }
                //项目信息
                List<OrganizationProjectMessage> data2 = organizationProjectMessageDao.getDataByProcessId(oldProcessId);
                if (data2.size() > 0) {
                    for (OrganizationProjectMessage organizationProjectMessageOld : data2) {
                        OrganizationProjectMessage organizationProjectMessageNew = new OrganizationProjectMessage();
                        BeanUtils.copyProperties(organizationProjectMessageOld, organizationProjectMessageNew);
                        organizationProjectMessageNew.setId_(null);
                        organizationProjectMessageNew.setProcessId(newProcessId);
                        organizationProjectMessageDao.save(organizationProjectMessageNew);
                    }
                }
                //本单位上年省部级课题清单
                List<ProvinceTaskList> data3 = provinceTaskListDao.getDataByProcessId(oldProcessId);
                if (data3.size() > 0) {
                    for (ProvinceTaskList provinceTaskListOld : data3) {
                        ProvinceTaskList provinceTaskListNew = new ProvinceTaskList();
                        BeanUtils.copyProperties(provinceTaskListOld, provinceTaskListNew);
                        provinceTaskListNew.setId_(null);
                        provinceTaskListNew.setProcessId(newProcessId);
                        provinceTaskListDao.save(provinceTaskListNew);
                    }
                }
                //合同信息
                List<ScienceContactTable> data4 = scienceContactTableDao.getDataByProcessId(oldProcessId);
                if (data4.size() > 0) {
                    for (ScienceContactTable scienceContactTableOld : data4) {
                        ScienceContactTable scienceContactTableNew = new ScienceContactTable();
                        BeanUtils.copyProperties(scienceContactTableOld, scienceContactTableNew);
                        scienceContactTableNew.setId_(null);
                        scienceContactTableNew.setProcessId(newProcessId);
                        scienceContactTableDao.save(scienceContactTableNew);
                    }
                }
                //专利清单
                List<OrgPatentList> data5 = orgPatentListDao.getDataByProcessId(oldProcessId);
                if (data5.size() > 0) {
                    for (OrgPatentList orgPatentListOld : data5) {
                        OrgPatentList orgPatentListNew = new OrgPatentList();
                        BeanUtils.copyProperties(orgPatentListOld, orgPatentListNew);
                        orgPatentListNew.setId_(null);
                        orgPatentListNew.setProcessId(newProcessId);
                        orgPatentListDao.save(orgPatentListNew);
                    }
                }
                // 本单位上年获得国家及省部级奖项的情况
                List<AwardSituationTable> data6 = awardSituationTableDao.getDataByProcessId(oldProcessId, "2");
                if (data6.size() > 0) {
                    for (AwardSituationTable awardSituationTableOld : data6) {
                        AwardSituationTable awardSituationTableNew = new AwardSituationTable();
                        BeanUtils.copyProperties(awardSituationTableOld, awardSituationTableNew);
                        awardSituationTableNew.setId_(null);
                        awardSituationTableNew.setProcessId(newProcessId);
                        awardSituationTableDao.save(awardSituationTableNew);
                    }
                }
                //本单位上年获得公司奖项的情况
                List<AwardSituationTable> data7 = awardSituationTableDao.getDataByProcessId(oldProcessId, "3");
                if (data7.size() > 0) {
                    for (AwardSituationTable awardSituationTableOld : data7) {
                        AwardSituationTable awardSituationTableNew = new AwardSituationTable();
                        BeanUtils.copyProperties(awardSituationTableOld, awardSituationTableNew);
                        awardSituationTableNew.setId_(null);
                        awardSituationTableNew.setProcessId(newProcessId);
                        awardSituationTableDao.save(awardSituationTableNew);
                    }
                }
                //本单位上年科技成果产出清单及得分
                List<LastAchieveScienceList> data8 = lastAchieveScienceListDao.getDataByProcessId(oldProcessId);
                if (data8.size() > 0) {
                    for (LastAchieveScienceList lastAchieveScienceListOld : data8) {
                        LastAchieveScienceList lastAchieveScienceListNew = new LastAchieveScienceList();
                        BeanUtils.copyProperties(lastAchieveScienceListOld, lastAchieveScienceListNew);
                        lastAchieveScienceListNew.setId_(null);
                        lastAchieveScienceListNew.setProcessId(newProcessId);
                        lastAchieveScienceListDao.save(lastAchieveScienceListNew);
                    }
                }
                //成果应用
                List<AchieveApplyListFontTable> data9 = achieveApplyListFontDao.getMaterialByProcessId(oldProcessId);
                if (data9.size() > 0) {
                    for (AchieveApplyListFontTable achieveApplyListFontTableOld : data9) {
                        AchieveApplyListFontTable achieveApplyListFontTableNew = new AchieveApplyListFontTable();
                        BeanUtils.copyProperties(achieveApplyListFontTableOld, achieveApplyListFontTableNew);
                        achieveApplyListFontTableNew.setId(null);
                        achieveApplyListFontTableNew.setProcessId(newProcessId);
                        achieveApplyListFontDao.save(achieveApplyListFontTableNew);
                    }
                }
                //项目人员信息
                List<ProjectPeopleTable> data10 = projectPeopleTableDao.getDataByProcessId(oldProcessId);
                if (data10.size() > 0) {
                    for (ProjectPeopleTable projectPeopleTableOld : data10) {
                        ProjectPeopleTable projectPeopleTableNew = new ProjectPeopleTable();
                        BeanUtils.copyProperties(projectPeopleTableOld, projectPeopleTableNew);
                        projectPeopleTableNew.setId_(null);
                        projectPeopleTableNew.setProcessId(newProcessId);
                        projectPeopleTableDao.save(projectPeopleTableNew);
                    }
                }
                //接口人审核数据
                List<TaskCheckTable> data11 = taskCheckTableDao.getTaskCheckTable(oldProcessId);
                if (data11.size() > 0) {
                    for (TaskCheckTable taskCheckTableOld : data11) {
                        TaskCheckTable taskCheckTableNew = new TaskCheckTable();
                        BeanUtils.copyProperties(taskCheckTableOld, taskCheckTableNew);
                        taskCheckTableNew.setId_(null);
                        taskCheckTableNew.setProcessId(newProcessId);
                        taskCheckTableDao.save(taskCheckTableNew);
                    }
                }
                //其他附件
                List<ProcessAttach> data12 = processAttachDao.getAttachByProcess2(oldProcessId);
                if (data12.size() > 0) {
                    for (ProcessAttach processAttachOld : data12) {
                        ProcessAttach processAttachNew = new ProcessAttach();
                        BeanUtils.copyProperties(processAttachOld, processAttachNew);
                        processAttachNew.setId(null);
                        processAttachNew.setProcessInfo(newProcessId);
                        processAttachDao.save(processAttachNew);
                    }
                }
                List<AwardTaskTable> data13 = awardTaskActionDao.getMaterialByProcessId(oldProcessId);
                if (data13.size() > 0) {
                    for (AwardTaskTable awardTaskTableOld : data13) {
                        AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                        BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                        awardTaskTableNew.setId(null);
                        awardTaskTableNew.setProcessId(newProcessId);
                        awardTaskActionDao.save(awardTaskTableNew);
                    }
                }
                logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
    }

    /**
     * 优秀专利奖
     * @param newProcessId
     * @param oldProcessId
     */
    public void syncDataFine(Long newProcessId,Long oldProcessId){
        logger.info("优秀专利奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
        //数据对比
        List<AwardDataCompareTable> data1 = awardDataCompareTableDao.getDataByProcessId(oldProcessId);
        if (data1.size() > 0) {
            for (AwardDataCompareTable awardDataCompareTableOld : data1) {
                AwardDataCompareTable awardDataCompareTableNew = new AwardDataCompareTable();
                BeanUtils.copyProperties(awardDataCompareTableOld, awardDataCompareTableNew);
                awardDataCompareTableNew.setId_(null);
                awardDataCompareTableNew.setProcessId(newProcessId);
                awardDataCompareTableDao.save(awardDataCompareTableNew);
            }
        }

        //专利获奖情况
        List<AwardSituationTable> data2 = awardSituationTableDao.getDataByProcessId(oldProcessId, "1");
        if (data2.size() > 0) {
            for (AwardSituationTable awardSituationTableOld : data2) {
                AwardSituationTable awardSituationTableNew = new AwardSituationTable();
                BeanUtils.copyProperties(awardSituationTableOld, awardSituationTableNew);
                awardSituationTableNew.setId_(null);
                awardSituationTableNew.setProcessId(newProcessId);
                awardSituationTableDao.save(awardSituationTableNew);
            }
        }
        //应用成果列表
        List<PatentApplicationMaterial> data3 = patentApplicationMaterialDao.getMaterialByProcessId(oldProcessId);
        if (data3.size() > 0) {
            for (PatentApplicationMaterial patentApplicationMaterialOld : data3) {
                PatentApplicationMaterial patentApplicationMaterialNew = new PatentApplicationMaterial();
                BeanUtils.copyProperties(patentApplicationMaterialOld, patentApplicationMaterialNew);
                patentApplicationMaterialNew.setId(null);
                patentApplicationMaterialNew.setProcessId(newProcessId);
                patentApplicationMaterialDao.save(patentApplicationMaterialNew);
            }
        }
        List<PatentApplicationMaterialDS> data4 = patentApplicationMaterialDSDao.getMaterialByProcessId(oldProcessId);
        if (data4.size() > 0) {
            for (PatentApplicationMaterialDS patentApplicationMaterialDSOld : data4) {
                PatentApplicationMaterialDS patentApplicationMaterialDSNew = new PatentApplicationMaterialDS();
                BeanUtils.copyProperties(patentApplicationMaterialDSOld, patentApplicationMaterialDSNew);
                patentApplicationMaterialDSNew.setId(null);
                patentApplicationMaterialDSNew.setProcessId(newProcessId);
                patentApplicationMaterialDSDao.save(patentApplicationMaterialDSNew);
            }
        }
        //研发项目费用
        List<ReserchProjectCost> data41 = reserchProjectCostDao.getDataByProcessId(oldProcessId,"2");
        if (data41.size() > 0) {
            for (ReserchProjectCost reserchProjectCostOld : data41) {
                ReserchProjectCost reserchProjectCostNew = new ReserchProjectCost();
                BeanUtils.copyProperties(reserchProjectCostOld, reserchProjectCostNew);
                reserchProjectCostNew.setId_(null);
                reserchProjectCostNew.setProcessId(newProcessId);
                reserchProjectCostDao.save(reserchProjectCostNew);
            }
        }
        List<PatentApplicationMaterialSF> data5 = patentApplicationMaterialSFDao.getMaterialByProcessId(oldProcessId);
        if (data5.size() > 0) {
            for (PatentApplicationMaterialSF patentApplicationMaterialSFOld : data5) {
                PatentApplicationMaterialSF patentApplicationMaterialSFNew = new PatentApplicationMaterialSF();
                BeanUtils.copyProperties(patentApplicationMaterialSFOld, patentApplicationMaterialSFNew);
                patentApplicationMaterialSFNew.setId(null);
                patentApplicationMaterialSFNew.setProcessId(newProcessId);
                patentApplicationMaterialSFDao.save(patentApplicationMaterialSFNew);
            }
        }
        //对外转化取得的经济收益一览表
        List<OutbeneFitslistTable> data6 = outbeneFitslistTableDao.getDataByProcessId(oldProcessId);
        if (data6.size() > 0) {
            for (OutbeneFitslistTable outbeneFitslistTableOld : data6) {
                OutbeneFitslistTable outbeneFitslistTableNew = new OutbeneFitslistTable();
                BeanUtils.copyProperties(outbeneFitslistTableOld, outbeneFitslistTableNew);
                outbeneFitslistTableNew.setId_(null);
                outbeneFitslistTableNew.setProcessId(newProcessId);
                outbeneFitslistTableDao.save(outbeneFitslistTableNew);
            }
        }
        //专利发明人
        List<PatentInventorTable> data7 = patentInventorTableDao.getDataByProcessId(oldProcessId);
        if (data7.size() > 0) {
            for (PatentInventorTable patentInventorTableOld : data7) {
                PatentInventorTable patentInventorTableNew = new PatentInventorTable();
                BeanUtils.copyProperties(patentInventorTableOld, patentInventorTableNew);
                patentInventorTableNew.setId_(null);
                patentInventorTableNew.setProcessId(newProcessId);
                patentInventorTableDao.save(patentInventorTableNew);
            }
        }
        //接口人审核数据
        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(oldProcessId);
        if (data8.size() > 0) {
            for (TaskCheckTable taskCheckTableOld : data8) {
                TaskCheckTable taskCheckTableNew = new TaskCheckTable();
                BeanUtils.copyProperties(taskCheckTableOld, taskCheckTableNew);
                taskCheckTableNew.setId_(null);
                taskCheckTableNew.setProcessId(newProcessId);
                taskCheckTableDao.save(taskCheckTableNew);
            }
        }
        //其他附件
        List<ProcessAttach> data9 = processAttachDao.getAttachByProcess2(oldProcessId);
        if (data9.size() > 0) {
            for (ProcessAttach processAttachOld : data9) {
                ProcessAttach processAttachNew = new ProcessAttach();
                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                processAttachNew.setId(null);
                processAttachNew.setProcessInfo(newProcessId);
                processAttachDao.save(processAttachNew);
            }
        }
        List<AwardTaskTable> data10 = awardTaskActionDao.getMaterialByProcessId(oldProcessId);
        if (data10.size() > 0) {
            for (AwardTaskTable awardTaskTableOld : data10) {
                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                awardTaskTableNew.setId(null);
                awardTaskTableNew.setProcessId(newProcessId);
                awardTaskActionDao.save(awardTaskTableNew);
            }
        }
        logger.info("优秀专利奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
    }

    /**
     * 科学
     * @param newProcessId
     * @param oldProcessId
     */
    public void syncDataScience(Long newProcessId,Long oldProcessId){
        logger.info("科学进步奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
        //申报单位
        List<AwardDeptSelect> data1 = awardDeptSelectDao.getDataByProcessId(oldProcessId);
        if (data1.size() > 0) {
            for (AwardDeptSelect awardDeptSelect : data1) {
                AwardDeptSelect awardDeptSelectNew = new AwardDeptSelect();
                BeanUtils.copyProperties(awardDeptSelect, awardDeptSelectNew);
                awardDeptSelectNew.setId_(null);
                awardDeptSelectNew.setProcessId(newProcessId);
                awardDeptSelectDao.save(awardDeptSelectNew);
            }
        }
        //研发项目清单
        List<ReserchProjectList> data2 = reserchProjectListDao.getDataByProcessId(oldProcessId);
        if (data2.size() > 0) {
            for (ReserchProjectList reserchProjectList : data2) {
                ReserchProjectList reserchProjectListNew = new ReserchProjectList();
                BeanUtils.copyProperties(reserchProjectList, reserchProjectListNew);
                reserchProjectListNew.setId_(null);
                reserchProjectListNew.setProcessId(newProcessId);
                reserchProjectListDao.save(reserchProjectListNew);
            }
        }
        //项目完成人
        List<ProjectFinishTable> data3 = projectFinishTableDao.getDataByProcessId(oldProcessId);
        if (data3.size() > 0) {
            for (ProjectFinishTable projectFinishTableOld : data3) {
                ProjectFinishTable projectFinishTableNew = new ProjectFinishTable();
                BeanUtils.copyProperties(projectFinishTableOld, projectFinishTableNew);
                projectFinishTableNew.setId_(null);
                projectFinishTableNew.setProcessId(newProcessId);
                projectFinishTableDao.save(projectFinishTableNew);
            }
        }
        //研发项目费用
        List<ReserchProjectCost> data4 = reserchProjectCostDao.getDataByProcessId(oldProcessId,"1");
        if (data4.size() > 0) {
            for (ReserchProjectCost reserchProjectCostOld : data4) {
                ReserchProjectCost reserchProjectCostNew = new ReserchProjectCost();
                BeanUtils.copyProperties(reserchProjectCostOld, reserchProjectCostNew);
                reserchProjectCostNew.setId_(null);
                reserchProjectCostNew.setProcessId(newProcessId);
                reserchProjectCostDao.save(reserchProjectCostNew);
            }
        }
        //成果产出
        List<AchieveOutput> data5 = achieveOutputDao.getDataByProcessId(oldProcessId);
        if (data5.size() > 0) {
            for (AchieveOutput achieveOutputOld : data5) {
                AchieveOutput achieveOutputNew = new AchieveOutput();
                BeanUtils.copyProperties(achieveOutputOld, achieveOutputNew);
                achieveOutputNew.setId_(null);
                achieveOutputNew.setProcessId(newProcessId);
                achieveOutputDao.save(achieveOutputNew);
            }
        }
        //成果应用范围清单
        List<ScienceProjectRateListTable> data6 = scienceProjectRateListDao.getMaterialByProcessId(oldProcessId);
        if (data6.size() > 0) {
            for (ScienceProjectRateListTable scienceProjectRateListTableOld : data6) {
                ScienceProjectRateListTable scienceProjectRateListTableNew = new ScienceProjectRateListTable();
                BeanUtils.copyProperties(scienceProjectRateListTableOld, scienceProjectRateListTableNew);
                scienceProjectRateListTableNew.setId(null);
                scienceProjectRateListTableNew.setProcessId(newProcessId);
                scienceProjectRateListDao.save(scienceProjectRateListTableNew);
            }
        }
        //附件信息
        List<AwardTaskTable> data7 = awardTaskActionDao.getMaterialByProcessId(oldProcessId);
        if (data7.size() > 0) {
            for (AwardTaskTable awardTaskTableOld : data7) {
                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                awardTaskTableNew.setId(null);
                awardTaskTableNew.setProcessId(newProcessId);
                awardTaskActionDao.save(awardTaskTableNew);
            }
        }
        //接口人审核数据
        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(oldProcessId);
        if (data8.size() > 0) {
            for (TaskCheckTable taskCheckTableOld : data8) {
                TaskCheckTable taskCheckTableNew = new TaskCheckTable();
                BeanUtils.copyProperties(taskCheckTableOld, taskCheckTableNew);
                taskCheckTableNew.setId_(null);
                taskCheckTableNew.setProcessId(newProcessId);
                taskCheckTableDao.save(taskCheckTableNew);
            }
        }
        //获奖情况
        List<ScienceAwardSituationTable> data9 = scienceAwardSituationTableDao.getDataByProcessId(oldProcessId);
        if (data9.size() > 0) {
            for (ScienceAwardSituationTable scienceAwardSituationTableOld : data9) {
                ScienceAwardSituationTable scienceAwardSituationTableNew = new ScienceAwardSituationTable();
                BeanUtils.copyProperties(scienceAwardSituationTableOld, scienceAwardSituationTableNew);
                scienceAwardSituationTableNew.setId_(null);
                scienceAwardSituationTableNew.setProcessId(newProcessId);
                scienceAwardSituationTableDao.save(scienceAwardSituationTableNew);
            }
        }
        //其他附件
        List<ProcessAttach> data10 = processAttachDao.getAttachByProcess2(oldProcessId);
        if (data10.size() > 0) {
            for (ProcessAttach processAttachOld : data10) {
                ProcessAttach processAttachNew = new ProcessAttach();
                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                processAttachNew.setId(null);
                processAttachNew.setProcessInfo(newProcessId);
                processAttachDao.save(processAttachNew);
            }
        }
        logger.info("科学进步奖-申报表单数据保存同步开始---->processId:" + oldProcessId);
    }

    public List<ExpertGroupAssign> getDataByAwardProcessIdSon(Long awardProcessId) {
        return expertGroupAssignDao.getDataByAwardProcessIdSon(awardProcessId);

    }

    public  List<ExpertGroupAssign> getDataByawardProcessId(Long awardProcessId) {
        return expertGroupAssignDao.getDataByawardProcessId(awardProcessId);

    }

    public HashMap<String, Object> createFormalCheck(String processId) throws NotLoginException {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<ExpertGroupAssign> tableAll = this.getDataByawardProcessId(Long.valueOf(processId.toString()));
        if (tableAll.size()>0){
            result.put("code","200");
            result.put("message","已经发起评奖初评");
            result.put("scProcessId",tableAll.get(0).getParentProcessId());
        }else {
            result.put("code","200");
            result.put("message","");
            result.put("scProcessId","");
        }
        return result;
    }

    public List<ExpertGroupAssign> getDataByCpProcessId(Long processInId,String type) {
        return expertGroupAssignDao.getDataByCpProcessId(processInId, null);
    }

}
