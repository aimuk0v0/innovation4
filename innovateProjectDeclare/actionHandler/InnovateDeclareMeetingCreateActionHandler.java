package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReview;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReviewProject;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewProjectService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.InnovateDeclareInfoService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * Description: 创新项目申报流程发起会议流程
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
 * 2025年 10 月 20日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class InnovateDeclareMeetingCreateActionHandler implements ActionHandler {

    private static final long serialVersionUID = 4207071446365527983L;
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final FlowService flowService = Constants.WEB_APPLICATION_CONTEXT.getBean(FlowService.class);
    private final ExpertReviewService expertReviewService = (ExpertReviewService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewService");
    private final ExpertReviewProjectService expertReviewProjectService = Constants.WEB_APPLICATION_CONTEXT.getBean(ExpertReviewProjectService.class);

    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();


        HashMap<String, Object> formData = formDataService.getProcessData(processInfo.getId());
        String interfacePerson = (String) formDataService.getProcessFieldValue(processInfo.getId(),"reviewExpert");
        Map<String, Object> map = JSON.parseObject(interfacePerson, Map.class);
        Staff staff = userCenterService.getCurrentStaff();
        String processName = "创新项目申报评审流程";
        int year = Calendar.getInstance().get(Calendar.YEAR);
        List<Map> values =(List) map.get("values");
        for (Map value : values) {
            String expert=  value.get("expert")+"";//专家
            String expertId= (String) value.get("expertId");//专家Id
            String processIds= (String) value.get("processIds");//项目流程ID
            String[] split = processIds.split(",");
            Long processIdNew=null;
            if (StringUtils.isNotBlank(expert)) {
                Staff expertStaff = userCenterService.getStaff(expert);
                if (expertStaff!=null) {
                    formData.put("expert", expert);
                    Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                    //创新项目申报评审流程流程Id
                    processIdNew = processService.create(flowId, null, formData, staff.getCode());
                    ProcessInfo processInfoNew = processService.get(processIdNew);
                    String title = processInfoNew.getTitle();
                    title=year+"-"+staff.getProvince()+"-"+title;
                    String key = expertReviewProjectService.createKey(expert);
                    processInfoNew.setKey(key);
                    processInfoNew.setTitle(title);
                    processService.update(processInfoNew);
                }
            }

            for (String s : split) {
                ExpertReviewProject expertReviewProject = new ExpertReviewProject();
                expertReviewProject.setProcessId(processIdNew);
                expertReviewProject.setProjectProcessId(Long.valueOf(s));
                expertReviewProjectService.save(expertReviewProject);
            }
            ExpertReview expertReview = new ExpertReview();
            expertReview.setMeetingStatus("待确认");
            expertReview.setProcessId(processIdNew);
            expertReview.setExpertId(expertId);
            expertReview.setProjectProcessId(processInfo.getId());
            expertReviewService.save(expertReview);

        }
        //将当前流程强制关单,为了不在oa有待办

        processService.closeProcess(processInfo.getId());



    }


    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
