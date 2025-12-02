package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

/**
 * <p>
 * Description:评奖会签流程离开事件
 * </p>
 *
 * @author liZhiRong
 */
public class AwardSignEndActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ExpertReviewCollectService expertReviewCollectService = (ExpertReviewCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertReviewCollectService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String countersignResult = (String) formDataService.getProcessFieldValue(processInfo, "countersignResult");//会签结果
        String countersignOpion = (String) formDataService.getProcessFieldValue(processInfo, "countersignOpion");//会签意见
        String processId = (String) formDataService.getProcessFieldValue(processInfo, "processId");
        ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(Long.valueOf(processId));
        reviewCollect.setCountersignStatus("已完成");
        reviewCollect.setCountersignResult(countersignResult);
        reviewCollect.setCountersignExplain(countersignOpion);
        expertReviewCollectService.update(reviewCollect);
    }
}
