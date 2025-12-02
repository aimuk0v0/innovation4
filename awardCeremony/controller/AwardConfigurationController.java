package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTemplateAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.*;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.sys.model.DomainValue;
import net.sf.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖配置
 * </p>
 *
 * @author lsl
 */
@SuppressWarnings({ "squid:S1192", "squid:S3776", "squid:S2293" })
@Controller
@RequestMapping("/awardConfiguration.do")
public class AwardConfigurationController {
    @Autowired
    private AuditConfigurationService auditConfigurationService;
    @Autowired
    private AwardTaskDeclaraInfoService awardTaskDeclaraInfoService;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService ;
    @Autowired
    private UserCenterService userCenterService;

    /**
     * 查询地市数量
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAwardConfigurationCity")
    public List<Map<String, Object>> getAwardConfigurationCity(HttpServletRequest request, HttpServletResponse response) {
        String province = request.getParameter("province");
        return auditConfigurationService.getAwardConfigurationCity(province);
    }
    //编辑和保存地市数量
    @ResponseBody
    @RequestMapping(params = "method=updateAwardConfigurationCity")
    public Map<String, Object> updateAwardConfigurationCity(HttpServletRequest request, HttpServletResponse response) {
        String data = request.getParameter("data");
        return auditConfigurationService.updateAwardConfigurationCity(data);
    }
    /**
     * 查询在职员工
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAwardConfigurationIncome")
    public List<Map<String, Object>> getAwardConfigurationIncome(HttpServletRequest request, HttpServletResponse response) {
        String province = request.getParameter("province");
        return auditConfigurationService.getAwardConfigurationIncome(province);
    }

    /**
     * 修改在职员工
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateAwardConfigurationIncome")
    public Map<String, Object> updateAwardConfigurationIncome(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        String data = request.getParameter("data");
        return auditConfigurationService.updateAwardConfigurationIncome(data);
    }
    /**
     * 查询专利数据
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAwardConfigurationPatent")
    public List<Map<String, Object>> getAwardConfigurationPatent(HttpServletRequest request, HttpServletResponse response) {
        String year = request.getParameter("year");
        return auditConfigurationService.getAwardConfigurationPatent(year);
    }

    /**
     * 修改专利数据
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateAwardConfigurationPatent")
    public Map<String, Object> updateAwardConfigurationPatent(HttpServletRequest request, HttpServletResponse response) throws ParseException {
        String data = request.getParameter("data");
        return auditConfigurationService.updateAwardConfigurationPatent(data);
    }

    @ResponseBody
    @RequestMapping(params = "method=loadProvince")
    public List<Map<String, Object>> loadProvince(HttpServletRequest request, HttpServletResponse response) {
        String type = request.getParameter("type");
        return auditConfigurationService.loadProvince(type);
    }

    @ResponseBody
    @RequestMapping(params = "method=loadProvinces")
    public List<String> loadProvinces(HttpServletRequest request, HttpServletResponse response) {
        String type = request.getParameter("type");
        return auditConfigurationService.loadProvinces(type);
    }

    /**
     * 查询评价下拉框数据
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardList")
    public List<HashMap<String, Object>> queryAwardList(HttpServletRequest request, HttpServletResponse response) {
        return awardTaskDeclaraInfoService.getExpertExtCertList();
    }

    @ResponseBody
    @RequestMapping(params = "method=queryAwardStatus")
    public HashMap<String, Object> queryAwardStatus(HttpServletRequest request, HttpServletResponse response) {
        String processId = request.getParameter("pjTaskId");
        return awardTaskDeclaraInfoService.queryAwardStatus(processId);
    }

    @ResponseBody
    @RequestMapping(params = "method=getTemplate")
    public AwardTemplateAttach getTemplate(HttpServletRequest request, HttpServletResponse response) {
        String type = request.getParameter("type");
        return awardTaskDeclaraInfoService.getTemplate(type);
    }

    /**
     * 总部科创部评奖管理员
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAwardRole")
    public String  getAwardRole(HttpServletRequest request, HttpServletResponse response) throws NotLoginException {
        InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "总部科创部评奖管理员", "评奖流程");
        if (innovateConfigRole != null){
            String staffAccount = userCenterService.getCurrentStaffAccount();
            String account = innovateConfigRole.getAccount();
            String accountName = innovateConfigRole.getAccountName();
            String[] nameSplit = accountName.split(",");
            String[] accountSplit = account.split(",");
            for (int i = 0; i < accountSplit.length; i++) {
                if (staffAccount.equals(accountSplit[i])){
                    return "1";
                }
            }
        }
        return "0";
    }




}
