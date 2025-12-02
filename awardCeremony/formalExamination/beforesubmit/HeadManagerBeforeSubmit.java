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
 * Description:总部科创部评奖管理员确认-提交校验
 * </p>
 *
 * @author lsl
 */
public class HeadManagerBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AwardFormalService awardFormalService = (AwardFormalService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFormalService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData)  {

        try {
            List<HashMap<String, Object>> list = awardFormalService.expertCollectTableQuery(pi.getId().toString(), "1");
            if (list!=null){
                for (HashMap<String, Object> hashMap : list) {
                    String awardAuditStatus = (String) hashMap.get("AWARD_AUDIT_STATUS");
                    if (!"专家形式审查完成".equals(awardAuditStatus)){
                        return "专家审查状态均为专家形式审查完成时才可以提交!!!";
                    }
                }
            }
        } catch (NotLoginException e) {
            e.printStackTrace();
        }

        return null;
    }
}
