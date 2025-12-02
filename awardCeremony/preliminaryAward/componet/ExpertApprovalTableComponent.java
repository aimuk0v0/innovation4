package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.componet;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.util.List;

/**
 * 初评 专家组长核准确认汇总表：
 * @author lsl
 */
public class ExpertApprovalTableComponent implements UserDefinedFieldAction {

    private final ExpertReviewCollectService expertReviewCollectService = Constants.WEB_APPLICATION_CONTEXT.getBean(ExpertReviewCollectService.class);
    private final ExpertGroupAssignService expertGroupAssignService = Constants.WEB_APPLICATION_CONTEXT.getBean(ExpertGroupAssignService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null && ("专家组长创新组织奖初评流程".equals(processInfo.getPdName())|| ("专家组长优秀专利初评流程".equals(processInfo.getPdName()))) && (!"专家组长任务分配".equals(processInfo.getTaskName()))) {
            return  expertGroupAssignService.getData(processInfo.getId(),null);
        }
        if (processInfo != null && "主方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName()) && (!"专家组长任务分配".equals(processInfo.getTaskName()))) {
            return  expertGroupAssignService.getData(processInfo.getId(),"主方向");
        }
        if (processInfo != null && "次方向专家组长科学技术进步奖初评流程".equals(processInfo.getPdName()) && (!"专家组长任务分配".equals(processInfo.getTaskName()))) {
            return  expertGroupAssignService.getData(processInfo.getId(),null);
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value){
        String taskName = processInfo.getTaskName();
        if (value == null) {
            return "value is null";
        }

        JSONObject json = JSONObject.fromObject(value);
        JSONArray array = json.getJSONArray("values");
        expertGroupAssignService.saveApprove(processInfo.getId(), (String) value);
        return "1";
    }
}
