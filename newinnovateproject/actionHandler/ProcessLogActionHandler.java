package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.constants.ProcessOperation;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateGroupmemberInfoService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceConfirmService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;

/**
 * <p>
 * Description: 日志离开事件
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 06 月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class ProcessLogActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateGroupmemberInfoService innovateGroupmemberInfoService = (InnovateGroupmemberInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateGroupmemberInfoService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);
    private final ProcessLogService processLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final Innovatev4Projectservice innovatev4Projectservice = (Innovatev4Projectservice) Constants.WEB_APPLICATION_CONTEXT.getBean("innovatev4Projectservice");
    private final MessageMaintenanceConfirmService messageMaintenanceConfirmService = (MessageMaintenanceConfirmService) Constants.WEB_APPLICATION_CONTEXT.getBean("messageMaintenanceConfirmService");

    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processInfo.getId());//当前单子

        //保存日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        String leader = (String) formDataService.getProcessFieldValue(processInfo, "budgetLeader");
        Staff leaderStaff = userCenterService.getStaff(leader);
        //if (logList.size()>0) {
        //    for (ProcessLog processLog : logList) {
        //        if ("创建工单".equals(processLog.getTaskName())) {
        //            StringBuffer log = new StringBuffer();
        //            if (leaderStaff != null) {
        //                log.append("给");
        //                log.append(leaderStaff.getName());
        //                log.append("发起了【项目经理审批】任务");
        //            }
        //            processLog.setMsg(processLog.getMsg() + log.toString());
        //            logService.update(processLog);
        //        }
        //    }
        //}

        if (taskInstance != null) {
            ProcessLog processLog=null;
            String taskName = taskInstance.getName();
            String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxprojectmanager");
            String budgetLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "budgetLeader");
            Staff staff = userCenterService.getStaff(cxprojectmanager);
            if (logList.size() > 0) {
                 processLog = logList.get(logList.size() - 1);
            }
            if ("项目经理审批".equals(taskName)) {
                String businessGroupLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "businessGroupLeader");
                String provincePartGeneral = (String) formDataService.getProcessFieldValue(processInfo.getId(), "provincePartGeneral");
                String dealType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "dealType");
                String hqjkIdea = (String) formDataService.getProcessFieldValue(processInfo.getId(), "hqjkIdea");
                    StringBuffer log = new StringBuffer();
                    if (staff!=null){
                        Staff businessGroupLeaderStaff = userCenterService.getStaff(businessGroupLeader);
                        Staff provincePartGeneralStaff = userCenterService.getStaff(provincePartGeneral);
                        if ("总部".equals(staff.getProvince())){
                            if ("同意".equals(dealType)){
                                log.append("给");
                                log.append(businessGroupLeaderStaff.getName());
                                log.append("发起了【业务组长审批】任务 ");
                                log.append("(审批意见: " + hqjkIdea+")");
                            }else{
                                log.append("给");
                                log.append(staff.getName());
                                log.append("发起了【重新发起】任务 ");
                                log.append("(审批意见: " + hqjkIdea+")");
                                processLog.setOpt(ProcessOperation.BACK_PROCESS);
                            }
                        }else {
                            if ("同意".equals(dealType)){
                                log.append("给");
                                log.append(provincePartGeneralStaff.getName());
                                log.append("发起了【部门总经理审批】任务 ");
                                log.append("(审批意见: " + hqjkIdea+")");
                            }else{
                                log.append("给");
                                log.append(staff.getName());
                                log.append("发起了【重新发起】任务 ");
                                log.append("(审批意见: " + hqjkIdea+")");
                                processLog.setOpt(ProcessOperation.BACK_PROCESS);
                            }

                        }
                    }
                processLog.setOptMsg(log.toString());
            }else if ("重新发起".equals(taskName)){
                    StringBuffer log = new StringBuffer();
                    Staff budgetLeaderStaff = userCenterService.getStaff(budgetLeader);
                    if (budgetLeaderStaff!=null){
                        log.append("给");
                        log.append(budgetLeaderStaff.getName());
                        log.append("发起了【项目经理审批】任务 ");
                    }
                processLog.setOptMsg(log.toString());
            }else if ("业务组长审批".equals(taskName)){
                String isPass = (String) formDataService.getProcessFieldValue(processInfo.getId(), "isPass");
                String approverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "approverOpinion");
                String partGeneral = (String) formDataService.getProcessFieldValue(processInfo.getId(), "partGeneral");
                StringBuffer log = new StringBuffer();
                Staff partGeneralStaff = userCenterService.getStaff(partGeneral);
                if ("同意".equals(isPass)){
                    log.append("给");
                    log.append(partGeneralStaff.getName());
                    log.append("发起了【部门总经理审批】任务 ");
                    log.append("(审批意见: " + approverOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + approverOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("部门总经理审批".equals(taskName)){
                String partGeneralResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "partGeneralResult");
                String partGeneralOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "partGeneralOpinion");
                //技术部主管
                String technicalLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeader");
                //研发接口人
                String reserchPortPerson = (String) formDataService.getProcessFieldValue(processInfo.getId(), "reserchPortPerson");
                StringBuffer log = new StringBuffer();
                Staff technicalLeaderStaff = userCenterService.getStaff(technicalLeader);
                Staff reserchPortPersonStaff = userCenterService.getStaff(reserchPortPerson);
                if ("总部".equals(staff.getProvince())){
                    if ("同意".equals(partGeneralResult)){
                        log.append("给");
                        log.append(technicalLeaderStaff.getName());
                        log.append("发起了【科技创新部主管审批】任务 ");
                        log.append("(审批意见: " + partGeneralOpinion+")");
                    }else{
                        log.append("给");
                        log.append(staff.getName());
                        log.append("发起了【重新发起】任务 ");
                        log.append("(审批意见: " + partGeneralOpinion+")");
                        processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    }
                }else {
                    if ("同意".equals(partGeneralResult)){
                        log.append("给");
                        log.append(reserchPortPersonStaff.getName());
                        log.append("发起了【研发接口人审批】任务 ");
                        log.append("(审批意见: " + partGeneralOpinion+")");
                    }else{
                        log.append("给");
                        log.append(staff.getName());
                        log.append("发起了【重新发起】任务 ");
                        log.append("(审批意见: " + partGeneralOpinion+")");
                        processLog.setOpt(ProcessOperation.BACK_PROCESS);
                    }
                }
                processLog.setOptMsg(log.toString());
            }else if ("研发接口人审批".equals(taskName)){
                String reserchPortManResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "reserchPortManResult");
                String reserchPortManOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "reserchPortManOpinion");
                String companyBranchVicePresident = (String) formDataService.getProcessFieldValue(processInfo.getId(), "companyBranchVicePresident");
                StringBuffer log = new StringBuffer();
                Staff companyBranchVicePresidentStaff = userCenterService.getStaff(companyBranchVicePresident);
                if ("同意".equals(reserchPortManResult)){
                    log.append("给");
                    log.append(companyBranchVicePresidentStaff.getName());
                    log.append("发起了【公司分管副总经理审批】任务 ");
                    log.append("(审批意见: " + reserchPortManOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + reserchPortManOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("公司分管副总经理审批".equals(taskName)){
                String companyManResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "companyManResult");
                String companyManOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "companyManOpinion");
                String technicalLeaderProvince = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeaderProvince");
                StringBuffer log = new StringBuffer();
                Staff technicalLeaderProvinceStaff = userCenterService.getStaff(technicalLeaderProvince);
                if ("同意".equals(companyManResult)){
                    log.append("给");
                    log.append(technicalLeaderProvinceStaff.getName());
                    log.append("发起了【科技创新部主管审批】任务 ");
                    log.append("(审批意见: " + companyManOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + companyManOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("科技创新部主管审批".equals(taskName)){
                String technicalLeaderResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeaderResult");
                String technicalLeaderOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeaderOpinion");
                String technicalDirector = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalDirector");
                StringBuffer log = new StringBuffer();
                Staff technicalDirectorStaff = userCenterService.getStaff(technicalDirector);
                if ("同意".equals(technicalLeaderResult)){
                    log.append("给");
                    log.append(technicalDirectorStaff.getName());
                    log.append("发起了【科技创新部总监审批】任务 ");
                    log.append("(审批意见: " + technicalLeaderOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + technicalLeaderOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("科技创新部总监审批".equals(taskName)){
                String technicalDirectorResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalDirectorResult");
                String technicalDirectorOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalDirectorOpinion");
                String technicalGeneralManager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalGeneralManager");
                StringBuffer log = new StringBuffer();
                Staff technicalGeneralManagerStaff = userCenterService.getStaff(technicalGeneralManager);
                if ("同意".equals(technicalDirectorResult)){
                    log.append("给");
                    log.append(technicalGeneralManagerStaff.getName());
                    log.append("发起了【科技创新部总经理审批】任务 ");
                    log.append("(审批意见: " + technicalDirectorOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + technicalDirectorOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("科技创新部总经理审批".equals(taskName)){
                String technicalGeneralManagerResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalGeneralManagerResult");
                String technicalGeneralManagerOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalGeneralManagerOpinion");
                StringBuffer log = new StringBuffer();
                if ("同意".equals(technicalGeneralManagerResult)){
                    List<String> flowNodeValueList = innovateBudgetSearchservice.getFlowNodeValueList(processInfo.getPdId());
                    if (flowNodeValueList.size()>0){
                        log.append("给");
                        log.append(staff.getName());
                        log.append("发起了【立项确认】任务 ");
                    }
                    log.append("(审批意见: " + technicalGeneralManagerOpinion+")");
                    try {
                        messageMaintenanceConfirmService.createMessageConfirmFlow(processInfo.getId());
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新发起】任务 ");
                    log.append("(审批意见: " + technicalGeneralManagerOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());


            }else if ("立项确认".equals(taskName)){
                StringBuffer log = new StringBuffer();
                String affirmIdea = (String) formDataService.getProcessFieldValue(processInfo.getId(), "affirmIdea");
                log.append("给");
                log.append(staff.getName());
                log.append("发起了【发起人结题】任务 ");
                log.append("(审批意见: " + affirmIdea+")");

                processLog.setOptMsg(log.toString());
            }
            logService.update(processLog);
        }

    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
