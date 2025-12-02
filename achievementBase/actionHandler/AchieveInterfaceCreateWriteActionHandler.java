package com.ultra.uflow.extend.innovatev4.achievementBase.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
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
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.springframework.beans.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:接口人流程发起填报人流程
 * </p>
 *
 * @author lsl
 */
public class AchieveInterfaceCreateWriteActionHandler implements ActionHandler {

    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateProjectAchieveService innovateProjectAchieveService = (InnovateProjectAchieveService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateProjectAchieveService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = (AchieveBaseMessageInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("achieveBaseMessageInfoService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //预发起流程
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String achieveProject = (String) formDataService.getProcessFieldValue(processInfo.getId(), "achieveProjectContact");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        List<Map> values = (List) map.get("datas");

        Staff currentStaff = userCenterService.getCurrentStaff();


        String processName = "成果基础信息登记填报流程";
        int i = 1;
        //填报人
        StringBuffer stringBuffer = new StringBuffer();

        for (Map value : values) {
            HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());

            String id = value.get("id") + "";
            String writePeople = (String) value.get("writePeople");
            String isDj = (String) value.get("isDj");
            InnovateProjectAchieve innovateProjectAchieve = innovateProjectAchieveService.get(Long.valueOf(id));
            if (!"1".equals(isDj)) {
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                //填报人账号
                formData.put("writePeople", writePeople);
                Staff staff = userCenterService.getStaff(writePeople);

                Staff interFacePeople = userCenterService.getStaff(innovateProjectAchieve.getInterfacePerson());
                formData.put("achiTjYear", "提交时自动生成");
                formData.put("comeInoovate", innovateProjectAchieve.getIsProject());
                formData.put("achieveSoruce", innovateProjectAchieve.getProjectName());
                formData.put("projectKey", innovateProjectAchieve.getProcessKey());
                formData.put("researchUnit", innovateProjectAchieve.getUnitName());
                formData.put("techInnovateContact", interFacePeople.getName());

                if ("创新平台项目".equals(innovateProjectAchieve.getIsProject())) {
                    InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(innovateProjectAchieve.getCxProcessId()));
                    ProcessInfo processInfo1 = processService.get(innovativeInfo.getProcessId());
                    formData.put("projectForm", innovativeInfo.getProjectform());
                    BigDecimal totalInvest = innovativeInfo.getTotalInvest();
                    if (totalInvest == null) {
                        totalInvest = innovativeInfo.getFieldsumbudget();
                    }
                    if (totalInvest != null) {
                        BigDecimal zyszjtrxj = totalInvest.divide(BigDecimal.valueOf(10000), 2, RoundingMode.HALF_UP);
                        formData.put("projectInvestment", zyszjtrxj + "");
                    } else {
                        formData.put("projectInvestment", "0");
                    }
                    String budgetLeader = formDataService.getProcessFieldValue(innovativeInfo.getProcessId(), "budgetLeader") + "";
                    if (StringUtils.isNotBlank(budgetLeader)){
                        formData.put("projectResponsible", budgetLeader);
                    }else {
                        formData.put("projectResponsible", processInfo1.getCreator());
                    }

                }

                if ("非创新平台项目".equals(innovateProjectAchieve.getIsProject())) {
                    InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findMainInfoByProcessId(innovateProjectAchieve.getCxProcessId());
                    formData.put("projectForm", innovateAchieveTable.getProjectform());
                    formData.put("projectInvestment", innovateAchieveTable.getTotalInvest().toString());
                    formData.put("projectResponsible", innovateAchieveTable.getProjectmanager());
                }
                if ("新增非创新平台项目".equals(innovateProjectAchieve.getIsProject())){
                    formData.put("projectResponsible", currentStaff.getCode());
                }
                //发起成果基础信息登记填报流程
                Long processIdNew = processService.create(flowId, null, formData, currentStaff.getCode());
                ProcessInfo processInfoTB = processService.get(processIdNew);
                //数据入库
                innovateProjectAchieve.setIsRegister(isDj);
                innovateProjectAchieve.setWriteProcessId(processIdNew);
                innovateProjectAchieve.setWritePerson(writePeople);
                innovateProjectAchieve.setWritePersonName(staff.getName());
                innovateProjectAchieveService.update(innovateProjectAchieve);
                //修改编号
                String distributeKey = achieveBaseMessageInfoService.createWriteKey(processInfo.getKey(), i);
                stringBuffer.append(staff.getName() + "【" + writePeople + "】发起成果基础信息登记填报流程,流程编号:" + distributeKey + ";");
                i++;
                processInfoTB.setKey(distributeKey);
                processService.update(processInfoTB);

                //日志--填报流程
                //派发流程
                List<ProcessLog> logListPf = achieveBaseMessageInfoService.findProcessesLogs(processInfo.getId());
                if (logListPf.size() > 0) {
                    ProcessLog processLog = logListPf.get(0);
                    ProcessLog processLogNew = new ProcessLog();
                    // 复制所有同名属性
                    BeanUtils.copyProperties(processLog, processLogNew);
                    processLogNew.setId(null);
                    // 设置新的关联关系（覆盖复制过来的）
                    processLogNew.setProcessInfo(processInfoTB);

                    processLogService.save(processLogNew);

                }
                List<ProcessLog> logList = achieveBaseMessageInfoService.findProcessesLogs(processIdNew);
                if (logList.size() > 0) {
                   //将发起的日志删除,重新生成
                    processLogService.delete(logList.get(1).getId());
                    ProcessLog processLog = new ProcessLog();
                    processLog.setOpt(21L);
                    processLog.setProcessInfo(processInfoTB);
                    processLog.setOperator(userCenterService.getCurrentStaffAccount());
                    processLog.setTime(new Date());
                    processLog.setTaskName("科技创新接口人处理");
                    processLog.setApp("PC");
                    processLog.setOptMsg("给"+staff.getName() + "【" + writePeople + "】发起成果基础信息登记填报流程,流程编号:" + distributeKey);
                    processLogService.save(processLog);
                }
            }


            //创新项目表数据更改
            InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.findInfoByKey(innovateProjectAchieve.getProcessKey());
            if (innovateAchieveTable != null && "1".equals(isDj)) {
                innovateAchieveTable.setStatus("无需登记");
                innovateAchieveTableService.update(innovateAchieveTable);
            }
        }


        //修改派发流程日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        if (logList.size() > 0) {
            ProcessLog processLog = logList.get(logList.size() - 1);
            if (stringBuffer.length() > 0) {

            }
            processLog.setOptMsg("给" + stringBuffer.toString());
            processLogService.update(processLog);
        }
    }
}
