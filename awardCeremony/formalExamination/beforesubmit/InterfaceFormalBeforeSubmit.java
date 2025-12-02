package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.beforesubmit;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:接口人处理环节-提交校验
 * </p>
 *
 * @author lsl
 */
public class InterfaceFormalBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData)  {

        try {
            List<HashMap<String, Object>> list = awardFormalService.interfaceTableQuery(pi.getId().toString());
            if (list.size()>0){
                for (HashMap<String, Object> hashMap : list) {
                    String supplementStatus = (String) hashMap.get("SUPPLEMENT_STATUS");
                    if ("未处理".equals(supplementStatus) || "处理中".equals(supplementStatus)){
                        return "补充状态均为“已完成”方可提交!!!";
                    }
                }
            }

        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return null;
    }
}
