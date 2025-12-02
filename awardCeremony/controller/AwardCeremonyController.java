package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AttentionProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectListService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.integration.pasm.dto.Staff;
import org.jbpm.graph.exe.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * <p>
 * Description:评价菜单下的所有流程
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "awardCeremony.do")
public class AwardCeremonyController {

    @Autowired
    private AuditSummaryService auditSummaryService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private ReserchProjectListService reserchProjectListService;

    @Autowired
    private AttentionProcessService attentionProcessService;
    @Autowired
    private FormDataService formDataService;

    @ResponseBody
    @RequestMapping(params = "method=userInfoFull")
    public RespBody<List<Map<String, Object>>> userInfoFull(String accounts,Long processId,String flowName) {
        try {
            List<Map<String, Object>> result = auditSummaryService.userInfoFull(accounts,processId,flowName);

            return RespBodyUtils.setSuccessRespBody(result);
        } catch (Exception e) {
//            logger.error("删除任务接口人目录失败!", e);
            return RespBodyUtils.setErrorRespBody(e);
        }
    }

    @ResponseBody
    @RequestMapping(params = "method=getAuditSummaryByProcessId")
    public RespBody<List<Map<String, Object>>> getAuditSummaryByProcessId(Long processId,String flowName) {
        try {
            List<Map<String, Object>> result = auditSummaryService.getAuditSummaryByProcessId(processId,flowName);
            return RespBodyUtils.setSuccessRespBody(result);
        } catch (Exception e) {
//            logger.error("删除任务接口人目录失败!", e);
            return RespBodyUtils.setErrorRespBody(e);
        }
    }

    /**
     * 接口人任务处理环节-下发功能
     * @param processId
     * @param flowName
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=xiaFaDeclare")
    public List<Map<String, Object>> xiaFaDeclare(String scode,Long processId,String flowName,String number) throws NotLoginException {
            List<Map<String, Object>> result = auditSummaryService.xiaFaDeclare(scode,processId,flowName,number);
            return result;
    }
    /**
     * 获取人员省分地市
     *
     */
    @ResponseBody
    @RequestMapping(params = "method=selectUserCity")
    public Map<String,String> selectUserCity(HttpServletRequest request, HttpServletResponse response)throws NotLoginException {
        String user = request.getParameter("user");
        Map<String,String> map = auditSummaryService.selectUserCity(user);
        return map;
    }

    /**
     * 专利应用年限查询
     * @param request
     * @param response
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=yearApplication")
    public Map<String,String> yearApplication(HttpServletRequest request, HttpServletResponse response)throws NotLoginException {
        String time = request.getParameter("time");
        String year = request.getParameter("year");
        String type = request.getParameter("type");
        Map<String,String> map = auditSummaryService.yearApplication(time,year,type);
        return map;
    }

    /**
     * 撤销
     * @param processId
     */
    @ResponseBody
    @RequestMapping(params = "method=closeProcess")
    public String closeProcess(Long processId) {

        try {
            ProcessLog processLog=null;
            processService.closeProcess(processId);
            //主流程添加日志
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processId);
            if (logList.size() > 0) {
                processLog = logList.get(logList.size() - 1);
            }
            processLog.setOptMsg("进行了撤销处理");
            processLogService.update(processLog);
            //更新表
            List<AuditSummary> auditSummaryList = auditSummaryService.getAuditSummaryByProcessId(processId);
            //申报流程表格状态更新
            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setStatus("撤销");
                    auditSummaryService.update(auditSummary);
                }
            }
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 审核页面打开
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=taskProcessAudit")
    public HashMap<String,Object> taskProcessAudit(HttpServletRequest request) {
        String processId = request.getParameter("processId");
        ProcessInfo processInfo1 = processService.get(Long.valueOf(processId));
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        if ("接口人审核".equals(processInfo1.getTaskName())){
            hashMap.put("processId",processInfo1.getId());
            hashMap.put("taskId",processInfo1.getTaskId());
            return hashMap;
        }else {
            //
            List<AuditSummary> auditSummaryList = auditSummaryService.getAuditSummaryByProcessId(Long.valueOf(processId));
            if (auditSummaryList.size()>0){
                for (AuditSummary auditSummary : auditSummaryList) {
                    auditSummary.setShStatus("审核中");
                    auditSummaryService.update(auditSummary);
                }
            }
            try {
                //将流程推送一步
                ProcessInstance processInstance = processService.signal(Long.valueOf(processId), "提交至任务节点0");
                ProcessInfo processInfo = processInstance.getProcessInfo();
                hashMap.put("processId",processInfo.getId());
                hashMap.put("taskId",processInfo.getTaskId());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return hashMap;
        }

    }

    @ResponseBody
    @RequestMapping(params = "method=query")
    public Map<String, Object> query(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("key");//研发项目编号
        String budgetCoding = request.getParameter("processKey");//预算项目编号
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);

        Page page = auditSummaryService.query(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    @ResponseBody
    @RequestMapping(params = "method=getSelectProject")
    public  List<HashMap<String, Object>> getSelectProject(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");//研发项目名称
        return reserchProjectListService.getSelect(Long.valueOf(processId));
    }

    /**
     * 是否是待阅页面
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryIsReadButton")
    public  Boolean queryIsReadButton(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return processService.isreadbutton(Long.valueOf(processId));
    }

    /**
     * 汇总
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardDeclareCollectTable")
    public Map<String, Object> queryAwardDeclareCollectTable(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String processId = request.getParameter("processId");//研发项目名称
        params.put("processId",processId);
        Page page = auditSummaryService.queryAwardDeclareCollectTable(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 科学
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryScienceCollectTable")
    public Map<String, Object> queryScienceCollectTable(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String processId = request.getParameter("processId");//研发项目名称
        params.put("processId",processId);
        Page page = auditSummaryService.queryScienceCollectTable(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 优秀
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryPatentCollectTable")
    public Map<String, Object> queryPatentCollectTable(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String processId = request.getParameter("processId");//研发项目名称
        params.put("processId",processId);
        Page page = auditSummaryService.queryPatentCollectTable(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    @ResponseBody
    @RequestMapping(params = "method=queryInnovateCollectTable")
    public Map<String, Object> queryInnovateCollectTable(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String processId = request.getParameter("processId");//研发项目名称
        params.put("processId",processId);
        Page page = auditSummaryService.queryInnovateCollectTable(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 保存待阅人
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=saveReadPeople")
    public void saveReadPeople(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String users = request.getParameter("users");
        attentionProcessService.addData(Long.valueOf(processId),users);
    }


    @ResponseBody
    @RequestMapping(params = "method=getTechMaturityLevelUpName")
    public  Object getTechMaturityLevelUpName(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");//研发项目名称
        Object techMaturityLevelUpName = formDataService.getProcessFieldValue(Long.valueOf(processId), "techMaturityLevelUpName");
        return techMaturityLevelUpName;

    }

    @ResponseBody
    @RequestMapping(params = "method=getFileSelect")
    public List<Map<String, Object>> getFileSelect(HttpServletRequest request, HttpServletResponse response) {
        return auditSummaryService.getFileSelect();
    }

}
