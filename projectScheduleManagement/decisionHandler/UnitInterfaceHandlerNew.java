package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.decisionHandler;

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
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveBaseMessageInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateAchieveTableService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.InnovateProjectAchieveService;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.TecAchieveConfigTableService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:研发单位接口人审核通用判断规则
 * </p>
 *
 * @author liZhiRong
 */
public class UnitInterfaceHandlerNew implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private final MessageMaintenanceService messageMaintenanceService = (MessageMaintenanceService) Constants.WEB_APPLICATION_CONTEXT.getBean("messageMaintenanceService");
    private final FlowService flowService = (FlowService) Constants.WEB_APPLICATION_CONTEXT.getBean("flowService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final TecAchieveConfigTableService tecAchieveConfigTableService = (TecAchieveConfigTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("tecAchieveConfigTableService");
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateProjectAchieveService innovateProjectAchieveService = (InnovateProjectAchieveService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateProjectAchieveService");
    private final InnovateAchieveTableService innovateAchieveTableService = (InnovateAchieveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateAchieveTableService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = (InnovateBudgetSearchservice) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetSearchservice");
    private final AchieveBaseMessageInfoService achieveBaseMessageInfoService = (AchieveBaseMessageInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("achieveBaseMessageInfoService");

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String pdName = processInfo.getPdName();//获取流程名，判断属于哪类流程，存入对应表中
        String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果

        String path = "";
        if (jkrApproverResult.equals("不同意")){
            //当审批结果选择“不同意”时提交，流程回退至项目负责人填报环节
            path="提交至项目负责人进度填报";
        }else if (pdName.equals("实施方案进度填报任务流程")){
            Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");//实施方案确定计划完成日期
            Date implementActualEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementActualEndDate");//实施方案实际完成日期
            path="提交至结束节点";
          /*  if (implementActualEndDate.before(implementPlanDate) || implementActualEndDate.equals(implementPlanDate)){
                //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                path="提交至结束节点";
            }else {
                //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                path="提交至科技创新管理岗审批";
            }*/
        }else if (pdName.equals("合同签订进度填报任务流程")){
            Date contractPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "contractPlanDate");//合同签订计划完成日期
            List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processInfo.getId());
            Object signingDate = list.get(0).get("SIGNING_DATE");
            Date parse = sdf.parse(signingDate.toString());
           path="提交至结束节点";
           /*if (parse.before(contractPlanDate) || parse.equals(contractPlanDate)){
                path="提交至结束节点";
            }else {
                path="提交至科技创新管理岗审批";
            }*/
        }else if (pdName.equals("项目结项进度填报任务流程")){
           // path="提交至科技创新管理岗审批";
            messageMaintenanceService.sedimentActualEndTime(processInfo.getId());
            path="提交至结束节点";
            //2025-11月新加的需求,项目结项的时候,发起项目

            //创新项目结项流程结束后自动根据项目“研发单位”，自动从“科技创新接口人配置”中匹配并获取对应的接口人，给对应的科技创新接口人发起【成果基础信息登记派发流程】

            String processName = "成果基础信息登记派发流程";
            HashMap<String, Object> formData = new HashMap<String, Object>();
            String innovativeProjectkey = (String) formDataService.getProcessFieldValue(processInfo.getId(), "innovativeProjectkey");
            //如果接口人不是空,下发数据
            InnovativeInfo innovativeInfo = innovateBudgetInfoService.findInfoByKey(innovativeProjectkey);
            if (innovativeInfo!=null && innovativeInfo.getResearchanddeunit() !=null){
                TecAchieveConfigTable tecAchieveConfigTable = tecAchieveConfigTableService.queryConfigPerson(innovativeInfo.getResearchanddeunit());
                if (tecAchieveConfigTable!=null&& tecAchieveConfigTable.getExpertCode()!=null) {
                    String user = tecAchieveConfigTable.getExpertCode();
                    //去重数据,发流程
                    Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                    Staff staff = userCenterService.getStaff(user);
                    //成果派发流程Id
                    //标题
                    formData.put("&title", innovativeInfo.getProjectname()+"成果基础信息登记");
                    //描述
                    formData.put("sytem", "系统");
                    formData.put("contactPerson", user);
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
                    if (logList.size() > 0) {
                        ProcessLog processLog = logList.get(0);
                        processLog.setOperator("系统");
                        processLog.setOptMsg("发起成果基础信息登记派发流程,工单编号: " + distributeKey);
                        processLogService.update(processLog);
                    }


                    //项目数据入库
                    InnovateProjectAchieve innovateProjectAchieve = new InnovateProjectAchieve();
                    //创新项目数据维护表
                    innovateProjectAchieve.setProcessId(processIdNew);
                    String cxProcessId=innovativeInfo.getProcessId().toString();
                    String processKey=innovativeInfo.getKey().toString();
                    innovateProjectAchieve.setProjectName(innovativeInfo.getProjectname());
                    innovateProjectAchieve.setCxProcessId(Long.valueOf(innovativeInfo.getProcessId()));
                    innovateProjectAchieve.setProcessKey(processKey);
                    InnovateAchieveTable achieveTable = innovateAchieveTableService.findMainInfoByCxProcessID(Long.valueOf(cxProcessId));
                    if (achieveTable == null) {
                        InnovateAchieveTable innovateAchieveTableNew = new InnovateAchieveTable();
                        innovateAchieveTableNew.setStatus("登记中");
                        innovateAchieveTableNew.setCxProcessId(Long.valueOf(cxProcessId));
                        innovateAchieveTableNew.setKey_(processKey);
                        innovateAchieveTableService.save(innovateAchieveTableNew);
                    }


                    innovateProjectAchieve.setIsProject("创新平台项目");
                    innovateProjectAchieve.setUnitId(innovativeInfo.getResearchanddeunit());
                    List<String> unit = innovateBudgetSearchservice.getUnit(innovativeInfo.getResearchanddeunit());
                    if (unit.size() > 0) {
                        innovateProjectAchieve.setUnitName(unit.get(0));
                    }


                    innovateProjectAchieve.setInterfacePerson(user);
                    Map<String, Object> budgetLeader = innovateProjectAchieveService.getBudgetLeader(cxProcessId);
                    innovateProjectAchieve.setWritePerson(budgetLeader.get("PROJECTMANAGER") + "");
                    innovateProjectAchieve.setWritePersonName(budgetLeader.get("STAFF_NAME") + "");
                    innovateProjectAchieveService.save(innovateProjectAchieve);
                    formDataService.setProcessFieldValue(processInfo.getId(), "contactPerson", user);
                }
            }
        }
        return path;
    }
}
