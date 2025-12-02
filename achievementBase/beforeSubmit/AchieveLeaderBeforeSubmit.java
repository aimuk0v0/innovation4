package com.ultra.uflow.extend.innovatev4.achievementBase.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description:科创部管理员提交校验
 * </p>
 *
 * @author lsl
 */
public class AchieveLeaderBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String technicalLeaderList = (String) formData.get("technicalLeaderList");
        String needZbWork = (String) formData.get("needZbWork");

        if ("是".equals(needZbWork)){
            Map<String, Object> map = JSON.parseObject(technicalLeaderList, Map.class);
            List<Map> values = (List) map.get("datas");
            boolean flag=true;
            for (Map value : values) {
                String autidResult = (String) value.get("autidResult");
                if ("不通过".equals(autidResult)){
                    flag=false;
                    break;
                }
            }
            if (flag){
                for (Map value : values) {
                    String techLeaderPeople =  value.get("techLeaderPeople")+"";
                    if ("".equals(techLeaderPeople) || techLeaderPeople==null || "null".equals(techLeaderPeople)){
                        return "请先配置总部业务部门审核人!!!";
                    }

                }
            }
        }


        return null;
    }
}
