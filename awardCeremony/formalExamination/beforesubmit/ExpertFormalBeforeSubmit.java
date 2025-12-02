package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description:专家形式审查-提交校验
 * </p>
 *
 * @author lsl
 */
public class ExpertFormalBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData)  {
        boolean flag=true;
        try {
            List<HashMap<String, Object>> list = awardFormalService.expertCollectTableQuery(pi.getId().toString(), "2");
            if (list!=null){
                for (HashMap<String, Object> hashMap : list) {
                    if (hashMap.get("EXPERT_AUDIT_RESULT")==null){
                        flag=false;
                        break;

                    }
                }
            }
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        if (!flag){
            return "等待所有奖项审批结束方可提交!!!";
        }
        return null;
    }
}
