package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.actionHandler;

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
 * Description: 日志离开事件-创新项目申报流程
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
 * 2025年 10月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class DeclareProcessLogActionHandler implements ActionHandler {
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


        //保存日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());


        if (taskInstance != null) {
            ProcessLog processLog=null;
            String taskName = taskInstance.getName();
            //发起人
            String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxprojectmanager");
            String provincePartGeneral = (String) formDataService.getProcessFieldValue(processInfo.getId(), "provincePartGeneral");
            String businessGroupLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "businessGroupLeader");//业务组长

            Staff staff = userCenterService.getStaff(cxprojectmanager);
            if (logList.size() > 0) {
                 processLog = logList.get(logList.size() - 1);
            }
            if ("重新申报".equals(taskName)){
                StringBuffer log = new StringBuffer();
                if ("总部".equals(staff.getProvince())){
                    Staff businessGroupLeaderStaff = userCenterService.getStaff(businessGroupLeader);
                    log.append("给");
                    log.append(businessGroupLeaderStaff.getName());
                    log.append("发起了【业务组长审批】任务 ");

                }else {
                    Staff provincePartGeneralStaff = userCenterService.getStaff(provincePartGeneral);
                    log.append("给");
                    log.append(provincePartGeneralStaff.getName());
                    log.append("发起了【部门总经理审批】任务 ");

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
                    log.append("发起了【重新申报】任务 ");
                    log.append("(审批意见: " + approverOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("部门总经理审批".equals(taskName)){
                String partGeneralResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "partGeneralResult");
                String partGeneralOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "partGeneralOpinion");
                //创新管理员
                String cxManager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManager");
                //研发接口人
                String reserchPortPerson = (String) formDataService.getProcessFieldValue(processInfo.getId(), "reserchPortPerson");
                StringBuffer log = new StringBuffer();
                Staff cxManagerStaff = userCenterService.getStaff(cxManager);
                Staff reserchPortPersonStaff = userCenterService.getStaff(reserchPortPerson);
                if ("总部".equals(staff.getProvince())){
                    if ("同意".equals(partGeneralResult)){
                        log.append("给");
                        log.append(cxManagerStaff.getName());
                        log.append("发起了【创新管理员初审】任务 ");
                        log.append("(审批意见: " + partGeneralOpinion+")");
                    }else{
                        log.append("给");
                        log.append(staff.getName());
                        log.append("发起了【重新申报】任务 ");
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
                        log.append("发起了【重新申报】任务 ");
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
                    log.append("发起了【重新申报】任务 ");
                    log.append("(审批意见: " + reserchPortManOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("公司分管副总经理审批".equals(taskName)){
                String companyManResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "companyManResult");
                String companyManOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "companyManOpinion");
                String cxManagerPro = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerPro");
                StringBuffer log = new StringBuffer();
                Staff cxManagerProStaff = userCenterService.getStaff(cxManagerPro);
                if ("同意".equals(companyManResult)){
                    log.append("给");
                    log.append(cxManagerProStaff.getName());
                    log.append("发起了【创新管理员初审】任务 ");
                    log.append("(审批意见: " + companyManOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新申报】任务 ");
                    log.append("(审批意见: " + companyManOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("创新管理员初审".equals(taskName)){
                String cxManagerResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerResult");
                String cxManagerOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerOpinion");



                StringBuffer log = new StringBuffer();
                Staff technicalDirectorStaff =null;
                if ("总部".equals(staff.getProvince())){
                    String cxManager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManager");
                    technicalDirectorStaff = userCenterService.getStaff(cxManager);
                }else {
                    String cxManagerPro = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerPro");
                    technicalDirectorStaff = userCenterService.getStaff(cxManagerPro);
                }

                if ("同意".equals(cxManagerResult)){
                    log.append("给");
                    log.append(technicalDirectorStaff.getName());
                    log.append("发起了【创新管理员终审】任务 ");
                    log.append("(审批意见: " + cxManagerOpinion+")");
                }else{
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新申报】任务 ");
                    log.append("(审批意见: " + cxManagerOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
                processLog.setOptMsg(log.toString());
            }else if ("创新管理员终审".equals(taskName)){
                String cxManagerEndResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerEndResult");
                String cxManagerEndOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxManagerEndOpinion");
                StringBuffer log = new StringBuffer();
                 if ("不同意".equals(cxManagerEndResult)){
                    log.append("给");
                    log.append(staff.getName());
                    log.append("发起了【重新申报】任务 ");
                    log.append("(审批意见: " + cxManagerEndOpinion+")");
                    processLog.setOpt(ProcessOperation.BACK_PROCESS);
                }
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
