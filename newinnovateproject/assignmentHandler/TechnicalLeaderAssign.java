/*
 * FileName: BusinessNewCityDeptAssign.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.assignmentHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.taskmgmt.def.AssignmentHandler;
import org.jbpm.taskmgmt.exe.Assignable;

/**
 * <p>
 * Description: 技术部主管任务执行人
 *
 * @author lzr
 * @version 1.1
 *
 * <p>
 * History:
 * <p>
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2022年7月12日 下午4:0:0          lzr       1.1         To create
 * </p>
 * @see
 * @since
 */
public class TechnicalLeaderAssign implements AssignmentHandler {

    private static final long serialVersionUID = 1L;
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");

    @Override
    public void assign(Assignable assignable, ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String account = "";
        String technicalLeaderProvince = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeaderProvince");//技术部主管(省份)
        String technicalLeader = (String) formDataService.getProcessFieldValue(processInfo.getId(), "technicalLeader");//技术部主管(总部)
        String cxprojectmanager = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxprojectmanager");//发起人
        Staff staff = userCenterService.getStaff(cxprojectmanager);
        if ("创新项目变更流程".equals(processInfo.getPdName())){
            staff = userCenterService.getStaff(processInfo.getCreator());
        }
        if (staff != null) {
            //总部
            if ("总部".equals(staff.getProvince())) {
                account = technicalLeader;
            } else {
                //省份
                account = technicalLeaderProvince;
            }
        }


        assignable.setActorId(account);


    }
}
