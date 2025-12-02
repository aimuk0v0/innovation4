package com.ultra.uflow.extend.innovatev4.innovateproject.actionhandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.ProcessAttach;
import com.ultra.uflow.module.file.service.FileService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.sql.Time;
import java.util.*;

/**
 * <p>
 * Description: 创新项目创建子流程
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
 * 2022年 06 月 07日   13:44         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class CreateInnovateBudgetUndertake implements ActionHandler {
    private ExecutionContext executionContext;
    private static final long serialVersionUID = -5301952420982007401L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateChildInfoService innovateChildInfoService = (InnovateChildInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateChildInfoService");
    private final FileService fileService = (FileService) Constants.WEB_APPLICATION_CONTEXT.getBean("fileService");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        this.executionContext = executionContext;
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Map<String, Object> formData = formDataService.getProcessData(processInfo.getId());

        //主流程所有日志
        List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
        //获取页面项目经理 发起子流程 并传送日志
        String projectManager = (String) formData.get("projectManager");
        String[] projectManagers = projectManager.split(",");
        StringBuffer Persons = new StringBuffer();
        long childrenProcessId=0;
        for (String  manager : projectManagers) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.putAll(formData);
            map.put("manger",manager);

            //发起子流程
            long flowId = flowService.getProcessDefinitionDTO("创新项目承接").getId();
            childrenProcessId = innovateMainInfoService.create(flowId, null, map, manager, processInfo.getKey());
            ProcessInfo childrenProcess = processService.get(childrenProcessId);
            InnovateChildInfo childInfo = new InnovateChildInfo();
            childInfo.setPrimaryProcessId(processInfo.getId());
            childInfo.setPrimaryKey(processInfo.getKey());
            childInfo.setProcessId(childrenProcessId);
            childInfo.setKey(childrenProcess.getKey());
            // 项目经理人员信息
            Staff staff = userCenterService.getStaff(manager);
            childInfo.setCreator(manager);
            childInfo.setCreateDate(new Date());
            childInfo.setStatus("0"); //未完成状态
            if(staff !=null ){
                childInfo.setCreatorName(staff.getName());
                childInfo.setCreatorEmail(staff.getEmail());
                childInfo.setCreatorTel(staff.getMobilePhone());
                childInfo.setProvince(staff.getProvince());
                childInfo.setCity(staff.getRegion());
            }
            innovateChildInfoService.save(childInfo);
            //记录子流程id
            //传日志 将主的日志全给子。
            for (ProcessLog logs : logList) {
                ProcessLog log = new ProcessLog();
                log.setProcessInfo(childrenProcess);
                log.setTime(logs.getTime());
                log.setOperator(logs.getOperator());
                log.setOpt(logs.getOpt());
                log.setOptMsg(logs.getOptMsg());
                log.setTaskName(logs.getTaskName());
                logService.save(log);
            }
            Persons.append(staff.getName()+"("+manager+")");
            //将主流程中的附件内容添加到子流程中
            List<ProcessAttach> attachByInfoName = innovateChildInfoService.getProcessAttach(processInfo.getId());
            if(attachByInfoName.size()>0){
                for (int i = 0; i < attachByInfoName.size(); i++) {
                    ProcessAttach processAttach = new ProcessAttach();
                    processAttach.setProcessInfo(childrenProcessId);
                    processAttach.setFileName(attachByInfoName.get(i).getFileName());
                    processAttach.setAttachId(attachByInfoName.get(i).getAttachId());
                    processAttach.setMark(attachByInfoName.get(i).getMark());
                    processAttach.setTaskName(attachByInfoName.get(i).getTaskName());
                    processAttach.setStates(attachByInfoName.get(i).getStates());
                    innovateChildInfoService.saveAttach(processAttach);
                }
            }


        }
        if (logList.size()>0){
            ProcessLog processLog1 =logList.get(logList.size()-1);
            processLog1.setOptMsg(Persons+"进行了承接");
        }
    }
}
