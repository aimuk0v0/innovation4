package com.ultra.uflow.extend.innovatev4.achievementBase.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * Description:成果填报人提交校验
 * </p>
 *
 * @author lsl
 */
public class AchieveWriteBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String achieveProject = (String) formData.get("achieveWrite");
        String achieveSoruce = (String) formDataService.getProcessFieldValue(pi.getId(),"achieveSoruce");//项目名称
        String projectKey = (String) formDataService.getProcessFieldValue(pi.getId(),"projectKey");//项目名称
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        List<Map> values = (List) map.get("datas");
        HashSet<String> hashSet = new HashSet<String>();
        // 用于存储重复的成果信息
        List<String> duplicates = new ArrayList<String>();
        HashMap<String, String> map1 = new HashMap<String, String>();
        int yfzb=0;
        int zjfcg=0;
        for (Map value : values) {
            String id_ =  value.get("id_")+"";
            String achieveWriteStatus = (String) value.get("achieveWriteStatus");
            String promotionContact = value.get("promotionContact")+"";
            String transferLeadUnit = value.get("transferLeadUnit")+"";
            String achievementIdent = value.get("achievementIdent")+"";
            String projectRdInvest = value.get("projectRdInvest")+"";
            String achievementRdRatio = value.get("achievementRdRatio")+"";
            String achievementType = value.get("achievementType")+"";
            String achievementForm = value.get("achievementForm")+"";
            String achievementName = value.get("achievementName")+"";

            // 创建唯一标识
            String uniqueKey = "成果名称:" + achievementName + "成果形式:" + achievementForm + "成果形态:" + achievementType;

            // 检查是否重复
            if (!hashSet.add(uniqueKey)) {
                duplicates.add(uniqueKey);
            }

            yfzb= Integer.valueOf(achievementRdRatio)+yfzb;
            if (!"已填报".equals(achieveWriteStatus)){
                return "请将所有成果进行填报后提交";
            }
            if ("主交付成果".equals(achievementIdent)){
                zjfcg++;
            }
            if ("知识产权".equals(achievementForm) || "论文专著".equals(achievementType)){
                if ("主交付成果".equals(achievementIdent)){
                  return "成果形式=知识产权或成果形态=论文专著时成果标识不能选择主交付成果";
                }
            }
        }

        // 检查是否有重复
        if (!duplicates.isEmpty()) {
            StringBuffer stringBuffer = new StringBuffer();
            stringBuffer.append("<div>项目名称:"+achieveSoruce+"</div>");
            stringBuffer.append("<div>项目编号:"+projectKey+"</div>");
            stringBuffer.append("<div>已存在同样成果</div>");
            for (String duplicate : duplicates) {
                stringBuffer.append("<div>"+duplicate+"</div>");
            }
            stringBuffer.append("<div>请到核实</div>");
            return stringBuffer.toString();
        }

        if (zjfcg==0){
            return "一个研发项目必须有一个成果的成果标识=主交付成果。";
        }
        if (yfzb!=100){
            return "成果研发投入占比(%)合计值必须等于100";
        }

        return null;
    }
}
