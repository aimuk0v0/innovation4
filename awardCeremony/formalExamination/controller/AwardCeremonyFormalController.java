package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.controller;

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
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.AwardFormalService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AttentionProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectListService;
import org.jbpm.graph.exe.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖流程-形式审查流程
 * </p>
 *
 * @author lsl
 */
@Controller
@RequestMapping(value = "awardCeremonyFormal.do")
public class AwardCeremonyFormalController {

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
    private AwardFormalService awardFormalService;


    /**
     * 查询形式审查流程
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardFormal")
    public  List<Map<String, Object>> queryAwardFormal(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return awardFormalService.queryAwardFormal(Long.valueOf(processId));
    }

    /**
     * 形式审查流程发起页面查询
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=awardFormalCreateQuery")
    public  List<HashMap<String, Object>> awardFormalCreateQuery(HttpServletRequest request) throws NotLoginException {
        //评奖流程的流程id
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardFormalService.awardFormalCreateQuery(processId, type);
    }

    /**
     * 查询总的审查流程专家审查汇总表
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertCollectTableQuery")
    public  List<HashMap<String, Object>> expertCollectTableQuery(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardFormalService.expertCollectTableQuery(processId,type);
    }

    /**
     * 接口人处理汇总表
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=interfaceTableQuery")
    public  List<HashMap<String, Object>> interfaceTableQuery(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return awardFormalService.interfaceTableQuery(processId);
    }

    /**
     * 专家意见接口
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertOpinion")
    public  List<HashMap<String, Object>> expertOpinion(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String awardProcessId = request.getParameter("awardProcessId");
        return awardFormalService.expertOpinion(processId,awardProcessId);
    }

    /**
     * 发起自行补充流程--接口人 申报人
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=createAddFlow")
    public  HashMap<String, Object> createAddFlow(HttpServletRequest request) throws NotLoginException {
        String type = request.getParameter("type");
        String awardType = request.getParameter("awardType");
        String awardProcessId = request.getParameter("awardProcessId");
        String id = request.getParameter("id");
        String reason = request.getParameter("reason");
        return awardFormalService.createAddFlow(type,awardProcessId,awardType,id,reason);
    }

    /**
     * 申报人补充专家形式审查说明
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=addFlowExpertFormal")
    public  List<HashMap<String, Object>> addFlowExpertFormal(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return awardFormalService.addFlowExpertFormal(processId);
    }

    /**
     * 接口人和申报人填写详情流程页面审查结果查询
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertResultOpinion")
    public  List<HashMap<String, Object>> expertResultOpinion(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        String contentType = request.getParameter("contentType");
        return awardFormalService.expertResultOpinion(processId,type,contentType);
    }

    /**
     * 专家再次审查回退按钮接口
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertBack")
    public  HashMap<String, Object> expertBack(HttpServletRequest request) throws NotLoginException {
        String data = request.getParameter("data");
        String reason = request.getParameter("reason");
        return  awardFormalService.expertBack(data,reason);
    }

    @ResponseBody
    @RequestMapping(params = "method=createFormalCheck")
    public  HashMap<String, Object> createFormalCheck(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return  awardFormalService.createFormalCheck(processId);
    }

    /**
     * 多任务环节转派
     * 1.当前任务环节名称
     * 2.taskId
     * 3.toUser-->转给谁
     * 4.processId
     * 5.转派原因
     */
    @ResponseBody
    @RequestMapping(params = "method=taskMuchByTurn")
    public String taskMuchByTurn(Long processId, Long taskId, String user, String message) {
        String result = "";
        try {
            result = awardFormalService.taskMuchByTurn(processId, taskId, user, message);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


}
