package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.controller;

import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.TechnologyExpert;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.TechnologyExpertConfigService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:科技委专家配置
 * </p>
 *
 * @author lsl
 */
@Controller
@RequestMapping(value = "technologyExpert.do")
public class TechnologyExpertConfigController {

    @Autowired
    private TechnologyExpertConfigService technologyExpertConfigService;

    @ResponseBody
    @RequestMapping(params = "method=getTechnologyExpertData")
    public List<Map<String, Object>> getTechnologyExpertData(HttpServletRequest request, HttpServletResponse response) {
        String state = request.getParameter("state");
        String major = request.getParameter("major");
        return technologyExpertConfigService.getTechnologyExpertData(state,major);
    }


    /**
     * 修改科技委专家配置
     * @param request
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateTechnologyExpertData")
    public Map<String, Object> updateTechnologyExpertData(HttpServletRequest request){
        String data = request.getParameter("data");
        String isChecked = request.getParameter("isChecked");
        return technologyExpertConfigService.updateTechnologyExpertData(data,isChecked);
    }

    /**
     * 查询专家下拉框
     * @param major 专业
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getExpertNameS")
    public List<Map<String, String>> getExpertNameS(String major) {
        return technologyExpertConfigService.getExpertBYMajor(major);
    }

    @ResponseBody
    @RequestMapping(params = "method=getExpert")
    public TechnologyExpert getExpert(String code, String major,String type) {
        return technologyExpertConfigService.getExpertByMajorAndCode(code,major,type);
    }
}
