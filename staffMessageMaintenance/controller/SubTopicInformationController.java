package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.controller;

import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SubTopicInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SubTopicInformationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:子课题信息
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "subTopicInformation.do")
public class SubTopicInformationController {

    @Autowired
    private SubTopicInformationService subTopicInformationService;

    @ResponseBody
    @RequestMapping(params = "method=getByProjectInformationId")
    public Map<String, Object> getByProjectInformationId(HttpServletRequest request, HttpServletResponse response) {

        String projectInformationId = request.getParameter("projectInformationId");
        List<SubTopicInformation> list = subTopicInformationService.getByProjectInformationId(Long.valueOf(projectInformationId));
        if (list == null || list.size()==0){
            return null;
        }
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("values", list);
        return map;
    }
}
