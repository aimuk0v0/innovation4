package com.ultra.uflow.extend.innovatev4.achieveChangePlan.controller;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.cache.ProcessConfigCache;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.constants.UflowEnums;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dto.ProcessInfoDTO;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.service.AchieveChangeInfoService;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.service.InnovativeProductInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleStatus;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectStatusService;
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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 * @version 1.0
 * @description: 成果转化页面数据查询
 * @date 2025/10/31 16:21
 */
@Controller
@RequestMapping(value = "techAchieveChangePage.do")
public class TechAchieveChangePageController {
    private  static final Log log = LogFactory.getLog(TechAchieveChangePageController.class);

    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private AchieveChangeInfoService achieveChangeInfoService;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private ProjectStatusService projectStatusService;
    @Autowired
    private InnovativeProductInfoService innovativeProductInfoService;

    @RequestMapping(params = "method=innovativeProductDetails")
    public ModelAndView innovativeProductDetails(HttpServletRequest request, HttpServletResponse response) {
        ModelAndView newMav = new ModelAndView("innovate/jsp/achievementTransformation/projectScheduleDetails.jsp");
        String processId = request.getParameter("processId");
        if (StringUtils.isNotEmpty(processId)) {
            Map<String, Object> stringObjectMap = innovativeProductInfoService.TStaffAwardPreliminary(processId);
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
            try {
                net.sf.json.JSONObject InitProject = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(stringObjectMap));
                //net.sf.json.JSONObject allStatusList = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(statusList));
                //项目立项数据
                newMav.addObject("InitProject", InitProject);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return newMav;
    }


}
