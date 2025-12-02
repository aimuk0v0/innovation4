package com.ultra.uflow.extend.innovatev4.achieveChangePlan.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.cache.ProcessConfigCache;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.constants.UflowEnums;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dto.ProcessInfoDTO;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.extrafunc.po.RspBody;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.service.AchieveChangeInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.sys.model.DomainValue;
import com.ultra.uflow.util.JacksonJsonMapper;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;
import org.jbpm.graph.def.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.*;

/**
 * @author lsl
 * @version 1.0
 * @description: 成果转化发起页面接口
 * @date 2025/10/31 16:21
 */
@Controller
@RequestMapping(value = "techAchieveChangePlan.do")
public class TechAchieveChangePlanController {
    private  static final Log log = LogFactory.getLog(TechAchieveChangePlanController.class);

    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private AchieveChangeInfoService achieveChangeInfoService;


    /**
     * 流程预发起
     * @param request
     * @param response
     * @return
     * @throws UnsupportedEncodingException
     */
    @RequestMapping(params = "method=createAchieveChangeProcess")
    public ModelAndView createAchieveChangeProcess(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
        String processName = "成果转化流程预发起";


        ProcessDefinition processDefinition = flowService.getJbpmProcess(processName);
        try {
            ProcessInfoDTO processInfoDto = processService.prepareCreate(processDefinition.getId());
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
            String form = objectMapper.writeValueAsString(processInfoDto.getForm());
            String transitions = objectMapper.writeValueAsString(processInfoDto.getTransitions());
            String topButtons = objectMapper.writeValueAsString(processInfoDto.getTopButtons());

            request.setAttribute("flowId", processDefinition.getId());
            request.setAttribute("processId", processInfoDto.getId());
            request.setAttribute("form", form);
            request.setAttribute("transitions", transitions);
            request.setAttribute("topButtons", topButtons);
            request.setAttribute("flowName", processInfoDto.getPdName());
            request.setAttribute("overloadEvent", processInfoDto.getOverloadEvent());
            request.setAttribute("userAccount", processService.getCurrentStaffAccount());
            return new ModelAndView(ProcessConfigCache.getURL(processInfoDto.getPdName(), UflowEnums.ProcessPageType.CREATE));
        } catch (NotLoginException e) {
            log.info(e);
        } catch (JsonGenerationException e) {
            log.info(e);
        } catch (JsonMappingException e) {
            log.info(e);
        } catch (IOException e) {
            log.info(e);
        }
        return null;
    }

    /**
     * 查询数据字典集合
     * @param type
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getBaseDomainValueList")
    public List<HashMap<String, List<String>>> getBaseDomainValueList(String type) {
        return achieveChangeInfoService.getBaseDomainValueList(type);
    }

    /**
     * 查询成果数据
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAchieve")
    public Map<String, Object> queryAchieve(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String achieveKey = request.getParameter("achieveKey");//成果编号
        String province = request.getParameter("province");//成果完成单位（研发单位)
        String form = request.getParameter("form");//成果形式
        String achievementType = request.getParameter("achievementType");//成果形态
        params.put("projectName", projectName);
        params.put("projectKey", projectKey);
        params.put("achieveKey", achieveKey);
        params.put("province", province);
        params.put("form", form);
        params.put("achievementType", achievementType);

        Page page = achieveChangeInfoService.queryAchieve(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }



}
