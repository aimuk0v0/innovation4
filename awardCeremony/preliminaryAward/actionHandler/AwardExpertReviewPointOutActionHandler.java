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
import org.apache.commons.lang.StringUtils;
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
 * Description:评奖专家评审打分离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardExpertReviewPointOutActionHandler implements ActionHandler {

    private final PerliJudgingScoreService perliJudgingScoreService = (PerliJudgingScoreService) Constants.WEB_APPLICATION_CONTEXT.getBean("perliJudgingScoreService");
    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final ExpertReviewCollectService expertReviewCollectService = (ExpertReviewCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewCollectService");
    private ExecutionContext executionContext;
    private static final Logger logger = Logger.getLogger(SaveInnovationSupplement.class);


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        final ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        TaskInstance taskInstance = executionContext.getTaskInstance();

        //计算总分
        String totalScore = perliJudgingScoreService.getTotalScore(processInfo.getId());
        //查询对应数据
        ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processInfo.getId());

        if (reviewCollect!=null){
            reviewCollect.setReviewStatus("已完成");

            if (StringUtils.isNotBlank(totalScore)){
                reviewCollect.setReviewTotalSocre(totalScore);
            }
            expertReviewCollectService.update(reviewCollect);

            //专家组长数据计算平均分
            String avgScore = perliJudgingScoreService.getAvgScore(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
            List<ExpertGroupAssign> assignList = expertGroupAssignService.getDataByAwardProcessIdSon(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
            if (assignList.size()>0){
                for (ExpertGroupAssign expertGroupAssign : assignList) {
                    if (StringUtils.isNotBlank(avgScore)){
                        expertGroupAssign.setAvgScore(avgScore);
                    }
                }
            }
            expertGroupAssignService.batchUpdate(assignList);
        }


    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }


}
