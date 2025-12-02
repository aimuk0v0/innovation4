package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.controller;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleStatus;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractInfoService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractMessageService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectStatusService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.JacksonJsonMapper;
import org.apache.commons.lang.StringUtils;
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
import java.text.ParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:项目进度管理菜单下的七个流程通用
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "projectScheduleManagement.do")
public class ProjectScheduleManagementController {

    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ContractMessageService contractMessageService;
    @Autowired
    private ContractInfoService contractInfoService;
    @Autowired
    private ProjectStatusService projectStatusService;

    /**
     * 实施方案进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=embodimentQuery")
    public Map<String, Object> embodimentQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.embodimentQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 技术规范书进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=technicalSpecificationsQuery")
    public Map<String, Object> technicalSpecificationsQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String date = request.getParameter("date");//实施方案计划完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("date",date);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.technicalSpecificationsQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 合同签订进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=contractSigningQuery")
    public Map<String, Object> contractSigningQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.contractSigningQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 方案设计进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=schemeDesignQuery")
    public Map<String, Object> schemeDesignQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.schemeDesignQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 研究开发进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=researchDevelopmentQuery")
    public Map<String, Object> researchDevelopmentQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.researchDevelopmentQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 验证测试进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=verificationTestingQuery")
    public Map<String, Object> verificationTestingQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.verificationTestingQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 项目结项进度管理查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=projectCompletionQuery")
    public Map<String, Object> projectCompletionQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String planSchedule = request.getParameter("planSchedule");//实施方案进度
        String link = request.getParameter("link");//实施方案填报审核环节
        String planFinishDate = request.getParameter("planFinishDate");//实施方案计划完成日期
        String realFinishDate = request.getParameter("realFinishDate");//实施方案实际完成日期
        String projectApprovalDate = request.getParameter("projectApprovalDate");//立项批复日期
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("planSchedule",planSchedule);
        params.put("link",link);
        params.put("planFinishDate",planFinishDate);
        params.put("realFinishDate",realFinishDate);
        params.put("projectApprovalDate",projectApprovalDate);
        Page page = projectScheduleManagementService.projectCompletionQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 流程发起
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=creatProject")
    public JSONObject creatProject(HttpServletRequest request){
        String flowType = request.getParameter("flowType");//发起的是何种流程
        String processIds = request.getParameter("processIds");
        String yfdw = request.getParameter("yfdw");
        JSONObject jsonObject = projectScheduleManagementService.creatProject(flowType, processIds,yfdw);
        return jsonObject;
    }

    @ResponseBody
    @RequestMapping(params = "method=judgeDepart")
    public String judgeDepart() {
        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        if (staff != null) {
            //总部
            if ("总部".equals(staff.getProvince())) {
                return "1";
            } else {
                //省份
                return "0";
            }
        }
        return null;
    }

    /**
     * 强制关单
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=closeProcess")
    public String closeProcess(Long processId) {
        projectScheduleManagementService.closeProcess(processId);
        return "";
    }

    /**
     * 查询当前登录人角色
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryRole")
    public Map<String, Object> queryRole() throws NotLoginException {
        HashMap<String, Object> role = projectScheduleManagementService.role();
        return role;
    }

    /**
     * 通过查询页面的填报按钮发起一条流程，并返回流程ID给前端
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=creatSingleProject")
    public Object creatSingleProject(HttpServletRequest request) {
        String processIds = request.getParameter("processIds");
        String yfdw = request.getParameter("yfdw");
        String flowType = request.getParameter("flowType");
        Object result = projectScheduleManagementService.creatSingleProject(processIds, yfdw, flowType);
        return result;
    }

    @ResponseBody
    @RequestMapping(params = "method=queryContract")
    public Map<String, Object> queryContract(HttpServletRequest request, HttpServletResponse response){
        //页码
        String pageNo = request.getParameter("pageNo");
        //每页条数
        String pageSize = request.getParameter("pageSize");
        //搜索字段
        String test = request.getParameter("test");
        //当前流程的流程id
        String processId = request.getParameter("processId");

        Map<String, Object> result = contractMessageService.queryContract(pageNo,pageSize,test,processId);
        return result;
    }
    /**
     * 项目进度综合查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=projectProgressControlQuery")
    public Map<String, Object> projectProgressControlQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("projectKey");//研发项目编号
        String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
        String dept = request.getParameter("dept");//研发单位
        String writeDate = request.getParameter("writeDate");//填报日期
        String finishMilestone = request.getParameter("finishMilestone");//已完成里程碑
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);
        params.put("dept",dept);
        params.put("finishMilestone",finishMilestone);
        params.put("writeDate",writeDate);

        Page page = projectScheduleManagementService.projectProgressControlQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }
    /**
     * 项目进度详情页面
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(params = "method=toProjectScheduleDetails")
    public ModelAndView toProjectScheduleDetails(HttpServletRequest request, HttpServletResponse response) {

        ModelAndView newMav = new ModelAndView("innovate/jsp/projectScheduleManagement/details/projectScheduleDetails.jsp");
        String processId = request.getParameter("processId");
        if (StringUtils.isNotEmpty(processId)) {
            HashMap<String, Object> dataInnt = projectScheduleManagementService.query(Long.valueOf(processId));
            List<ProjectScheduleStatus> statusList = projectStatusService.getStatusList();
            HashMap<String, Object> data = projectScheduleManagementService.findByProcessIdAndProcess(Long.valueOf(processId));
            Map<String, Object> statusRelationMap = new HashMap<String, Object>();
            statusRelationMap.put("1", dataInnt);
            statusRelationMap.put("2", data.get("ProjectOne"));
            statusRelationMap.put("3", data.get("ProjectTwo"));
            statusRelationMap.put("4", data.get("ProjectThree"));
            statusRelationMap.put("5", data.get("ProjectFour"));
            statusRelationMap.put("6", data.get("ProjectFive"));
            statusRelationMap.put("7", data.get("ProjectSix"));
            statusRelationMap.put("8", data.get("ProjectSeven"));
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
                try {
                    net.sf.json.JSONObject InitProject = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(dataInnt));


                    net.sf.json.JSONObject mainData = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(data));

                    net.sf.json.JSONObject statusRelationMapJson = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(statusRelationMap));
                    //net.sf.json.JSONObject allStatusList = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(statusList));
                    String allStatusList =JSON.toJSONString(statusList);
                    newMav.addObject("processId", processId);
                    //项目立项数据
                    newMav.addObject("InitProject", InitProject);
                    //主要数据
                    newMav.addObject("mainData", mainData);
                    newMav.addObject("allStatusList", allStatusList);
                    newMav.addObject("statusRelationMap", statusRelationMapJson);
                    newMav.addObject("title", dataInnt.get("PROJECTNAME").toString());


                } catch (IOException e) {
                    e.printStackTrace();
                }
        }
        return newMav;
    }

    /**
     * 项目进度详情页面4A
     * @param request
     * @param response
     * @return
     */
    @RequestMapping(params = "method=toProjectScheduleDetails4A")
    public ModelAndView toProjectScheduleDetails4A(HttpServletRequest request, HttpServletResponse response) {
        ModelAndView newMav = new ModelAndView("newinnovate/jsp/projectScheduleManagement/details/projectScheduleDetails.jsp");
        String processId = request.getParameter("processId");
        if (StringUtils.isNotEmpty(processId)) {
            HashMap<String, Object> dataInnt = projectScheduleManagementService.query(Long.valueOf(processId));
            List<ProjectScheduleStatus> statusList = projectStatusService.getStatusList();
            HashMap<String, Object> data = projectScheduleManagementService.findByProcessIdAndProcess(Long.valueOf(processId));
            Map<String, Object> statusRelationMap = new HashMap<String, Object>();
            statusRelationMap.put("1", dataInnt);
            statusRelationMap.put("2", data.get("ProjectOne"));
            statusRelationMap.put("3", data.get("ProjectTwo"));
            statusRelationMap.put("4", data.get("ProjectThree"));
            statusRelationMap.put("5", data.get("ProjectFour"));
            statusRelationMap.put("6", data.get("ProjectFive"));
            statusRelationMap.put("7", data.get("ProjectSix"));
            statusRelationMap.put("8", data.get("ProjectSeven"));
            ObjectMapper objectMapper = JacksonJsonMapper.getInstance();
            try {
                net.sf.json.JSONObject InitProject = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(dataInnt));


                net.sf.json.JSONObject mainData = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(data));

                net.sf.json.JSONObject statusRelationMapJson = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(statusRelationMap));
                //net.sf.json.JSONObject allStatusList = new net.sf.json.JSONObject().fromObject(objectMapper.writeValueAsString(statusList));
                String allStatusList =JSON.toJSONString(statusList);
                newMav.addObject("processId", processId);
                //项目立项数据
                newMav.addObject("InitProject", InitProject);
                //主要数据
                newMav.addObject("mainData", mainData);
                newMav.addObject("allStatusList", allStatusList);
                newMav.addObject("statusRelationMap", statusRelationMapJson);
                newMav.addObject("title", dataInnt.get("PROJECTNAME").toString());


            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return newMav;
    }

    @ResponseBody
    @RequestMapping(params = "method=getAccountDetail")
    public Map<String, Object> getAccountDetail(HttpServletRequest request, HttpServletResponse response) throws UnsupportedEncodingException {
        String account = request.getParameter("account");
        Map<String, Object> map = projectScheduleManagementService.getAccountDetail(account);

        return map;
    }


    /**
     * 批量催办
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=creatProjectBatch")
    public JSONObject creatProjectBatch(HttpServletRequest request){
        String flowType = request.getParameter("flowType");//发起的是何种流程
        String processIds = request.getParameter("processIds");//流程id集合
        JSONObject jsonObject = projectScheduleManagementService.creatProjectBatch(flowType,processIds);
        return jsonObject;
    }

    @ResponseBody
    @RequestMapping(params = "method=getContractMessage")
    public ContractMessage findContractMessageByContractId(String contractId) {
        ContractMessage contractMessageByContractNumber = contractMessageService.findContractMessageByContractId(contractId);
        return contractMessageByContractNumber;
    }

    /**
     * 增加一条合同信息，那么此条数据就保存入库
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=saveContractInfo")
    public HashMap<String, Object> saveContractInfo(HttpServletRequest request, HttpServletResponse response) {
        String contractInfoMap = request.getParameter("contractInfoMap");
        String processId = request.getParameter("processId");
        HashMap<String, Object> map = contractInfoService.saveContractInfo(processId, contractInfoMap);
        return map;
    }

    @ResponseBody
    @RequestMapping(params = "method=deleteContractInfoById")
    public HashMap<String, Object> deleteContractInfoById(HttpServletRequest request, HttpServletResponse response) {
        HashMap<String, Object> message =new HashMap<String, Object>();
        String contractInfoId = request.getParameter("contractInfoId");
        try {
            contractInfoService.deleteContractInfoById(contractInfoId);
            message.put("code","success");
            message.put("message",contractInfoId);
        }catch (Exception e){
            message.put("code","fail");
        }
        return message;
    }

    @ResponseBody
    @RequestMapping(params = "method=getContractMessageNumber")
    public Integer getContractMessageNumber(Long processId){
        List<ContractInfo> list = contractInfoService.getContractInfoByProcessId(processId);
        if (list == null){
            return 0;
        }else {
            int size = list.size();
            return size;
        }
    }

    @ResponseBody
    @RequestMapping(params = "method=compareTimeSizes")
    public HashMap<String, Object> compareTimeSizes(Long processId,String flowName,String chooseDate){
        HashMap<String, Object> map = null;
        try {
            map = projectScheduleManagementService.compareTimeSizes(processId, flowName, chooseDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return map;
    }

    @ResponseBody
    @RequestMapping(params = "method=getContractRealTime")
    public Map<Object, Object> getContractRealTime(Long processId){
        List<Map<Object, Object>> list = contractMessageService.queryContractMessageByProcessId(processId);
        if (list.size()>0){
            return list.get(0);
        }
        return null;
    }

}
