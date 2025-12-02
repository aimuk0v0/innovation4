package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateProblemService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;

@Controller
@RequestMapping("/innovativeProject.do")
public class InnovativeProjectController {

    @Autowired
    private Innovatev4Projectservice innovativeProjectService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private InnovateUpdateService innovateUpdateService;
    @Autowired
    private InnovateProblemService innovateProblemService;

    @ResponseBody
    @RequestMapping(params = "method=getProjectByName")
    public JSONObject getProjectByName(HttpServletRequest request){
        String projectName = request.getParameter("projectName");
        String moneyCheck = request.getParameter("moneyCheck");
        Innovatev4Project project = innovativeProjectService.getProjectByName(projectName);
        JSONObject json = JSONObject.parseObject(JSONObject.toJSONString(project));
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        json.put("planStartTime", format.format(json.getDate("planStartTime")));//开始时间
        json.put("planEndTime", format.format(json.getDate("planEndTime")));//结束时间
        String insertReserveLabel = innovativeProjectService.queryDomainLabel("InsertOrOver", json.getString("insertReserve"));
        String professionalLineLabel = innovativeProjectService.queryDomainLabel("professionLine", json.getString("professionalLine"));
        String expendTypeLabel = innovativeProjectService.queryDomainLabel("primaryType", json.getString("expendType"));
        json.put("insertReserveLabel", insertReserveLabel);//新增/结转
        json.put("professionalLineLabel", professionalLineLabel);//专业条线
        json.put("expendTypeLabel", expendTypeLabel);//研发项目支出类型
        if (!"1".equals(moneyCheck)) {
            //金额进行处理
            //项目总金额（元）--总预算
            BigDecimal totalinvest = json.getBigDecimal("totalinvest");
            BigDecimal zys = totalinvest.divide(BigDecimal.valueOf(10000), getNum(totalinvest), RoundingMode.HALF_UP);
            json.put("zys", zys.toString());

            //人工费用（元）--总预算
            BigDecimal laborCost = json.getBigDecimal("laborCost");
            BigDecimal zysrgfy = laborCost.divide(BigDecimal.valueOf(10000), getNum(laborCost), RoundingMode.HALF_UP);
            json.put("zysrgfy", zysrgfy.toString());

            //直接投入费用小计（元）--总预算
            BigDecimal directinputCost = json.getBigDecimal("directinputCost");
            BigDecimal zyszjtrxj = directinputCost.divide(BigDecimal.valueOf(10000), getNum(directinputCost), RoundingMode.HALF_UP);
            json.put("zyszjtrxj", zyszjtrxj.toString());

            //总预算：直接投入费用-资本类（元）
            BigDecimal directInputCostCapitalAll = json.getBigDecimal("directInputCostCapitalAll");
            if (directInputCostCapitalAll != null) {
                BigDecimal zyszjtrfyzb = directInputCostCapitalAll.divide(BigDecimal.valueOf(10000), getNum(directInputCostCapitalAll), RoundingMode.HALF_UP);
                json.put("zyszjtrfyzb", zyszjtrfyzb.toString());
            }


            //总预算：直接投入费用-成本类（元）
            BigDecimal directInputCostAll = json.getBigDecimal("directInputCostAll");
            if (directInputCostAll != null) {
                BigDecimal zyszjtrfycb = directInputCostAll.divide(BigDecimal.valueOf(10000), getNum(directInputCostAll), RoundingMode.HALF_UP);
                json.put("zyszjtrfycb", zyszjtrfycb.toString());
            }


            //其中：委托研发费用小计（元）--总预算
            BigDecimal developmentCost = json.getBigDecimal("developmentCost");
            BigDecimal zyswtfyxj = developmentCost.divide(BigDecimal.valueOf(10000), getNum(developmentCost), RoundingMode.HALF_UP);
            json.put("zyswtfyxj", zyswtfyxj.toString());

            //总预算：委托研发费用-成本类（元）
            BigDecimal developmentCostAll = json.getBigDecimal("developmentCostAll");
            if (developmentCostAll != null) {
                BigDecimal zyswtfycbl = developmentCostAll.divide(BigDecimal.valueOf(10000), getNum(developmentCostAll), RoundingMode.HALF_UP);
                json.put("zyswtfycbl", zyswtfycbl.toString());
            }


            //总预算：委托研发费用-资本类（元）
            BigDecimal developmentCostCapitalAll = json.getBigDecimal("developmentCostCapitalAll");
            if (developmentCostCapitalAll != null) {
                BigDecimal zyswtfyzbl = developmentCostCapitalAll.divide(BigDecimal.valueOf(10000), getNum(developmentCostCapitalAll), RoundingMode.HALF_UP);
                json.put("zyswtfyzbl", zyswtfyzbl.toString());
            }


            //总预算其他费用
            BigDecimal otherCost = json.getBigDecimal("otherCost");
            BigDecimal zysOther = otherCost.divide(BigDecimal.valueOf(10000), getNum(otherCost), RoundingMode.HALF_UP);
            json.put("zysOther", zysOther.toString());

            //本年总预算(元)
            BigDecimal fieldSumBudget = json.getBigDecimal("fieldSumBudget");
            BigDecimal yearZys = fieldSumBudget.divide(BigDecimal.valueOf(10000), getNum(fieldSumBudget), RoundingMode.HALF_UP);
            json.put("yearZys", yearZys.toString());

            //本年度预算:人工费用
            BigDecimal laborCostYear = json.getBigDecimal("laborCostYear");
            if (laborCostYear != null) {
                BigDecimal yearZysLabor = laborCostYear.divide(BigDecimal.valueOf(10000), getNum(laborCostYear), RoundingMode.HALF_UP);
                json.put("yearZysLabor", yearZysLabor.toString());
            }


            //本年度预算:其他费用
            BigDecimal otherCostYear = json.getBigDecimal("otherCostYear");
            if (otherCostYear != null) {
                BigDecimal num0 = otherCostYear.divide(BigDecimal.valueOf(10000), getNum(otherCostYear), RoundingMode.HALF_UP);
                json.put("otherCostYear", num0.toString());
            }


            //本年度预算：直接投入费用-资本类
            BigDecimal directInputCostCapitalYear = json.getBigDecimal("directInputCostCapitalYear");
            if (directInputCostCapitalYear != null) {
                BigDecimal num1 = directInputCostCapitalYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostCapitalYear), RoundingMode.HALF_UP);
                json.put("directInputCostCapitalYear", num1.toString());
            }


