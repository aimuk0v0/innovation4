package com.ultra.uflow.extend.innovatev4.achievementBase.beforeSubmit;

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
 * Description:填报人修改总部业务部门
 * </p>
 *
 * @author lsl
 */
public class WriteUpdateBeforeSubmit implements IBeforeSubmit {

    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final AchievementStatisticsService achievementStatisticsService = (AchievementStatisticsService) Constants.WEB_APPLICATION_CONTEXT.getBean("achievementStatisticsService");
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String achieveProject = (String) formData.get("updateLastAb");
        Map<String, Object> map = JSON.parseObject(achieveProject, Map.class);
        if (achieveProject!=null && achieveProject.contains("datas")){
            List<Map> values = (List) map.get("datas");
            List<AchievementStatistics> list = achievementStatisticsService.getInnovateDataZbWorkProcessId(pi.getId().toString());
            HashSet<String> hashSet = new HashSet<String>();
            for (Map value : values) {
                String bizDepartmentUpdate =  value.get("bizDepartmentUpdate")+"";
                Object people =  value.get("people")+"";
                if (list.size()>0){
                    if (bizDepartmentUpdate.equals(list.get(0).getBizDepartment())){
                        return "请根据实际情况更新业务部门，无需与原有信息保持一致";
                    }
                }
                if ("".equals(people)) {
                    return "由于科创管理员尚未完成配置，请联系科创管理员处理";
                }

            }
        }



        return null;
    }
}
