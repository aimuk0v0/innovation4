package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.ProjectAuditQuertzService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ModificationRecordLog;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ChiefEngineerDetailsService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceConfirmService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ModificationRecordLogService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:总工信息维护
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "messageMaintenance.do")
public class MessageMaintenanceController {

    @Autowired
    private MessageMaintenanceService messageMaintenanceService;
    @Autowired
    private ChiefEngineerDetailsService chiefEngineerDetailsService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @Autowired
    private MessageMaintenanceConfirmService messageMaintenanceConfirmService;
    @Autowired
    private ModificationRecordLogService modificationRecordLogService;
    @Autowired
    private ProjectAuditQuertzService projectAuditQuertzService;

    @ResponseBody
    @RequestMapping(params = "method=zgMessageSpQuery")
    public Map<String, Object> zgMessageSpQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        Map<String, String> params = new LinkedHashMap<String, String>();
        String key = request.getParameter("key");//工单编号
        String title = request.getParameter("title");//工单标题
        String politicalStatus = request.getParameter("politicalStatus");//政治面貌
        String staffName = request.getParameter("staffName");//总工姓名
        String xueLi = request.getParameter("xueLi");//学历
        String gender = request.getParameter("gender");//性别
        String technicalTitle = request.getParameter("technicalTitle");//职称
        String professionalField = request.getParameter("professionalField");//专业领域
        String unit = request.getParameter("unit");//研发单位
        String taskName = request.getParameter("taskName");//当前任务
        params.put("key",key);
        params.put("title",title);
        params.put("politicalStatus",politicalStatus);
        params.put("staffName",staffName);
        params.put("xueLi",xueLi);
        params.put("gender",gender);
        params.put("technicalTitle",technicalTitle);
        params.put("professionalField",professionalField);
        params.put("unit",unit);
        params.put("taskName",taskName);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        //总工信息审批查询综合页面，科创部可以看所有，总工可以看自己的
        Staff staff = userCenterService.getCurrentStaff();
        InnovateConfigRole innovateConfigRole = messageMaintenanceService.getInnovateConfigRoleByFlow("总部", "总部", staff.getCode(), "科创部查看权限", "总工信息维护流程");
        if (innovateConfigRole == null){
            params.put("staffName",staff.getName());
            map.put("staffRole", "noStaff");
        }
        if(StringUtils.isNotBlank(staffName)){
            params.put("staffNameNew",staffName);
        }
        Page page = messageMaintenanceService.zgMessageSpQuery(pageNo, pageSize, params);

        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 总工明细查询
     * @param request
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=zgDetailsQuery")
    public Map<String, Object> zgDetailsQuery(HttpServletRequest request, int pageNo, int pageSize){
        Map<String, String> params = new LinkedHashMap<String, String>();
        String staffName = request.getParameter("staffName");//总工姓名
        String unit = request.getParameter("unit");//研发单位
        String politicalStatus = request.getParameter("politicalStatus");//政治面貌
        String gender = request.getParameter("gender");//性别
        String xueLi = request.getParameter("xueLi");//学历
        String professionalField = request.getParameter("professionalField");//专业领域
        String technicalTitle = request.getParameter("technicalTitle");//职称
        String selectedExperts = request.getParameter("selectedExperts");//入选专家
        String intoTime = request.getParameter("intoTime");//入库时间
        String intoTimeEnd = request.getParameter("intoTimeEnd");
        String changeTime = request.getParameter("changeTime");//变更时间
        String changeTimeEnd = request.getParameter("changeTimeEnd");//变更时间


        params.put("politicalStatus",politicalStatus);
        params.put("staffName",staffName);
        params.put("xueLi",xueLi);
        params.put("gender",gender);
        params.put("technicalTitle",technicalTitle);
        params.put("professionalField",professionalField);
        params.put("unit",unit);
        params.put("selectedExperts",selectedExperts);
        params.put("intoTime",intoTime);
        params.put("intoTimeEnd",intoTimeEnd);
        params.put("changeTime",changeTime);
        params.put("changeTimeEnd",changeTimeEnd);
        Page page = chiefEngineerDetailsService.zgDetailsQuery(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }
    /**
     * 总工信息任务调度
     */
    @RequestMapping(params = "method=zgDetailsDispatch")
    public Map<String, Object> zgDetailsDispatch(HttpServletRequest request, HttpServletResponse response){
        projectAuditQuertzService.executeProjectAudit();
        return new HashMap<String, Object>();
    }
    /**
     * 修改
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=updateStatus")
    public String updateStatus(HttpServletRequest request, HttpServletResponse response) throws Exception {
        //主键ID
        String id = request.getParameter("id");
        //状态
        String status = request.getParameter("status");
        String result="";
        try {
            result = chiefEngineerDetailsService.updateStatus(id, status);
        } catch (Exception e) {
            return "error";
        }
        return result;
    }

    /**
     * 各单位研发项目总工数量分布情况
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getZgSlFbQk")
    public Map<String, Object> getZgSlFbQk(HttpServletRequest request) {
        //统计维度
        String statisticalDimension = request.getParameter("statisticalDimension");
        //排序方式
        String sortOrder = request.getParameter("sortOrder");
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getZgSlFbQk(statisticalDimension,sortOrder,year);
    }

    /**
     * 年龄结构饼状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAgeStructure")
    public Map<String, Object> getAgeStructure(HttpServletRequest request) {
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getAgeStructure(year);
    }

    /**
     * 学历结构饼状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getXueLiStructure")
    public Map<String, Object> getXueLiStructure(HttpServletRequest request) {
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getXueLiStructure(year);
    }

    /**
     * 职称结构饼状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getTitleStructure")
    public Map<String, Object> getTitleStructure(HttpServletRequest request) {
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getTitleStructure(year);
    }

    /**
     * 专业结构饼状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getProfessionalStructure")
    public Map<String, Object> getProfessionalStructure(HttpServletRequest request) {
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getProfessionalStructure(year);
    }

    /**
     * 性别结构饼状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getGenderStructure")
    public Map<String, Object> getGenderStructure(HttpServletRequest request) {
        //年份
        String year = request.getParameter("year");
        return messageMaintenanceService.getGenderStructure(year);
    }

    /**
     * 项目数量TOP
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getProjectNumberTop")
    public List<Map<Object, Object>> getProjectNumberTop(HttpServletRequest request) {
        //统计维度
        String top = request.getParameter("top");
        String year = request.getParameter("year");
        List<Map<Object, Object>> projectNumberTop = messageMaintenanceService.getProjectNumberTop(Long.valueOf(top),year);
        return projectNumberTop;
    }

    /**
     * 时间跨度TOP
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getTimeSpanTop")
    public List<Map<Object, Object>> getTimeSpanTop(HttpServletRequest request) {
        //统计维度
        String top = request.getParameter("top");
        String year = request.getParameter("year");
        List<Map<Object, Object>> timeSpanTop = messageMaintenanceService.getTimeSpanTop(Long.valueOf(top),year);
        return timeSpanTop;
    }

    /**
     * 发明专利TOP
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getInventionPatentTop")
    public List<Map<Object, Object>> getInventionPatentTop(HttpServletRequest request) {
        //统计维度
        String top = request.getParameter("top");
        String year = request.getParameter("year");
        List<Map<Object, Object>> inventionPatentTop = messageMaintenanceService.getInventionPatentTop(Long.valueOf(top),year);
        return inventionPatentTop;
    }

    /**
     * 获奖TOP
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getWinAnAwardTop")
    public List<Map<Object, Object>> getWinAnAwardTop(HttpServletRequest request) {
        //统计维度
        String top = request.getParameter("top");
        String year = request.getParameter("year");
        List<Map<Object, Object>> winAnAwardTop = messageMaintenanceService.getWinAnAwardTop(Long.valueOf(top),year);
        return winAnAwardTop;
    }

    /**
     * 各研发单位项目总工数量分布预计变化情况
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getYearChangeSituation")
    public Map<String, Object> getYearChangeSituation(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        //统计维度
        String statisticalDimension = request.getParameter("statisticalDimension");
        return messageMaintenanceService.getYearChangeSituation(dataDimension,statisticalDimension);
    }

    /**
     * 年龄结构柱状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAgeSituation")
    public Map<String, Object> getAgeSituation(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        return messageMaintenanceService.getAgeSituation(dataDimension,"年龄");
    }

    /**
     * 学历结构柱状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getXueLiByYear")
    public Map<String, Object> getXueLiByYear(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        return messageMaintenanceService.getAgeSituation(dataDimension,"学历");
    }

    /**
     * 职称结构柱状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getTechnicalTitleByYear")
    public Map<String, Object> getTechnicalTitleByYear(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        return messageMaintenanceService.getAgeSituation(dataDimension,"职称");
    }

    /**
     * 专业结构柱状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getProfessionalFieldByYear")
    public Map<String, Object> getProfessionalFieldByYear(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        return messageMaintenanceService.getAgeSituation(dataDimension,"专业");
    }

    /**
     * 性别结构柱状图
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getGenderByYear")
    public Map<String, Object> getGenderByYear(HttpServletRequest request) {
        //数据分布维度
        String dataDimension = request.getParameter("dataDimension");
        return messageMaintenanceService.getAgeSituation(dataDimension,"性别");
    }

    /**
     * 获取总工最新的个人基本信息
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getEmployeeMessage")
    public Map<String,Object> getEmployeeMessage() throws NotLoginException {
        String staffAccount = userCenterService.getCurrentStaffAccount();
        ChiefEngineerDetails details = chiefEngineerDetailsService.getChiefEngineerDetailsByCode(staffAccount);
        Map<String,Object> resMap = new HashMap<String,Object>();
        if (details != null){
            SimpleDateFormat sdfOutput  = new SimpleDateFormat("yyyy-MM-dd");
            resMap.put("staffCode",details.getEmployeeCode());
            resMap.put("researchAndDeUnit",details.getUnitId());
            if (details.getEntryTime() != null){
                resMap.put("entryTime",sdfOutput.format(details.getEntryTime()));
            }
            resMap.put("politicalStatus",details.getPoliticalStatus());
            resMap.put("gender",details.getGender());
            resMap.put("educationalBackground",details.getEducationalBackground());
            if (details.getDateOfBirth() != null){
                resMap.put("dateOfBirth",sdfOutput.format(details.getDateOfBirth()));
            }
            resMap.put("technicalTitle",details.getTechnicalTitle());
            resMap.put("titleName",details.getTitleName());
            resMap.put("professionalField",details.getProfessionalField());
        }
        return resMap;
    }

    @ResponseBody
    @RequestMapping(params = "method=queryInnovateProject")
    public Map<String, Object> queryInnovateProject(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

        Map<String, String> params = new LinkedHashMap<String, String>();
        String projectName = request.getParameter("projectName");//研发项目名称
        String projectKey = request.getParameter("key");//研发项目编号
        String budgetCoding = request.getParameter("processKey");//预算项目编号
        params.put("projectName",projectName);
        params.put("projectKey",projectKey);
        params.put("budgetCoding",budgetCoding);

        Page page = messageMaintenanceService.queryInnovateProject(pageNo, pageSize, params);
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 把研发单位ID转换成中文
     * @param researchanddeunit
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=convertIdToName")
    public String convertIdToName(String researchanddeunit) {
        List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunit);
        if (unit.size()>0){
            return unit.get(0);
        }else {
            return "";
        }
    }


    @ResponseBody
    @RequestMapping(params = "method=csUse")
    public String csUse(String csParam) {
        String messageConfirmFlow = messageMaintenanceConfirmService.createMessageConfirmFlow(Long.valueOf(csParam));
        return messageConfirmFlow;
    }

    /**
     * 查询出一定时间范围内的，正常关闭的创新项目，给项目负责人和子课题负责人发送待办
     * @param beginTime
     * @param endTime
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=createByTimeRange")
    public String createByTimeRange(String beginTime,String endTime) {
        String byTimeRange = messageMaintenanceService.createByTimeRange(beginTime, endTime);
        return byTimeRange;
    }

    /**
     * 向指定账号发送总工信息维护流程
     * @param staffAccount
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=createFlowByAccount")
    public String createFlowByAccount(String staffAccount) {
        String processId = messageMaintenanceService.createFlowByAccount(staffAccount);
        return processId;
    }

    /**
     * 给初始化的总工发送邮件
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=initialSendEmail")
    public String initialSendEmail() {
        String s = chiefEngineerDetailsService.initialSendEmail();
        return s;
    }

    /**
     * 查询出附件和子课题负责人，然后传递给前端
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=sedimentData")
    public Map<String, Object> sedimentData(HttpServletRequest request) {
        String processId = request.getParameter("processId");
        String fileLinkId = request.getParameter("fileLinkId");
        Map<String, Object> map = messageMaintenanceService.sedimentData(processId, fileLinkId);
        return map;
    }

    /**
     * 查询出日志
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=findByChiefEngineerCode")
    public List<ModificationRecordLog> findByChiefEngineerCode(HttpServletRequest request) {
        String pageNumber = request.getParameter("pageNumber");
        String staffAccount = request.getParameter("staffAccount");
        List<ModificationRecordLog> list = modificationRecordLogService.findByChiefEngineerCode(staffAccount, Integer.parseInt(pageNumber), 5);
        return list;
    }

    @ResponseBody
    @RequestMapping(params = "method=rightSubTopic")
    public String rightSubTopic() {
        String s = modificationRecordLogService.rightSubTopic();
        return s;
    }

    @ResponseBody
    @RequestMapping(params = "method=brushCount")
    public int brushCount(Long pageParam) {
        int i = modificationRecordLogService.brushCount(pageParam);
        return i;
    }

    @ResponseBody
    @RequestMapping(params = "method=brushSediCount")
    public int brushSediCount(Long pageParam) {
        int i = modificationRecordLogService.brushSediCount(pageParam);
        return i;
    }

}
