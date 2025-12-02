package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.cache.ProcessConfigCache;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.constants.UflowEnums;
import com.ultra.uflow.core.process.dto.ProcessInfoDTO;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewProjectService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.ExpertReviewService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.InnovateDeclareInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.util.JacksonJsonMapper;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 * @version 1.0
 * @description: 专家评审查询
 * @date 2025/10/20 9:50
 */
@Controller
@RequestMapping(value = "expertReviewMeeting.do")
public class ExpertReviewMeetingController {
    static Logger logger = Logger.getLogger(ExpertReviewMeetingController.class);

    @Autowired
    private InnovateDeclareInfoService innovateDeclareInfoService;
    @Autowired
    private ExpertReviewProjectService expertReviewProjectService;
    @Autowired
    private ExpertReviewService expertReviewService;
    @Autowired
    private ProcessService processService;




    /**
     * 待评审项目查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertReviewProjectQuery")
    public Map<String, Object> expertReviewProjectQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String province = request.getParameter("province");//省份
        String major = request.getParameter("major");//研发项目形式
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("province", province);
        params.put("major", major);
        Page<HashMap<String, Object>> Page = innovateDeclareInfoService.expertReviewQuery(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }

    /**
     * 专家评审进度查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=expertReviewProQuery")
    public Map<String, Object> expertReviewProQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String meetingName = request.getParameter("meetingName");
        String major = request.getParameter("major");
        String status = request.getParameter("status");
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("meetingName", meetingName);
        params.put("major", major);
        params.put("status", status);
        Page<HashMap<String, Object>> Page = expertReviewService.expertReviewProQuery(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }

    /**
     * 预发起工单，打开工单创建页面
     * @param request
     * @param response
     * @return
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(params = "method=prepareCreate")
    public ModelAndView prepareCreate(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
        Long flowId = Long.parseLong(request.getParameter("flowId"));
        String processIds = request.getParameter("processIds");
        try {
            ProcessInfoDTO processInfoDto = processService.prepareCreate(flowId);
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
            String form = objectMapper.writeValueAsString(processInfoDto.getForm());
            String transitions = objectMapper.writeValueAsString(processInfoDto.getTransitions());
            String topButtons = objectMapper.writeValueAsString(processInfoDto.getTopButtons());

            request.setAttribute("processId", processInfoDto.getId());
            request.setAttribute("form", form);
            request.setAttribute("transitions", transitions);
            request.setAttribute("topButtons", topButtons);
            request.setAttribute("flowName", processInfoDto.getPdName());
            request.setAttribute("overloadEvent", processInfoDto.getOverloadEvent());
            request.setAttribute("userAccount", processService.getCurrentStaffAccount());
            request.setAttribute("flowId", flowId);
            request.setAttribute("processIds", processIds);

            return new ModelAndView(ProcessConfigCache.getURL(processInfoDto.getPdName(), UflowEnums.ProcessPageType.CREATE));
        } catch (NotLoginException e) {
            e.printStackTrace();
        } catch (JsonGenerationException e) {
            e.printStackTrace();
        } catch (JsonMappingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 查询项目信息
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryProjectData")
    public  List<Map<String, Object>> queryProjectData(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String processIds = request.getParameter("processIds");
        if (StringUtils.isNotBlank(processIds)){
            return innovateDeclareInfoService.getMaterialByProcessId(processIds);
        }else {
            return expertReviewProjectService.getMaterialByProcessId(processId);
        }
    }


    /**
     * 查询专家信息
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryExpertData")
    public  List<Map<String, Object>> queryExpertData(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return expertReviewService.getMaterialByProcessId(processId);

    }

    /**
     * 发流程-通知专家
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=createProcess")
    public  HashMap<String, Object> createProcess(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String expertId = request.getParameter("expertId");
        String expert = request.getParameter("expert");
        return expertReviewService.createProcess(processId,expertId,expert);

    }

    /**
     * 会议取消/会议确认
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=meetingConfirm")
    public  HashMap<String, Object> meetingConfirm(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return expertReviewService.meetingConfirm(processId,type);

    }

    /**
     * 查询状态
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryStatus")
    public  String queryStatus(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return expertReviewService.queryStatus(processId);

    }

    /**
     * 修改会议流程状态-定时任务
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateMeetingStatus")
    public HashMap<String,Object> updateMeetingStatus(){
        return expertReviewService.updateMeetingStatus();
    }



}
