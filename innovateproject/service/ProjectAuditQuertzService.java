package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.extend.innovatev2.thesisMonograph.launchFlow.InitiatorEntryController;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateProblemDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ChiefEngineerDetailsDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.MessageMaintenanceConfirmDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentProjectInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkProjectInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SedimentProjectInformationService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ZgkProjectInformationService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 总工项目自动稽核定时任务服务类
 */
@Service
public class ProjectAuditQuertzService {

    @Autowired
    private ChiefEngineerDetailsDao chiefEngineerDetailsDao;

    @Autowired
    private MessageMaintenanceService messageMaintenanceService;

    @Autowired
    private InnovateProblemDao innovateProblemDao;
    @Autowired
    private ZgkProjectInformationService zgkProjectInformationService;

    @Autowired
    private MessageMaintenanceConfirmDao messageMaintenanceConfirmDao;

    @Autowired
    private SedimentProjectInformationService sedimentProjectInformationService;

    
    private  static final Log log = LogFactory.getLog(ProjectAuditQuertzService.class);

    /**
     * 执行总工项目自动稽核任务
     */
    public void executeProjectAudit() {
        log.info("开始执行总工项目自动稽核任务");
        try {
            job();
            log.info("总工项目自动稽核任务执行完成");
        } catch (Exception e) {
            log.error("执行总工项目自动稽核任务时发生异常", e);
        }
    }
    

    
    public void job() {
        log.info("开始执行job方法");
        //获取所有没有在途单的总工
        List<String> zgk = chiefEngineerDetailsDao.getZgk();
        log.info("获取到没有在途单的总工数量: " + (zgk != null ? zgk.size() : 0));
        
        //获取所有审批完成创新项目
        List<Map<Object, Object>> innovateProjectInfo = chiefEngineerDetailsDao.getInnovateProjectInfo();
        log.info("获取到审批完成的创新项目数量: " + (innovateProjectInfo != null ? innovateProjectInfo.size() : 0));
        
        //记录所有项目负责人和总工的对应关系
        HashMap<String, List<Map<Object, Object>>> projectManagerToZgkMap = new HashMap<String, List<Map<Object, Object>>>();
        //将项目负责人和总工信息匹配为map对应关系
        if (innovateProjectInfo != null) {
            for (Map<Object, Object> project : innovateProjectInfo) {
                if (project == null) {
                    continue;
                }
                Object projectManagerObj = project.get("PROJECTMANAGER");
                String projectManager = projectManagerObj.toString();
                //记录项目负责人和总工的对应关系
                List<Map<Object, Object>> zgkProjects = projectManagerToZgkMap.get(projectManager);
                if(zgkProjects == null){
                    zgkProjects = new ArrayList<Map<Object, Object>>();
                }
                zgkProjects.add(project);
                projectManagerToZgkMap.put(projectManager, zgkProjects);

                //查询子课题
                Object pid =  project.get("PROCESS_ID");
                //记录子课题负责人和项目的关系
                if(pid == null || pid.toString().isEmpty()){
                    continue;
                }
                Long processId;
                try {
                    processId = Long.parseLong(pid.toString());
                } catch (NumberFormatException e) {
                    log.error("解析process_id为Long类型时发生异常: " + pid, e);
                    continue;
                }
                List<InnovateProblem> innovateProblems = innovateProblemDao.getDataByProcessId(processId);
                if (innovateProblems == null || innovateProblems.isEmpty()) {
                    log.warn("该项目没有子课题,跳过: " + project);
                    continue;
                }

                for (InnovateProblem problem : innovateProblems) {
                    if (problem == null) {
                        continue;
                    }
                    String StaffAccount = problem.getStaffAccount();
                    if (StaffAccount == null || StaffAccount.isEmpty()) {
                        continue;
                    }
                    //如果子课题负责人和项目负责人相同，则跳过
                    if(StaffAccount.equals(projectManager)){
                        continue;
                    }
                    //记录子课题负责人和项目的对应关系
                    List<Map<Object, Object>> problemZgkProjects = projectManagerToZgkMap.get(StaffAccount);
                    if(problemZgkProjects == null){
                        problemZgkProjects = new ArrayList<Map<Object, Object>>();
                    }
                    problemZgkProjects.add(project);
                    projectManagerToZgkMap.put(StaffAccount, problemZgkProjects);
                }

            }
        }
        log.info("项目负责人与总工映射关系构建完成，涉及项目负责人数量: " + projectManagerToZgkMap.size());
        log.info("项目负责人与总工映射关系构建完成，涉及项目负责人: " + projectManagerToZgkMap.keySet());

        int chiefEngineerCount = 0;
        int processedChiefEngineerCount = 0;
        //遍历所有总工
        if (zgk != null) {
            chiefEngineerCount = zgk.size();
            for (String zg : zgk) {
                if (zg == null || zg.isEmpty()) {
                    continue;
                }
                //获取总工信息
                ChiefEngineerDetails details = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(zg);
                if (details == null) {
                    log.warn("未找到账号为 " + zg + " 的总工信息");
                    continue;
                }
                Long processId = details.getProcessId();
                String chiefEngineerCode = details.getChiefEngineerCode();
                log.info("处理总工[" + zg + "]，流程ID: " + processId);
                
                //获取总工关联的项目
                List<Map<Object, Object>> zgkProjectInfo = chiefEngineerDetailsDao.getZgkProjectInfo(processId);
                log.info("总工[" + zg + "]关联的项目数量: " + (zgkProjectInfo != null ? zgkProjectInfo.size() : 0));
                
                //获取当前项目负责人的所有项目
                List<Map<Object, Object>> projectManagerProjects = projectManagerToZgkMap.get(zg);
                log.info("项目负责人[" + zg + "]负责的项目数量: " + (projectManagerProjects != null ? projectManagerProjects.size() : 0));
                
                // 获取缺失的项目
                List<Map<Object, Object>> missingProjects = getCompareResult(zgkProjectInfo, projectManagerProjects);
                log.info("总工[" + zg + "]缺失的项目数量: " + (missingProjects != null ? missingProjects.size() : 0));

                //获取沉淀表中的项目
                List<SedimentProjectInformation> sedimentProjects = sedimentProjectInformationService.getSedimentProjectInformationList(zg);
                log.info("沉淀表中[" + zg + "]负责的项目数量: " + (sedimentProjects != null ? sedimentProjects.size() : 0));

                //获取缺失的沉淀项目
                List<Map<Object, Object>> missingSedimentProjects = getMissingSedimentProjects(sedimentProjects, projectManagerProjects);
                log.info("总工[" + zg + "]缺失的沉淀项目数量: " + (missingSedimentProjects != null ? missingSedimentProjects.size() : 0));

                //如果存在缺失项目，则补全信息存入关联表
                completeMissingProjects(missingProjects, processId);
                //获取缺失的沉淀项目,则存入沉淀表
                completeMissingSedimentProjects(missingSedimentProjects,details,zg);
                processedChiefEngineerCount++;
            }
        }
        log.info("job方法执行完成，总工总数: " + chiefEngineerCount + "，已处理总工数量: " + processedChiefEngineerCount);
    }
    /**
     * 对比当前总工关联的项目和当前所有的项目，找出缺失的项目信息
     * @param relatedProjects 总工关联的项目列表
     * @param allProjects 所有项目列表
     * @return 缺失的项目信息列表
     */
    public List<Map<Object, Object>> getCompareResult(List<Map<Object, Object>> relatedProjects, List<Map<Object, Object>> allProjects) {
        log.debug("开始执行getCompareResult方法");
        log.info("参数: relatedProjects=" + relatedProjects + ", allProjects=" + allProjects);
        List<Map<Object, Object>> missingProjects = new ArrayList<Map<Object, Object>>();

        // 创建一个集合存储关联项目中的项目名称
        List<String> relatedProjectNames = new ArrayList<String>();
        if (relatedProjects != null && !relatedProjects.isEmpty()) {
            for (Map<Object, Object> relatedProject : relatedProjects) {
                if (relatedProject == null) {
                    continue;
                }
                Object projectNameObj = relatedProject.get("PROJECT_NAME");
                if (projectNameObj != null) {
                    relatedProjectNames.add(projectNameObj.toString());
                }
            }
        }
        log.info("关联项目名称数量: " + relatedProjectNames.size());
        log.info("关联项目名称: " + relatedProjectNames);

        // 遍历所有项目，找出在关联项目中不存在的项目
        int missingCount = 0;
        if (allProjects != null && !allProjects.isEmpty()) {
            for (Map<Object, Object> project : allProjects) {
                if (project == null) {
                    continue;
                }
                Object projectNameObj = project.get("PROJECTNAME");
                if (projectNameObj != null) {
                    String projectName = projectNameObj.toString();
                    if (!relatedProjectNames.contains(projectName)) {
                        missingProjects.add(project);
                        missingCount++;
                    }
                }
            }
        }
        log.info("找到缺失的项目数量: " + missingCount);
        log.info("缺失的项目信息: " + missingProjects);
        log.info("getCompareResult方法执行完成");
        return missingProjects;
    }

