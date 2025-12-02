package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardPreliminaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:专家核准环节提交校验
 *
 * @author lsl
 */
public class ExpertGroupApprovedBeforeSubmit implements IBeforeSubmit {

    private final ExpertGroupAssignService expertGroupAssignService = (ExpertGroupAssignService) Constants.WEB_APPLICATION_CONTEXT.getBean("expertGroupAssignService");
    private final AwardPreliminaryService awardPreliminaryService = (AwardPreliminaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardPreliminaryService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String expertApproval = (String) formData.get("expertApproval");
        Map<String, Object>  map = JSON.parseObject(expertApproval, Map.class);
        List<Map> values =(List) map.get("values");
        for (Map value : values) {
            //专家审批状态
            String expertStatus= (String) value.get("expertStatus");
            //是否获奖
            String isAward= (String) value.get("isAward");
            String awardReason= (String) value.get("awardReason");
            if ("评审中".equals(expertStatus)){
                return "专家评审状态全部为已完成才可提交!!!";
            }
            if("是".equals(isAward)){
                boolean atLeast300Bytes = isAtLeast300Bytes(awardReason);
                if (!atLeast300Bytes){
                    return "获奖为是的获奖理由至少填写300字!!!";
                }
            }
        }
        return null;
    }

    public boolean isAtLeast300Bytes(String str) {
        if (str == null) {
            return false;
        }
        return str.getBytes().length >= 300;
    }
}
