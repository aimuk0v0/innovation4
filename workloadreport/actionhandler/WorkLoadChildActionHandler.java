/*
 * FileName: InnovateCityKnotEndActionHandler.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.workloadreport.actionhandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * Description:工作量上报项目经理子任务提交
 * </p>
 *
 * @author liusl
 * @version 4.1
 *
 * <p>
 * History:
 * <p>
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2022-10 上午10:32:55          liusl        4.1         To create
 * </p>
 * @see
 * @since
 */
public class WorkLoadChildActionHandler implements ActionHandler {

    private static final long serialVersionUID = 1L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final WorkloadChildService workloadChildService = (WorkloadChildService) Constants.WEB_APPLICATION_CONTEXT.getBean("workloadChildService");
    private final InnovateWorkloadReportService innovateWorkloadReportService = (InnovateWorkloadReportService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateWorkloadReportService");
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        /**
         * 结束事件修改子任务的主表信息
         * 添加状态(本流程的状态记录为1)
         * 根据状态判断是否推主流程
         * (不包含自己，如果其他子流程的状态全部为1，则推主流程到发起人结题
         * 否则，不做任何处理)
         * */
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        Long childPiid = processInfo.getId();

        WorkloadChildInfo currentMember = workloadChildService.findInnovateInfoByProcessId(childPiid);


        //获取主流程ID，通过主流程ID 获取多有的子流程主表，判断所有的子流程是都结束了
        Long mainProcessId = currentMember.getPrimaryProcessId();//主流程id
        List<WorkloadChildInfo> members = workloadChildService.getGroupMemberInfoByProcess(mainProcessId);
        int number=0;
        if (members != null && !members.isEmpty()) {
            for (int i = 0; i < members.size(); i++) {
                WorkloadChildInfo member = members.get(i);
                //子流程没有提交的
                if ("0".equals(member.getStatus())) {
                    number++;
                }
            }
        }

            //将员工的信息进行同步为主流程的
            List<InnovateWorkloadReport> groupMemberInfoByProcess = innovateWorkloadReportService.getGroupMemberInfoByProcess(childPiid);//子流程的数据
            //子流程同步主流程
            for (InnovateWorkloadReport innovateWorkloadReport :groupMemberInfoByProcess) {
                innovateWorkloadReport.setProcessId(mainProcessId);
                innovateWorkloadReportService.update(innovateWorkloadReport);
            }
        currentMember.setStatus("1"); //已完成
        workloadChildService.update(currentMember);
        Boolean isSignal = true;
        if (members != null && !members.isEmpty()) {
            for (int i = 0; i < members.size(); i++) {
                WorkloadChildInfo member = members.get(i);
                //对本子流程不做判断
                if (member.getProcessId().longValue() == childPiid) {
                    continue;
                }
                //如果有一个子流程没有完成，则不推主流程
                if ("0".equals(member.getStatus())) {
                    isSignal = false;
                }
            }
        }
        //主流程添加日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(mainProcessId);
        ProcessInfo processInfo1 = new ProcessInfo();
        processInfo1.setId(mainProcessId);
        ProcessLog log = new ProcessLog();
        log.setProcessInfo(processInfo1);
        log.setTime(new Date());
        //当前处理人
        Staff currentStaff = userCenterService.getCurrentStaff();
        if (currentStaff!=null){
            log.setOperator(currentStaff.getCode());
        }
        log.setOpt(logList.get(1).getOpt());
        log.setTaskName("工作量上报项目经理填写");
        logService.save(log);
        if (isSignal) {
                processService.signal(mainProcessId, "项目经理整理");
        }

    }
}
