package com.ultra.uflow.extend.innovatev4.newinnovateproject.decisionHandler;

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
 * Description: 创新项目发起路径判断
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * --------------------------------------------------------------------------------
 * 2023年 04 月 11日   13:44         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class InnovateCreateHandler implements DecisionHandler {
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
        String dealType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "dealType");
        String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxprojectmanager");//发起人
        Staff staff = userCenterService.getStaff(cxprojectmanager);
        String path = "";
        if ("创新项目变更流程".equals(processInfo.getPdName())){
            staff = userCenterService.getStaff(processInfo.getCreator());
        }
        if ("同意".equals(dealType)){
            if (staff!=null){
                if ("总部".equals(staff.getProvince())){
                    path="总部";
                }else {
                    path="省份";
                }
            }
        }else {
            path="不同意";
        }

        return path;
    }
}
