package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.TechnicalDemandNumber;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总部科创部评奖管理员审核汇总表组件
 * </p>
 *
 * @author liZhiRong
 */
public class HeadAuditSummaryComponent implements UserDefinedFieldAction {

    private final AuditSummaryService auditSummaryService = Constants.WEB_APPLICATION_CONTEXT.getBean(AuditSummaryService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            List<AuditSummary> list = auditSummaryService.getAuditSummaryBypProcessId(processInfo.getId());
            if (list != null) {
                List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
                for (AuditSummary auditSummary : list) {
                    Map<String, Object> type = new HashMap<String, Object>();
                    type.put("sonProcessId", auditSummary.getProcessId());
                    type.put("awardType", auditSummary.getAwardType());
                    String interfaceApplicantPerson = auditSummary.getInterfaceApplicantPerson();
                    Staff staff = userCenterService.getStaff(interfaceApplicantPerson);
                    type.put("interfaceApplicantPersonName", staff.getName());
                    type.put("interfaceApplicantPersonUnit", staff.getUserOrgs());
                    type.put("processKey", auditSummary.getProcessKey());
                    type.put("processStatus", auditSummary.getStatus());
                    result.add(type);
                }
                return JSON.toJSONString(result);
            }
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return null;
    }
}
