package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReview;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReviewProject;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewProjectService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目申报流程会议结束流程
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
public class InnovateDeclareMeetingOutActionHandler implements ActionHandler {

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
        String processFieldValue = (String) formDataService.getProcessFieldValue(processInfo.getId(), "AttendMeeting");
        int i=0;
        if ("是".equals(processFieldValue)){
            List<Map<String, Object>> mapList = expertReviewService.getDataCheckMeeting(processInfo.getId().toString());
            if (mapList.size()>0){
                for (Map<String, Object> map : mapList) {
                    Object attendmeeting = map.get("ATTENDMEETING");
                    if (attendmeeting!=null){
                        if ("是".equals(attendmeeting.toString())){
                            i++;
                        }
                    }

                }
                if (mapList.size()==i){
                    String projectProcessId =  mapList.get(0).get("PROJECT_PROCESS_ID")+"";
                    List<ExpertReview> expertReviewList = expertReviewService.getMeetingData(projectProcessId);
                    if (expertReviewList.size()>0){
                        for (ExpertReview expertReview : expertReviewList) {
                            expertReview.setMeetingStatus("会议确认");
                        }
                    }
                    expertReviewService.batchUpdate(expertReviewList);
                }
            }else {
                ExpertReview expertReview = expertReviewService.getMeetingDataByProcessId(processInfo.getId().toString());
                if (expertReview!=null){
                    expertReview.setMeetingStatus("会议确认");
                }
                expertReviewService.update(expertReview);
            }

        }
    }


    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
