package com.ultra.uflow.extend.innovatev4.workloadreport.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "workloadSearch.do")
public class WorkloadReportSearchController {

    @Autowired
    private InnovateWorkloadReportService innovateWorkloadReportService;

    /**
     * 待办
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getTodoList")
    public JSONObject getTodoList(HttpServletRequest request) {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        Page page = innovateWorkloadReportService.getTodoList(pageNo, pageSize);
        JSONObject json = new JSONObject();
        json.put("total", page.getTotalLength());
        json.put("page", page.getPageNo());
        json.put("rows", page.getData());
        return json;
    }

    /**
     * 工作量上报
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=workloadReportQuery")
    public JSONObject workloadReportQuery(HttpServletRequest request) throws NotLoginException {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        String title = request.getParameter("title");
        String key = request.getParameter("key");
        String date = request.getParameter("date");
        String dept = request.getParameter("dept");
        String task = request.getParameter("task");
        String sendDate = request.getParameter("sendDate");

        Map<String, String> params = new HashMap<String, String>();
        params.put("title", title);
        params.put("key", key);
        params.put("date", date);
        params.put("dept", dept);
        params.put("task", task);
        //推送人力时间
        params.put("sendDate", sendDate);

        Page page = innovateWorkloadReportService.getWorkloadReport(pageNo, pageSize, params);
        JSONObject json = new JSONObject();
        json.put("total", page.getTotalLength());
        json.put("page", page.getPageNo());
        json.put("rows", page.getData());
        return json;
    }

    /**
     * 工作量明细
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=workloadReportDetail")
    public JSONObject workloadReportDetail(HttpServletRequest request) throws NotLoginException {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        String staffName = request.getParameter("staffName");
        String staffAccount = request.getParameter("staffAccount");
        String name = request.getParameter("name");
        String code = request.getParameter("code");
        String date = request.getParameter("date");
        String province = request.getParameter("province");
        String businessline = request.getParameter("businessline");
        String expendType = request.getParameter("expendType");
        String major = request.getParameter("major");

        Map<String, String> params = new HashMap<String, String>();
        params.put("staffName", staffName);
        params.put("staffAccount", staffAccount);
        params.put("name", name);
        params.put("code", code);
        params.put("date", date);
        params.put("province", province);
        params.put("businessline", businessline);
        params.put("expendType", expendType);
        params.put("major", major);

        Page page = innovateWorkloadReportService.getWorkloadReportDetail(pageNo, pageSize, params);
        JSONObject json = new JSONObject();
        json.put("total", page.getTotalLength());
        json.put("page", page.getPageNo());
        json.put("rows", page.getData());
        return json;
    }

    /**
     * 人工费用
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getManCost")
    public JSONObject getManCost(HttpServletRequest request) throws NotLoginException {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        String staffName = request.getParameter("staffName");
        String staffAccount = request.getParameter("staffAccount");
        String name = request.getParameter("name");
        String code = request.getParameter("code");
        String province = request.getParameter("province");
        String businessline = request.getParameter("businessline");
        String expendType = request.getParameter("expendType");
        String major = request.getParameter("major");

        //上报月
        String date = request.getParameter("date");

        Map<String, String> params = new HashMap<String, String>();
        params.put("staffName", staffName);
        params.put("staffAccount", staffAccount);
        params.put("name", name);
        params.put("code", code);
        params.put("province", province);
        params.put("businessline", businessline);
        params.put("expendType", expendType);
        params.put("major", major);
        params.put("date", date);
        Page page = innovateWorkloadReportService.getManCost(pageNo, pageSize, params);
        JSONObject json = new JSONObject();
        json.put("total", page.getTotalLength());
        json.put("page", page.getPageNo());
        json.put("rows", page.getData());
        return json;
    }

    /**
     * 下拉列表
     * @param domainCode
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getDomainValue")
    public JSONArray getDomainValue(String domainCode){
        JSONArray result = new JSONArray();
        List<Map<String, String>> list = innovateWorkloadReportService.getDomainValue(domainCode);
        for (Map<String, String> map:list) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", map.get("DOMAIN_VALUE"));
            jsonObject.put("name", map.get("VALUE_MEANING"));
            result.add(jsonObject);
        }
        return result;
    }

    /**
     * 研发单位下拉框
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=researchCompanyVale")
    public JSONArray researchCompanyVale(){
        JSONArray result = new JSONArray();
        List<Map<String, String>> list = innovateWorkloadReportService.researchCompanyVale();
        for (Map<String, String> map:list) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", map.get("DOMAIN_VALUE"));
            jsonObject.put("name", map.get("VALUE_MEANING"));
            result.add(jsonObject);
        }
        return result;
    }
}
