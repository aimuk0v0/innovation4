package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev3.innovationprojectsupplement.actionhandler.SaveInnovationSupplement;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.BeanUtils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:初评专家组长部门领导审批离开事件
 * 如果审批通过,将专家评审流程推送结束
 * 将专家评审打分流程推送结束
 * </p>
 *
 * @author lsl
 */
public class AwardExpertGroupDepLeaderOutActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final AwardScoringExpertsService awardScoringExpertsService = (AwardScoringExpertsService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardScoringExpertsService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final ProcessLogService processLogService = (ProcessLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("processLogService");
    private final AwardPreliminaryService awardPreliminaryService = (AwardPreliminaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardPreliminaryService");
    private final ExpertApproveTableService expertApproveTableService = (ExpertApproveTableService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertApproveTableService");
    private final FlowService flowService = (FlowService) Constants.WEB_APPLICATION_CONTEXT.getBean("flowService");
    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final ExpertReviewCollectService expertReviewCollectService = (ExpertReviewCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewCollectService");
    private ExecutionContext executionContext;
    private static final Logger logger = Logger.getLogger(SaveInnovationSupplement.class);


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        final ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();
        String dealResult = (String) formDataService.getProcessFieldValue(processInfo.getId(), "dealResult");

        if ("通过".equals(dealResult)){
            if ("专家组长创新组织奖初评流程".equals(processInfo.getPdName()) || "专家组长优秀专利初评流程".equals(processInfo.getPdName()) || "次方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName())) {
                List<ExpertGroupAssign> expertGroupAssignData = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),null);
                if (expertGroupAssignData.size()>0){
                    for (ExpertGroupAssign expertGroupAssign : expertGroupAssignData) {
                        List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(expertGroupAssign.getNewProcessId()));
                        if (pointData!=null){
                            for (HashMap<String, Object> pointDatum : pointData) {
                                //专家评审流程id
                                String pProcessId = pointDatum.get("P_PROCESS_ID")+"";
                                //专家打分评审流程id
                                String processId = pointDatum.get("PROCESS_ID")+"";
                                ProcessInfo processInfo1 = processService.get(Long.valueOf(pProcessId));
                                ProcessInfo processInfo2 = processService.get(Long.valueOf(processId));
                                //流程没有关闭
                                if (processInfo1.getTaskId()!=-1){
                                    processService.signal(processInfo1.getId(),"提交至结束节点");
                                }
                                if (processInfo2.getTaskId()!=-1){
                                    processService.signal(processInfo2.getId(),"提交至结束节点");
                                }
                            }
                        }
                    }
                }
            }

            if ("主方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName()) ) {
                List<ExpertGroupAssign> expertGroupAssignData = expertGroupAssignService.getExpertGroupAssignData(processInfo.getId(),"主方向");
                if (expertGroupAssignData.size()>0){
                    for (ExpertGroupAssign expertGroupAssign : expertGroupAssignData) {
                        List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(expertGroupAssign.getNewProcessId()));
                        if (pointData!=null){
                            for (HashMap<String, Object> pointDatum : pointData) {
                                //专家评审流程id
                                String pProcessId = pointDatum.get("P_PROCESS_ID")+"";
                                //专家打分评审流程id
                                String processId = pointDatum.get("PROCESS_ID")+"";
                                ProcessInfo processInfo1 = processService.get(Long.valueOf(pProcessId));
                                ProcessInfo processInfo2 = processService.get(Long.valueOf(processId));
                                //流程没有关闭
                                if (processInfo1.getTaskId()!=-1){
                                    processService.signal(processInfo1.getId(),"提交至结束节点");
                                }
                                if (processInfo2.getTaskId()!=-1){
                                    processService.signal(processInfo2.getId(),"提交至结束节点");
                                }
                            }
                        }
                    }
                }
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
