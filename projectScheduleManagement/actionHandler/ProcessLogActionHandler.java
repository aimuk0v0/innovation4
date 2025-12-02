package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:各环节的流转日志；各环节的任务结束事件
 * </p>
 *
 * @author liZhiRong
 */
public class ProcessLogActionHandler implements ActionHandler {

    private final InnovateMainInfoService innovateMainInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateMainInfoService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final ProjectScheduleManagementService projectScheduleManagementService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProjectScheduleManagementService.class);
    private final ContractMessageService contractMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(ContractMessageService.class);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        ProcessLog processLog = logList.get(logList.size() - 1);
        String pdName = processInfo.getPdName();
        String taskName = processInfo.getTaskName();
        Staff staff = userCenterService.getCurrentStaff();
        String province = staff.getProvince();
        StringBuffer log = new StringBuffer();
        ProjectScheduleManage psm = projectScheduleManagementService.findByProcessId(processInfo.getId());
        if (pdName.equals("实施方案进度填报任务流程")){
            if (taskName.equals("项目负责人进度填报")){
                String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo, "isItCompleted");
                String implementProgress = (String) formDataService.getProcessFieldValue(processInfo, "implementProgress");
                psm.setProgressSituation(implementProgress);
                Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo, "implementPlanDate");
                psm.setPlanDate(implementPlanDate);
                if (isItCompleted.equals("是")){
                    if ("总部".equals(province)){
                        String fqUnitInterfacePerson = (String) formDataService.getProcessFieldValue(processInfo, "fqUnitInterfacePerson");//研发单位接口人
                        Staff staff1 = userCenterService.getStaff(fqUnitInterfacePerson);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【研发单位接口人审批】任务");
                        psm.setProcessingSteps("研发单位接口人审批");
                        psm.setProcessingPersonnel(fqUnitInterfacePerson);
                    }else {
                        String DepartmentLeader = (String) formDataService.getProcessFieldValue(processInfo, "DepartmentLeader");//部门领导
                        Staff staff1 = userCenterService.getStaff(DepartmentLeader);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【部门领导审批】任务");
                        psm.setProcessingSteps("部门领导审批");
                        psm.setProcessingPersonnel(DepartmentLeader);
                    }
                    Date implementActualEndDate = (Date) formDataService.getProcessFieldValue(processInfo, "implementActualEndDate");
                    psm.setAntualEndDate(implementActualEndDate);
                    psm.setIsItCompleted("是");
                    psm.setApprovalSchedule("审批中");
                }else {
                    psm.setIsItCompleted("否");
                    psm.setApprovalSchedule("未完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }
            }else if (taskName.equals("部门领导审批")){
                String bmApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverResult");//审批结果
                String bmApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverOpinion");//审批意见
                if (bmApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+bmApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if (FlagNewOld == null) {
                        String bmInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost");//科技创新管理岗
                        Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");//实施方案确定计划完成日期
                        Date implementActualEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementActualEndDate");//实施方案实际完成日期
                        if (implementActualEndDate.before(implementPlanDate) || implementActualEndDate.equals(implementPlanDate)) {
                            //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                            psm.setApprovalSchedule("已完成");
                            psm.setForcedShutdown("0");
                            formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost", "");
                            psm.setProcessingPersonnel("");
                            psm.setProcessingSteps("");
                        } else {
                            //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                            formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost", bmInnovationManagementPost);
                            Staff staff1 = userCenterService.getStaff(bmInnovationManagementPost);
                            log.append("给" + staff1.getName() + "发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见：" + bmApproverOpinion);
                            psm.setProcessingPersonnel(bmInnovationManagementPost);
                        }
                    } else {
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost", "");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }
                }
            }else if (taskName.equals("研发单位接口人审批")){
                String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果
                String jkrApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverOpinion");//审批意见
                if (jkrApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+jkrApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if (FlagNewOld == null){
                        String jkrInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrInnovationManagementPost");//科技创新管理岗
                        Date implementPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementPlanDate");//实施方案确定计划完成日期
                        Date implementActualEndDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "implementActualEndDate");//实施方案实际完成日期
                        if (implementActualEndDate.before(implementPlanDate) || implementActualEndDate.equals(implementPlanDate)){
                            //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                            psm.setApprovalSchedule("已完成");
                            psm.setForcedShutdown("0");
                            formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost","");
                            psm.setProcessingPersonnel("");
                            psm.setProcessingSteps("");
                        }else {
                            //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                            formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost",jkrInnovationManagementPost);
                            Staff staff1 = userCenterService.getStaff(jkrInnovationManagementPost);
                            log.append("给"+staff1.getName()+"发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见："+jkrApproverOpinion);
                            psm.setProcessingPersonnel(jkrInnovationManagementPost);
                        }
                    }else {
                        //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost","");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }

                }
            }else if (taskName.equals("科技创新管理岗审批")){
                String glgApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverResult");//审批结果
                String glgApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverOpinion");//审批意见
                if (glgApproverResult.equals("同意")){
                    psm.setApprovalSchedule("已完成");
                    psm.setForcedShutdown("0");
                    psm.setProcessingPersonnel("");
                    psm.setProcessingSteps("");
                }else {
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意、回退至填报环节。审批意见："+glgApproverOpinion);
                }
            }
        }else if (pdName.equals("技术规范书进度填报任务流程")){
            if (taskName.equals("项目负责人进度填报")){
                String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo, "isItCompleted");
                String technicalSpecificationsProgess = (String) formDataService.getProcessFieldValue(processInfo, "technicalSpecificationsProgess");
                psm.setProgressSituation(technicalSpecificationsProgess);
                if (isItCompleted.equals("是")){
                    if ("总部".equals(province)){
                        String fqUnitInterfacePerson = (String) formDataService.getProcessFieldValue(processInfo, "fqUnitInterfacePerson");//研发单位接口人
                        Staff staff1 = userCenterService.getStaff(fqUnitInterfacePerson);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【研发单位接口人审批】任务");
                        psm.setProcessingSteps("研发单位接口人审批");
                        psm.setProcessingPersonnel(fqUnitInterfacePerson);
                    }else {
                        String DepartmentLeader = (String) formDataService.getProcessFieldValue(processInfo, "DepartmentLeader");//部门领导
                        Staff staff1 = userCenterService.getStaff(DepartmentLeader);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【部门领导审批】任务");
                        psm.setProcessingSteps("部门领导审批");
                        psm.setProcessingPersonnel(DepartmentLeader);
                    }
                    Date reviewedAndApprovedDate = (Date) formDataService.getProcessFieldValue(processInfo, "reviewedAndApprovedDate");
                    psm.setReviewedApprovedDate(reviewedAndApprovedDate);
                    psm.setIsItCompleted("是");
                    psm.setApprovalSchedule("审批中");
                }else if (isItCompleted.equals("否")){
                    psm.setIsItCompleted("否");
                    psm.setApprovalSchedule("未完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }else {
                    psm.setIsItCompleted("不涉及");
                    psm.setApprovalSchedule("已完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }
            }else if (taskName.equals("部门领导审批")){
                String bmApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverResult");//审批结果
                String bmApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverOpinion");//审批意见
                if (bmApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+bmApproverOpinion);
                }else {
                    psm.setApprovalSchedule("已完成");
                    psm.setForcedShutdown("0");
                    psm.setProcessingPersonnel("");
                    psm.setProcessingSteps("");
                }
            }else if (taskName.equals("研发单位接口人审批")){
                String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果
                String jkrApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverOpinion");//审批意见
                if (jkrApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+jkrApproverOpinion);
                }else {
                    psm.setApprovalSchedule("已完成");
                    psm.setForcedShutdown("0");
                    psm.setProcessingPersonnel("");
                    psm.setProcessingSteps("");
                }
            }
        }else if (pdName.equals("合同签订进度填报任务流程")){
            if (taskName.equals("项目负责人进度填报")){
                String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo, "isItCompleted");
                String contractProgess = (String) formDataService.getProcessFieldValue(processInfo, "contractProgess");
                psm.setProgressSituation(contractProgess);
                Date contractPlanDate = (Date) formDataService.getProcessFieldValue(processInfo, "contractPlanDate");
                psm.setPlanDate(contractPlanDate);
                psm.setAntualEndDate(null);
                if (isItCompleted.equals("是")){
                    if ("总部".equals(province)){
                        String fqUnitInterfacePerson = (String) formDataService.getProcessFieldValue(processInfo, "fqUnitInterfacePerson");//研发单位接口人
                        Staff staff1 = userCenterService.getStaff(fqUnitInterfacePerson);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【研发单位接口人审批】任务");
                        psm.setProcessingSteps("研发单位接口人审批");
                        psm.setProcessingPersonnel(fqUnitInterfacePerson);
                    }else {
                        String DepartmentLeader = (String) formDataService.getProcessFieldValue(processInfo, "DepartmentLeader");//部门领导
                        Staff staff1 = userCenterService.getStaff(DepartmentLeader);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【部门领导审批】任务");
                        psm.setProcessingSteps("部门领导审批");
                        psm.setProcessingPersonnel(DepartmentLeader);
                    }
                    psm.setIsItCompleted("是");
                    psm.setApprovalSchedule("审批中");
                    List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processInfo.getId());
                    Object signingDate = list.get(0).get("SIGNING_DATE");
                    Date parse = sdf.parse(signingDate.toString());
                    psm.setAntualEndDate(parse);
                }else if (isItCompleted.equals("否")){
                    psm.setIsItCompleted("否");
                    psm.setApprovalSchedule("未完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }else {
                    psm.setIsItCompleted("不涉及");
                    psm.setApprovalSchedule("已完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }
            }else if (taskName.equals("部门领导审批")){
                String bmApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverResult");//审批结果
                String bmApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverOpinion");//审批意见
                if (bmApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+bmApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if (FlagNewOld == null) {
                        Date contractPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "contractPlanDate");//合同签订计划完成日期
                        List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processInfo.getId());
                        Object signingDate = list.get(0).get("SIGNING_DATE");
                        Date parse = sdf.parse(signingDate.toString());
                        if (parse.before(contractPlanDate) || parse.equals(contractPlanDate)) {
                            //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                            psm.setApprovalSchedule("已完成");
                            psm.setForcedShutdown("0");
                            formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost", "");
                            psm.setProcessingPersonnel("");
                            psm.setProcessingSteps("");
                        } else {
                            String bmInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost");//科技创新管理岗
                            //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                            formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost", bmInnovationManagementPost);
                            Staff staff1 = userCenterService.getStaff(bmInnovationManagementPost);
                            log.append("给" + staff1.getName() + "发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见：" + bmApproverOpinion);
                            psm.setProcessingPersonnel(bmInnovationManagementPost);
                        }
                    } else {
                        //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost", "");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }
                }
            }else if (taskName.equals("研发单位接口人审批")){
                String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果
                String jkrApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverOpinion");//审批意见
                if (jkrApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+jkrApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if (FlagNewOld == null){
                        Date contractPlanDate = (Date) formDataService.getProcessFieldValue(processInfo.getId(), "contractPlanDate");//合同签订计划完成日期
                        List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processInfo.getId());
                        Object signingDate = list.get(0).get("SIGNING_DATE");
                        Date parse = sdf.parse(signingDate.toString());
                        if (parse.before(contractPlanDate) || parse.equals(contractPlanDate)){
                            //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                            psm.setApprovalSchedule("已完成");
                            psm.setForcedShutdown("0");
                            formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost","");
                            psm.setProcessingPersonnel("");
                            psm.setProcessingSteps("");
                        }else {
                            String jkrInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrInnovationManagementPost");//科技创新管理岗

                            //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                            formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost",jkrInnovationManagementPost);
                            Staff staff1 = userCenterService.getStaff(jkrInnovationManagementPost);
                            log.append("给"+staff1.getName()+"发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见："+jkrApproverOpinion);
                            psm.setProcessingPersonnel(jkrInnovationManagementPost);
                        }
                    }else {
                        //当审批结果选择“同意”且实际完成日期早于计划完成日期时提交，流程结束，任务关闭，实施方案进度更新为“已完成”
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost","");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }

                }
            }else if (taskName.equals("科技创新管理岗审批")){
                String glgApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverResult");//审批结果
                String glgApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverOpinion");//审批意见
                if (glgApproverResult.equals("同意")){
                    psm.setApprovalSchedule("已完成");
                    psm.setForcedShutdown("0");
                    psm.setProcessingPersonnel("");
                    psm.setProcessingSteps("");
                }else {
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意、回退至填报环节。审批意见："+glgApproverOpinion);
                }
            }
        }else if (pdName.equals("方案设计进度填报任务流程") || pdName.equals("研究开发进度填报任务流程") || pdName.equals("验证测试进度填报任务流程")){
            String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo, "isItCompleted");
            String projectProgess = (String) formDataService.getProcessFieldValue(processInfo, "projectProgess");
            Date projectPlanDate = (Date) formDataService.getProcessFieldValue(processInfo, "projectPlanDate");
            psm.setPlanDate(projectPlanDate);
            psm.setProgressSituation(projectProgess);
            if (isItCompleted.equals("是")){
                Date projectActualDate = (Date) formDataService.getProcessFieldValue(processInfo, "projectActualDate");
                psm.setAntualEndDate(projectActualDate);
                psm.setIsItCompleted("是");
                psm.setApprovalSchedule("已完成");
            }else {
                psm.setIsItCompleted("否");
                psm.setApprovalSchedule("未完成");
                psm.setProcessingSteps("");
                psm.setProcessingPersonnel("");
                psm.setForcedShutdown("0");
            }
        }else if (pdName.equals("项目结项进度填报任务流程")){
            if (taskName.equals("项目负责人进度填报")){
                String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo, "isItCompleted");
                String projectProgess = (String) formDataService.getProcessFieldValue(processInfo, "projectProgess");
                psm.setProgressSituation(projectProgess);
                Date projectPlanDate = (Date) formDataService.getProcessFieldValue(processInfo, "projectPlanDate");
                psm.setPlanDate(projectPlanDate);
                if (isItCompleted.equals("是")){
                    if ("总部".equals(province)){
                        String fqUnitInterfacePerson = (String) formDataService.getProcessFieldValue(processInfo, "fqUnitInterfacePerson");//研发单位接口人
                        Staff staff1 = userCenterService.getStaff(fqUnitInterfacePerson);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【研发单位接口人审批】任务");
                        psm.setProcessingSteps("研发单位接口人审批");
                        psm.setProcessingPersonnel(fqUnitInterfacePerson);
                    }else {
                        String DepartmentLeader = (String) formDataService.getProcessFieldValue(processInfo, "DepartmentLeader");//部门领导
                        Staff staff1 = userCenterService.getStaff(DepartmentLeader);
                        log.append("给"+staff1.getName()+"发起了");
                        log.append("【部门领导审批】任务");
                        psm.setProcessingSteps("部门领导审批");
                        psm.setProcessingPersonnel(DepartmentLeader);
                    }
                    Date projectActualDate = (Date) formDataService.getProcessFieldValue(processInfo, "projectActualDate");
                    psm.setAntualEndDate(projectActualDate);
                    psm.setIsItCompleted("是");
                    psm.setApprovalSchedule("审批中");
                }else if (isItCompleted.equals("否")){
                    psm.setIsItCompleted("否");
                    psm.setApprovalSchedule("未完成");
                    psm.setProcessingSteps("");
                    psm.setProcessingPersonnel("");
                    psm.setForcedShutdown("0");
                }
            }else if (taskName.equals("部门领导审批")){
                String bmApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverResult");//审批结果
                String bmApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmApproverOpinion");//审批意见
                if (bmApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+bmApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if(FlagNewOld==null){
                    String bmInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "bmInnovationManagementPost");//科技创新管理岗
                    //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                    formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost",bmInnovationManagementPost);
                    Staff staff1 = userCenterService.getStaff(bmInnovationManagementPost);
                    log.append("给"+staff1.getName()+"发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见："+bmApproverOpinion);
                    psm.setProcessingPersonnel(bmInnovationManagementPost);
                   }else{
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost","");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }
                }
            }else if (taskName.equals("研发单位接口人审批")){
                String jkrApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverResult");//审批结果
                String jkrApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrApproverOpinion");//审批意见
                if (jkrApproverResult.equals("不同意")){
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意。审批意见："+jkrApproverOpinion);
                }else {
                    String FlagNewOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "FlagNewOld");
                    if(FlagNewOld==null){
                        String jkrInnovationManagementPost = (String) formDataService.getProcessFieldValue(processInfo.getId(), "jkrInnovationManagementPost");//科技创新管理岗
                        //当审批结果选择“同意”且实际完成日期晚于计划完成日期时提交，流程流转至科技创新管理岗审批环节，实施方案进度为“审批中”
                        formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost",jkrInnovationManagementPost);
                        Staff staff1 = userCenterService.getStaff(jkrInnovationManagementPost);
                        log.append("给"+staff1.getName()+"发起了【科技创新管理岗审批】任务，审批结果：同意。审批意见："+jkrApproverOpinion);
                        psm.setProcessingPersonnel(jkrInnovationManagementPost);
                    }else{
                        psm.setApprovalSchedule("已完成");
                        psm.setForcedShutdown("0");
                        formDataService.setProcessFieldValue(processInfo.getId(), "glgInnovationManagementPost","");
                        psm.setProcessingPersonnel("");
                        psm.setProcessingSteps("");
                    }

                }
            }else if (taskName.equals("科技创新管理岗审批")){
                String glgApproverResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverResult");//审批结果
                String glgApproverOpinion = (String) formDataService.getProcessFieldValue(processInfo.getId(), "glgApproverOpinion");//审批意见
                if (glgApproverResult.equals("同意")){
                    psm.setApprovalSchedule("已完成");
                    psm.setForcedShutdown("0");
                    psm.setProcessingPersonnel("");
                    psm.setProcessingSteps("");
                }else {
                    String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");
                    Staff staff1 = userCenterService.getStaff(processingPersonnel);
                    psm.setProcessingSteps("项目负责人进度填报");
                    psm.setProcessingPersonnel(processingPersonnel);
                    log.append("给"+staff1.getName()+"发起了【项目负责人进度填报】任务，审批结果：不同意、回退至填报环节。审批意见："+glgApproverOpinion);
                }
            }
        }
        processLog.setOptMsg(log.toString());
        logService.update(processLog);
        projectScheduleManagementService.update(psm);
    }
}
