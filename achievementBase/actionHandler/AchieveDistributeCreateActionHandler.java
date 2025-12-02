package com.ultra.uflow.extend.innovatev4.achievementBase.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateProjectAchieveService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclaraInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:派发流程发起
 * </p>
 *
 * @author lsl
 */
public class AchieveDistributeCreateActionHandler implements ActionHandler {

    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateProjectAchieveService innovateProjectAchieveService = (InnovateProjectAchieveService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateProjectAchieveService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = (InnovateBudgetSearchservice) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetSearchservice");
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = (AchieveBaseMessageInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("achieveBaseMessageInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //预发起流程
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String achieveProject = (String) formDataService.getProcessFieldValue(processInfo.getId(), "achieveProject");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        List<Map> values = (List) map.get("datas");
        StringBuffer key = new StringBuffer();
        HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());
        HashSet<String> codeSet = new HashSet<String>();
        Staff currentStaff = userCenterService.getCurrentStaff();

        for (Map value : values) {
            String cxProcessId = value.get("cxProcessId") + "";
            String isProject = (String) value.get("isProject");
            String projectName = value.get("projectName") + "";
            String processKey = value.get("processKey") + "";
            String unitNameId = value.get("unitNameId") + "";
            String unitName = value.get("unitName") + "";
            String interfacePerson = value.get("interfacePerson") + "";
            String interFace = value.get("interFace") + "";
            codeSet.add(interFace);
        }
        String processName = "成果基础信息登记派发流程";
        for (String user : codeSet) {
            //去重数据,发流程
            Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
            Staff staff = userCenterService.getStaff(user);
            //成果派发流程Id
            formData.put("contactPerson", user);
            formData.put("creator", currentStaff.getCode());
            formData.put("creator_dept", currentStaff.getUserOrgs());
            formData.put("creator_tel", currentStaff.getMobilePhone());
            formData.put("creator_Email", currentStaff.getEmail());
            formData.put("taskCreateTime", new Date());
            formData.put("techInnovateJkrName", staff.getCode());
            formData.put("techInnovateJkrDept", staff.getUserOrgs());
            formData.put("techInnovateJkrTel", staff.getMobilePhone());
            formData.put("techInnovateJkrEmail", staff.getEmail());
            //发起派发流程
            Long processIdNew = processService.create(flowId, null, formData, user);

            ProcessInfo processInfoPf = processService.get(processIdNew);
            //数据入库
            AchieveBaseMessageInfo achieveBaseMessageInfo = new AchieveBaseMessageInfo();
            achieveBaseMessageInfo.setCreateTime(new Date());
            achieveBaseMessageInfo.setProcessId(processIdNew);
            String distributeKey = achieveBaseMessageInfoService.createDistributeKey(userCenterService.getCurrentStaffAccount());
            achieveBaseMessageInfo.setProcessKey(distributeKey);
            achieveBaseMessageInfoService.save(achieveBaseMessageInfo);
            //修改编号
            processInfoPf.setKey(distributeKey);
            processService.update(processInfoPf);

            //日志
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processIdNew);
            if (logList.size()>0){
                ProcessLog processLog = logList.get(0);
                processLog.setOptMsg("发起成果基础信息登记派发流程,工单编号: "+distributeKey);
                processLogService.update(processLog);
            }
            for (Map value : values) {
                String interFace = value.get("interFace") + "";
                String cxProcessId = value.get("cxProcessId") + "";
                String isProject = (String) value.get("isProject");
                String projectName = value.get("projectName") + "";
                String processKey = value.get("processKey") + "";
                String unitNameId = value.get("unitNameId") + "";
                String unitName = value.get("unitName") + "";
                String interfacePerson = value.get("interfacePerson") + "";
                if (user.equals(interFace)) {
                    //项目数据入库
                    InnovateProjectAchieve innovateProjectAchieve = new InnovateProjectAchieve();
                    //创新项目数据维护表
                    InnovateAchieveTable innovateAchieveTable = new InnovateAchieveTable();
                    innovateProjectAchieve.setProcessId(processIdNew);
                    if ("新增非创新平台项目".equals(isProject)) {
                        String projectKey = achieveBaseMessageInfoService.createProjectKey(interFace);
                        innovateProjectAchieve.setProcessKey(projectKey);
                        innovateProjectAchieve.setCxProcessId(innovateAchieveTable.getId_());
                        innovateProjectAchieve.setProjectName(projectName);
                        innovateAchieveTable.setKey_(projectKey);
                        innovateAchieveTable.setProjectname(projectName);
                        innovateAchieveTable.setResearchanddeunit(unitNameId);
                        innovateAchieveTable.setComeIn("新增");
                        innovateAchieveTable.setStatus("登记中");

                        innovateAchieveTableService.update(innovateAchieveTable);
                    }
                    if ("创新平台项目".equals(isProject)) {
                        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
                        innovateProjectAchieve.setProjectName(innovativeInfo.getProjectname());
                        innovateProjectAchieve.setCxProcessId(Long.valueOf(cxProcessId));
                        innovateProjectAchieve.setProcessKey(processKey);
                        InnovateAchieveTable achieveTable = innovateAchieveTableService.findMainInfoByCxProcessID(Long.valueOf(cxProcessId));
                        if (achieveTable == null) {
                            InnovateAchieveTable innovateAchieveTableNew = new InnovateAchieveTable();
                            innovateAchieveTableNew.setStatus("登记中");
                            innovateAchieveTableNew.setCxProcessId(Long.valueOf(cxProcessId));
                            innovateAchieveTableNew.setKey_(processKey);
                            innovateAchieveTableService.save(innovateAchieveTableNew);
                        } else {
                            achieveTable.setStatus("登记中");
                            innovateAchieveTableService.update(achieveTable);
                        }
                    }
                    if ("非创新平台项目".equals(isProject)) {
                        innovateProjectAchieve.setProjectName(projectName);
                        innovateProjectAchieve.setCxProcessId(Long.valueOf(cxProcessId));
                        innovateProjectAchieve.setProcessKey(processKey);
                        InnovateAchieveTable achieveTable = innovateAchieveTableService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
                        achieveTable.setStatus("登记中");
                        innovateAchieveTableService.update(achieveTable);
                    }
                    innovateProjectAchieve.setIsProject(isProject);
                    innovateProjectAchieve.setUnitId(unitNameId);
                    if ("".equals(unitName) || StringUtils.isBlank(unitName)) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(unitNameId);
                        if (unit.size() > 0) {
                            innovateProjectAchieve.setUnitName(unit.get(0));
                        }
                    } else {
                        innovateProjectAchieve.setUnitName(unitName);
                    }
                    innovateProjectAchieve.setInterfacePerson(interFace);
                    if ("创新平台项目".equals(isProject)) {
                        Map<String, Object> budgetLeader = innovateProjectAchieveService.getBudgetLeader(cxProcessId);
                        innovateProjectAchieve.setWritePerson(budgetLeader.get("PROJECTMANAGER") + "");
                        innovateProjectAchieve.setWritePersonName(budgetLeader.get("STAFF_NAME") + "");
                    } else if ("非创新平台项目".equals(isProject)) {
                        InnovateAchieveTable innovateAchieveTable1 = innovateAchieveTableService.get(Long.valueOf(cxProcessId));
                        innovateProjectAchieve.setWritePerson(innovateAchieveTable1.getProjectmanager());
                        Staff staff1 = userCenterService.getStaff(innovateAchieveTable1.getProjectmanager());
                        if (staff1!=null){
                            innovateProjectAchieve.setWritePersonName(staff1.getName());
                        }

                    }
                    innovateProjectAchieveService.save(innovateProjectAchieve);
                    formDataService.setProcessFieldValue(processInfo.getId(), "contactPerson", interFace);
                }
            }
        }
    }

}
