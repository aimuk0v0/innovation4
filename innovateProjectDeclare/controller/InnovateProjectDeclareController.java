package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.InnovateDeclareInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.controller.NewInnovateBudgetController;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 * @version 1.0
 * @description: 创新项目申报流程业务查询
 * @date 2025/10/20 9:50
 */
@Controller
@RequestMapping(value = "innovateProjectDeclare.do")
public class InnovateProjectDeclareController {
    static Logger logger = Logger.getLogger(InnovateProjectDeclareController.class);

    @Autowired
    private InnovateDeclareInfoService innovateDeclareInfoService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;

    /**
     * 部门经理和业务组长数据
     * @param account
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getPeopleData")
    public Map<String, Object> getPeopleData(String account,String type) throws NotLoginException {
        return innovateDeclareInfoService.getPeopleData(account,type);
    }

    /**
     * 申报进度查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=innovateDeclareQuery")
    public Map<String, Object> innovateDeclareQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String key = request.getParameter("key");//研发项目编码
        String province = request.getParameter("province");//省份
        String city = request.getParameter("city");//地市
        String major = request.getParameter("major");//专业
        String activityType = request.getParameter("activityType");//研发活动类型
        String activityCostType = request.getParameter("costType");//研发项目支出类型
        String costType = innovatev4Projectservice.getMajorValues("项目支出类型", activityCostType);
        String projectStatus = request.getParameter("status");//项目状态
        String taskName = request.getParameter("taskName");//当前任务
        String createTime = request.getParameter("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        String projectForm = request.getParameter("form");//研发项目形式
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("key", key);
        params.put("province", province);
        params.put("city", city);
        params.put("major", major);
        params.put("activityType", activityType);
        params.put("costType", costType);
        params.put("status", projectStatus);
        params.put("taskName", taskName);
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        params.put("form", projectForm);
        Page<HashMap<String, Object>> Page = innovateDeclareInfoService.innovateDeclareQuery(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }


    /**
     * 申报结果查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=innovateDeclareResultQuery")
    public Map<String, Object> innovateDeclareResultQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String key = request.getParameter("key");//研发项目编码
        String province = request.getParameter("province");//省份
        String activityType = request.getParameter("activityType");//研发活动类型
        String createTime = request.getParameter("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("key", key);
        params.put("province", province);
        params.put("activityType", activityType);
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        Page<HashMap<String, Object>> Page = innovateDeclareInfoService.innovateDeclareResultQuery(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }
}
