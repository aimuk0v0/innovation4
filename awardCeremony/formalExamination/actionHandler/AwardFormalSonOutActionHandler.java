package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖流程-详情子流程形式审查-发起离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardFormalSonOutActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    private final FormalCollectService formalCollectService = (FormalCollectService) Constants.WEB_APPLICATION_CONTEXT.getBean("formalCollectService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        FormalCollectTable formalCollectTable = formalCollectService.findMainInfoByProcessId(processInfo.getId());
        List<FormalReviewSituation> list = formalCollectService.getDataFormalReviewSituationIsPass(processInfo.getId());
        if (list.size()>0){
            //专家有不通过的
            formalCollectTable.setExpertAuditResult("不通过");
        }else {
            formalCollectTable.setExpertAuditResult("通过");
        }
        formalCollectService.update(formalCollectTable);

    }
}
