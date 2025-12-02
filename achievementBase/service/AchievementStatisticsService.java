package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.adobe.xfa.Obj;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchieveBaseMessageInfoDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchievementStatisticsDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.TecAchieveConfigTableDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveApplyListFontTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.jbpm.impl.JbpmTiService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.apache.poi.hslf.dev.PPDrawingTextListing;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author lsl
 *
 */
@Service
@Transactional
public class AchievementStatisticsService extends BaseService<AchievementStatistics> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AchievementStatisticsDao achievementStatisticsDao;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private InnovateAchieveTableService innovateAchieveTableService;
    @Autowired
    private InnovateProjectAchieveService innovateProjectAchieveService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private TecAchieveConfigTableDao tecAchieveConfigTableDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private AchieveBaseMessageInfoService achieveBaseMessageInfoService;
    @Override
    protected BaseDao<AchievementStatistics> getDao() {
        return achievementStatisticsDao;
    }



    public AchievementStatistics createData(String key,String processId){
        AchievementStatistics achievementStatistics = new AchievementStatistics();
        achievementStatistics.setAchieveStatus("未完成");
        achievementStatistics.setRelatedProjectNo(key);
        InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(key);
        Long cxProcessId = innovateAchieveTable.getCxProcessId();
        if (cxProcessId==null){
            cxProcessId= innovateAchieveTable.getId_();
        }
        achievementStatistics.setCxProcessId(cxProcessId);
        achievementStatistics.setProcessId(Long.valueOf(processId));
        achievementStatisticsDao.save(achievementStatistics);
        return achievementStatistics;
    }

    public List<AchievementStatistics> findMainInfoByProcessId(String  cxKey) {
        return achievementStatisticsDao.getNewestThresholdValueFile(cxKey);
    }
    public List<AchievementStatistics> findMainInfoByProcessIdAndkey(String  cxKey,String processId) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if ("成果基础信息登记确认流程".equals(processInfo.getPdName())){
            return achievementStatisticsDao.findMainInfoByProcessIdAndkey(cxKey,processId,"成果基础信息登记确认流程");
        }
        if ("成果基础信息登记总部业务部门审核流程".equals(processInfo.getPdName())){
            return achievementStatisticsDao.findMainInfoByProcessIdAndkey(cxKey,processId,"成果基础信息登记总部业务部门审核流程");
        }

        if ("成果基础信息登记填报流程".equals(processInfo.getPdName())){
            return achievementStatisticsDao.findMainInfoByProcessIdAndkey(cxKey,processId,"成果基础信息登记填报流程");
        }
        return null;


    }

    public List<AchievementStatistics> findMainInfoByAchieveProcessId(String  processId) {
        List<AchievementStatistics> list = achievementStatisticsDao.findMainInfoByAchieveProcessId(processId);

        return list;
    }

    public List<AchievementStatistics> findMainInfoByTb(String  processId) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        List<AchievementStatistics> list=new ArrayList<AchievementStatistics>();
        if ("成果基础信息登记总部业务部门审核流程".equals(processInfo.getPdName())){
            AchievementStatistics achievementStatistics = this.findMainInfoByDejiProcessId(processInfo.getId().toString());
            if (achievementStatistics!=null){
                list = achievementStatisticsDao.findMainInfoByTb(achievementStatistics.getProcessId().toString());
            }

        }else {
             list = achievementStatisticsDao.findMainInfoByTb(processId);
            if (list.size()>0){
                for (AchievementStatistics achievementStatistics : list) {
                    if (achievementStatistics.getTechLeaderPeople()==null){
                        TecAchieveConfigTable configTable = tecAchieveConfigTableDao.findByDeptId(achievementStatistics.getBizDepartment(), "总部业务部门配置人");
                        if (configTable!=null){
                            achievementStatistics.setTechLeaderPeople(configTable.getExpertCode());
                        }
                    }
                }
            }
        }

        return list;
    }


    public void saveMaterial(Long processId, String value)  {
        boolean flag=false;
        ProcessInfo processInfo = processService.get(processId);
        boolean datas = StringUtils.contains(value, "datas");

        HashMap<String, Object> formDataOld = formDataService.getProcessData(processInfo.getId());
        String comeInoovate = (String) formDataService.getProcessFieldValue(processId, "comeInoovate");
        String achieveSoruce = (String) formDataService.getProcessFieldValue(processId, "achieveSoruce");
        String projectKeyPage = (String) formDataService.getProcessFieldValue(processId, "projectKey");
        String projectForm = (String) formDataService.getProcessFieldValue(processId, "projectForm");
        if (projectForm==null){
            projectForm= (String) formDataOld.get("projectForm");
        }
        String projectInvestment = (String) formDataService.getProcessFieldValue(processId, "projectInvestment");
        if (projectInvestment==null){
            projectInvestment= (String) formDataOld.get("projectInvestment");
        }
        String projectResponsible = (String) formDataService.getProcessFieldValue(processId, "projectResponsible");
        if (projectResponsible==null){
            projectResponsible= (String) formDataOld.get("projectResponsible");
        }
        String processName = "成果基础信息登记确认流程";
        Calendar calendar = Calendar.getInstance();

        int currentYear = calendar.get(Calendar.YEAR);
        formDataService.setProcessFieldValue(processId,"achiTjYear",currentYear+"");
        StringBuffer stringBuffer = new StringBuffer();
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    int i=1;
                    for (Map<String, Object> values : valueList) {

                        String id_ = values.get("id_") + "";
                        String achieveWriteStatus = (String) values.get("achieveWriteStatus");
                        String promotionContact = values.get("promotionContact") + "";
                        String transferLeadUnit = values.get("transferLeadUnit") + "";
                        String achievementIdent = values.get("achievementIdent") + "";
                        String projectRdInvest = values.get("projectRdInvest") + "";
                        String achievementRdRatio = values.get("achievementRdRatio") + "";
                        String achievementType = values.get("achievementType") + "";
                        String achievementForm = values.get("achievementForm") + "";
                        String achievementName = values.get("achievementName") + "";
                        AchievementStatistics achievementStatistics = this.get(Long.valueOf(id_));
                        if (processId.equals(achievementStatistics.getProcessId())) {
                            achievementStatistics.setAchieveWriteStatus(achieveWriteStatus);
                            achievementStatistics.setPromotionContact(promotionContact);
                            achievementStatistics.setTransferLeadUnit(transferLeadUnit);
                            List<String> unit = innovateBudgetSearchservice.getUnit(transferLeadUnit);
                            if (unit.size() > 0) {
                                achievementStatistics.setAchievementUnitName(unit.get(0));
                            }
                            achievementStatistics.setAchievementIdent(achievementIdent);
                            BigDecimal bigDecimal = new BigDecimal(projectRdInvest);
                            BigDecimal achievementRdRatiobigDecimal = new BigDecimal(achievementRdRatio);
                            achievementStatistics.setAchievementRdInvest(bigDecimal);
                            achievementStatistics.setAchievementRdRatio(achievementRdRatiobigDecimal);
                            achievementStatistics.setAchievementType(achievementType);
                            achievementStatistics.setAchievementForm(achievementForm);
                            achievementStatistics.setAchievementName(achievementName);
                            achievementStatistics.setProjectLeader(projectResponsible==null? "" :projectResponsible);

                            achievementStatistics.setFromInnovPlatform(comeInoovate);
                            achievementStatistics.setProjectName(achieveSoruce);
                            achievementStatistics.setProjectForm(projectForm==null? "" :projectForm);
                            if (projectInvestment!=null){
                                achievementStatistics.setProjectRdInvest(new BigDecimal(projectInvestment));
                            }
                            achievementStatistics.setStatisticYear(String.valueOf(currentYear));
                            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                            //填报人账号
                            Staff currentStaff = null;
                            try {
                                currentStaff = userCenterService.getCurrentStaff();
                                Staff staff = userCenterService.getStaff(achievementStatistics.getPromotionContact());
                                HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());
                                formData.put("confirmPerson", achievementStatistics.getPromotionContact());
                                if ("新增非创新平台项目".equals(comeInoovate)){
                                    String projectForm1 = values.get("projectForm") + "";
                                    String projectResponsible1 = values.get("projectResponsible") + "";
                                    String projectInvestment1 = values.get("projectInvestment") + "";
                                    formData.put("projectForm",projectForm1);
                                    formData.put("projectResponsible",projectResponsible1);
                                    formData.put("projectInvestment",projectInvestment1);
                                }
                                Long processIdNew = processService.create(flowId, null, formData, currentStaff.getCode());
                                ProcessInfo processInfoTB = processService.get(processIdNew);
                                String projectKeyNew="";
                                projectKeyNew=processInfo.getKey() + "-0-" + i;
                                processInfoTB.setKey(processInfo.getKey() + "-0-" + i);
                                processService.update(processInfoTB);
                                achievementStatistics.setAchieveProcessId(processIdNew);

                                //成果编号
                                if (achievementStatistics.getProcessKey()==null){
                                     String projectKey = this.createProjectKey(achievementStatistics.getPromotionContact(),i);
                                    achievementStatistics.setProcessKey(projectKey);
                                }
                                this.update(achievementStatistics);

                                stringBuffer.append(staff.getName() + "【" + achievementStatistics.getPromotionContact() + "】发起成果基础信息登记确认流程,流程编号:" + projectKeyNew + ";");

                                //修改日志
                                //填报流程的日志
                                List<ProcessLog> logListTB = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());

                                if (logListTB.size() > 0) {
                                    for (ProcessLog processLog : logListTB) {
                                        if(!"填报人处理".equals(processLog.getTaskName())){
                                            ProcessLog processLogNew = new ProcessLog();
                                            // 复制所有同名属性
                                            BeanUtils.copyProperties(processLog, processLogNew);
                                            processLogNew.setId(null);
                                            // 设置新的关联关系（覆盖复制过来的）
                                            processLogNew.setProcessInfo(processInfoTB);
                                            processLogService.save(processLogNew);
                                        }
                                    }
                                }
                                List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processIdNew);
                                if (logList.size() > 0) {
                                    //将发起的日志删除,重新生成
                                    processLogService.delete(logList.get(logList.size()-1).getId());
                                    ProcessLog processLog = new ProcessLog();
                                    processLog.setOpt(21L);
                                    processLog.setProcessInfo(processInfoTB);
                                    processLog.setOperator(userCenterService.getCurrentStaffAccount());
                                    processLog.setTime(new Date());
                                    processLog.setTaskName("填报人处理");
                                    processLog.setApp("PC");
                                    processLog.setOptMsg("给"+staff.getName() + "【" + staff.getCode() + "】发起成果基础信息登记填报流程,流程编号:" + projectKeyNew);
                                    processLogService.save(processLog);
                                }
                            } catch (NotLoginException e) {
                                e.printStackTrace();
                            }
                            i++;
                        }else {
                            //是旧流程发起来的,将占比和研发投入修改
                            BigDecimal bigDecimal = new BigDecimal(projectRdInvest);
                            BigDecimal achievementRdRatiobigDecimal = new BigDecimal(achievementRdRatio);
                            achievementStatistics.setAchievementRdInvest(bigDecimal);
                            achievementStatistics.setAchievementRdRatio(achievementRdRatiobigDecimal);
                            this.update(achievementStatistics);

                            //因为这个是登记填报流程,直接登记完成
                            InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(projectKeyPage);
                            if (innovateAchieveTable!=null){
                                innovateAchieveTable.setStatus("登记完成");
                                innovateAchieveTableService.update(innovateAchieveTable);
                            }
                        }
                    }
                }
                //修改填报流程的日志
                ProcessLog processLog = new ProcessLog();
                processLog.setOpt(21L);
                processLog.setProcessInfo(processInfo);
                try {
                    processLog.setOperator(userCenterService.getCurrentStaffAccount());
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
                processLog.setTime(new Date());
                processLog.setTaskName("填报人处理");
                processLog.setApp("PC");
                processLog.setOptMsg("给"+stringBuffer);
                processLogService.save(processLog);
            }
        }
    }

    /**
     * 生成成果编号
     * @param user
     * @param i
     * @return
     */
    public  String  createProjectKey(String user,int i){
        //设置编号
        StringBuilder nextSerial = new StringBuilder();
        Staff staff = userCenterService.getStaff(user);
        nextSerial.append("CG-");
        String province=null;
        Properties sp = new Properties();
        try {
            province = staff.getProvince();
            //province="湖南省";
            if (StringUtils.isNotBlank(province)) {
                province = province.replace("省", "");

                //解决乱码问题
                sp.load(new InputStreamReader(Client.class.getClassLoader().getResourceAsStream("provinceCode.properties"), "UTF-8"));
                String provinceCode = sp.getProperty(province);
                nextSerial.append(provinceCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("生成编号出错");
        }
        if (StringUtils.isNotBlank(province)) {
            nextSerial.append("-");
        }
        nextSerial.append(format.format(new Date()));
        nextSerial.append("-");
        Integer treeNumber = 0000001;


        AchievementStatistics achievementStatistics = achievementStatisticsDao.getDataOneOrder(nextSerial.toString());
        if (achievementStatistics != null) {
            String key = achievementStatistics.getProcessKey();
            if (key == null) {
                // 使用i来生成编码
                nextSerial.append(String.format("%06d", treeNumber ));
            } else {
                if (key.contains(format.format(new Date()))) {
                    int lastIndex = key.lastIndexOf("-");
                    String result = key.substring(lastIndex + 1);
                    // 使用i来递增
                    treeNumber = Integer.valueOf(result) + 1;
                    nextSerial.append(String.format("%06d", treeNumber));
                } else {
                    // 使用i来生成编码
                    nextSerial.append(String.format("%06d", treeNumber ));
                }
            }
        } else {
            // 使用i来生成编码
            nextSerial.append(String.format("%06d", treeNumber ));
        }

        return nextSerial.toString();
    }

    /**
     * 查询除了自己的其他未结束成果流程
     * @param processId
     * @return
     */
    public  List<AchievementStatistics> findAllAchieveData(String processId){
        return achievementStatisticsDao.findAllAchieveData(processId);
    }

    /**
     * 查询审核结果
     * todo 去补充其他人审批
     * @param processId
     * @return
     */
    public List<Map<String, Object>> queryResultMessage(Long processId) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        HashMap<String, Object> data = new HashMap<String, Object>();
        Map<String, String> map = achievementStatisticsDao.queryResult(processId);
        if(map!=null){

            String confirmperson = map.get("CONFIRMPERSON") + "";
            String confirmResult = map.get("CONFIRMRESULT") + "";

            String confirmTimeObj = map.get("CONFIRMTIME1");

            String confirmOption = map.get("CONFIRMOPTION") + "";

            String vgbmldr = map.get("VGBMLDR") + "";
            String vgbmldrResult = map.get("VGBMLDRRESULT") + "";


            Object vgbmldrTimeObj = map.get("VGBMLDRTIME1");

            String vgbmldrOp = map.get("VGBMLDROP") + "";

            if (StringUtils.isNotBlank(confirmResult) && !"null".equals(confirmResult)){
                data.put("role","成果推广联系人");
                Staff staff = userCenterService.getStaff(confirmperson);
                data.put("name",staff.getName());
                data.put("time",confirmTimeObj);
                data.put("result",confirmResult);
                if ("不通过".equals(confirmResult)){
                    data.put("confirmOption",confirmOption);
                }
                list.add(data);
                data = new HashMap<String, Object>();
                if (StringUtils.isNotBlank(vgbmldrResult) && !"null".equals(vgbmldrResult)){
                    data.put("role","成果推广部门领导审核");
                    Staff staff1 = userCenterService.getStaff(vgbmldr);
                    data.put("name",staff1.getName());
                    data.put("time",vgbmldrTimeObj);
                    data.put("result",vgbmldrResult);
                    if ("不通过".equals(vgbmldrResult)){
                        data.put("confirmOption",vgbmldrOp);
                    }
                    list.add(data);
                }
            }
            List<AchievementStatistics> mainInfoByAchieveProcessId = this.findMainInfoByAchieveProcessId(processId.toString());
            if (mainInfoByAchieveProcessId.size()>0){
                AchievementStatistics achievementStatistics = mainInfoByAchieveProcessId.get(0);
                if (achievementStatistics.getTechInterfaceResult()!=null){
                    data = new HashMap<String, Object>();
                    data.put("role","科技创新接口人审核");
                    String techInnovateJkr = (String) formDataService.getProcessFieldValue(achievementStatistics.getProcessId(), "techInnovateJkr");
                    Date techInnovateJkrTime = (Date) formDataService.getProcessFieldValue(achievementStatistics.getProcessId(), "techInnovateJkrTime");
                    Staff staff1 = userCenterService.getStaff(techInnovateJkr);
                    data.put("name",staff1.getName());
                    data.put("time",sdf.format(techInnovateJkrTime));
                    data.put("result",achievementStatistics.getTechInterfaceResult());
                    if ("不通过".equals(achievementStatistics.getTechInterfaceResult())){
                        data.put("confirmOption",achievementStatistics.getTechInterfaceReason());
                    }
                    list.add(data);
                }
                if (achievementStatistics.getTechLeaderResult()!=null){
                    data = new HashMap<String, Object>();
                    data.put("role","科创部管理员审核");
                    String technicalLeaderPerson = (String) formDataService.getProcessFieldValue(achievementStatistics.getProcessId(), "technicalLeaderPerson");
                    Date technicalLeaderTime = (Date) formDataService.getProcessFieldValue(achievementStatistics.getProcessId(), "technicalLeaderTime");
                    Staff staff1 = userCenterService.getStaff(technicalLeaderPerson);
                    data.put("name",staff1.getName());
                    data.put("time",sdf.format(technicalLeaderTime));
                    data.put("result",achievementStatistics.getTechLeaderResult());
                    if ("不通过".equals(achievementStatistics.getTechLeaderResult())){
                        data.put("confirmOption",achievementStatistics.getTechLeaderReason());
                    }
                    list.add(data);
                }
            }


        }


        return list;
    }


    /**
     * 科技创新接口人审核
     * @param processId
     * @param value
     */
    public void saveMaterialNew(Long processId, String value)  {
        boolean flag=false;
        ProcessInfo processInfo = processService.get(processId);
        boolean datas = StringUtils.contains(value, "datas");
        int i=0;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    for (Map<String, Object> values : valueList) {
                        String id_ = values.get("id_") + "";
                        String autidResult = (String) values.get("autidResult");
                        Object autidExplain =  values.get("autidExplain");
                        AchievementStatistics achievementStatistics = this.get(Long.valueOf(id_));
                        achievementStatistics.setTechInterfaceResult(autidResult);
                        if (!"".equals(autidExplain)){
                            achievementStatistics.setTechInterfaceReason(autidExplain.toString());
                        }
                        this.update(achievementStatistics);
                    }
                }
            }
        }

    }

    /**
     * 科创管理员审核
     * @param processId
     * @param value
     */
    public void saveMaterialNewSh(Long processId, String value)  {
        boolean flag=false;
        ProcessInfo processInfo = processService.get(processId);

        //是否需要总部业务部门审核
        String needZbWork = formDataService.getProcessFieldValue(processId, "needZbWork")+"";
        boolean datas = StringUtils.contains(value, "datas");
        int i=0;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    for (Map<String, Object> values : valueList) {
                        String id_ = values.get("id_") + "";
                        String autidResult = (String) values.get("autidResult");
                        Object autidExplain =  values.get("autidExplain");
                        String techLeaderPeople = (String) values.get("techLeaderPeople");
                        AchievementStatistics achievementStatistics = this.get(Long.valueOf(id_));
                        achievementStatistics.setTechLeaderPeople(techLeaderPeople);

                        achievementStatistics.setTechLeaderResult(autidResult);
                        if (!"".equals(autidExplain)){
                            achievementStatistics.setTechLeaderReason(autidExplain.toString());
                        }
                        this.update(achievementStatistics);
                    }
                }
            }
        }
    }
    public  AchievementStatistics findMainInfoByDejiProcessId(String processId){
        return achievementStatisticsDao.findMainInfoByDejiProcessId(processId);
    }

    /**
     * 通过总部业务部门审核流程查询数据
     * @param processId
     * @return
     */
    public List<AchievementStatistics> getInnovateDataZbWorkProcessId(String  processId) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if (processInfo!=null){
            List<AchievementStatistics> list=new ArrayList<AchievementStatistics>();
            AchievementStatistics achievementStatistics = this.findMainInfoByDejiProcessId(processInfo.getId().toString());
            if (achievementStatistics!=null){
                list.add(achievementStatistics);
            }
            return list;
        }else {
            return null;
        }
    }

    public List<AchievementStatistics> findMainInfoByCxkey(String  cxKey) {
        return achievementStatisticsDao.findMainInfoByProcessId(cxKey);
    }

    public String getIsCanDj(String key){
        boolean flag=false;
        List<AchievementStatistics> mainInfoByProcessId = this.findMainInfoByProcessId(key);
        if (mainInfoByProcessId.size()>0){
            for (AchievementStatistics achievementStatistics : mainInfoByProcessId) {
                if ("已完成".equals(achievementStatistics.getAchieveStatus())){
                    flag=true;
                    break;
                }
            }
        }
        if (flag){
            return "0";
        }else {
            //无需登记为灰色
            return "1";
        }
    }

    public  AchievementStatistics queryByProcessId(String processId){
        return achievementStatisticsDao.findMainInfoByDejiProcessId(processId);
    }
}
