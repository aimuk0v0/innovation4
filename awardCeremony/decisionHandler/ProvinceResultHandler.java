package com.ultra.uflow.extend.innovatev4.awardCeremony.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

/**
 * <p>
 * Description:派发流程-二级流程-部门领导确认结果
 * </p>
 *
 * @author lsl
 */
public class ProvinceResultHandler implements DecisionHandler {
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    @Override
    public String decide(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        //审批结果
        String provinceResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "provinceResult");
        //接口人账号
        String interfaceName = (String) formDataService.getProcessFieldValue(processInfo.getId(), "interfaceName");

        String path = "";
        if ("通过".equals(provinceResult)){
            Staff staff = userCenterService.getStaff(interfaceName);
            if (staff!=null){
                if ("总部".equals(staff.getProvince())){
                    path="提交至结束节点";
                }else {
                    //省分
                    path="提交至分管领导确认";

                }
            }
        }else {
            path="提交至接口人任务处理";
        }

        return path;
    }
}
