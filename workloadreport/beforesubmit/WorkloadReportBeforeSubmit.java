/*
 * FileName: CjBeforeSubmit.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.workloadreport.beforesubmit;

import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 工作量上报提交前验证
 * </p>
 */
@SuppressWarnings({"squid:S3776", "squid:S1854", "squid:S1481", "squid:S1066", "squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776"})
public class WorkloadReportBeforeSubmit implements IBeforeSubmit {

    private static final Logger log = Logger.getLogger(WorkloadReportBeforeSubmit.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final WorkloadReportThresholdValueService workloadReportThresholdValueService = (WorkloadReportThresholdValueService) Constants.WEB_APPLICATION_CONTEXT.getBean("workloadReportThresholdValueService");
    private final InnovateWorkloadReportService innovateWorkloadReportService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateWorkloadReportService.class);

    @SuppressWarnings("unchecked")
    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String xmtd = (String) formData.get("xmtd");
        String result = null;
        String reportMonth = "";
        String projectCode = "";
        Map<String, Object> valueMap = JSONArray.parseObject(xmtd, Map.class);
        ArrayList<String> list = new ArrayList<String>();
        HashSet<String> hashSet = new HashSet<String>();
        if (valueMap != null && !valueMap.isEmpty()) {
            List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
            if (valueList != null && !valueList.isEmpty()) {
                for (Map<String, Object> values : valueList) {
                    reportMonth = (String) values.get("reportMonth");
                    projectCode = (String) values.get("projectCode");
                    String workload = (String) values.get("workload");
                    String staffName = (String) values.get("staffName");
                    String major = (String) values.get("major");
                    list.add(staffName);
                    hashSet.add(staffName);

                    if (Double.parseDouble(workload) > 23) {
                        result = "每条工作量不能超过23天";
                        return result;
                    }
                    if (Double.parseDouble(workload) <= 0) {
                        result = "请填写工作量";
                        return result;
                    }
                    if (workload.contains(".")){
                        result = "工作量不允许填写小数，请核对后提交";
                        return result;
                    }

                }
            }
        }
        if (list.size() != hashSet.size()) {
            result = "请检查是否有重复员工!!!!!";
            return result;
        }
        boolean flag = innovateWorkloadReportService.isWorkloadReport(projectCode, reportMonth);
        if (flag) {
            result = "此项目工作量上报的月份已上报，请不要重复上报";
            return result;
        }
        System.out.println("===========xmtd:" + xmtd);


        //拿到员工
        StringBuffer stringBuffer = new StringBuffer();
        if (valueMap != null && !valueMap.isEmpty()) {
            List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
            if (valueList != null && !valueList.isEmpty()) {
                String projectProcssId = (String)formDataService.getProcessFieldValue(pi.getId(), "projectProcssId");
                for (Map<String, Object> values : valueList) {
                    Long workLoadNum = 0L;
                    long reportedNum = 0L;
                    String reportMonthNew = (String) values.get("reportMonth");//月份
                    if (StringUtils.isEmpty(reportMonth)){
                        String reportMonth1 = (String) formDataService.getProcessFieldValue(pi.getId(), "reportMonth");
                        reportMonth=reportMonth1;
                    }
                    String code = (String) values.get("staffName");//账号
                    List<InnovateWorkloadReport> innovateWorkloadReports = workloadReportThresholdValueService.queryByCodeAndReportMonth(code, reportMonthNew,pi.getId());
                    String workload = (String) values.get("workload");
                    workLoadNum =workLoadNum+ Long.valueOf(workload);
                    if (innovateWorkloadReports!=null){
                        for (InnovateWorkloadReport innovateWorkloadReport : innovateWorkloadReports) {
                            String workload1 = innovateWorkloadReport.getWorkload();
                            workLoadNum += Long.valueOf(workload1);
                            reportedNum += Long.valueOf(workload1);
                        }
                    }
                    WorkloadReportThresholdValue workloadReportThresholdValue = workloadReportThresholdValueService.queryThresholdByMontAndYear(reportMonth);
                    if (workloadReportThresholdValue==null){
                        return "请先联系管理员,配置工作量阈值!!!";
                    }
                    if (workloadReportThresholdValue!=null){
                        if (Long.valueOf(workloadReportThresholdValue.getValue()) < workLoadNum) {
                            long num = Long.valueOf(workloadReportThresholdValue.getValue()) - reportedNum;
                            Staff staff = userCenterService.getStaff(code);
                            if (staff!=null){
                                stringBuffer.append("</br>"+staff.getName()+"已经填报"+reportedNum+"天，还可填报"+num+"天！</br>");
                            }

                        }
                    }
                    workLoadNum=0L;
                }
            }
        }
        if (stringBuffer.length() > 0) {
            result = stringBuffer.toString() +
                    "<h1>&nbsp</h1><h1 style='color:red;font-size:14px'>提示:" +
                    "每位员工每个月工作量合计值不能超过月度工作量阈值管理中工作量阈值</h1>";
            return result;
        }
        return result;
    }

}
