package com.ultra.uflow.extend.innovatev4.awardCeremony.beforesubmit;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import org.apache.axis.utils.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description   总部科创部评奖管理员确认 提交校验
 * </p>
 *
 * @author lsl
 */
public class scienceTechnologyBeforeSubmit implements IBeforeSubmit {


    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");


    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        List<AuditSummary> data = auditSummaryService.getAuditSummaryBypProcessId(pi.getId());

        if (data.size()>0){
            for (AuditSummary datum : data) {
                if (!"确认完成".equals(datum.getStatus())){
                    return "待所有任务均确认完成后本环节才可提交!!!";
                }
            }
        }
        return null;
    }

}
