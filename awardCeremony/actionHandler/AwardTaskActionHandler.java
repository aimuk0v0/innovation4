package com.ultra.uflow.extend.innovatev4.awardCeremony.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardDeclarePersonService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:离开事件
 * </p>
 *
 * @author liZhiRong
 */
public class AwardTaskActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final AwardDeclarePersonService awardDeclarePersonService = (AwardDeclarePersonService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardDeclarePersonService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Object interfacePerson = formDataService.getProcessFieldValue(processInfo.getId(), "interfacePerson");//奖项申报接口人
        Map<String, Object> map = JSON.parseObject(interfacePerson.toString(), Map.class);
        List<Map> values =(List) map.get("datas");
        //发起评奖任务申报流程
        awardDeclarePersonService.createAwardTask(processInfo,values);
    }
}
