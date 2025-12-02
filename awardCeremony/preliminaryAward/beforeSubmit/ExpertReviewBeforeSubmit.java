package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.beforeSubmit;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardPreliminaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 专家评审流程提交校验 ---对应的评审是否提交
 * 专家优秀专利奖评审流程
 * 专家创新组织奖评审流程
 * 主方向专家科学技术进步奖评审流程
 * 次方向专家科学技术进步奖评审流程
 * </p>
 *
 * @author lsl
 */
public class ExpertReviewBeforeSubmit implements IBeforeSubmit {

    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final ExpertReviewCollectService expertReviewCollectService = (ExpertReviewCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewCollectService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {


        List<ExpertReviewCollect> reviewData = expertReviewCollectService.getReviewData(pi.getId());
        if (reviewData.size() > 0) {
            for (ExpertReviewCollect reviewCollect : reviewData) {
                if (!("已完成").equals(reviewCollect.getReviewStatus())) {
                    return "待所有评审状态为已完成时本环节可提交";
                }
            }
        }

        return null;
    }
}
