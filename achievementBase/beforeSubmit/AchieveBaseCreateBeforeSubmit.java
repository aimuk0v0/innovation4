package com.ultra.uflow.extend.innovatev4.achievementBase.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.module.file.model.Attach;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description:成果派发流程提交校验
 * </p>
 *
 * @author lsl
 */
public class AchieveBaseCreateBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String achieveProject = (String) formData.get("achieveProject");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        List<Map> values = (List) map.get("datas");
        HashSet<String> hashSet = new HashSet<String>();
        for (Map value : values) {
            String cxProcessId =  value.get("cxProcessId")+"";
            String isProject = (String) value.get("isProject");
            String projectName = value.get("projectName")+"";
            String processKey = value.get("processKey")+"";
            String unitNameId = value.get("unitNameId")+"";
            String unitName = value.get("unitName")+"";
            String interfacePerson = value.get("interfacePerson")+"";
            String interFace = value.get("interFace")+"";
            if ("".equals(interFace)){
                return "由于科创管理员尚未完成科技创新接口人配置，请联系科创管理员处理。";
            }
            hashSet.add(cxProcessId+isProject+projectName);
        }
        if (hashSet.size()!=values.size()){
            return "请勿填写重复数据,请确认!";
        }

        return null;
    }
}