            //本年度预算：直接投入费用-成本类
            BigDecimal directInputCostYear = json.getBigDecimal("directInputCostYear");
            if (directInputCostYear != null) {
                BigDecimal num2 = directInputCostYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostYear), RoundingMode.HALF_UP);
                json.put("directInputCostYear", num2.toString());
            }


            //本年度预算：直接投入费用小计
            BigDecimal directInputCostSubYear = json.getBigDecimal("directInputCostSubYear");
            if (directInputCostSubYear != null) {
                BigDecimal num3 = directInputCostSubYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostSubYear), RoundingMode.HALF_UP);
                json.put("directInputCostSubYear", num3.toString());
            }


            //本年度预算：委托研发费用-成本类
            BigDecimal developmentCostYear = json.getBigDecimal("developmentCostYear");
            if (developmentCostYear != null) {
                BigDecimal num4 = developmentCostYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostYear), RoundingMode.HALF_UP);
                json.put("developmentCostYear", num4.toString());
            }


            //本年度预算：委托研发费用-资本类
            BigDecimal developmentCostCapitalYear = json.getBigDecimal("developmentCostCapitalYear");
            if (developmentCostCapitalYear != null) {
                BigDecimal num5 = developmentCostCapitalYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostCapitalYear), RoundingMode.HALF_UP);
                json.put("developmentCostCapitalYear", num5.toString());
            }


            //本年度预算：委托研发费用小计
            BigDecimal developmentCostSubYear = json.getBigDecimal("developmentCostSubYear");
            if (developmentCostSubYear != null) {
                BigDecimal num6 = developmentCostSubYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostSubYear), RoundingMode.HALF_UP);
                json.put("developmentCostSubYear", num6.toString());
            }
        }else {
            //项目总金额（元）--总预算
            BigDecimal totalinvest = json.getBigDecimal("totalinvest");
            json.put("zys", totalinvest.toString());

            //人工费用（元）--总预算
            BigDecimal laborCost = json.getBigDecimal("laborCost");
            json.put("zysrgfy", laborCost.toString());

            //直接投入费用小计（元）--总预算
            BigDecimal directinputCost = json.getBigDecimal("directinputCost");
            json.put("zyszjtrxj", directinputCost.toString());

            //总预算：直接投入费用-资本类（元）
            BigDecimal directInputCostCapitalAll = json.getBigDecimal("directInputCostCapitalAll");
            if (directInputCostCapitalAll != null) {
                json.put("zyszjtrfyzb", directInputCostCapitalAll.toString());
            }


            //总预算：直接投入费用-成本类（元）
            BigDecimal directInputCostAll = json.getBigDecimal("directInputCostAll");
            if (directInputCostAll != null) {
                json.put("zyszjtrfycb", directInputCostAll.toString());
            }


            //其中：委托研发费用小计（元）--总预算
            BigDecimal developmentCost = json.getBigDecimal("developmentCost");
            json.put("zyswtfyxj", developmentCost.toString());

            //总预算：委托研发费用-成本类（元）
            BigDecimal developmentCostAll = json.getBigDecimal("developmentCostAll");
            if (developmentCostAll != null) {
                json.put("zyswtfycbl", developmentCostAll.toString());
            }


            //总预算：委托研发费用-资本类（元）
            BigDecimal developmentCostCapitalAll = json.getBigDecimal("developmentCostCapitalAll");
            if (developmentCostCapitalAll != null) {
                json.put("zyswtfyzbl", developmentCostCapitalAll.toString());
            }


            //总预算其他费用
            BigDecimal otherCost = json.getBigDecimal("otherCost");
            json.put("zysOther", otherCost.toString());

            //本年总预算(元)
            BigDecimal fieldSumBudget = json.getBigDecimal("fieldSumBudget");
            json.put("yearZys", fieldSumBudget.toString());

            //本年度预算:人工费用
            BigDecimal laborCostYear = json.getBigDecimal("laborCostYear");
            if (laborCostYear != null) {
                json.put("yearZysLabor", laborCostYear.toString());
            }


            //本年度预算:其他费用
            BigDecimal otherCostYear = json.getBigDecimal("otherCostYear");
            if (otherCostYear != null) {
                json.put("otherCostYear", otherCostYear.toString());
            }


            //本年度预算：直接投入费用-资本类
            BigDecimal directInputCostCapitalYear = json.getBigDecimal("directInputCostCapitalYear");
            if (directInputCostCapitalYear != null) {
                json.put("directInputCostCapitalYear", directInputCostCapitalYear.toString());
            }


            //本年度预算：直接投入费用-成本类
            BigDecimal directInputCostYear = json.getBigDecimal("directInputCostYear");
            if (directInputCostYear != null) {
                json.put("directInputCostYear", directInputCostYear.toString());
            }


            //本年度预算：直接投入费用小计
            BigDecimal directInputCostSubYear = json.getBigDecimal("directInputCostSubYear");
            if (directInputCostSubYear != null) {
                json.put("directInputCostSubYear", directInputCostSubYear.toString());
            }


            //本年度预算：委托研发费用-成本类
            BigDecimal developmentCostYear = json.getBigDecimal("developmentCostYear");
            if (developmentCostYear != null) {
                json.put("developmentCostYear", developmentCostYear.toString());
            }


            //本年度预算：委托研发费用-资本类
            BigDecimal developmentCostCapitalYear = json.getBigDecimal("developmentCostCapitalYear");
            if (developmentCostCapitalYear != null) {
                json.put("developmentCostCapitalYear", developmentCostCapitalYear.toString());
            }


            //本年度预算：委托研发费用小计
            BigDecimal developmentCostSubYear = json.getBigDecimal("developmentCostSubYear");
            if (developmentCostSubYear != null) {
                json.put("developmentCostSubYear", developmentCostSubYear.toString());
            }
        }

        return json;
    }

    public int getNum(BigDecimal data){
        return 2;
    }

    /**
     * 查询出附件文件
     * @param processId
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getFileTaskName")
    public List<ProcessAttach> getFileTaskName(Long processId) throws NotLoginException {
        return innovativeProjectService.getFileTaskName(processId);
    }

    /**
     *通过项目名称查询创新项目数据
     */
    @ResponseBody
    @RequestMapping(params = "method=getProjectByNameUpdate")
    public JSONObject getProjectByNameUpdate(HttpServletRequest request){
        String projectName = request.getParameter("projectName");
        String processId = request.getParameter("processId");
        return innovateUpdateService.findInfoByProjectName(projectName,processId);
    }

    /**
     *查询子课题
     */
    @ResponseBody
    @RequestMapping(params = "method=getProblemUpdate")
    public List<InnovateProblem> getProblemUpdate(HttpServletRequest request){
        String cxProcessId = request.getParameter("cxProcessId");
        return innovateProblemService.getInnovateProblem(Long.valueOf(cxProcessId.toString()));
    }

    @ResponseBody
    @RequestMapping(params = "method=getStaffByAccount")
    public HashMap<String,Object> getStaff(HttpServletRequest request) {
        String account = request.getParameter("account");
        return innovateProblemService.getStaffByAccount(account);
    }


}
