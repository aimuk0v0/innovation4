package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateAnnouncement;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateAnnouncementService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriod;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ReportingPeriodLogService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ReportingPeriodService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportData;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportDataService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.map.JsonMappingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

/**
 * @author lsl
 */
@Controller
@RequestMapping(value = "reportingPeriod.do")
public class ReportingPeriodController {

    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");
    private final Logger logger = Logger.getLogger(ReportingPeriodController.class);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    @Autowired
    private ReportingPeriodService reportingPeriodService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateAnnouncementService innovateAnnouncementService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private ReportingPeriodLogService reportingPeriodLogService;


    /**
     * 申报周期
     */
    @ResponseBody
    @RequestMapping(params = "method=reportingPeriodQuery")
    public Map<String, Object> reportingPeriodQuery(HttpServletRequest request, int pageNo, int pageSize) {


        String title = request.getParameter("title");
        String status = request.getParameter("status");
        Map<String, String> params = new LinkedHashMap<String, String>();

        params.put("title", title);
        params.put("status", status);


        Page<HashMap<String, Object>> page = reportingPeriodService.preQuery(params, pageNo, pageSize);
        Map<String, Object> mapResult = new HashMap<String, Object>();
        List<HashMap<String, Object>> listData = page.getData();

        mapResult.put("total", page.getTotalLength());
        mapResult.put("page", page.getPageNo());
        mapResult.put("rows", listData);
        return mapResult;
    }

    /**
     * 查询最新的id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNewId")
    public String getNewId(){
        long newId = reportingPeriodService.getNewId();
        return String.valueOf(newId);
    }


    /**
     * 查询周期信息
     * @param req
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getMessageInfo")
    public Map<String, Object> getMessageInfo(HttpServletRequest req, HttpServletResponse response) {
        String id = req.getParameter("id");
        return  reportingPeriodService.getMessageInfo(Long.valueOf(id));
    }

    /**
     * 发布
     * @param req
     * @param resp
     * @return
     * @throws ParseException
     */
    @ResponseBody
    @RequestMapping(params = "method=updateMessageInfo")
    public HashMap<String,Object> updateMessageInfo(HttpServletRequest req, HttpServletResponse resp) throws ParseException {
        HashMap<String, Object> hashMap=new HashMap<String, Object>();
        String params = req.getParameter("params");
        net.sf.json.JSONObject jsonObject = net.sf.json.JSONObject.fromObject(params);
        String id = jsonObject.getString("id");
        String title = jsonObject.getString("title");
        String start = jsonObject.getString("start");
        String typeC = jsonObject.getString("typeC");
        String end = jsonObject.getString("end");
        String bzsm = jsonObject.getString("bzsm");
        String reason = jsonObject.getString("reason");
        ReportingPeriod reportingPeriod = null;
        reportingPeriod = reportingPeriodService.getReData(Long.valueOf(id));
        if (reportingPeriod==null){
            reportingPeriod=new ReportingPeriod();
        }
        //保存数据
        reportingPeriod.setId_(Long.valueOf(id));
        reportingPeriod.setProjectTitle(title);
        reportingPeriod.setDeclareStartTime(sdf.parse(start));
        reportingPeriod.setDeclareEndTime(sdf.parse(end));
        reportingPeriod.setProjectCycle(typeC);
        reportingPeriod.setRemark_(bzsm);
        reportingPeriod.setStatus_("发布");
        reportingPeriodService.saveOrUpdate(reportingPeriod);
        //保存日志
        ReportingPeriodLog processLog = new ReportingPeriodLog();
        try {
            Staff staff = userCenterService.getCurrentStaff();
            if (StringUtils.isNotBlank(reason)){
                processLog.setMessage_(staff.getName()+"更正了创新项目申报公告，更正原因："+reason);
            }else {
                processLog.setMessage_(staff.getName()+"发布项目申报公告");
            }

        } catch (NotLoginException e) {
            e.printStackTrace();
        }

        processLog.setProcessId(Long.valueOf(id));
        processLog.setCreateTime(new Date());
        reportingPeriodLogService.saveOrUpdate(processLog);
        hashMap.put("message","发布成功!");
        hashMap.put("code","200");
        return hashMap;
    }

    /**
     * 添加附件关联关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=addToContractFile")
    public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String pjExpertId = request.getParameter("pjExpertId");
        String fileName = request.getParameter("fileName");
        reportingPeriodService.addToExtProcessAttach(fileId,pjExpertId,fileName);
    }

    /**
     * 通过专家id删除附件-新增取消按钮调用
     * @param id
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteFile")
    public void deleteFile(String id){
        reportingPeriodService.deleteAwardFileByExpertId(id);
    }

    /**
     * 通过附件id删除附件关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteAwardFile")
    public void deleteAwardFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        reportingPeriodService.deleteAwardFile(fileId);
    }

    //根据流程获得有效的附件
    @ResponseBody
    @RequestMapping(params = "method=getAttachList")
    public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
        String awardExpertId = request.getParameter("awardExpertId");
        List<Attach> attachList = reportingPeriodService.getAttachByProcessInfo(awardExpertId);
        return attachList;
    }

    /**
     * 日志查询
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getLogList")
    public List<Map<String, String>> getLogList(HttpServletRequest request, HttpServletResponse response) {
        String id = request.getParameter("id");
        List<Map<String, String>> logs = new ArrayList<Map<String, String>>();
        if (StringUtils.isNotEmpty(id)) {
            //根据需求id去日志表中查询得到该需求下日志的集合
            logs = reportingPeriodService.getLogListNew(Long.valueOf(id));
        }
        return logs;
    }

    /**
     * 修改创新项目申报周期公告状态-定时任务
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateReportingDateNotice")
    public HashMap<String,Object> updateReportingDateNotice(){
        return reportingPeriodService.updateReportingDateNotice();
    }





}
