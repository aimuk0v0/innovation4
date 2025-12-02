package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service;

import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.AwardFormalDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.*;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.jbpm.impl.JbpmManager;
import com.ultra.uflow.module.file.dao.ProcessAttachDao;
import com.ultra.uflow.module.file.model.ProcessAttach;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * Description:形式审查流程
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardFormalService extends BaseService<Serializable> {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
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
    private FormalCollectService formalCollectService;
    @Autowired
    private AwardFormalDao awardFormalDao;
    @Autowired
    private FlowService flowService;
    @Autowired
    private AwardDeptSelectDao awardDeptSelectDao;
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
    private AuditSummaryService auditSummaryService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private JbpmManager jbpmManager;

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }


    public List<Map<String, Object>> queryAwardFormal(Long processId) {
        List<Map<String, Object>> list = awardFormalDao.queryAwardFormal(processId);
        return list;
    }

    public List<HashMap<String, Object>> awardFormalCreateQuery(String processId, String type) {
        if ("科学技术进步奖".equals(type)) {
            List<HashMap<String, Object>> data = awardFormalDao.queryScienceCollectTable(processId);
            if (data != null) {
                for (HashMap<String, Object> datum : data) {
                    String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
                    Staff staff = userCenterService.getStaff(person);
                    if (staff != null) {
                        datum.put("DEPT", staff.getUserOrgs());
                    }
                }
            }

            return data;
        }

        if ("优秀专利奖".equals(type)) {
            List<HashMap<String, Object>> data = awardFormalDao.queryPatentCollectTable(processId);
            if (data != null) {
                for (HashMap<String, Object> datum : data) {
                    String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
                    Staff staff = userCenterService.getStaff(person);
                    if (staff != null) {
                        datum.put("DEPT", staff.getUserOrgs());
                    }
                }
            }
            return data;
        }

        if ("创新组织奖".equals(type)) {
            List<HashMap<String, Object>> data = awardFormalDao.queryInnovateCollectTable(processId);
            if (data != null) {
                for (HashMap<String, Object> datum : data) {
                    String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
                    Staff staff = userCenterService.getStaff(person);
                    if (staff != null) {
                        datum.put("DEPT", staff.getUserOrgs());
                    }
                }
            }
            return data;
        }
        return null;
    }

    /**
     * 评奖流程形式审查发起
     *
     * @param processInfo 程形式审查
     * @param mapList1    程形式审查组件信息
     * @param mapList2    程形式审查组件信息
     * @param mapList3    程形式审查组件信息
     */
    public void createAwardFormalTask(ProcessInfo processInfo, List<Map> mapList1, List<Map> mapList2, List<Map> mapList3) throws NotLoginException {
        String parentKey = nextSerial(processInfo.getKey());
        processInfo.setKey(parentKey);
        //专家集合,通过该集合发起专家审查流程
        HashSet<String> expertsList = new HashSet<String>();
        //总的list集合(包含重复的专家)
        ArrayList<Map> mapsTotal = new ArrayList<Map>();
        mapsTotal.addAll(mapList1);
        mapsTotal.addAll(mapList2);
        mapsTotal.addAll(mapList3);

        //评奖主流程
        String awardPProcessId = mapsTotal.get(0).get("awardPProcessId").toString();
        //评奖流程明细
        String processId = mapsTotal.get(0).get("awardProcessId").toString();
        //评奖流程数据
        ProcessInfo awardProcessInfo = processService.get(Long.valueOf(processId));
        Long processInfoId = processInfo.getId();
        //先生成评奖形式审查流程
        Object awardTaskYear = formDataService.getProcessFieldValue(Long.valueOf(processId), "awardTaskYearText");
        Object taskEndTimeActual = formDataService.getProcessFieldValue(Long.valueOf(processId), "taskEndTime");
        Object awardTaskName = formDataService.getProcessFieldValue(Long.valueOf(processId), "awardTaskName");
        Date date = new Date();

        formDataService.setProcessFieldValue(processInfoId, "awardTaskYearText", awardTaskYear);
        formDataService.setProcessFieldValue(processInfoId, "taskEndTimeActual", sdf.format(taskEndTimeActual));
        formDataService.setProcessFieldValue(processInfoId, "awardTaskName", awardTaskName);
        formDataService.setProcessFieldValue(processInfoId, "reqUser", awardProcessInfo.getCreator());
        Staff staff = userCenterService.getStaff(awardProcessInfo.getCreator());
        formDataService.setProcessFieldValue(processInfoId, "reqDept", staff.getUserOrgs());
        formDataService.setProcessFieldValue(processInfoId, "reqPhone", staff.getMobilePhone());
        formDataService.setProcessFieldValue(processInfoId, "reqMail", staff.getEmail());
        formDataService.setProcessFieldValue(processInfoId, "headAuditSummary", "1");
        processInfo.setTitle(awardTaskYear + "年-评奖任务形式审查");
        logger.info("评奖形式审查流程发起流程ID" + processInfoId);
        logger.info("评奖形式审查流程结束----------------------------------------end");

        for (Map map : mapsTotal) {
            String expert = map.get("expert").toString();
            String[] expertList = expert.split(",");
            for (String expertCode : expertList) {
                expertsList.add(expertCode);
            }
        }
        HashMap<String, Object> formData = formDataService.getProcessData(processInfoId);
        //发起总的专家审查流程
        HashMap<String, Object> expertFlowTotal = createExpertFlowTotal(expertsList, formData, processInfo, awardProcessInfo, awardPProcessId);
        //专家再次审查编号生成
        int i = 1;
        Integer number = (Integer) expertFlowTotal.get("number");
        i=number;
        String keyAgain = createExpertAgain();
        for (Map map : mapsTotal) {
            //奖项类型
            String awardType = map.get("awardType").toString();
            logger.info("奖项类别++++++++++++++++++++++" + awardType);
            //专家
            String expert = map.get("expert").toString();
            String awardProcessId = map.get("awardProcessId").toString();
            ProcessInfo newProcessInfo = processService.get(Long.valueOf(awardProcessId));
            String[] expertList = expert.split(",");
            //专家组长
            String expertGroup = map.get("expertGroup").toString();
            for (String expertCode : expertList) {
                //发起详情审查流程
                createExpertFlow(expertCode, processInfo, newProcessInfo, awardType, expertFlowTotal, awardPProcessId);
            }
            //以奖项申报及专家组长维度给专家组长发起“专家再次形式审查”任务
            String sixNumber  =String.format("%06d", Integer.valueOf(i));
            String key = keyAgain + sixNumber;
            createExpertAgainFlow(expertGroup, formData, processInfo, key, awardPProcessId, awardType, newProcessInfo);
            i++;
        }

    }


    /**
     * 发起总的专家审查流程
     *
     * @param expertsList      专家集合
     * @param formData         数据
     * @param processInfo      审查流程业务数据
     * @param awardProcessInfo 评奖流程业务数据
     */
    public HashMap<String, Object> createExpertFlowTotal(HashSet<String> expertsList, HashMap<String, Object> formData, ProcessInfo processInfo, ProcessInfo awardProcessInfo, String awardPProcessId) {
        logger.info("总的专家审查流程开始----------------------------------------start");
        logger.info("总的专家审查专家账号----------------------------------------:" + expertsList);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        Object awardTaskYear = formDataService.getProcessFieldValue(Long.valueOf(processInfo.getId()), "awardTaskYearText");
        String title = awardTaskYear.toString() + "年-评奖任务专家形式审查";
        String processName = "专家形式审查流程";
        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
        int i = 1;
        String expertTotalKey1 = createExpertTotal();
        String key = "";

        for (String expertTotal : expertsList) {
            FormalCollectTable formalCollectTable = new FormalCollectTable();
            String sixNumber  =String.format("%06d", Integer.valueOf(i));
            key = expertTotalKey1 + sixNumber;
            logger.info("专家编号+++++++" + key);
            formData.put("examiner", expertTotal);
            formData.put("&title", title);
            hashMap.put(expertTotal, key);

            try {
                Long newProcessId = processService.create(flowId, -1L, formData);
                ProcessInfo info = processService.get(newProcessId);
                info.setTitle(title);
                info.setKey(key);
                processService.save(info);
                hashMap.put("PROCESSID", newProcessId);
                //保存汇总表
                formalCollectTable.setProcessId(info.getId());
                //formalCollectTable.setAwardType(awardType);
                formalCollectTable.setCreateTime(new Date());
                formalCollectTable.setProcessKey(key);
                formalCollectTable.setpProcessId(processInfo.getId());
                formalCollectTable.setExpertCode(expertTotal);
                Staff staff = userCenterService.getStaff(expertTotal);
                formalCollectTable.setExpertName(staff.getName());
                formalCollectTable.setAwardAuditStatus("专家形式审查");
                formalCollectTable.setAwardProcessId(Long.valueOf(awardPProcessId));
                formalCollectTable.setFlowName(processName);
                formalCollectTable.setAwardProcessIdSon(awardProcessInfo.getId());
                formalCollectService.save(formalCollectTable);
                i++;

                /**
                 * 日志
                 */
                List<ProcessLog> logList = awardFormalDao.findProcessesLogs(info);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起评奖形式审查流程,评奖任务申报编号:");
                    logOpt.append(processInfo.getKey());
                    logOpt.append(",同时给专家" + staff.getName() + "【" + expertTotal + "】发起专家形式审查流程，专家形式审查编号：" + key);
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
        }
        hashMap.put("number",i);
        logger.info("总的专家审查流程结束----------------------------------------end");
        return hashMap;

    }

    /**
     * 发起专家审查流程明细流程
     *
     * @param expertCode
     * @param processInfo
     * @param awardProcessInfo 评奖明细的业务数据
     */
    public void createExpertFlow(String expertCode, final ProcessInfo processInfo, final ProcessInfo awardProcessInfo, String awardType, HashMap<String, Object> expertFlowTotal, String awardPProcessId) {
        logger.info("详情审查流程开始----------------------------------------start");
        String awardProcessInfoTitle = awardProcessInfo.getTitle();
        //评奖流程的业务数据
        HashMap<String, Object> formData = formDataService.getProcessData(awardProcessInfo.getId());
        formData.put("expert", expertCode);
        String parentKey = (String) expertFlowTotal.get(expertCode);
        Long PPROCESSID = (Long) expertFlowTotal.get("PROCESSID");
        String processKey = createExpertDetailKey(parentKey, 0);

        logger.info(awardType + "-审查编号生成===============================" + processKey);
        logger.info(awardType + "-审查编号专家===============================" + expertCode);
        FormalCollectTable formalCollectTable = new FormalCollectTable();
        //发起创新组织奖形式审查
        try {
            if ("创新组织奖".equals(awardType)) {
                String processName = "创新组织奖形式审查流程";
                String title = awardProcessInfoTitle.replaceAll("创新组织奖申报", "创新组织奖形式审查");
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(processKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);

                //保存汇总表
                formalCollectTable.setProcessId(sonProcessInfo.getId());
                formalCollectTable.setAwardType(awardType);
                formalCollectTable.setCreateTime(new Date());
                formalCollectTable.setProcessKey(processKey);
                formalCollectTable.setpProcessId(Long.valueOf(PPROCESSID));
                formalCollectTable.setExpertCode(expertCode);
                Staff staff = userCenterService.getStaff(expertCode);
                formalCollectTable.setExpertName(staff.getName());
                formalCollectTable.setAwardAuditStatus("专家形式审查");
                formalCollectTable.setAwardProcessId(Long.valueOf(awardPProcessId));
                formalCollectTable.setAwardProcessIdSon(awardProcessInfo.getId());
                formalCollectTable.setFlowName(processName);
                formalCollectService.save(formalCollectTable);

                /**
                 * 日志
                 */
                List<ProcessLog> logList = awardFormalDao.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起评奖形式审查流程,评奖任务申报编号:");
                    logOpt.append(processInfo.getKey());
                    logOpt.append(",同时给专家" + staff.getName() + "【" + expertCode + "】发起" + processName + "，编号：" + processKey);
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }

                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + processInfo.getId());
                        //本单位上年科技创新专人专岗设置情况
                        List<LastYearScienceSituation> data1 = lastYearScienceSituationDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrganizationProjectMessage> data2 = organizationProjectMessageDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProvinceTaskList> data3 = provinceTaskListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceContactTable> data4 = scienceContactTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrgPatentList> data5 = orgPatentListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data6 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "2");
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
                        List<AwardSituationTable> data7 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "3");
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
                        List<LastAchieveScienceList> data8 = lastAchieveScienceListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AchieveApplyListFontTable> data9 = achieveApplyListFontDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ProjectPeopleTable> data10 = projectPeopleTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data11 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data12 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data12.size() > 0) {
                            for (ProcessAttach processAttachOld : data12) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data13 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data13.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data13) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("创新组织奖-申报表单数据保存同步结束---->processId:" + processInfo.getId());
                    


            } else if ("科学技术进步奖".equals(awardType)) {
                //发起科学技术进步奖形式审查
                String processName = "科学技术进步奖形式审查流程";
                String title = awardProcessInfoTitle.replaceAll("科学技术进步奖申报", "科学技术进步奖形式审查");
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(processKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);

                //保存汇总表
                formalCollectTable.setProcessId(sonProcessInfo.getId());
                formalCollectTable.setAwardType(awardType);
                formalCollectTable.setCreateTime(new Date());
                formalCollectTable.setProcessKey(processKey);
                formalCollectTable.setpProcessId(Long.valueOf(PPROCESSID));
                formalCollectTable.setExpertCode(expertCode);
                Staff staff = userCenterService.getStaff(expertCode);
                formalCollectTable.setExpertName(staff.getName());
                formalCollectTable.setAwardAuditStatus("专家形式审查");
                formalCollectTable.setAwardProcessId(Long.valueOf(awardPProcessId));
                formalCollectTable.setAwardProcessIdSon(awardProcessInfo.getId());
                formalCollectTable.setFlowName(processName);
                formalCollectService.save(formalCollectTable);

                /**
                 * 日志
                 */
                List<ProcessLog> logList = awardFormalDao.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起评奖形式审查流程,评奖任务申报编号:");
                    logOpt.append(processInfo.getKey());
                    logOpt.append(",同时给专家" + staff.getName() + "【" + expertCode + "】发起" + processName + "，编号：" + processKey);
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }

                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("科学技术进步奖-申报表单数据保存同步开始---->processId:" + processInfo.getId());
                        //申报单位
                        List<AwardDeptSelect> data1 = awardDeptSelectDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectList> data2 = reserchProjectListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProjectFinishTable> data3 = projectFinishTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data4 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"1");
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
                        List<AchieveOutput> data5 = achieveOutputDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceProjectRateListTable> data6 = scienceProjectRateListDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<AwardTaskTable> data7 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ScienceAwardSituationTable> data9 = scienceAwardSituationTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProcessAttach> data10 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (ProcessAttach processAttachOld : data10) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        logger.info("科学技术进步奖-申报表单数据保存同步结束---->processId:" + processInfo.getId());
                    

            } else if ("优秀专利奖".equals(awardType)) {
                //发起优秀专利奖形式审查
                String processName = "优秀专利奖形式审查流程";
                String title = awardProcessInfoTitle.replaceAll("优秀专利奖申报", "优秀专利奖形式审查");
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(processKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);


                //保存汇总表
                formalCollectTable.setProcessId(sonProcessInfo.getId());
                formalCollectTable.setAwardType(awardType);
                formalCollectTable.setCreateTime(new Date());
                formalCollectTable.setProcessKey(processKey);
                formalCollectTable.setpProcessId(Long.valueOf(PPROCESSID));
                formalCollectTable.setExpertCode(expertCode);
                Staff staff = userCenterService.getStaff(expertCode);
                formalCollectTable.setExpertName(staff.getName());
                formalCollectTable.setAwardAuditStatus("专家形式审查");
                formalCollectTable.setAwardProcessId(Long.valueOf(awardPProcessId));
                formalCollectTable.setAwardProcessIdSon(awardProcessInfo.getId());
                formalCollectTable.setFlowName(processName);
                formalCollectService.save(formalCollectTable);
                /**
                 * 日志
                 */
                List<ProcessLog> logList = awardFormalDao.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起评奖形式审查流程,评奖任务申报编号:");
                    logOpt.append(processInfo.getKey());
                    logOpt.append(",同时给专家" + staff.getName() + "【" + expertCode + "】发起" + processName + "，编号：" + processKey);
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }

                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("优秀专利奖-申报表单数据保存同步开始---->processId:" + processInfo.getId());
                        //数据对比
                        List<AwardDataCompareTable> data1 = awardDataCompareTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data2 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "1");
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
                        List<PatentApplicationMaterial> data3 = patentApplicationMaterialDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data3.size() > 0) {
                            for (PatentApplicationMaterial patentApplicationMaterialOld : data3) {
                                PatentApplicationMaterial patentApplicationMaterialNew = new PatentApplicationMaterial();
                                BeanUtils.copyProperties(patentApplicationMaterialOld, patentApplicationMaterialNew);
                                patentApplicationMaterialNew.setId(null);
                                patentApplicationMaterialNew.setProcessId(newProcessId);
                                patentApplicationMaterialDao.save(patentApplicationMaterialNew);
                            }
                        }
                        List<PatentApplicationMaterialDS> data4 = patentApplicationMaterialDSDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data41 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"2");
                        if (data41.size() > 0) {
                            for (ReserchProjectCost reserchProjectCostOld : data41) {
                                ReserchProjectCost reserchProjectCostNew = new ReserchProjectCost();
                                BeanUtils.copyProperties(reserchProjectCostOld, reserchProjectCostNew);
                                reserchProjectCostNew.setId_(null);
                                reserchProjectCostNew.setProcessId(newProcessId);
                                reserchProjectCostDao.save(reserchProjectCostNew);
                            }
                        }
                        List<PatentApplicationMaterialSF> data5 = patentApplicationMaterialSFDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<OutbeneFitslistTable> data6 = outbeneFitslistTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<PatentInventorTable> data7 = patentInventorTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data9 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data9.size() > 0) {
                            for (ProcessAttach processAttachOld : data9) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data10 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data10) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("优秀专利奖-申报表单数据保存同步结束---->processId:" + processInfo.getId());
                    

            }
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        logger.info("详情审查流程结束----------------------------------------end");
    }

    /**
     * 发起专家再次审查流程
     *
     * @param expertGroup
     * @param formData
     * @param processInfo
     * @return
     */
    public void createExpertAgainFlow(String expertGroup, HashMap<String, Object> formData, ProcessInfo processInfo, String key, String awardPProcessId, String awardType, ProcessInfo awardProcessInfo) {
        logger.info("专家再次审查流程开始----------------------------------------start");
        Object awardTaskYear = formDataService.getProcessFieldValue(Long.valueOf(processInfo.getId()), "awardTaskYearText");
        String title = awardTaskYear.toString() + "年-评奖任务专家再次形式审查";
        String processName = "专家再次形式审查流程";
        Long flowId = flowService.getProcessDefinitionDTO(processName).getId();

        formData.put("examiner", expertGroup);
        formData.put("&title", title);
        logger.info("专家再次形式审查流程编号===================" + key);
        try {
            Long newProcessId = processService.create(flowId, -1L, formData);
            ProcessInfo info = processService.get(newProcessId);
            info.setTitle(title);
            info.setKey(key);
            processService.save(info);
            FormalCollectTable formalCollectTable = new FormalCollectTable();
            //保存汇总表
            formalCollectTable.setProcessId(info.getId());
            formalCollectTable.setAwardType(awardType);
            formalCollectTable.setCreateTime(new Date());
            formalCollectTable.setProcessKey(key);
            formalCollectTable.setpProcessId(processInfo.getId());
            formalCollectTable.setExpertCode(expertGroup);
            Staff staff = userCenterService.getStaff(expertGroup);
            formalCollectTable.setExpertName(staff.getName());
            formalCollectTable.setAwardAuditStatus("专家形式审查");
            formalCollectTable.setAwardProcessId(Long.valueOf(awardPProcessId));
            formalCollectTable.setAwardProcessIdSon(awardProcessInfo.getId());
            formalCollectTable.setFlowName(processName);
            formalCollectService.save(formalCollectTable);

            /**
             * 日志
             */
            List<ProcessLog> logList = awardFormalDao.findProcessesLogs(info);
            StringBuffer logOpt = new StringBuffer();
            if (logList.size() > 0) {
                ProcessLog processLog = logList.get(0);
                logOpt.append("发起评奖形式审查流程,评奖任务申报编号:");
                logOpt.append(processInfo.getKey());
                logOpt.append(",同时给专家" + staff.getName() + "【" + expertGroup + "】发起专家再次形式审查流程，专家再次形式审查编号：" + key);
                processLog.setOptMsg(logOpt.toString());
                processLogService.update(processLog);
            }

        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        logger.info("专家再次审查流程结束----------------------------------------end");
    }

    /**
     * 生成评奖形式审查流程工单编号
     *
     * @return
     */
    public String nextSerial(String processKey) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("XS-");
        nextSerial.append(dateFormat.format(new Date()));
        nextSerial.append("-");

        String sixNumber = "";
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo(processKey, "评奖形式审查流程");
        if (newProcessInfo == null) {
            sixNumber = "000001";
        } else {
            String key = newProcessInfo.getKey();
            sixNumber = key.substring(key.length() - 6);
            sixNumber = String.valueOf(Integer.parseInt(sixNumber) + 1);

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
     * 专家形式审查编号
     *
     * @param
     * @return
     */
    public String createExpertTotal() {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("XS-");
        //时间戳
        String format = dateFormat.format(new Date());
        nextSerial.append(format);
        nextSerial.append("-");
        String number = "";
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo("1", "专家形式审查流程','专家再次形式审查流程");
        if (newProcessInfo == null) {
            number = "1";
        } else {
            String key = newProcessInfo.getKey();
            String substring = key.substring(0, 12);
            if (nextSerial.toString().equals(substring)) {
                String[] split = key.split("-");
                if (split.length >= 4) {
                    String orderNum = split[2];
                    number = String.valueOf(Long.valueOf(orderNum) + 1L);
                }
            } else {
                number = "1";
            }

        }
        nextSerial.append(number);
        nextSerial.append("-");
        logger.info("自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }

    /**
     * 专家再次审查编号生成
     *
     * @return
     */
    public String createExpertAgain() {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("XS-");
        //时间戳
        String format = dateFormat.format(new Date());
        nextSerial.append(format);
        nextSerial.append("-");
        String number = "";
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo("1", "专家再次形式审查流程");
        if (newProcessInfo == null) {
            number = "1";
        } else {
            String key = newProcessInfo.getKey();
            String substring = key.substring(0, 12);
            if (nextSerial.toString().equals(substring)) {
                String[] split = key.split("-");
                if (split.length >= 4) {
                    String orderNum = split[2];
                    number = String.valueOf(Long.valueOf(orderNum) + 1L);
                }
            } else {
                number = "1";
            }

        }
        nextSerial.append(number);
        nextSerial.append("-");
        logger.info("自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }


    /**
     * 生成审查流程明细流程编号
     *
     * @param processKey
     * @param i
     * @return
     */
    public String createExpertDetailKey(String processKey, int i) {
        StringBuilder nextSerial = new StringBuilder();
        String num = "";
        nextSerial.append(processKey);
        nextSerial.append("-");
        ProcessInfo processInfo = awardFormalDao.findProcessInfo("科学技术进步奖形式审查流程','优秀专利奖形式审查流程','创新组织奖形式审查流程','补充奖项信息流程",processKey);
        if (processInfo == null) {
            num = "001";
        } else {
            String substring = processInfo.getKey().substring(processInfo.getKey().length() - 3);
            num = String.format("%03d", Integer.valueOf(substring) + 1);
        }
        nextSerial.append(num);
        return nextSerial.toString();
    }


    /**
     * 查询总的审查流程专家审查汇总表
     *
     * @param processId 流程id
     * @return
     */
    public List<HashMap<String, Object>> expertCollectTableQuery(String processId, String type) throws NotLoginException {
        List<HashMap<String, Object>> data = null;
        if ("1".equals(type)) {
            String flowNames = "'专家形式审查流程'";
            data = awardFormalDao.expertCollectTableQuery(null, processId, null, null, flowNames, null);
            for (HashMap<String, Object> dataDetail : data) {
                String expertCode = dataDetail.get("EXPERT_CODE").toString();
                Staff staff = userCenterService.getStaff(expertCode);
                if (staff != null) {
                    dataDetail.put("EXPERT_DEPT", staff.getUserOrgs());
                }

            }
        }

        if ("2".equals(type)) {
            String flowNames = "'科学技术进步奖形式审查流程','优秀专利奖形式审查流程','创新组织奖形式审查流程'";
            List<HashMap<String, Object>> mapList = awardFormalDao.expertCollectTableQuery(processId, null, null, null, null, null);
            if (mapList != null) {
                String awardProcessId = mapList.get(0).get("AWARD_PROCESS_ID").toString();
                String examiner = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "examiner");
                data = awardFormalDao.expertCollectTableQuery(null, null, awardProcessId, null, flowNames, examiner);
                for (HashMap<String, Object> dataDetail : data) {
                    String awardProcessSon = dataDetail.get("AWARD_PROCESS_ID_SON").toString();
                    String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessSon), "declareName");
                    String declareDept = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessSon), "declareDept");
                    Staff staff = userCenterService.getStaff(declareName);
                    if (staff != null) {
                        dataDetail.put("DECLARENAME", staff.getName());
                    }
                    dataDetail.put("DECLAREDEPT", declareDept);
                }
            }
        }

        if ("3".equals(type)) {
            String flowNames = "'科学技术进步奖形式审查流程','优秀专利奖形式审查流程','创新组织奖形式审查流程'";
            List<HashMap<String, Object>> mapList = awardFormalDao.expertCollectTableQuery(processId, null, null, null, null, null);
            if (mapList != null) {
                String awardProcessIdS = mapList.get(0).get("AWARD_PROCESS_ID_SON").toString();
                data = awardFormalDao.expertCollectTableQuery(null, null, null, awardProcessIdS, flowNames, null);
                for (HashMap<String, Object> dataDetail : data) {
                    String awardProcessSon = dataDetail.get("AWARD_PROCESS_ID_SON").toString();
                    String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessSon), "declareName");
                    String declareDept = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessSon), "declareDept");
                    Staff staff = userCenterService.getStaff(declareName);
                    if (staff != null) {
                        dataDetail.put("DECLARENAME", staff.getName());
                    }
                    dataDetail.put("DECLAREDEPT", declareDept);
                }
            }
        }
        return data;
    }

    public void addAwardFormal(Long processId, String value) {
        boolean datas = StringUtils.contains(value, "datas");
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    for (Map<String, Object> values : valueList) {
                        Object id = values.get("ID_");
                        Object explain = values.get("explain");
                        FormalCollectTable formalCollectTable = formalCollectService.get(Long.valueOf(id.toString()));
                        if (!"".equals(explain)){
                            formalCollectTable.setExpertAuditExplain(explain.toString());
                        }

                        formalCollectService.update(formalCollectTable);
                    }
                }
            }
        }
    }

    public List<HashMap<String, Object>> expertCollectTableQuery(String processId) throws NotLoginException {
        String flowNames = "'专家形式审查流程'";
        return awardFormalDao.expertCollectTableQuery(null, null, processId, null, flowNames, null);

    }

    /**
     * 创建接口人流程编号
     *
     * @param
     * @param i
     * @return
     */
    public String createExpertInterfaceKey(int i) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("XS-");
        //时间戳
        String format = dateFormat.format(new Date());
        nextSerial.append(format);
        nextSerial.append("-");
        String number = "";
        ProcessInfo newProcessInfo = awardFormalDao.findProcessInfo("科学技术进步奖形式审查流程','优秀专利奖形式审查流程','创新组织奖形式审查流程','补充奖项信息流程", nextSerial.toString());
        if (newProcessInfo == null) {
            number = "0";

        } else {
            String key = newProcessInfo.getKey();
            String substring = key.substring(0, 12);
            if (nextSerial.toString().equals(substring)) {
                String[] split = key.split("-");
                if (split.length >= 4) {
                    String orderNum = split[2];
                    number = String.valueOf(Long.valueOf(orderNum) + 1L);
                }
            } else {
                number = "0";
            }
        }
        nextSerial.append(number);
        nextSerial.append("-");
        String sixNumber = String.format("%06d", Integer.valueOf(i) + 1);
        nextSerial.append(sixNumber);
        nextSerial.append("-");
        String num = String.format("%03d", Integer.valueOf(i) + 1);
        nextSerial.append(num);
        logger.info("接口人自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }

    /**
     * 接口人处理汇总表
     *
     * @param processId
     * @return
     * @throws NotLoginException
     */
    public List<HashMap<String, Object>> interfaceTableQuery(String processId) throws NotLoginException {
        List<HashMap<String, Object>> data = awardFormalDao.interfaceTableQuery(processId);
        if (data != null) {
            for (HashMap<String, Object> datum : data) {
                String person = (String) datum.get("INTERFACE_APPLICANT_PERSON");
                String processNewKey = (String) datum.get("PROCESS_NEW_KEY");
                BigDecimal interfaceNewId = (BigDecimal) datum.get("INTERFACE_NEW_ID");

                Staff staff = userCenterService.getStaff(person);
                if (staff != null) {
                    datum.put("DEPT", staff.getUserOrgs());
                }
            }
        }
        return data;
    }

    /**
     * 接口人处理汇总表
     *
     * @param processId
     * @return
     * @throws NotLoginException
     */
    public List<HashMap<String, Object>> expertOpinion(String processId, String awardProcessId) throws NotLoginException {
        List<HashMap<String, Object>> data = awardFormalDao.expertOpinion(processId, awardProcessId);
        if (data != null) {
            for (HashMap<String, Object> datum : data) {
                String person = (String) datum.get("EXPERT_CODE");
                Staff staff = userCenterService.getStaff(person);
                if (staff != null) {
                    datum.put("DEPT", staff.getUserOrgs());
                }
            }
        }
        return data;
    }

    public HashMap<String, Object> createAddFlow(String type, String awardProcessId, String awardType, String id, String reason) throws NotLoginException {
        HashMap<String, Object> result = new HashMap<String, Object>();
        final ProcessInfo awardProcessInfo = processService.get(Long.valueOf(awardProcessId));
        HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(awardProcessId));
        FormalInterfaceTable formalInterfaceTable = formalInterfaceService.get(Long.valueOf(id));
        if ("接口人".equals(type)) {
            if ("创新组织奖".equals(awardType)) {
                String processName = "创新组织奖接口人补充流程";
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                String title = awardProcessInfo.getTitle();
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);

                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }

                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //本单位上年科技创新专人专岗设置情况
                        List<LastYearScienceSituation> data1 = lastYearScienceSituationDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrganizationProjectMessage> data2 = organizationProjectMessageDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProvinceTaskList> data3 = provinceTaskListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceContactTable> data4 = scienceContactTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrgPatentList> data5 = orgPatentListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data6 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "2");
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
                        List<AwardSituationTable> data7 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "3");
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
                        List<LastAchieveScienceList> data8 = lastAchieveScienceListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AchieveApplyListFontTable> data9 = achieveApplyListFontDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ProjectPeopleTable> data10 = projectPeopleTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data11 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data12 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data12.size() > 0) {
                            for (ProcessAttach processAttachOld : data12) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data13 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data13.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data13) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                    
            }

            if ("优秀专利奖".equals(awardType)) {
                String processName = "优秀专利奖接口人补充流程";
                String title = awardProcessInfo.getTitle();
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);

                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);
                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("优秀专利奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //数据对比
                        List<AwardDataCompareTable> data1 = awardDataCompareTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data2 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "1");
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
                        List<PatentApplicationMaterial> data3 = patentApplicationMaterialDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data3.size() > 0) {
                            for (PatentApplicationMaterial patentApplicationMaterialOld : data3) {
                                PatentApplicationMaterial patentApplicationMaterialNew = new PatentApplicationMaterial();
                                BeanUtils.copyProperties(patentApplicationMaterialOld, patentApplicationMaterialNew);
                                patentApplicationMaterialNew.setId(null);
                                patentApplicationMaterialNew.setProcessId(newProcessId);
                                patentApplicationMaterialDao.save(patentApplicationMaterialNew);
                            }
                        }
                        List<PatentApplicationMaterialDS> data4 = patentApplicationMaterialDSDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data41 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"2");
                        if (data41.size() > 0) {
                            for (ReserchProjectCost reserchProjectCostOld : data41) {
                                ReserchProjectCost reserchProjectCostNew = new ReserchProjectCost();
                                BeanUtils.copyProperties(reserchProjectCostOld, reserchProjectCostNew);
                                reserchProjectCostNew.setId_(null);
                                reserchProjectCostNew.setProcessId(newProcessId);
                                reserchProjectCostDao.save(reserchProjectCostNew);
                            }
                        }
                        List<PatentApplicationMaterialSF> data5 = patentApplicationMaterialSFDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<OutbeneFitslistTable> data6 = outbeneFitslistTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<PatentInventorTable> data7 = patentInventorTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data9 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data9.size() > 0) {
                            for (ProcessAttach processAttachOld : data9) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data10 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data10) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("优秀专利奖-申报表单数据保存同步结束---->processId:" + sonProcessInfo.getId());
                    

            }

            if ("科学技术进步奖".equals(awardType)) {
                String processName = "科学技术进步奖接口人补充流程";
                String title = awardProcessInfo.getTitle();
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);
                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("科学技术进步奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //申报单位
                        List<AwardDeptSelect> data1 = awardDeptSelectDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectList> data2 = reserchProjectListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProjectFinishTable> data3 = projectFinishTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data4 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"1");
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
                        List<AchieveOutput> data5 = achieveOutputDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceProjectRateListTable> data6 = scienceProjectRateListDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<AwardTaskTable> data7 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ScienceAwardSituationTable> data9 = scienceAwardSituationTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProcessAttach> data10 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (ProcessAttach processAttachOld : data10) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        logger.info("科学技术进步奖-申报表单数据保存同步结束---->processId:" + sonProcessInfo.getId());
                    


            }
            formalInterfaceTable.setSupplementWay("自行补充");
            formalInterfaceTable.setSupplementStatus("处理中");
            formalInterfaceService.update(formalInterfaceTable);
        } else {
            //给申报人发起流程
            String interfaceName = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessId), "interfaceName");
            if ("创新组织奖".equals(awardType)) {
                String processName = "创新组织奖申报人补充奖项信息流程";
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                String title = awardProcessInfo.getTitle();
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();

                formData.put("addReason", reason);
                formData.put("dealPeople", String.valueOf(formData.get("declareName")));
                formData.put("dealTime", sdf.format(new Date()));
                formData.put("dealDept", String.valueOf(formData.get("declareDept")));
                formData.put("dealTel", String.valueOf(formData.get("declarePhone")));
                formData.put("dealEmail", String.valueOf(formData.get("declareEmail")));
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);
                formDataService.setProcessFieldValue(newProcessId, "expertResult", "1");
                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);


                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //本单位上年科技创新专人专岗设置情况
                        List<LastYearScienceSituation> data1 = lastYearScienceSituationDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrganizationProjectMessage> data2 = organizationProjectMessageDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProvinceTaskList> data3 = provinceTaskListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceContactTable> data4 = scienceContactTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<OrgPatentList> data5 = orgPatentListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data6 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "2");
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
                        List<AwardSituationTable> data7 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "3");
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
                        List<LastAchieveScienceList> data8 = lastAchieveScienceListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AchieveApplyListFontTable> data9 = achieveApplyListFontDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ProjectPeopleTable> data10 = projectPeopleTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data11 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data12 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data12.size() > 0) {
                            for (ProcessAttach processAttachOld : data12) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data13 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data13.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data13) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("创新组织奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                    
            }

            if ("优秀专利奖".equals(awardType)) {
                String processName = "优秀专利奖申报人补充奖项信息流程";
                String title = awardProcessInfo.getTitle();
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                formData.put("addReason", reason);
                formData.put("dealPeople", String.valueOf(formData.get("declareName")));
                formData.put("dealTime", sdf.format(new Date()));
                formData.put("dealDept", String.valueOf(formData.get("declareDept")));
                formData.put("dealTel", String.valueOf(formData.get("declarePhone")));
                formData.put("dealEmail", String.valueOf(formData.get("declareEmail")));
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);
                formDataService.setProcessFieldValue(newProcessId, "expertResult", "1");

                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);

                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("优秀专利奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //数据对比
                        List<AwardDataCompareTable> data1 = awardDataCompareTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<AwardSituationTable> data2 = awardSituationTableDao.getDataByProcessId(awardProcessInfo.getId(), "1");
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
                        List<PatentApplicationMaterial> data3 = patentApplicationMaterialDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data3.size() > 0) {
                            for (PatentApplicationMaterial patentApplicationMaterialOld : data3) {
                                PatentApplicationMaterial patentApplicationMaterialNew = new PatentApplicationMaterial();
                                BeanUtils.copyProperties(patentApplicationMaterialOld, patentApplicationMaterialNew);
                                patentApplicationMaterialNew.setId(null);
                                patentApplicationMaterialNew.setProcessId(newProcessId);
                                patentApplicationMaterialDao.save(patentApplicationMaterialNew);
                            }
                        }
                        List<PatentApplicationMaterialDS> data4 = patentApplicationMaterialDSDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data41 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"2");
                        if (data41.size() > 0) {
                            for (ReserchProjectCost reserchProjectCostOld : data41) {
                                ReserchProjectCost reserchProjectCostNew = new ReserchProjectCost();
                                BeanUtils.copyProperties(reserchProjectCostOld, reserchProjectCostNew);
                                reserchProjectCostNew.setId_(null);
                                reserchProjectCostNew.setProcessId(newProcessId);
                                reserchProjectCostDao.save(reserchProjectCostNew);
                            }
                        }
                        List<PatentApplicationMaterialSF> data5 = patentApplicationMaterialSFDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<OutbeneFitslistTable> data6 = outbeneFitslistTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<PatentInventorTable> data7 = patentInventorTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ProcessAttach> data9 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data9.size() > 0) {
                            for (ProcessAttach processAttachOld : data9) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        List<AwardTaskTable> data10 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (AwardTaskTable awardTaskTableOld : data10) {
                                AwardTaskTable awardTaskTableNew = new AwardTaskTable();
                                BeanUtils.copyProperties(awardTaskTableOld, awardTaskTableNew);
                                awardTaskTableNew.setId(null);
                                awardTaskTableNew.setProcessId(newProcessId);
                                awardTaskActionDao.save(awardTaskTableNew);
                            }
                        }
                        logger.info("优秀专利奖-申报表单数据保存同步结束---->processId:" + sonProcessInfo.getId());
                    

            }

            if ("科学技术进步奖".equals(awardType)) {
                String processName = "科学技术进步奖申报人补充奖项信息流程";
                String title = awardProcessInfo.getTitle();
                String flowName = "创新组织奖接口人补充流程','科学技术进步奖接口人补充流程','优秀专利奖接口人补充流程','优秀专利奖申报人补充奖项信息流程','创新组织奖申报人补充奖项信息流程','科学技术进步奖申报人补充奖项信息流程";
                String expertInterfaceAddKey = createExpertInterfaceAddKey(flowName);
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                formData.put("addReason", reason);
                formData.put("dealPeople", String.valueOf(formData.get("declareName")));
                formData.put("dealTime", sdf.format(new Date()));
                formData.put("dealDept", String.valueOf(formData.get("declareDept")));
                formData.put("dealTel", String.valueOf(formData.get("declarePhone")));
                formData.put("dealEmail", String.valueOf(formData.get("declareEmail")));
                final Long newProcessId = processService.create(flowId, -1L, formData);
                final ProcessInfo sonProcessInfo = processService.get(newProcessId);
                formDataService.setProcessFieldValue(newProcessId, "expertResult", "1");
                sonProcessInfo.setKey(expertInterfaceAddKey);
                sonProcessInfo.setTitle(title);
                processService.save(sonProcessInfo);
                formalInterfaceTable.setProcessNewKey(expertInterfaceAddKey);
                formalInterfaceTable.setInterfaceNewId(newProcessId);
                /**
                 * 日志
                 */
                List<ProcessLog> logList = this.findProcessesLogs(sonProcessInfo);
                StringBuffer logOpt = new StringBuffer();
                if (logList.size() > 0) {
                    ProcessLog processLog = logList.get(0);
                    logOpt.append("发起"+processName+",评奖任务编号:");
                    logOpt.append(sonProcessInfo.getKey());
                    processLog.setOptMsg(logOpt.toString());
                    processLogService.update(processLog);
                }
                /**
                 * 申报表单数据同步
                 */
                
                        logger.info("科学技术进步奖-申报表单数据保存同步开始---->processId:" + sonProcessInfo.getId());
                        //申报单位
                        List<AwardDeptSelect> data1 = awardDeptSelectDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectList> data2 = reserchProjectListDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProjectFinishTable> data3 = projectFinishTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ReserchProjectCost> data4 = reserchProjectCostDao.getDataByProcessId(awardProcessInfo.getId(),"1");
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
                        List<AchieveOutput> data5 = achieveOutputDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ScienceProjectRateListTable> data6 = scienceProjectRateListDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<AwardTaskTable> data7 = awardTaskActionDao.getMaterialByProcessId(awardProcessInfo.getId());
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
                        List<TaskCheckTable> data8 = taskCheckTableDao.getTaskCheckTable(awardProcessInfo.getId());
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
                        List<ScienceAwardSituationTable> data9 = scienceAwardSituationTableDao.getDataByProcessId(awardProcessInfo.getId());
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
                        List<ProcessAttach> data10 = processAttachDao.getAttachByProcess2(awardProcessInfo.getId());
                        if (data10.size() > 0) {
                            for (ProcessAttach processAttachOld : data10) {
                                ProcessAttach processAttachNew = new ProcessAttach();
                                BeanUtils.copyProperties(processAttachOld, processAttachNew);
                                processAttachNew.setId(null);
                                processAttachNew.setProcessInfo(newProcessId);
                                processAttachDao.save(processAttachNew);
                            }
                        }
                        logger.info("科学技术进步奖-申报表单数据保存同步结束---->processId:" + sonProcessInfo.getId());
                    


            }
            formalInterfaceTable.setSupplementWay("申报人");
            formalInterfaceTable.setSupplementStatus("处理中");
            formalInterfaceService.update(formalInterfaceTable);

            //该流程的形式审查流程状态修改为:申报人处理

            FormalInterfaceTable formalInterfaceTable1 = formalInterfaceService.get(Long.valueOf(id));
            List<FormalCollectTable> tableList = formalCollectService.findMainInfoByAwardSonProcessId(formalInterfaceTable1.getAwardProcessIdSon());
            if (tableList.size() > 0) {
                for (FormalCollectTable formalCollectTable : tableList) {
                    formalCollectTable.setAwardAuditStatus("申报人处理");
                    formalCollectService.update(formalCollectTable);
                }
            }

        }


        result.put("code", 200);
        return result;
    }

    /**
     * 接口人补充编号
     *
     * @param
     * @return
     */
    public String createExpertInterfaceAddKey(String flowName) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("XS-");
        //时间戳
        String format = dateFormat.format(new Date());
        nextSerial.append(format);
        nextSerial.append("-");
        String number = "";
        String sixNumber = "";
        String num = "";
        String n = "";
        ProcessInfo newProcessInfo = awardFormalDao.findNewProcessInfo("1", flowName);
        number = "0";
        sixNumber = "000001";
        num = "001";
        n = "0";
        if (newProcessInfo == null) {
            number = "0";
            sixNumber = "000001";
            num = "001";
            n = "0";
        } else {
            String key = newProcessInfo.getKey();
            String substring = key.substring(0, 12);
            if (nextSerial.toString().equals(substring)) {
                String haveNumber = key.substring(12, 13);
                String haveSixNumber = key.substring(14, 20);
                String haveNum = key.substring(21, 24);
                String haveN = key.substring(25, 26);
                if (haveNumber.equals("9")) {
                    number = "0";
                    if ("999999".equals(haveSixNumber)) {
                        sixNumber = "000001";
                        if ("999".equals(haveNum)) {
                            num = "001";
                            n = String.valueOf(Long.valueOf(haveN) + 1L);
                        } else {
                            num = String.valueOf(Long.valueOf(haveNum) + 1L);
                        }
                    } else {
                        sixNumber = String.valueOf(Long.valueOf(haveSixNumber) + 1L);
                    }
                } else {
                    number = String.valueOf(Long.valueOf(haveNumber) + 1L);
                }
            } else {
                number = "0";
            }
        }
        nextSerial.append(number);
        nextSerial.append("-");
        nextSerial.append(String.format("%06d", Long.valueOf(sixNumber)));
        nextSerial.append("-");
        nextSerial.append(String.format("%03d", Long.valueOf(num)));
        nextSerial.append("-");
        nextSerial.append(n);
        logger.info("接口人补充编号自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }


    public List<HashMap<String, Object>> addFlowExpertFormal(String processId) throws NotLoginException {
        List<HashMap<String, Object>> data = awardFormalDao.addFlowExpertFormal(processId);
        if (data != null) {
            for (HashMap<String, Object> datum : data) {
                String person = (String) datum.get("EXPERT_CODE");
                Staff staff = userCenterService.getStaff(person);
                if (staff != null) {
                    datum.put("DEPT", staff.getUserOrgs());
                }
            }
        }
        return data;
    }

    public List<HashMap<String, Object>> expertResultOpinion(String processId, String type, String contentType) throws NotLoginException {
        List<HashMap<String, Object>> data = awardFormalDao.expertResultOpinion(processId, type, contentType);
        if (data != null) {
            for (HashMap<String, Object> datum : data) {
                BigDecimal process_id = (BigDecimal) datum.get("PROCESS_ID");
                String expert = (String) formDataService.getProcessFieldValue(Long.valueOf(process_id.toString()), "expert");
                if (StringUtils.isNotEmpty(expert)) {
                    Staff staff = userCenterService.getStaff(expert);
                    if (staff != null) {
                        datum.put("expertName", staff.getName());
                    }
                }

            }
        }
        return data;
    }

    public HashMap<String, Object> expertBack(String data,String reason) throws NotLoginException {
        HashMap<String, Object> result = new HashMap<String, Object>();
        try {
            JSONObject jsonValues = JSONObject.fromObject(data);

            String processKey = (String) jsonValues.get("PROCESS_KEY");
            String awardType = (String) jsonValues.get("AWARD_TYPE");
            String expert = (String) jsonValues.get("EXPERT_CODE");
            Integer processId = (Integer) jsonValues.get("PROCESS_ID");
            Integer awardProcessId = (Integer) jsonValues.get("AWARD_PROCESS_ID");
            Integer awardProcessIdSon = (Integer) jsonValues.get("AWARD_PROCESS_ID_SON");
            //发起接口人补充流程

            int i = 0;
            List<AuditSummary> auditSummaries = auditSummaryService.getAuditSummaryByProcessId(Long.valueOf(awardProcessIdSon.toString()));
            String expertInterfaceKey = this.createExpertInterfaceKey(i);
            logger.info("发起补充奖项信息流程编号生成===========" + expertInterfaceKey);
            Object awardTaskYear = formDataService.getProcessFieldValue(Long.valueOf(awardProcessIdSon.toString()), "awardTaskYearText");
            String title = awardTaskYear.toString() + "年-评奖任务接口人形式审查处理";
            String processName = "补充奖项信息流程";
            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
            HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(awardProcessId.toString()));
            formData.put("&title", title);
            String interfaceName = (String) formDataService.getProcessFieldValue(auditSummaries.get(0).getpProcessId(), "interfaceName");
            formData.put("examiner", interfaceName);
            //回退原因
            formData.put("expertAgainR", reason);
            Long newProcessId = processService.create(flowId, -1L, formData);
            logger.info("发起补充奖项信息流程==========" + newProcessId);
            ProcessInfo infoNew = processService.get(newProcessId);
            infoNew.setTitle(title);
            infoNew.setKey(expertInterfaceKey);
            processService.save(infoNew);

            FormalInterfaceTable formalInterfaceTable = new FormalInterfaceTable();
            if (auditSummaries.size() > 0) {
                formalInterfaceTable.setAwardProcessIdInterface(auditSummaries.get(0).getpProcessId());
            }
            formalInterfaceTable.setAwardProcessId(Long.valueOf(awardProcessId.toString()));
            formalInterfaceTable.setAwardProcessIdSon(Long.valueOf(awardProcessIdSon.toString()));
            formalInterfaceTable.setAwardType(awardType);
            formalInterfaceTable.setProcessKey(processKey);
            formalInterfaceTable.setSupplementStatus("未处理");
            formalInterfaceTable.setInterfaceCreateId(Long.valueOf(processId.toString()));
            formalInterfaceTable.setProcessId(newProcessId);

            formalInterfaceService.save(formalInterfaceTable);
            List<FormalCollectTable> mainInfoByAwardSonProcessId = formalCollectService.findMainInfoByAwardSonProcessId(Long.valueOf(awardProcessIdSon.toString()));
            if (mainInfoByAwardSonProcessId.size() > 0) {
                for (FormalCollectTable collectTable : mainInfoByAwardSonProcessId) {
                    collectTable.setAwardAuditStatus("接口人处理");
                }
                formalCollectService.batchUpdate(mainInfoByAwardSonProcessId);
            }
            FormalCollectTable collectTable = formalCollectService.findMainInfoByAwardProcessId(Long.valueOf(awardProcessId.toString()),expert);
            collectTable.setAwardAuditStatus("补充信息中");
            formalCollectService.update(collectTable);
            result.put("code", 200);
        } catch (Exception e) {
            result.put("code", 500);
        }
        return result;
    }

    public HashMap<String, Object> createFormalCheck(String processId) throws NotLoginException {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<FormalCollectTable> tableAll = formalCollectService.getTableByAwardProcessId(Long.valueOf(processId.toString()));
        if (tableAll.size()>0){
            result.put("code","200");
            result.put("message","已经发起形式审查申请");
            result.put("scProcessId",tableAll.get(0).getpProcessId());
        }else {
            result.put("code","200");
            result.put("message","");
            result.put("scProcessId","");
        }
        return result;
    }


    public List<ProcessLog> findProcessesLogs(ProcessInfo processInfo) {
        return awardFormalDao.findProcessesLogs(processInfo);
    }

    /**
     * 转派业务逻辑处理
     *
     * @param processId
     * @param taskId
     * @param toUser
     * @param turnReson
     * @return
     * @throws NotLoginException
     */
    public String taskMuchByTurn(Long processId, Long taskId, String toUser, String turnReson) throws NotLoginException {
        String result = "";
        ProcessInfo processInfo = processService.get(processId);
        TaskInstance task = jbpmManager.getTaskInstance(taskId);

        try {
            /**
             * 判断是否有汇总表里已经处理的
             */
            List<HashMap<String, Object>> list = this.expertCollectTableQuery(processInfo.getId().toString(), "2");
            //汇总表存储
            if (list != null) {
                for (HashMap<String, Object> hashMap : list) {
                    //详细流程的Id
                    BigDecimal processIdChild = (BigDecimal) hashMap.get("PROCESS_ID");
                    Object expertAuditResult = hashMap.get("EXPERT_AUDIT_RESULT");
                    if (expertAuditResult!=null ){
                        result= "汇总表中奖项形式审查已进行处理,无法进行转派";
                        return result;
                    }
                    ProcessInfo processInfoChild = processService.get(Long.valueOf(processIdChild.toString()));
                    Long taskIdChild = processInfoChild.getTaskId();
                    processService.reassign(Long.valueOf(processIdChild.toString()), taskIdChild, toUser, turnReson);

                    //修改表数据
                    Staff staff = userCenterService.getStaff(toUser);
                    FormalCollectTable formalCollectTable = formalCollectService.findMainInfoByProcessId(processInfoChild.getId());

                    if (formalCollectTable!=null){
                        formalCollectTable.setExpertCode(staff.getCode());
                        formalCollectTable.setExpertName(staff.getName());
                        formalCollectService.update(formalCollectTable);
                    }
                }
            }
            Staff user = userCenterService.getStaff(toUser);
            //转派任务
            result = processService.reassign(processId, taskId, toUser, turnReson);

            FormalCollectTable formalCollectTable = formalCollectService.findMainInfoByProcessId(processId);

            if (formalCollectTable!=null){
                formalCollectTable.setExpertCode(user.getCode());
                formalCollectTable.setExpertName(user.getName());
                formalCollectService.update(formalCollectTable);
            }
            formDataService.setProcessFieldValue(processId, "examiner", user.getCode());
            formDataService.setProcessFieldValue(processId, "examDept", user.getUserOrgs());
            formDataService.setProcessFieldValue(processId, "examPhone", user.getMobilePhone());
            formDataService.setProcessFieldValue(processId, "examEmail", user.getEmail());
        } catch (NotLoginException e) {
            e.printStackTrace();
        }

        return result;
    }
    public List<FormalCollectTable> getData(Long awardProcessId, String expert) {
        return awardFormalDao.getData(awardProcessId, expert);
    }

    public FormalCollectTable getDataBy(Long awardProcessIdSon) {
        return awardFormalDao.getDataBy(awardProcessIdSon);
    }

}
