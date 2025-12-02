package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.beforeSubmit;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardPreliminaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:初评流程提交校验
 * 是否所有的专家组长审批完成
 * </p>
 *
 * @author lsl
 */
public class PreliminaryFlowBeforeSubmit implements IBeforeSubmit {

    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        List<ExpertGroupAssign> list = expertGroupAssignService.getDataByCpProcessId(pi.getId(), null);
        if (list.size()>0){
            for (ExpertGroupAssign expertGroupAssign : list) {
                ProcessInfo processInfo = processService.get(expertGroupAssign.getProcessId());
                if (processInfo.getTaskId()!=-1){
                    return "请等待所有专家组长审批结束再进行提交!!";
                }
            }
        }

        return null;
    }
}
