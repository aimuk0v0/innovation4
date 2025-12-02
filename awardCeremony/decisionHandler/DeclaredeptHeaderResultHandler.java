package com.ultra.uflow.extend.innovatev4.awardCeremony.decisionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateGroupmemberInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.graph.node.DecisionHandler;

import java.util.List;

/**
 * <p>
 * Description:申报流程-第三阶层流程-部门领导审批判断
 * </p>
 *
 * @author lsl
 */
public class DeclaredeptHeaderResultHandler implements DecisionHandler {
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
            //当前登录人
            Staff staff = userCenterService.getCurrentStaff();
            if (staff!=null){
                if ("总部".equals(staff.getProvince())){
                    path="部门领导审批通过";
                }else {
                    if(StringUtils.isNotEmpty(staff.getRegion())){
                        //地市
                        path="地市部门领导审批通过";
                    }else {
                        //省份
                        path="部门领导审批通过";
                    }

                }
            }
        }else {
            path="部门领导审批不通过";
        }

        return path;
    }
}
