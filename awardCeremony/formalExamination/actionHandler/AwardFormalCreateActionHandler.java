package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardDeclarePersonService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖流程形式审查-发起离开事件
 * </p>
 *
 * @author lsl
 */
public class AwardFormalCreateActionHandler implements ActionHandler {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        List<Map> valuesPa=null;
        List<Map> valueSc=null;
        List<Map> valuesIn=null;
        boolean flag=false;
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        //优秀专利奖
        Object assignPatent = formDataService.getProcessFieldValue(processInfo.getId(), "assignPatent");
        Map<String, Object> map = JSON.parseObject(assignPatent.toString(), Map.class);
        boolean datas = StringUtils.contains((String) assignPatent, "datas");



        //科学技术进步奖
        Object assignScience = formDataService.getProcessFieldValue(processInfo.getId(), "assignScience");
        Map<String, Object> mapSc = JSON.parseObject(assignScience.toString(), Map.class);


        boolean datas1 = StringUtils.contains((String) assignScience, "datas");
        //组织创新奖
        Object assignInnovate = formDataService.getProcessFieldValue(processInfo.getId(), "assignInnovate");
        Map<String, Object> mapIn = JSON.parseObject(assignInnovate.toString(), Map.class);


        boolean datas2 = StringUtils.contains((String) assignInnovate, "datas");

        if (datas){
             valuesPa =(List) map.get("datas");
            flag=true;
        }

        if (datas1){
             valueSc =(List) mapSc.get("datas");
            flag=true;
        }

        if (datas2){
             valuesIn =(List) mapIn.get("datas");
            flag=true;
        }
        if (flag){
            //发起评奖形式审查流程
            awardFormalService.createAwardFormalTask(processInfo,valuesPa,valueSc,valuesIn);
        }else {
            return;
        }

    }
}
