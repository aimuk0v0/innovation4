package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateProblemDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ChiefEngineerDetailsDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.MessageMaintenanceConfirmDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentTopicInformationDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentProjectInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentSubtopicInformation;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:总工信息维护确认流程
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class MessageMaintenanceConfirmService extends BaseService<Serializable> {

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private InnovateProblemDao innovateProblemDao;
    @Autowired
    private ChiefEngineerDetailsDao chiefEngineerDetailsDao;
    @Autowired
    private MessageMaintenanceConfirmDao messageMaintenanceConfirmDao;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private SedimentProjectInformationService sedimentProjectInformationService;
    @Autowired
    private MessageMaintenanceService messageMaintenanceService;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private SedimentTopicInformationDao sedimentTopicInformationDao;

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    //给科创部发起【总工信息维护确认流程-科创部确认】任务 processId 代表着创新项目的流程ID 774284
    public String createMessageConfirmFlow(Long processId){
        logger.info(" 给科创部发起【总工信息维护确认流程-科创部确认】任务 "+processId);
        String budgetLeader = (String) formDataService.getProcessFieldValue(processId, "budgetLeader");//项目负责人
        Boolean temValue = false;//temValue代表着是否需要给科创部发送【总工信息维护确认流程-科创部确认】任务，false，代表不需要
        Staff budgetLeaderStaff = userCenterService.getStaff(budgetLeader);
        List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(processId);
        if (budgetLeaderStaff != null){
            ChiefEngineerDetails details = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(budgetLeader);
            if (details != null){
                //说明已经录入总工库
                this.insertSedimentProjectInformation(processId,budgetLeader,details);
            }else {
                List<Map<Object, Object>> list = messageMaintenanceConfirmDao.haveInTransitDocuments(budgetLeader);
                if (workloadInfos != null && workloadInfos.size()>0){
                    //说明有子课题负责人
                    Set<String> actors = new HashSet<String>();
                    for (InnovateProblem workloadInfo : workloadInfos) {
                        String staffAccount = workloadInfo.getStaffAccount();
                        Staff staffAccountStaff = userCenterService.getStaff(staffAccount);
                        if (staffAccountStaff != null){
                            if (budgetLeaderStaff != null && budgetLeader.equals(staffAccount)){
                                continue;
                            }
                            actors.add(staffAccount);
                        }
                    }
                    for (String staffAccount : actors) {
                        ChiefEngineerDetails detailsNew = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(staffAccount);
                        if (detailsNew != null){
                            //说明已经录入总工库--子课题
                            this.insertSedimentProjectInformation(processId,staffAccount,detailsNew);
                        }
                    }

                }
                if (list.size()==0){
                    //说明不存在在途单
                    String s = this.sendConfirmTask(processId);
                    return s;
                }
            }
        }

        if (workloadInfos != null && workloadInfos.size()>0){
            //说明有子课题负责人
            Set<String> actors = new HashSet<String>();
            for (InnovateProblem workloadInfo : workloadInfos) {
                String staffAccount = workloadInfo.getStaffAccount();
                Staff staffAccountStaff = userCenterService.getStaff(staffAccount);
                if (staffAccountStaff != null){
                    if (budgetLeaderStaff != null && budgetLeader.equals(staffAccount)){
                        continue;
                    }
                    actors.add(staffAccount);
                }
            }
            for (String staffAccount : actors) {
                ChiefEngineerDetails details = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(staffAccount);
                if (details != null){
                    //说明已经录入总工库--子课题
                    this.insertSedimentProjectInformation(processId,staffAccount,details);
                }else {
                    List<Map<Object, Object>> list = messageMaintenanceConfirmDao.haveInTransitDocuments(staffAccount);
                    if (list.size()==0){
                        //说明不存在在途单
                        temValue = true;
                        break;
                    }
                }
            }
            if (temValue){
                String s = this.sendConfirmTask(processId);
                return s;
            }
        }else {
            //说明没有子课题负责人
        }
        return "success";
    }

    //系统自动将研发项目“项目名称、是否属于公司项目、项目立项计划日期、项目立项完成日期、项目结项计划完成日期、
    // 项目负责人、项目类型、项目归属业务”添加至该“项目负责人/子课题负责人”的项目信息中，并邮件通知项目负责人/子课题负责人
    public void insertSedimentProjectInformation(Long processId,String staffCode,ChiefEngineerDetails details){
        List<Map<String, Object>> list = messageMaintenanceConfirmDao.queryInnovateProjectByProcessId(processId);
        if (list.size()>0){
            List<SedimentProjectInformation> projectInformationList = sedimentProjectInformationService.getSedimentProjectInformationList(staffCode);
            SedimentProjectInformation projectInformation = new SedimentProjectInformation();
            projectInformation.setStaffCode(staffCode);
            Object KEY_ = list.get(0).get("KEY_");
            if (KEY_ != null && StringUtils.isNotEmpty(KEY_.toString())){
                projectInformation.setProjectKey(KEY_.toString());
            }
            Object projectname = list.get(0).get("PROJECTNAME");
            if (projectname != null){
                projectInformation.setProjectName(projectname.toString());
                projectInformation.setCompanyProject("是");
            }
            Object researchUnit = list.get(0).get("RESEARCHUNIT");
            if (researchUnit != null && StringUtils.isNotEmpty(researchUnit.toString())){
                projectInformation.setResearchUnitId(Long.valueOf(researchUnit.toString()));
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Object projectApprovalDate = list.get(0).get("PROJECT_APPROVAL_DATE");
            if (projectApprovalDate != null){
                try {
                    projectInformation.setProjectCompleteDate(sdf.parse(projectApprovalDate.toString()));

                    List<Date> dateList = new ArrayList<Date>();
                    dateList.add(sdf.parse(projectApprovalDate.toString()));
                    if (details.getFirstProjectComplete() != null){
                        dateList.add(details.getFirstProjectComplete());
                    }
                    Collections.sort(dateList);
                    Date firstDate = dateList.get(0);
                    details.setFirstProjectComplete(firstDate);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object projectSetEndDate = list.get(0).get("PROJECT_SET_END_DATE");
            if (projectSetEndDate != null){
                try {
                    projectInformation.setProjectPlanDate(sdf.parse(projectSetEndDate.toString()));

                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object xmjxPlanDate = list.get(0).get("XMJX_PLAN_DATE");
            if (xmjxPlanDate != null && StringUtils.isNotEmpty(xmjxPlanDate.toString())){
                try {
                    projectInformation.setConclusionPlanDate(sdf.parse(xmjxPlanDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object xmjxAntualEndDate = list.get(0).get("XMJX_ANTUAL_END_DATE");
            if (xmjxAntualEndDate != null && StringUtils.isNotEmpty(xmjxAntualEndDate.toString())){
                try {
                    projectInformation.setConclusionCompleteDate(sdf.parse(xmjxAntualEndDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object projectmanager = list.get(0).get("PROJECTMANAGER");
            if (projectmanager != null){
                projectInformation.setProjectLeader(projectmanager.toString());
            }
            Object projectType = list.get(0).get("PROJECT_TYPE");
            if (projectType != null){
                projectInformation.setProjectType(projectType.toString());
            }
            Object vestingBusiness = list.get(0).get("VESTING_BUSINESS");
            if (vestingBusiness != null){
                projectInformation.setProjectBusiness(vestingBusiness.toString());
            }
            if (projectInformationList!=null){
                projectInformation.setSortOrder(Long.valueOf(projectInformationList.size()+1));
            }else {
                projectInformation.setSortOrder(1L);
            }
            Object profession = list.get(0).get("PROFESSION");
            if (profession != null && StringUtils.isNotEmpty(profession.toString())){
                String professionStr = profession.toString();
                // 判断是否以 "领域" 结尾，如果不是则拼接
                if (!professionStr.endsWith("领域")) {
                    professionStr = professionStr + "领域";
                }
                projectInformation.setKeyAreas(professionStr);
            }
            //生成随机数14位
            Random random = new Random();
            StringBuilder sb = new StringBuilder();
            // 首位 1-9（避免 0 开头），后续 13 位 0-9
            sb.append(random.nextInt(9) + 1); // 第一位 1-9
            for (int i = 0; i < 13; i++) {
                sb.append(random.nextInt(10)); // 后续位 0-9
            }
            messageMaintenanceService.sedimentData(processId.toString(), sb.toString());
            projectInformation.setFileLinkId(sb.toString());
            sedimentProjectInformationService.save(projectInformation);
            List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(processId);
            if (workloadInfos != null && workloadInfos.size()>0) {
                StringBuilder stringBuilder = new StringBuilder();
                Long projectInformationId = projectInformation.getId();
                //说明有子课题负责人
                for (int i = 0; i < workloadInfos.size(); i++) {
                    String staffAccount = workloadInfos.get(i).getStaffAccount();
                    if (i==(workloadInfos.size()-1)){
                        stringBuilder.append(staffAccount);
                    }else {
                        stringBuilder.append(staffAccount).append(",");
                    }
                    Staff staffAccountStaff = userCenterService.getStaff(staffAccount);
                    SedimentSubtopicInformation subtopicInformation = new SedimentSubtopicInformation();
                    subtopicInformation.setProjectInformationId(projectInformationId);
                    subtopicInformation.setSubProjectCode(staffAccountStaff.getCode());
                    subtopicInformation.setSubProjectName(staffAccountStaff.getName());
                    subtopicInformation.setTopicName(workloadInfos.get(i).getProblemName());
                    subtopicInformation.setNumber(Long.valueOf(i+1));
                    sedimentTopicInformationDao.save(subtopicInformation);
                }
                projectInformation.setSubProjectLeader(stringBuilder.toString());
                sedimentProjectInformationService.save(projectInformation);
            }
            details.setChangeTime(new Date());
            chiefEngineerDetailsDao.update(details);
            /*StringBuffer message=new StringBuffer();
            Staff staff = userCenterService.getStaff(staffCode);
            message.append(staff.getName()+"，");
            message.append("您好，");
            String title = "总工信息维护通知";
            message.append(projectname+"，");
            message.append("已通过科技创新部总经理审批，系统已将部分项目信息添加至总工项目信息中，请及时在创新管理平台-总工信息维护模块补全项目具体信息");
            logger.info("进入2+++++++++"+staff.getCode());
            if (staff != null) {
                SendMailMessage sendMailMessage = new SendMailMessage();
                sendMailMessage.setReToEmail(staff.getEmail());
                sendMailMessage.setSubject(title);
                sendMailMessage.setText(message.toString());
                sendMailMessage.setIsSSL(1);
                sendMailMessage.setProcessId(Long.valueOf(processId));
                String email1 = staff.getEmail();
                if (email1 != null) {
                    try {
                        emailMessageLogService.sendEmail(sendMailMessage, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }*/
        }
    }

    //给科创部发送【总工信息维护确认流程-科创部确认】任务
    public String sendConfirmTask(Long processId){
        ProcessInfo processInfo = processService.get(processId);
        HashMap<String, Object> formData = new HashMap<String, Object>();
        String projectNameBudget = (String) formDataService.getProcessFieldValue(processId, "projectNameBudget");//项目名称
        String budgetCoding = (String) formDataService.getProcessFieldValue(processId, "budgetCoding");//预算编码

        String insertReserve = (String) formDataService.getProcessFieldValue(processId, "insertReserve");//新增/结转
        Object projectApprovalDate = formDataService.getProcessFieldValue(processId, "projectApprovalDate");//立项批复日期
        String cooperationNumber = (String) formDataService.getProcessFieldValue(processId, "cooperationNumber");//拟合作伙伴数量
        String projectType = (String) formDataService.getProcessFieldValue(processId, "projectType");//项目类型
        String vestingBusiness = (String) formDataService.getProcessFieldValue(processId, "vestingBusiness");//项目归属业务
        String budgetLeader = (String) formDataService.getProcessFieldValue(processId, "budgetLeader");//项目负责人
        InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "科创部审核", "总工信息维护流程");
        InnovativeInfo mainInfoByProcessId = innovateBudgetInfoService.findMainInfoByProcessId(processId);
        if (mainInfoByProcessId != null) {
            String researchanddeunit = mainInfoByProcessId.getResearchanddeunit();
            formData.put("researchAndDeUnit1",researchanddeunit);
        }
        formData.put("projectNameBudget",projectNameBudget);
        formData.put("processId",processId.toString());
        formData.put("projectKey",processInfo.getKey());
        formData.put("budgetCoding",budgetCoding);
        if (StringUtils.isNotEmpty(insertReserve)){
            if (insertReserve.equals("1")){
                formData.put("insertReserve","新增");
            }else if (insertReserve.equals("0")){
                formData.put("insertReserve","新增");
            }else {
                formData.put("insertReserve",insertReserve);
            }
        }

        formData.put("projectApprovalDate",projectApprovalDate);
        formData.put("cooperationNumber",cooperationNumber);
        formData.put("projectType",projectType);
        formData.put("vestingBusiness",vestingBusiness);
        formData.put("budgetLeader",budgetLeader);
        formData.put("appover",innovateConfigRole.getAccount());
        formData.put("&title", projectNameBudget+"-总工信息维护确认任务");
        Long newProcessId = null;
        try {
//            newProcessId = processService.create("总工信息维护确认流程", -1L, formData);
            Long flowId = flowService.getProcessDefinitionDTO("总工信息维护确认流程").getId();
            newProcessId = processService.create(flowId, null, formData,innovateConfigRole.getAccount());
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        ProcessInfo info = processService.get(newProcessId);
        info.setTitle(projectNameBudget+"-总工信息维护确认任务");
        String serial = messageMaintenanceService.nextSerial("ZG-");
        info.setKey(serial);
        processService.update(info);

        //修改流转日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(info.getId());
        ProcessLog processLog=null;
        if (logList.size() > 0) {
            processLog = logList.get(logList.size() - 1);
        }
        processLog.setOperator("系统");
        processLog.setOptMsg("发起工单，工单号："+serial);
        processLogService.update(processLog);
        return newProcessId.toString();
    }

    /**
     * 系统发起-总工信息维护流程
     * @param processId
     * @return
     */
    public String systemCreateMessageFlow(Long processId){
        String budgetLeader = (String) formDataService.getProcessFieldValue(processId, "budgetLeader");//项目负责人
        ChiefEngineerDetails budgetLeaderDetails = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(budgetLeader);
        if (budgetLeaderDetails == null) {
            //说明未录入总工库
            List<Map<String, Object>> mapList = messageMaintenanceService.submitCheck(budgetLeader);
            if (mapList.size() == 0){
                //说明项目负责人不存在“在途总工信息维护工单”
                //发待办
                this.sendPreInitiated(budgetLeader,processId);
            }
        }
        List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(processId);
        if (workloadInfos != null){
            for (InnovateProblem workloadInfo : workloadInfos) {
                ChiefEngineerDetails staffAccountDetails = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(workloadInfo.getStaffAccount());
                if (staffAccountDetails == null) {
                    //说明未录入总工库
                    List<Map<String, Object>> list = messageMaintenanceService.submitCheck(workloadInfo.getStaffAccount());
                    if (list.size() == 0){
                        //说明子课题负责人不存在“在途总工信息维护工单”
                        //发待办
                        this.sendPreInitiated(workloadInfo.getStaffAccount(),processId);
                    }
                }
            }
        }
        return null;
    }

    public void sendPreInitiated(String staffAccount,Long processId){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String format = dateFormat.format(new Date());//时间戳
        String staffName = userCenterService.getStaff(staffAccount).getName();
        String processTitle=format+"总工信息维护-"+staffName+"-系统推送";

        //修改标题

        HashMap<String, Object> formData = new HashMap<String, Object>();
        formData.put("systemCreate","是");
        formData.put("staffAccount",staffAccount);
        formData.put("&title", processTitle);
        Long newProcessId = null;
        try {
            newProcessId = processService.create("总工信息维护流程", -1L, formData);
//            Long flowId = flowService.getProcessDefinitionDTO("总工信息维护流程").getId();
//            newProcessId = processService.create(flowId, null, formData,staffAccount);
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        ProcessInfo processInfo = processService.get(newProcessId);
        String serial = messageMaintenanceService.nextSerial("ZG-");

        processInfo.setKey(serial);
        processInfo.setTitle(processTitle);
        processService.update(processInfo);
        //修改流转日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        ProcessLog processLog=null;
        if (logList.size() > 0) {
            processLog = logList.get(logList.size() - 1);
        }
        processLog.setOperator("系统");
        processLog.setOptMsg("发起工单，工单编号："+serial);
        processLogService.update(processLog);

        List<Map<String, Object>> list = messageMaintenanceConfirmDao.queryInnovateProjectByProcessId(processId);
        if (list.size()>0){
            SedimentProjectInformation projectInformation = new SedimentProjectInformation();
            projectInformation.setStaffCode(staffAccount);
            Object KEY_ = list.get(0).get("KEY_");
            if (KEY_ != null && StringUtils.isNotEmpty(KEY_.toString())){
                projectInformation.setProjectKey(KEY_.toString());
            }
            Object projectname = list.get(0).get("PROJECTNAME");
            if (projectname != null){
                projectInformation.setProjectName(projectname.toString());
                projectInformation.setCompanyProject("是");
            }
            Object researchUnit = list.get(0).get("RESEARCHUNIT");
            if (researchUnit != null && StringUtils.isNotEmpty(researchUnit.toString())){
                projectInformation.setResearchUnitId(Long.valueOf(researchUnit.toString()));
            }
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Object projectApprovalDate = list.get(0).get("PROJECT_APPROVAL_DATE");
            if (projectApprovalDate != null){
                try {
                    projectInformation.setProjectCompleteDate(sdf.parse(projectApprovalDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object projectSetEndDate = list.get(0).get("PROJECT_SET_END_DATE");
            if (projectSetEndDate != null){
                try {
                    projectInformation.setProjectPlanDate(sdf.parse(projectSetEndDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object xmjxPlanDate = list.get(0).get("XMJX_PLAN_DATE");
            if (xmjxPlanDate != null && StringUtils.isNotEmpty(xmjxPlanDate.toString())){
                try {
                    projectInformation.setConclusionPlanDate(sdf.parse(xmjxPlanDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object xmjxAntualEndDate = list.get(0).get("XMJX_ANTUAL_END_DATE");
            if (xmjxAntualEndDate != null && StringUtils.isNotEmpty(xmjxAntualEndDate.toString())){
                try {
                    projectInformation.setConclusionCompleteDate(sdf.parse(xmjxAntualEndDate.toString()));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            Object projectmanager = list.get(0).get("PROJECTMANAGER");
            if (projectmanager != null){
                projectInformation.setProjectLeader(projectmanager.toString());
            }
            Object projectType = list.get(0).get("PROJECT_TYPE");
            if (projectType != null){
                projectInformation.setProjectType(projectType.toString());
            }
            Object vestingBusiness = list.get(0).get("VESTING_BUSINESS");
            if (vestingBusiness != null){
                projectInformation.setProjectBusiness(vestingBusiness.toString());
            }
            projectInformation.setSortOrder(1L);
            Object profession = list.get(0).get("PROFESSION");
            if (profession != null && StringUtils.isNotEmpty(profession.toString())){
                String professionStr = profession.toString();
                // 判断是否以 "领域" 结尾，如果不是则拼接
                if (!professionStr.endsWith("领域")) {
                    professionStr = professionStr + "领域";
                }
                projectInformation.setKeyAreas(professionStr);
            }
            //生成随机数14位
            Random random = new Random();
            StringBuilder sb = new StringBuilder();
            // 首位 1-9（避免 0 开头），后续 13 位 0-9
            sb.append(random.nextInt(9) + 1); // 第一位 1-9
            for (int i = 0; i < 13; i++) {
                sb.append(random.nextInt(10)); // 后续位 0-9
            }
            messageMaintenanceService.sedimentData(processId.toString(), sb.toString());
            projectInformation.setFileLinkId(sb.toString());
            sedimentProjectInformationService.save(projectInformation);
            List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(processId);
            if (workloadInfos != null && workloadInfos.size()>0) {
                StringBuilder stringBuilder = new StringBuilder();
                Long projectInformationId = projectInformation.getId();
                //说明有子课题负责人
                for (int i = 0; i < workloadInfos.size(); i++) {
                    String subAccount = workloadInfos.get(i).getStaffAccount();
                    if (i==(workloadInfos.size()-1)){
                        stringBuilder.append(subAccount);
                    }else {
                        stringBuilder.append(subAccount).append(",");
                    }
                    Staff staffAccountStaff = userCenterService.getStaff(subAccount);
                    SedimentSubtopicInformation subtopicInformation = new SedimentSubtopicInformation();
                    subtopicInformation.setProjectInformationId(projectInformationId);
                    subtopicInformation.setSubProjectCode(staffAccountStaff.getCode());
                    subtopicInformation.setSubProjectName(staffAccountStaff.getName());
                    subtopicInformation.setTopicName(workloadInfos.get(i).getProblemName());
                    subtopicInformation.setNumber(Long.valueOf(i+1));
                    sedimentTopicInformationDao.save(subtopicInformation);
                }
                projectInformation.setSubProjectLeader(stringBuilder.toString());
                sedimentProjectInformationService.update(projectInformation);
            }
        }
    }
}
