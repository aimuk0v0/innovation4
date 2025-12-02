package com.ultra.uflow.extend.innovatev4.achieveChangePlan.beforeSubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:成果转化发起校验
 * </p>
 *
 * @author lsl
 */
public class AchieveChangeCreateBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String achieveProject = (String) formData.get("achieveChange");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        if (achieveProject!=null && achieveProject.contains("datas")){
            List<Map> values = (List) map.get("datas");
            if (values.size()==0){
                return "请至少添加一条数据!";
            }
        }else {
            return "请至少添加一条数据!";
        }



        return null;
    }
}
