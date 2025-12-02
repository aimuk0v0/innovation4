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
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 是否是总部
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
public class CreatetorBudgetHeader implements DecisionHandler {
    private ExecutionContext executionContext;
    private static final long serialVersionUID = -5301952420982007401L;
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final ProcessLogService logService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessLogService.class);
    private final InnovateMainInfoService innovateMainInfoService = (InnovateMainInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateMainInfoService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateChildInfoService innovateChildInfoService = (InnovateChildInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateChildInfoService");


//    @Override
//    public void execute(ExecutionContext executionContext) throws Exception {
//        this.executionContext = executionContext;
//        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
//        Map<String, Object> formData = formDataService.getProcessData(processInfo.getId());
//
//        //获取判断决定
//        String path ="";
//        Staff staff =null;
//        String dealType = (String) formData.get("dealType");
//        if (dealType.equals("同意")){
//            String creator = processInfo.getCreator();
//             staff = userCenterService.getStaff(creator);
//            if (staff.getProvince().equals("总部")){
//
//            }else {
//
//            }
//        }
//        for (String  manager : projectManagers) {
//            Map<String, Object> map = new HashMap<String, Object>();
//            map.putAll(formData);
//            map.put("manger",manager);
//
//            //发起子流程
//            long flowId = flowService.getProcessDefinitionDTO("创新项目承接").getId();
//            long childrenProcessId = innovateMainInfoService.create(flowId, null, map, manager, processInfo.getKey());
//            ProcessInfo childrenProcess = processService.get(childrenProcessId);
//            InnovateChildInfo childInfo = new InnovateChildInfo();
//            childInfo.setPrimaryProcessId(processInfo.getId());
//            childInfo.setPrimaryKey(processInfo.getKey());
//            childInfo.setProcessId(childrenProcessId);
//            childInfo.setKey(childrenProcess.getKey());
//            // 项目经理人员信息
//            Staff staff = userCenterService.getStaff(manager);
//            childInfo.setCreator(manager);
//            childInfo.setCreateDate(new Date());
//            childInfo.setStatus("0"); //未完成状态
//            if(staff !=null ){
//                childInfo.setCreatorName(staff.getName());
//                childInfo.setCreatorEmail(staff.getEmail());
//                childInfo.setCreatorTel(staff.getMobilePhone());
//                childInfo.setProvince(staff.getProvince());
//                childInfo.setCity(staff.getRegion());
//            }
//            innovateChildInfoService.save(childInfo);
//
//
//        }


    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = processService.getProcessInfoByPIId(executionContext.getProcessInstance().getId());
        this.executionContext = executionContext;
        String path = "";
        Staff staff = null;
        String creator = processInfo.getCreator();
        String dealType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "dealType");
        staff = userCenterService.getStaff(creator);
        if ("同意".equals(dealType)) {
            if ("总部".equals(staff.getProvince())) {
                path = "总部发起";
            } else {
                path = "同意";
            }
        } else {
            path = "回退";
        }
        return path;
    }
}