    /**
     * 对比当前总工关联的沉淀项目和当前所有的沉淀项目，找出缺失的项目信息
     * @param relatedProjects 总工关联的沉淀项目列表
     * @param allProjects 所有沉淀项目列表
     * @return 缺失的沉淀项目信息列表
     */
    public List<Map<Object, Object>> getMissingSedimentProjects(List<SedimentProjectInformation> relatedProjects, List<Map<Object, Object>> allProjects) {
        log.info("开始执行getMissingSedimentProjects方法");
        log.info("参数: relatedProjects=" + relatedProjects + ", allProjects=" + allProjects);
        List<Map<Object, Object>> missingSedimentProjects = new ArrayList<Map<Object, Object>>();
        // 创建一个集合存储关联项目中的项目名称
        List<String> relatedProjectNames = new ArrayList<String>();
        if (relatedProjects != null) {
            for (SedimentProjectInformation relatedProject : relatedProjects) {
                if (relatedProject == null) {
                    continue;
                }
                Object projectNameObj = relatedProject.getProjectName();
                if (projectNameObj != null) {
                    relatedProjectNames.add(projectNameObj.toString());
                }
            }
        }
        log.info("关联项目名称数量: " + relatedProjectNames.size());
        log.info("关联项目名称: " + relatedProjectNames);
        // 遍历所有项目，找出在关联项目中不存在的项目
        int missingCount = 0;
        if (allProjects != null) {
            for (Map<Object, Object> project : allProjects) {
                if (project == null) {
                    continue;
                }
                Object projectNameObj = project.get("PROJECTNAME");
                if (projectNameObj != null) {
                    String projectName = projectNameObj.toString();
                    if (!relatedProjectNames.contains(projectName)) {
                        missingSedimentProjects.add(project);
                        missingCount++;
                    }
                }
            }
        }
        log.info("找到缺失的项目数量: " + missingCount);
        log.info("缺失的项目信息: " + missingSedimentProjects);
        log.info("getMissingSedimentProjects方法执行完成");
        return missingSedimentProjects;
    }

