package com.ultra.uflow.extend.innovatev4.awardCeremony.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import org.apache.axis.utils.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description:接口人审批提交(判断是否所有申报流程提交完毕)
 * </p>
 *
 * @author lsl
 */
public class InterfacePersonProcessingBeforeSubmit implements IBeforeSubmit {


    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");


    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String result=null;
        List<AuditSummary> data = auditSummaryService.getData(pi.getId());
        if (data.size()==0){
            return "请先选择奖项申报人进行申报!!!";
        }
        if (data.size()>0){
            for (AuditSummary datum : data) {
               if ("撤销".equals(datum.getStatus())){
                   continue;
                }
                if (datum.getShResult()==null){
                    return "接口人审核结果需全部通过可提交!!!";
                }
                if ("不通过".equals(datum.getShResult())){
                    return "接口人审核结果需全部通过可提交!!!";
                }
            }
        }
        return null;
    }

}
