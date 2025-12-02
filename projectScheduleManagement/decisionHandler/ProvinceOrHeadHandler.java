package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

/**
 * <p>
 * Description:项目负责人审核：省分还是总部判断
 * </p>
 *
 * @author liZhiRong
 */
public class ProvinceOrHeadHandler implements DecisionHandler {

    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final MessageMaintenanceService messageMaintenanceService = (MessageMaintenanceService) Constants.WEB_APPLICATION_CONTEXT.getBean("messageMaintenanceService");

    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String isItCompleted = (String) formDataService.getProcessFieldValue(processInfo.getId(), "isItCompleted");//实施方案是否完成
        String processingPersonnel = (String) formDataService.getProcessFieldValue(processInfo.getId(), "processingPersonnel");//填报人
        String path = "";
        if ("是".equals(isItCompleted)){
            Staff staff = userCenterService.getStaff(processingPersonnel);
            if (staff!=null){
                if ("总部".equals(staff.getProvince())){
                    path="总部";
                }else {
                    path="省份";
                }
            }
        }else {
            String pdName = processInfo.getPdName();
            if (StringUtils.isNotEmpty(pdName) && pdName.equals("项目结项进度填报任务流程")){
                messageMaintenanceService.sedimentActualEndTime(processInfo.getId());
            }
            path="否";
        }

        return path;
    }
}