    /**
     * 补全缺失项目信息并存入关联表
     * @param missingProjects 缺失的项目信息列表
     * @param processId 流程ID
     */
    public void completeMissingProjects(List<Map<Object, Object>> missingProjects, Long processId) {
        log.debug("开始执行completeMissingProjects方法，流程ID: " + processId);
        if (missingProjects == null || missingProjects.isEmpty()) {
            log.debug("缺失项目为空或数量为0，无需处理");
            return;
        }
        
        int savedProjectCount = 0;
        for (Map<Object, Object> missingProject : missingProjects){
            if (missingProject == null) {
                continue;
            }
            
            Object process_id = missingProject.get("PROCESS_ID");
            log.debug("处理缺失项目，项目流程ID: " + process_id);

            ZgkProjectInformation zgkProjectInformation = new ZgkProjectInformation();
            
            // 设置流程ID
            zgkProjectInformation.setProcessId(processId);
            
            // 设置项目名称（来自PROJECTNAME字段）
            Object projectNameObj = missingProject.get("PROJECTNAME");
            if (projectNameObj != null) {
                zgkProjectInformation.setProjectName(projectNameObj.toString());
                log.debug("设置项目名称: " + projectNameObj.toString());
            }
            
            // 设置项目编码（来自KEY_字段）
            Object projectKeyObj = missingProject.get("KEY_");
            if (projectKeyObj != null) {
                zgkProjectInformation.setProjectKey(projectKeyObj.toString());
                log.debug("设置项目编码: " + projectKeyObj.toString());
            }
            
            // 设置是否属于公司项目（固定值"是"）
            zgkProjectInformation.setCompanyProject("是");
            log.debug("设置公司项目标识为: 是");
            
            // 设置研发单位（来自RESEARCHUNIT字段）
            Object researchUnitObj = missingProject.get("RESEARCHUNIT");
            if (researchUnitObj != null) {
                try {
                    Long researchUnitId = Long.valueOf(researchUnitObj.toString());
                    zgkProjectInformation.setResearchUnitId(researchUnitId);
                    log.debug("设置研发单位ID: " + researchUnitId);
                } catch (NumberFormatException e) {
                    log.warn("无法转换研发单位ID: " + researchUnitObj);
                }
            }
            
            // 设置项目立项计划日期（来自PROJECT_SET_END_DATE字段）
            Object projectSetEndDateObj = missingProject.get("PROJECT_SET_END_DATE");
            if (projectSetEndDateObj != null && !"".equals(projectSetEndDateObj)) {
                try {
                    // 解析日期字符串 "yyyy-mm-dd" 格式
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date projectPlanDate = sdf.parse(projectSetEndDateObj.toString());
                    zgkProjectInformation.setProjectPlanDate(projectPlanDate);
                    log.debug("设置项目立项计划日期: " + projectSetEndDateObj.toString());
                } catch (ParseException e) {
                    log.warn("无法解析项目立项计划日期: " + projectSetEndDateObj);
                }
            }
            
            // 设置项目立项完成日期（来自PROJECT_APPROVAL_DATE字段）
            Object projectApprovalDateObj = missingProject.get("PROJECT_APPROVAL_DATE");
            if (projectApprovalDateObj != null && !"".equals(projectApprovalDateObj)) {
                try {
                    // 解析日期字符串 "yyyy-mm-dd" 格式
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date projectCompleteDate = sdf.parse(projectApprovalDateObj.toString());
                    zgkProjectInformation.setProjectCompleteDate(projectCompleteDate);
                    log.debug("设置项目立项完成日期: " + projectApprovalDateObj.toString());
                } catch (ParseException e) {
                    log.warn("无法解析项目立项完成日期: " + projectApprovalDateObj);
                }
            }
            
            // 设置项目结项计划日期（来自xmjx_plan_date字段）
            Object xmjxPlanDateObj = missingProject.get("XMJX_PLAN_DATE");
            if (xmjxPlanDateObj != null && !"".equals(xmjxPlanDateObj)) {
                try {
                    // 解析日期字符串 "yyyy-mm-dd" 格式
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date conclusionPlanDate = sdf.parse(xmjxPlanDateObj.toString());
                    zgkProjectInformation.setConclusionPlanDate(conclusionPlanDate);
                    log.debug("设置项目结项计划日期: " + xmjxPlanDateObj.toString());
                } catch (ParseException e) {
                    log.warn("无法解析项目结项计划日期: " + xmjxPlanDateObj);
                }
            }
            
            // 设置项目结项完成日期（来自xmjx_antual_end_date字段）
            Object xmjxAntualEndDateObj = missingProject.get("XMJX_ANTUAL_END_DATE");
            if (xmjxAntualEndDateObj != null && !"".equals(xmjxAntualEndDateObj)) {
                try {
                    // 解析日期字符串 "yyyy-mm-dd" 格式
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    Date conclusionCompleteDate = sdf.parse(xmjxAntualEndDateObj.toString());
                    zgkProjectInformation.setConclusionCompleteDate(conclusionCompleteDate);
                    log.debug("设置项目结项完成日期: " + xmjxAntualEndDateObj.toString());
                } catch (ParseException e) {
                    log.warn("无法解析项目结项完成日期: " + xmjxAntualEndDateObj);
                }
            }
            
            // 设置项目负责人（来自projectManager字段）
            Object projectManagerObj = missingProject.get("PROJECTMANAGER");
            if (projectManagerObj != null) {
                zgkProjectInformation.setProjectLeader(projectManagerObj.toString());
                log.debug("设置项目负责人: " + projectManagerObj.toString());
            }
            
            // 设置攻关领域（来自PROFESSION字段）
            Object professionObj = missingProject.get("PROFESSION");
            if (professionObj != null) {
                String profession = professionObj.toString();
                String professionStr = profession;
                // 判断是否以 "领域" 结尾，如果不是则拼接
                if (!professionStr.endsWith("领域")) {
                    professionStr = professionStr + "领域";
                }
                zgkProjectInformation.setKeyAreas(professionStr);
                log.debug("设置攻关领域: " + professionStr);
            }
            
            // 设置项目类型
            Object projectTypeObj = missingProject.get("PROJECT_TYPE");
            if (projectTypeObj != null) {
                zgkProjectInformation.setProjectType(projectTypeObj.toString());
                log.debug("设置项目类型: " + projectTypeObj.toString());
            }
            
            // 设置项目归属业务
            Object vestingBusinessObj = missingProject.get("VESTING_BUSINESS");
            if (vestingBusinessObj != null) {
                zgkProjectInformation.setProjectBusiness(vestingBusinessObj.toString());
                log.debug("设置项目归属业务: " + vestingBusinessObj.toString());
            }

            //生成filelinkid
            if (process_id != null) {
                //生成随机数14位
                Random random = new Random();
                StringBuilder sb = new StringBuilder();
                // 首位 1-9（避免 0 开头），后续 13 位 0-9
                sb.append(random.nextInt(9) + 1); // 第一位 1-9
                for (int i = 0; i < 13; i++) {
                    sb.append(random.nextInt(10)); // 后续位 0-9
                }
                messageMaintenanceService.sedimentData(process_id.toString(), sb.toString());
                zgkProjectInformation.setFileLinkId(sb.toString());
                log.debug("生成并设置文件链接ID: " + sb.toString());
            }

            //子课题
            if (process_id != null) {
                Long prid;
                try {
                    if (process_id instanceof BigDecimal){
                        prid = ((BigDecimal) process_id).longValue();
                    }else if (process_id instanceof Long){
                        prid = (Long) process_id;
                    }else {
                        prid = Long.parseLong(process_id.toString());
                    }
                }catch (Exception e){
                    log.error("解析子课题ID时出错: " + process_id, e);
                    continue; // 跳过当前循环，继续处理下一个项目
                }
                List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(prid);
                if (workloadInfos != null && workloadInfos.size()>0){
                    //说明有子课题负责人
                    Set<String> actors = new HashSet<String>();
                    for (InnovateProblem workloadInfo : workloadInfos) {
                        if (workloadInfo != null) {
                            String staffAccount = workloadInfo.getStaffAccount();
                            if (staffAccount != null) {
                                actors.add(staffAccount);
                            }
                        }
                    }
                    //转换为逗号间隔符串
                    StringBuilder s = new StringBuilder();
                    for (String actor : actors) {
                        if (s.length() > 0) {
                            s.append(",");
                        }
                        s.append(actor);
                    }
                    String subProjectLeader = s.toString();
                    zgkProjectInformation.setSubProjectLeader(subProjectLeader);
                    log.debug("设置子课题负责人: " + subProjectLeader);
                }
            }
            // 设置排序（默认值）
            zgkProjectInformation.setSortOrder(0L);
            log.debug("设置排序值为默认值: 0");

            zgkProjectInformationService.save(zgkProjectInformation);
            savedProjectCount++;
            log.debug("保存项目信息成功");
        }
        log.info("completeMissingProjects方法执行完成，共保存了 " + savedProjectCount + " 个缺失项目");
    }
    /**
     * 补全缺失沉淀项目信息并存入沉淀表
     * @param missingProjects 缺失的项目信息列表
     * @param details  ChiefEngineerDetails 总工
     * @param staffCode 总工账号
     */
    public void completeMissingSedimentProjects(List<Map<Object, Object>> missingProjects,ChiefEngineerDetails details,String staffCode) {
        for (Map<Object, Object> missingProject : missingProjects) {
            log.info("开始处理缺失项目: " + missingProject);
            Long processId = null;
            Object process_id = missingProject.get("PROCESS_ID");
            if (process_id instanceof BigDecimal){
                 processId = ((BigDecimal) process_id).longValue();
            }else if (process_id instanceof Long){
                 processId = (Long) process_id;
            }else {
                processId = Long.parseLong(process_id.toString());
            }
            if (processId != null){
                insertSedimentData(processId, staffCode, details);
            }
        }
    }

    /**
     * 插入沉淀表数据
     * @param processId
     */
    public void insertSedimentData(Long processId, String staffCode,ChiefEngineerDetails details) {
        List<Map<String, Object>> list = messageMaintenanceConfirmDao.queryInnovateProjectByProcessId(processId);
        // 添加空列表检查
        if (list == null || list.isEmpty()) {
            log.warn("未找到流程ID为 " + processId + " 的项目信息");
            return;
        }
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
        log.info("添加项目信息成功,项目名称: " + projectInformation.getProjectName());
    }

}