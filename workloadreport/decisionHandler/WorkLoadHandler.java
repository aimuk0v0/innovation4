package com.ultra.uflow.extend.innovatev4.workloadreport.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 工作量上报项目经理提交判断节点和发起子流程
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
public class WorkLoadHandler implements DecisionHandler {
    private ExecutionContext executionContext;
    private static final long serialVersionUID = -5301952420982007401L;
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final WorkloadChildService workloadChildService = Constants.WEB_APPLICATION_CONTEXT.getBean(WorkloadChildService.class);
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = processService.getProcessInfoByPIId(executionContext.getProcessInstance().getId());
        this.executionContext = executionContext;
        String path = "";
        String province = (String) formDataService.getProcessFieldValue(processInfo.getId(), "province");//项目经理省份(总部,省份)
        String ifTask = (String) formDataService.getProcessFieldValue(processInfo.getId(), "ifTask");//是否分发任务(是,否)
        if ("否".equals(ifTask)){
            if ("总部".equals(province)){
                path = "总部";
            }else {
                path = "省份";
            }
        }else {
            //分发子任务进入等待节点
            path = "任务分发";
            //主流程表单数据
            Map<String, Object> formData = formDataService.getProcessData(processInfo.getId());
            //获取页面项目经理 发起子流程
            String projectManager = (String) formData.get("projectManager");
            String projectProcssId = (String) formData.get("projectProcssId");
            String[] projectManagers = projectManager.split(",");
            StringBuffer taskActor = new StringBuffer();
            for (String  manager : projectManagers) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.putAll(formData);
                map.put("manger",manager);
                map.put("projectProcssId",projectProcssId);
                //发起子流程
                long flowId = flowService.getProcessDefinitionDTO("项目经理处理子任务").getId();
                long childrenProcessId = innovateMainInfoService.create(flowId, null, map, manager, processInfo.getKey());
                ProcessInfo childrenProcess = processService.get(childrenProcessId);
                WorkloadChildInfo childInfo = new WorkloadChildInfo();
                childInfo.setPrimaryProcessId(processInfo.getId());
                childInfo.setPrimaryKey(processInfo.getKey());
                childInfo.setProcessId(childrenProcessId);
                childInfo.setKey(childrenProcess.getKey());
                // 项目经理人员信息
                Staff staff = userCenterService.getStaff(manager);
                childInfo.setCreator(manager);
                childInfo.setCreateDate(new Date());
                childInfo.setStatus("0"); //未完成状态
                taskActor.append(staff.getName()+"("+staff.getCode()+");");
                if(staff !=null ){
                    childInfo.setCreatorName(staff.getName());
                    childInfo.setCreatorEmail(staff.getEmail());
                    childInfo.setCreatorTel(staff.getMobilePhone());
                    childInfo.setProvince(staff.getProvince());
                    childInfo.setCity(staff.getRegion());
                }
                workloadChildService.save(childInfo);
            }
            processInfo.setTaskName("项目经理填写信息");
            formDataService.setProcessFieldValue(processInfo.getId(),"taskChild","是");
            processInfo.setCreator(userCenterService.getCurrentStaff().getCode());
            processService.update(processInfo);
            //主流程添加日志
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
            ProcessLog log = logList.get(logList.size() - 1);//最新日志
            log.setOptMsg("子任务分发于:"+taskActor);
            logService.update(log);
        }
        return path;
    }
}
