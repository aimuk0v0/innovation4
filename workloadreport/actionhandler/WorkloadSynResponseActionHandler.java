/*
 * FileName: SaveSpontaneousInnovationInfo.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.workloadreport.actionhandler;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.sync.SendSTIProjectBudgetData;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.message.SOAPHeaderElement;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;

import javax.xml.namespace.QName;
import javax.xml.rpc.ServiceException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * Description: 工作量上报流程结束事件
 * </p>
 */
@SuppressWarnings("squid:S3776")
public class WorkloadSynResponseActionHandler implements ActionHandler {

    private static final long serialVersionUID = 1L;
    protected static Logger logger = Logger.getLogger(WorkloadSynResponseActionHandler.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final InnovateWorkloadReportService innovateWorkloadReportService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateWorkloadReportService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProcessService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);

    private ExecutionContext executionContext;


    @Override
    public void execute(ExecutionContext executionContext) throws NotLoginException {
        this.executionContext = executionContext;
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Long id = processInfo.getId();//工作量上报当前流程id
        Long budgetProcessId = innovateWorkloadReportService.getBudgetProcessId(id);
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(budgetProcessId);
        String projectProcssId = (String) formDataService.getProcessFieldValue(processInfo, "projectProcssId");
        Long processId = Long.valueOf(projectProcssId);
        System.out.println("====projectProcssId:" + projectProcssId);
        ProcessInfo projectProcss = processService.get(processId);
        String key = projectProcss.getKey();
        String title = innovativeInfo.getProjectnamebudget();
        String projectName = innovativeInfo.getProjectnamebudget();
        String projectCode = innovativeInfo.getKey();
        String professionalline = innovativeInfo.getProfessionalline();
        String profession = innovativeInfo.getProfession();
        String reportMonth = (String) formDataService.getProcessFieldValue(processInfo, "reportMonth");
        String year = reportMonth.substring(0, reportMonth.indexOf("年"));
        String month = reportMonth.substring(reportMonth.indexOf("年") + 1, reportMonth.indexOf("月"));

        List<InnovateWorkloadReport> list = innovateWorkloadReportService.getWorkloadInfoList(processInfo.getId());

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("key", key);
        map.put("title", title);
        map.put("projectName", projectName);
        map.put("projectCode", projectCode);
        map.put("specialityLine", professionalline);
        map.put("speciality", profession);

        map.put("year", year);
        map.put("month", month);
        List<Map<String, Object>> empList = new ArrayList<Map<String, Object>>();
        for (InnovateWorkloadReport info : list) {
            Map<String, Object> emp = new HashMap<String, Object>();
            String account = info.getStaffName();
            Staff staff = userCenterService.getStaff(account);
            emp.put("empName", staff.getName());
            emp.put("empAccount", staff.getCode());
            emp.put("region", info.getProjectLevel());
            emp.put("inputDays", info.getWorkload());
            emp.put("devContent", info.getProjectContent());
            emp.put("remark", info.getRemarks());
            empList.add(emp);
        }
        map.put("empList", empList);
        String json = new Gson().toJson(map);
        ArrayList<String> list1 = new ArrayList<String>();
        list1.add(json);
        HashMap<String, ArrayList<String>> hashMap = new HashMap<String, ArrayList<String>>();
        hashMap.put("param",list1);
        String jsonLast = new Gson().toJson(hashMap);
        String getWay = DemandUtil.getAppUrl("getWay.url");
        String ReveUrl = DemandUtil.getAppUrl("pushDataHr.url");
        //String jsonParam=JSON.toJSONString(map);//参数
        logger.info("推送财务管理系统json数据"+json);
        String data= getPersonMessageService.httpUpdateGatewayPostRl(getWay+ReveUrl, jsonLast);

        //String retMsgStr = responseMap.get("retMsg");
        String decode = this.unicodeDecode(data);
        //String s =  webServiceClientSynInnovationProjectInfoNew(json);
        logger.info("给hr推送日志链接返回----------");
        logger.info("返回的报文" + data);
        //12人力推送数据
        WebServiceLog webServiceLog = new WebServiceLog(id, jsonLast, decode, 12);
        webServiceLogService.save(webServiceLog);
    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

    /**
     * @param string
     * @return 转换之后的内容*
     * @Title: unicodeDecode
     * @Description: unicode解码 将Unicode的编码转换为中文
     * */
    public String unicodeDecode(String string) {
        Pattern pattern = Pattern.compile("(\\\\u(\\p{XDigit}{4}))");
        Matcher matcher = pattern.matcher(string);
        char ch;
        while (matcher.find()) {
            ch = (char) Integer.parseInt(matcher.group(2), 16);
            string = string.replace(matcher.group(1), ch + "");
        }
        return string;
    }



}