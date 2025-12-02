package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.email.model.SendMailMessage;
import com.ultra.uflow.email.service.EmailMessageLogService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.constant.OrgInnovateConstant;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.*;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportHRService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.jws.WebParam;
import javax.xml.rpc.ServiceException;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author lsl
 */
@Service
@Transactional
public class NewBudgetProjectSyncService extends BaseService<Serializable> {
    private final Log log = LogFactory.getLog(NewBudgetProjectSyncService.class);

    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;

    @Autowired
    private WebServiceLogService webServiceLogService;

    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;

    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;

    @Autowired
    private FormDataService formDataService;

    @Autowired
    private InnovateChildInfoService innovateChildInfoService;

    @Autowired
    private InnovateBudgetSearchdao innovateBudgetSearchdao;

    @Autowired
    private ProcessService processService;

    @Autowired
    private GetPersonMessageService getPersonMessageService;

    @Autowired
    private InnovateSiteService innovateSiteService;





    public JSONObject budgetSearchBudgetProjectSync(JSONObject paramB)  {
        String info = paramB.toJSONString();
        log.info("接受的预算数据===============================" + info);
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();

        //如果info是空的
        if (paramB.size()==0) {
            log.info("接受错误===============================数据为空" );
            WebServiceLog webServiceLog = new WebServiceLog(0, info, new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE,  OrgInnovateConstant.BUSI_CODE03, "接口执行异常").toString(), 9);
            webServiceLogService.save(webServiceLog);
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "接口执行异常"));
        }
        //接受的数据
        BudgetSearchBudgetRequestParam budgetSearchBudgetRequestParam = gson.fromJson(info, new TypeToken<BudgetSearchBudgetRequestParam>() {
        }.getType());
        if (budgetSearchBudgetRequestParam == null) {
            WebServiceLog webServiceLog = new WebServiceLog(0, info, new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "接口执行异常").toString(), 9);
            webServiceLogService.save(webServiceLog);
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "接口执行异常"));
        } else {
            //推送的数据
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            JSONObject jsonObject = JudgeIsEmpty(budgetSearchBudgetRequestParam);
            if (jsonObject.size() != 0) {
                WebServiceLog webServiceLog = new WebServiceLog(0, info, jsonObject.toJSONString(), 9);
                webServiceLogService.save(webServiceLog);
                log.info("接受错误==============================="+jsonObject.toJSONString());
                return jsonObject;
            }
            //判断数据为更改/新增(UPDATE  ADD)
            String actionType = budgetSearchBudgetRequestParam.getActionType();
            String budgetCode = budgetSearchBudgetRequestParam.getBudgetCode();
            String budgetName = budgetSearchBudgetRequestParam.getBudgetName();
            String createUnit = budgetSearchBudgetRequestParam.getCreateUnit();
            String isNew = budgetSearchBudgetRequestParam.getIsNew();
            String budgetYear = budgetSearchBudgetRequestParam.getBudgetYear();
            String primaryType = budgetSearchBudgetRequestParam.getPrimaryType();
            String vestingBusiness = budgetSearchBudgetRequestParam.getVestingBusiness();
            String professional = budgetSearchBudgetRequestParam.getProfessional();

            //总预算:人工费用（元）
            BigDecimal laborCost = budgetSearchBudgetRequestParam.getLaborCostAll();
            //总预算：直接投入费用-资本类（元）
            BigDecimal directInputCostCapitalAll = budgetSearchBudgetRequestParam.getDirectInputCostCapitalAll();
            //总预算：直接投入费用-成本类（元）
            BigDecimal directInputCostAll = budgetSearchBudgetRequestParam.getDirectInputCostAll();
            //总预算：直接投入费用小计（元）
            BigDecimal directInputCost = budgetSearchBudgetRequestParam.getDirectInputCostSubAll();
            //总预算：委托研发费用-资本类（元）
            BigDecimal developmentCostCapitalAll = budgetSearchBudgetRequestParam.getDevelopmentCostCapitalAll();
            //总预算：委托研发费用-成本类（元）
            BigDecimal developmentCostAll = budgetSearchBudgetRequestParam.getDevelopmentCostAll();
            //总预算：委托研发费用小计（元）
            BigDecimal developmentCost = budgetSearchBudgetRequestParam.getDevelopmentCostSubAll();
            //总预算：其他费用（元）
            BigDecimal otherCost = budgetSearchBudgetRequestParam.getOtherCostAll();
            //总预算:项目总预算（元）
            BigDecimal totalInvest = budgetSearchBudgetRequestParam.getTotalInvest();
            //本年度预算:人工费用（元）
            BigDecimal laborCostYear=budgetSearchBudgetRequestParam.getLaborCostYear();
            //本年度预算：直接投入费用-资本类（元）
            BigDecimal directInputCostCapitalYear=budgetSearchBudgetRequestParam.getDirectInputCostCapitalYear();
            //本年度预算：直接投入费用-成本类（元）
            BigDecimal directInputCostYear=budgetSearchBudgetRequestParam.getDirectInputCostYear();
            //本年度预算：直接投入费用小计（元）
            BigDecimal directInputCostSubYear=budgetSearchBudgetRequestParam.getDirectInputCostSubYear();
            //本年度预算：委托研发费用-资本类（元）
            BigDecimal developmentCostCapitalYear=budgetSearchBudgetRequestParam.getDevelopmentCostCapitalYear();
            //本年度预算：委托研发费用-成本类（元）
            BigDecimal developmentCostYear=budgetSearchBudgetRequestParam.getDevelopmentCostYear();
            //本年度预算：委托研发费用小计（元）
            BigDecimal developmentCostSubYear=budgetSearchBudgetRequestParam.getDevelopmentCostSubYear();
            //本年度预算：其他费用（元）
            BigDecimal otherCostYear=budgetSearchBudgetRequestParam.getOtherCostYear();
            //本年度预算:项目本年度预算（元）
            BigDecimal currentInvest = budgetSearchBudgetRequestParam.getCurrentInvest();
            Date planEndTime = budgetSearchBudgetRequestParam.getPlanEndTime();
            Date planStartTime = budgetSearchBudgetRequestParam.getPlanStartTime();
            String remarks = budgetSearchBudgetRequestParam.getRemarks();
            String projectSituation="";
            String professionLine="";


            if ("UPDATE".equals(actionType)){
                List<Innovatev4Project> list = innovatev4Projectservice.getBudCode(budgetSearchBudgetRequestParam.getBudgetCode());
                if (list.size()>0) {
                    //1.推送数据修改
                    Innovatev4Project innovatev4Project = list.get(0);//数据库已经存在的数据
                    innovatev4Project.setBudgetCoding(budgetCode);
                    innovatev4Project.setProjectName(budgetName);
                    //获取单位名称
                    List<String> unit = innovateBudgetSearchservice.getUnit(createUnit);
                    if (unit.size() > 0) {
                        innovatev4Project.setResearchUnit(unit.get(0));//创建单位researchAndDeUnit
                    }
                    innovatev4Project.setSelfif(createUnit);
                    innovatev4Project.setFieldSumBudget(currentInvest);
                    innovatev4Project.setInsertReserve(isNew);
                    innovatev4Project.setPlanStartTime(planStartTime);
                    innovatev4Project.setPlanEndTime(planEndTime);
                    innovatev4Project.setExpendType(primaryType);
                    innovatev4Project.setRemars(remarks);
                    innovatev4Project.setTotalinvest(totalInvest);
                    innovatev4Project.setLaborCost(laborCost);
                    innovatev4Project.setDirectinputCost(directInputCost);
                    innovatev4Project.setDevelopmentCost(developmentCost);
                    innovatev4Project.setOtherCost(otherCost);
                    innovatev4Project.setBudgetYear(budgetYear);

                    innovatev4Project.setVestingBusiness(vestingBusiness);
                    innovatev4Project.setProfession(professional);
                    innovatev4Project.setDirectInputCostCapitalAll(directInputCostCapitalAll);
                    innovatev4Project.setDirectInputCostAll(directInputCostAll);
                    innovatev4Project.setDevelopmentCostCapitalAll(developmentCostCapitalAll);
                    innovatev4Project.setDevelopmentCostAll(developmentCostAll);

                    innovatev4Project.setLaborCostYear(laborCostYear);
                    innovatev4Project.setDirectInputCostCapitalYear(directInputCostCapitalYear);
                    innovatev4Project.setDirectInputCostYear(directInputCostYear);
                    innovatev4Project.setDirectInputCostSubYear(directInputCostSubYear);
                    innovatev4Project.setDevelopmentCostCapitalYear(developmentCostCapitalYear);
                    innovatev4Project.setDevelopmentCostYear(developmentCostYear);
                    innovatev4Project.setDevelopmentCostSubYear(developmentCostSubYear);
                    innovatev4Project.setOtherCostYear(otherCostYear);

                    innovatev4Project.setInitDept("1");//设置推送pms状态(1:未推送)
                    innovatev4Projectservice.update(innovatev4Project);//修改数据
                    //2.业务数据修改
                    List<InnovativeInfo> innovativeInfos = innovateBudgetInfoService.getInfoByBudgetCoding(budgetCode);
                    if (innovativeInfos != null) {
                        if (innovativeInfos.size() > 0) {
                            InnovativeInfo innovativeInfo = innovativeInfos.get(0);
                            innovativeInfo.setProjectname(innovatev4Project.getProjectName());
                            innovativeInfo.setProjectnamebudget(innovatev4Project.getProjectName());
                            //innovativeInfo.setResearchanddeunit(innovatev4Project.getResearchUnit());
                            innovativeInfo.setProjectcondition(innovatev4Project.getPeojectCodition());
                            innovativeInfo.setTechnologicalinnovation(innovatev4Project.getTecInnovation());
                            innovativeInfo.setExpectedresults(innovatev4Project.getExpecteResults());
                            innovativeInfo.setProfessionalline(innovatev4Project.getProfessionalLine());
                            innovativeInfo.setPlanstarttime(innovatev4Project.getPlanEndTime());
                            innovativeInfo.setPlanendtime(innovatev4Project.getPlanEndTime());
                            HashMap<String, String> map = new HashMap<String, String>();
                            //{"laborCost":"69.5","directinputCost":"","developmentCost":"300","otherCost":"","sum":"369.5"}
                            map.put("laborCost", String.valueOf(innovatev4Project.getLaborCost()));
                            map.put("directinputCost", String.valueOf(innovatev4Project.getDirectinputCost()));
                            map.put("developmentCost", String.valueOf(innovatev4Project.getDevelopmentCost()));
                            map.put("otherCost", String.valueOf(innovatev4Project.getOtherCost()));
                            map.put("sum", String.valueOf(innovatev4Project.getTotalinvest()));
                            String newMap = new Gson().toJson(map);
                            innovativeInfo.setCostbudget(newMap);
                            innovativeInfo.setFieldsumbudget(innovatev4Project.getFieldSumBudget());
                            innovativeInfo.setExpendtype(innovatev4Project.getExpendType());
                            innovativeInfo.setRemark(innovatev4Project.getRemars());


                            innovativeInfo.setLaborCost(innovatev4Project.getLaborCost());
                            innovativeInfo.setDirectInputCost(innovatev4Project.getDirectinputCost());
                            innovativeInfo.setDevelopmentCost(innovatev4Project.getDevelopmentCost());
                            innovativeInfo.setOtherCost(innovatev4Project.getOtherCost());
                            innovativeInfo.setDirectInputCostCapitalAll(innovatev4Project.getDirectInputCostCapitalAll());
                            innovativeInfo.setDirectInputCostAll(innovatev4Project.getDirectInputCostAll());
                            innovativeInfo.setDevelopmentCostCapitalAll(innovatev4Project.getDevelopmentCostCapitalAll());
                            innovativeInfo.setDevelopmentCostAll(innovatev4Project.getDevelopmentCostAll());

                            innovativeInfo.setLaborCostYear(innovatev4Project.getLaborCostYear());
                            innovativeInfo.setDirectInputCostCapitalYear(innovatev4Project.getDirectInputCostCapitalYear());
                            innovativeInfo.setDirectInputCostYear(innovatev4Project.getDirectInputCostYear());
                            innovativeInfo.setDirectInputCostSubYear(innovatev4Project.getDirectInputCostSubYear());
                            innovativeInfo.setDevelopmentCostCapitalYear(innovatev4Project.getDevelopmentCostCapitalYear());
                            innovativeInfo.setDevelopmentCostYear(innovatev4Project.getDevelopmentCostYear());
                            innovativeInfo.setDevelopmentCostSubYear(innovatev4Project.getDevelopmentCostSubYear());
                            innovativeInfo.setOtherCostYear(innovatev4Project.getOtherCostYear());
                            innovativeInfo.setProfession(innovatev4Project.getProfession());
                            innovativeInfo.setVestingBusiness(innovatev4Project.getVestingBusiness());

                            innovativeInfo.setTotalInvest(totalInvest);


                            //innovativeInfo.setResearchanddeunit(createUnit);
                            innovateBudgetInfoService.update(innovativeInfo);
                            Long processId = innovativeInfo.getProcessId();//主流程id
                            //3.主流程页面数据修改
                            formDataService.setProcessFieldValue(processId, "projectNameBudget", innovatev4Project.getProjectName());//项目名称
                            formDataService.setProcessFieldValue(processId, "insertReserve", isNew);
                            formDataService.setProcessFieldValue(processId, "planStartTime", planStartTime);
                            formDataService.setProcessFieldValue(processId, "costBudget", newMap);
                            formDataService.setProcessFieldValue(processId, "fieldsumBudget", String.valueOf(totalInvest));
                            formDataService.setProcessFieldValue(processId, "planEndTime", planEndTime);
                            formDataService.setProcessFieldValue(processId, "remark", remarks);//备注
                            formDataService.setProcessFieldValue(processId, "expendType", primaryType);
                            formDataService.setProcessFieldValue(processId, "vestingBusiness", vestingBusiness);
                            formDataService.setProcessFieldValue(processId, "profession", professional);

                            Object valueM = formDataService.getProcessFieldValue(processId, "moneyCheck");
                            String moneyCheck = String.valueOf(valueM);
                            if (!"1".equals(moneyCheck)) {
                                //金额进行处理
                                //项目总金额（元）--总预算
                                BigDecimal zys = totalInvest.divide(BigDecimal.valueOf(10000), getNum(totalInvest), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "totalinvest", zys.toString());

                                //人工费用（元）--总预算
                                BigDecimal zysrgfy = laborCost.divide(BigDecimal.valueOf(10000), getNum(laborCost), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "laborCost", zysrgfy.toString());

                                //直接投入费用小计（元）--总预算
                                BigDecimal zyszjtrxj = directInputCost.divide(BigDecimal.valueOf(10000), getNum(directInputCost), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directinputCost", zyszjtrxj.toString());

                                //总预算：直接投入费用-资本类（元）
                                BigDecimal zyszjtrfyzb = directInputCostCapitalAll.divide(BigDecimal.valueOf(10000), getNum(directInputCostCapitalAll), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directInputCostCapitalAll", zyszjtrfyzb.toString());


                                //总预算：直接投入费用-成本类（元）
                                BigDecimal zyszjtrfycb = directInputCostAll.divide(BigDecimal.valueOf(10000), getNum(directInputCostAll), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directInputCostAll", zyszjtrfycb.toString());

                                //其中：委托研发费用小计（元）--总预算
                                BigDecimal zyswtfyxj = developmentCost.divide(BigDecimal.valueOf(10000), getNum(developmentCost), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCost", zyswtfyxj.toString());

                                //总预算：委托研发费用-成本类（元）
                                BigDecimal zyswtfycbl = developmentCostAll.divide(BigDecimal.valueOf(10000), getNum(developmentCostAll), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCostAll", zyswtfycbl.toString());

                                //总预算：委托研发费用-资本类（元）
                                BigDecimal zyswtfyzbl = developmentCostCapitalAll.divide(BigDecimal.valueOf(10000), getNum(developmentCostCapitalAll), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCostCapitalAll", zyswtfyzbl.toString());

                                //总预算其他费用
                                BigDecimal zysOther = otherCost.divide(BigDecimal.valueOf(10000), getNum(otherCost), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "otherCost", zysOther.toString());

                                //本年总预算(元)
                                BigDecimal yearZys = currentInvest.divide(BigDecimal.valueOf(10000), getNum(currentInvest), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "currentInvest", yearZys.toString());

                                //本年度预算:人工费用
                                BigDecimal yearZysLabor = laborCostYear.divide(BigDecimal.valueOf(10000), getNum(laborCostYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "laborCostYear", yearZysLabor.toString());

                                //本年度预算:其他费用
                                BigDecimal num0 = otherCostYear.divide(BigDecimal.valueOf(10000), getNum(otherCostYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "otherCostYear", num0.toString());

                                //本年度预算：直接投入费用-资本类
                                BigDecimal num1 = directInputCostCapitalYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostCapitalYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directInputCostCapitalYear", num1.toString());

                                //本年度预算：直接投入费用-成本类
                                BigDecimal num2 = directInputCostYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directInputCostYear", num2.toString());

                                //本年度预算：直接投入费用小计
                                BigDecimal num3 = directInputCostSubYear.divide(BigDecimal.valueOf(10000), getNum(directInputCostSubYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "directInputCostSubYear", num3.toString());

                                //本年度预算：委托研发费用-成本类
                                BigDecimal num4 = developmentCostYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCostYear", num4.toString());


                                //本年度预算：委托研发费用-资本类
                                BigDecimal num5 = developmentCostCapitalYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostCapitalYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCostCapitalYear", num5.toString());

                                //本年度预算：委托研发费用小计
                                BigDecimal num6 = developmentCostSubYear.divide(BigDecimal.valueOf(10000), getNum(developmentCostSubYear), RoundingMode.HALF_UP);
                                formDataService.setProcessFieldValue(processId, "developmentCostSubYear", num6.toString());
                            }else {
                                //项目总金额（元）--总预算
                                formDataService.setProcessFieldValue(processId, "totalinvest", totalInvest.toString());

                                //人工费用（元）--总预算
                                formDataService.setProcessFieldValue(processId, "laborCost", laborCost.toString());

                                //直接投入费用小计（元）--总预算
                                formDataService.setProcessFieldValue(processId, "directinputCost", directInputCost.toString());

                                //总预算：直接投入费用-资本类（元）
                                formDataService.setProcessFieldValue(processId, "directInputCostCapitalAll", directInputCostCapitalAll.toString());


                                //总预算：直接投入费用-成本类（元）
                                formDataService.setProcessFieldValue(processId, "directInputCostAll", directInputCostAll.toString());

                                //其中：委托研发费用小计（元）--总预算
                                formDataService.setProcessFieldValue(processId, "developmentCost", developmentCost.toString());

                                //总预算：委托研发费用-成本类（元）
                                formDataService.setProcessFieldValue(processId, "developmentCostAll", developmentCostAll.toString());

                                //总预算：委托研发费用-资本类（元）
                                formDataService.setProcessFieldValue(processId, "developmentCostCapitalAll", developmentCostCapitalAll.toString());

                                //总预算其他费用
                                formDataService.setProcessFieldValue(processId, "otherCost", otherCost.toString());

                                //本年总预算(元)
                                formDataService.setProcessFieldValue(processId, "currentInvest", currentInvest.toString());

                                //本年度预算:人工费用
                                formDataService.setProcessFieldValue(processId, "laborCostYear", laborCostYear.toString());

                                //本年度预算:其他费用
                                formDataService.setProcessFieldValue(processId, "otherCostYear", otherCostYear.toString());

                                //本年度预算：直接投入费用-资本类
                                formDataService.setProcessFieldValue(processId, "directInputCostCapitalYear", directInputCostCapitalYear.toString());

                                //本年度预算：直接投入费用-成本类
                                formDataService.setProcessFieldValue(processId, "directInputCostYear", directInputCostYear.toString());

                                //本年度预算：直接投入费用小计
                                formDataService.setProcessFieldValue(processId, "directInputCostSubYear", directInputCostSubYear.toString());

                                //本年度预算：委托研发费用-成本类
                                formDataService.setProcessFieldValue(processId, "developmentCostYear", developmentCostYear.toString());


                                //本年度预算：委托研发费用-资本类
                                formDataService.setProcessFieldValue(processId, "developmentCostCapitalYear", developmentCostCapitalYear.toString());

                                //本年度预算：委托研发费用小计
                                formDataService.setProcessFieldValue(processId, "developmentCostSubYear", developmentCostSubYear.toString());
                            }

                            //从创新项目中拿到项目情况
                            projectSituation=innovativeInfo.getProjectcondition();
                            //从创新项目中拿取专业条线
                            if (StringUtils.isEmpty(innovativeInfo.getProfessionalline()) || innovativeInfo.getProfessionalline()==null){
                                professionLine="Z0";
                            }else {
                                professionLine=innovativeInfo.getProfessionalline();
                            }

                            List<InnovateChildInfo> childInfos = innovateChildInfoService.getGroupMemberInfoByProcess(processId);
                            //4.子流程页面数据修改
                            if (childInfos != null) {
                                if (childInfos.size() > 0) {
                                    InnovateChildInfo innovateChildInfo = childInfos.get(0);
                                    Long childInfoProcessId = innovateChildInfo.getProcessId();//子流程
                                    formDataService.setProcessFieldValue(childInfoProcessId, "projectNameBudget", innovatev4Project.getProjectName());//项目名称
//                            if (unit.size() > 0) {
//                                formDataService.setProcessFieldValue(childInfoProcessId, "researchAndDeUnit", unit.get(0));//研发单位
//                            }
                                    formDataService.setProcessFieldValue(childInfoProcessId, "insertReserve", isNew);//新增
                                    formDataService.setProcessFieldValue(childInfoProcessId, "planStartTime", planStartTime);//计划开始时间
                                    formDataService.setProcessFieldValue(childInfoProcessId, "costBudget", newMap);//计划结束时间
                                    formDataService.setProcessFieldValue(childInfoProcessId, "fieldsumBudget", String.valueOf(totalInvest));//计划结束时间
                                    formDataService.setProcessFieldValue(childInfoProcessId, "planEndTime", planEndTime);//计划结束时间
                                    formDataService.setProcessFieldValue(childInfoProcessId, "remark", remarks);//备注
                                    formDataService.setProcessFieldValue(childInfoProcessId, "expendType", primaryType);//备注
                                }
                            }
                            //5.pms数据重新推送
                            WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByProcessId(processId);
                            if (webServiceLog==null){
                                webServiceLog=innovateBudgetSearchdao.getPushToPmsFailByPatentProcessId(processId);
                            }
                            if (webServiceLog != null) {
                                List<Map<String, String>> listParams=new ArrayList<Map<String, String>>();
                                Map<String, String> codeMap=new HashMap<String, String>();
                                String dataPMs = webServiceLog.getRequest();//推送的数据old
                                if (!"1".equals(webServiceLog.getVersion())){
                                    Map<String, String> codeMapParams = new Gson().fromJson(dataPMs, new TypeToken<HashMap<String, String>>() {
                                    }.getType());
                                    listParams.add(codeMapParams);
                                }else {
                                    ObjectMapper objectMapper = new ObjectMapper();

                                    // 方式1：直接解析为Map
                                    Map<String, Object> jsonMap = null;
                                    try {
                                        jsonMap = objectMapper.readValue(dataPMs, Map.class);
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                    List<Map<String, String>> params = (List<Map<String, String>>) jsonMap.get("params");
                                    listParams=params;
                                }
                                if (listParams.size()>0){
                                    codeMap=listParams.get(0);
                                }

                                //已经推送的参数

                                String respose = webServiceLog.getRespose();

                                boolean flag=true;
                                //旧的编码
                                String requestId = (String) codeMap.get("requestId");
                                //推送PMS的方式(ADD UPD DEL)    ADD UPDATE
                                String actionTypeHave = (String) codeMap.get("actionType");
                                //旧的数据的类型进行修改为新的类型
                                if ("UPDATE".equals(actionTypeHave)){
                                    actionTypeHave="UPD";
                                }
                                List<Map<String, Object>> dataList = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                if (dataList.size()>0){
                                    String researchanddeunit = (String) dataList.get(0).get("RESEARCHANDDEUNIT");
                                    if (StringUtils.isNotEmpty(researchanddeunit)) {
                                        createUnit=researchanddeunit;
                                    } else {
                                        String value = null;
                                        String value2 = (String) formDataService.getProcessFieldValue(processId, "researchAndDeUnit");//研发单位
                                        String value1 = (String) formDataService.getProcessFieldValue(processId, "researchAndDeUnit1");//研发单位
                                        String ifcomeFinance = (String) formDataService.getProcessFieldValue(processId, "ifcomeFinance");//是否来自财务
                                        if ("是".equals(ifcomeFinance)) {
                                            value = value2;
                                        } else {
                                            value = value1;
                                        }
                                        List<String> creatUnitCode = innovateBudgetSearchservice.getCreatUnitCode(value);
                                        if (creatUnitCode.size() > 0) {
                                            for (int i = 0; i < creatUnitCode.size(); i++) {
                                                if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                                                    createUnit=creatUnitCode.get(i);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }

                                //已经推送的类型(已经推送过)
                                String primaryTypeOld = codeMap.get("primaryType");
                                String code=null;
                                String busiCode=null;
                                if (StringUtils.isNotEmpty(respose)&&respose.contains("busiCode")){
                                    if (respose.contains("retMsg")){
                                        String retMsg = respose.substring(8, respose.length() - 1);
                                        Map retMsgMap = (Map) JSON.parse(retMsg);
                                        code = (String) retMsgMap.get("returnCode");
                                        busiCode = (String) retMsgMap.get("busiCode");
                                    }else {
                                        Map retMsgMap = (Map) JSON.parse(respose);
                                        code = (String) retMsgMap.get("returnCode");
                                        busiCode = (String) retMsgMap.get("busiCode");
                                    }
                                    if ("000".equals(code)){
                                        if ("01".equals(primaryTypeOld) && "01".equals(primaryType)){
                                            //如果上次推送的是01(资本类),新推送也是01,修改状态
                                            codeMap.clear();
                                            codeMap.put("actionType", "UPD");
                                            codeMap.put("requestId",requestId);
                                        }else if("01".equals(primaryTypeOld) && "02".equals(primaryType)){
                                            //上次推送的是01(资本类),新推送02,推送删除状态
                                            codeMap.clear();
                                            codeMap.put("actionType", "DEL");
                                            codeMap.put("requestId",requestId);
                                        }else if("02".equals(primaryTypeOld) && "01".equals(primaryType)){
                                            //上次推送的是02(资本类),新推送01,新增状态
                                            //清空数据
                                            codeMap.clear();
                                            codeMap.put("actionType", "ADD");
                                            //使用新的规则
                                            if (requestId.contains("GLCX")) {
                                                // 替换"GLCX"为"CHNTZCP"
                                                String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                // 截取前面12位
                                                String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                requestId=truncatedRequestId+""+processId;
                                            }
                                            codeMap.put("requestId",requestId);
                                        }else if("02".equals(primaryTypeOld) && "02".equals(primaryType)){
                                            //上次推送02,新推送02,不进行推送
                                            flag=false;
                                        }
                                    }else {
                                        //推送失败的数据 999的情况
                                        //重新下发旧数据
                                        //两次下发的支出类型都是一样的,按照原来的格式进行下发,不会有02是ADD下发的情况
                                        if (primaryTypeOld.equals(primaryType)){
                                            codeMap.clear();
                                            //失败的进行,原来的操作
                                            codeMap.put("actionType", actionTypeHave);
                                            //只有在新增时候,用新的规则
                                            if ("ADD".equals(actionTypeHave)){
                                                //使用新的规则
                                                if (requestId.contains("GLCX")) {
                                                    // 替换"GLCX"为"CHNTZCP"
                                                    String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                    // 截取前面12位
                                                    String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                    requestId=truncatedRequestId+""+processId;
                                                }
                                            }
                                            codeMap.put("requestId",requestId);
                                        }else {
                                            //两次下发的情况不一样,需要先PMS进行下发上一次的数据
                                            //1. 资本01-管理02,需要进行删除操作
                                            if ("01".equals(primaryTypeOld) && "02".equals(primaryType)){
                                                codeMap.clear();
                                                codeMap.put("actionType", actionTypeHave);
                                                if ("ADD".equals(actionTypeHave)){
                                                    //使用新的规则
                                                    if (requestId.contains("GLCX")) {
                                                        // 替换"GLCX"为"CHNTZCP"
                                                        String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                        // 截取前面12位
                                                        String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                        requestId=truncatedRequestId+""+processId;
                                                    }
                                                }
                                                codeMap.put("requestId",requestId);
                                                // 检查projectcondition是否不为null且不是空字符串
                                                if (projectSituation != null && !projectSituation.isEmpty()) {
                                                    // 检查字符串长度是否大于1300
                                                    if (projectSituation.length() > 1300) {
                                                        // 如果大于1300，截取前1300个字符
                                                        projectSituation = projectSituation.substring(0, 1300);
                                                    }
                                                }
                                                codeMap.put("constructionContent",projectSituation);
                                                String projectform1 = (String) codeMap.get("PROJECTFORM");
                                                codeMap.put("researchType","04");
                                                if (StringUtils.isEmpty(projectform1)) {
                                                    List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                                    if(List.size()>0){
                                                        String projectform = (String) List.get(0).get("PROJECTFORM");
                                                        if (StringUtils.isEmpty(projectform)){
                                                            codeMap.put("researchType","04");
                                                        }else {
                                                            codeMap.put("researchType",projectform);
                                                        }
                                                    }
                                                }else {
                                                    codeMap.put("researchType",projectform1);
                                                }
                                                codeMap.put("sysFlg","CHNTZCP");
                                                codeMap.put("busiType","06");
                                                codeMap.put("orderType","Y");
                                                codeMap.put("builtType","01");
                                                codeMap.put("secondaryType","15");
                                                codeMap.put("budgetCode", budgetCode);
                                                codeMap.put("subjectNumber",innovativeInfo.getKey() );
                                                codeMap.put("budgetName", budgetName);
                                                codeMap.put("budgetYear", budgetYear);
                                                codeMap.put("createUnit", createUnit);
                                                codeMap.put("primaryType", primaryTypeOld);
                                                codeMap.put("developmentCost", String.valueOf(developmentCost));
                                                codeMap.put("directInputCost", String.valueOf(directInputCost));
                                                codeMap.put("laborCost", String.valueOf(laborCost));
                                                codeMap.put("otherCost", String.valueOf(otherCost));
                                                codeMap.put("isNew", isNew);
                                                codeMap.put("professionLine", professionLine);
                                                codeMap.put("remarks", remarks);
                                                codeMap.put("totalInvest", String.valueOf(totalInvest));
                                                codeMap.put("directInputCostK", String.valueOf(directInputCostCapitalAll));
                                                codeMap.put("directInputCostC", String.valueOf(directInputCostAll));
                                                codeMap.put("developmentCostK", String.valueOf(developmentCostCapitalAll));
                                                codeMap.put("developmentCostC", String.valueOf(developmentCostAll));
                                                codeMap.put("currentInvest", String.valueOf(currentInvest));
                                                codeMap.put("uesdInvest", "");
                                                codeMap.put("remainInvest", "");


                                                ArrayList<Map<String, String>> paramNewArrayList = new ArrayList<Map<String, String>>();
                                                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                                if (innovateSiteList.size()>0){
                                                    for (InnovateSite innovateSite : innovateSiteList) {
                                                        Map<String, String> targetMap = new HashMap<String, String>(codeMap);
                                                        targetMap.put("siteId",innovateSite.getSiteNumber());
                                                        if (innovateSite.getRequestId()==null){
                                                            String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                            innovateSite.setRequestId(requestIdNew);
                                                            targetMap.put("requestId",innovateSite.getRequestId());
                                                            innovateSiteService.update(innovateSite);
                                                        }else {
                                                            targetMap.put("requestId",innovateSite.getRequestId());
                                                        }
                                                        paramNewArrayList.add(targetMap);
                                                    }
                                                }else {
                                                    if ( innovativeInfo.getRequestId()!=null){
                                                        codeMap.put("requestId",innovativeInfo.getRequestId());
                                                    }else {
                                                        String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                        innovativeInfo.setRequestId(requestIdNew);
                                                        codeMap.put("requestId",requestIdNew);
                                                        innovateBudgetInfoService.update(innovativeInfo);
                                                    }
                                                    paramNewArrayList.add(codeMap);
                                                }

                                                String getWay = DemandUtil.getAppUrl("getWay.url");
                                                String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                                HashMap<String, Object> param = new HashMap<String, Object>();
                                                param.put("params",paramNewArrayList);
                                                String paramNews = gson.toJson(param);
                                                System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                                //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                                String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                                net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                                if (!"".equals(json.toString())) {
                                                    log.info("PMS返回报文：" + json);
                                                }
                                                //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                                webServiceLog = new WebServiceLog(processId, paramNews.toString(), json.toString(), 10,"1");
                                                webServiceLog.setCreateTime(new Date());
                                                webServiceLogService.save(webServiceLog);

                                                String codeNew = (String) json.get("returnCode");
                                                String busiCodeNew = (String) json.get("busiCode");

                                                if ("000".equals(codeNew)){
                                                    codeMap.put("actionType", "DEL");
                                                }else {
                                                    codeMap.put("actionType", actionTypeHave);
                                                }

                                            }
                                            //2. 管理02-资本01,需要进行新增操作
                                            else if ("02".equals(primaryTypeOld) && "01".equals(primaryType)){
                                                codeMap.clear();
                                                codeMap.put("actionType", actionTypeHave);
                                                if ("ADD".equals(actionTypeHave)){
                                                    //使用新的规则
                                                    if (requestId.contains("GLCX")) {
                                                        // 替换"GLCX"为"CHNTZCP"
                                                        String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                        // 截取前面12位
                                                        String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                        requestId=truncatedRequestId+""+processId;
                                                    }
                                                }
                                                codeMap.put("requestId",requestId);
                                                // 检查projectcondition是否不为null且不是空字符串
                                                if (projectSituation != null && !projectSituation.isEmpty()) {
                                                    // 检查字符串长度是否大于1300
                                                    if (projectSituation.length() > 1300) {
                                                        // 如果大于1300，截取前1300个字符
                                                        projectSituation = projectSituation.substring(0, 1300);
                                                    }
                                                }
                                                codeMap.put("constructionContent",projectSituation);
                                                String projectform1 = (String) codeMap.get("PROJECTFORM");
                                                codeMap.put("researchType","04");
                                                if (StringUtils.isEmpty(projectform1)) {
                                                    List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                                    if(List.size()>0){
                                                        String projectform = (String) List.get(0).get("PROJECTFORM");
                                                        if (StringUtils.isEmpty(projectform)){
                                                            codeMap.put("researchType","04");
                                                        }else {
                                                            codeMap.put("researchType",projectform);
                                                        }
                                                    }
                                                }else {
                                                    codeMap.put("researchType",projectform1);
                                                }
                                                codeMap.put("sysFlg","CHNTZCP");
                                                codeMap.put("busiType","06");
                                                codeMap.put("orderType","Y");
                                                codeMap.put("builtType","01");
                                                codeMap.put("secondaryType","15");
                                                codeMap.put("budgetCode", budgetCode);
                                                codeMap.put("subjectNumber",innovativeInfo.getKey() );
                                                codeMap.put("budgetName", budgetName);
                                                codeMap.put("budgetYear", budgetYear);
                                                codeMap.put("createUnit", createUnit);
                                                codeMap.put("primaryType", primaryTypeOld);
                                                codeMap.put("developmentCost", String.valueOf(developmentCost));
                                                codeMap.put("directInputCost", String.valueOf(directInputCost));
                                                codeMap.put("laborCost", String.valueOf(laborCost));
                                                codeMap.put("otherCost", String.valueOf(otherCost));
                                                codeMap.put("isNew", isNew);
                                                codeMap.put("professionLine", professionLine);
                                                codeMap.put("remarks", remarks);
                                                codeMap.put("totalInvest", String.valueOf(totalInvest));
                                                codeMap.put("directInputCostK", String.valueOf(directInputCostCapitalAll));
                                                codeMap.put("directInputCostC", String.valueOf(directInputCostAll));
                                                codeMap.put("developmentCostK", String.valueOf(developmentCostCapitalAll));
                                                codeMap.put("developmentCostC", String.valueOf(developmentCostAll));
                                                codeMap.put("currentInvest", String.valueOf(currentInvest));
                                                codeMap.put("uesdInvest", "");
                                                codeMap.put("remainInvest", "");
                                                ArrayList<Map<String, String>> paramNewArrayList = new ArrayList<Map<String, String>>();
                                                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                                if (innovateSiteList.size()>0){
                                                    for (InnovateSite innovateSite : innovateSiteList) {
                                                        Map<String, String> targetMap = new HashMap<String, String>(codeMap);
                                                        targetMap.put("siteId",innovateSite.getSiteNumber());
                                                        if (innovateSite.getRequestId()==null){
                                                            String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                            innovateSite.setRequestId(requestIdNew);
                                                            targetMap.put("requestId",innovateSite.getRequestId());
                                                            innovateSiteService.update(innovateSite);
                                                        }else {
                                                            targetMap.put("requestId",innovateSite.getRequestId());
                                                        }
                                                        paramNewArrayList.add(targetMap);
                                                    }
                                                }else {
                                                    if ( innovativeInfo.getRequestId()!=null){
                                                        codeMap.put("requestId",innovativeInfo.getRequestId());
                                                    }else {
                                                        String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                        innovativeInfo.setRequestId(requestIdNew);
                                                        codeMap.put("requestId",requestIdNew);
                                                        innovateBudgetInfoService.update(innovativeInfo);
                                                    }
                                                    paramNewArrayList.add(codeMap);
                                                }

                                                String getWay = DemandUtil.getAppUrl("getWay.url");
                                                String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                                HashMap<String, Object> param = new HashMap<String, Object>();
                                                param.put("params",paramNewArrayList);
                                                String paramNews = gson.toJson(param);
                                                System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                                //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                                String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                                net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                                if (!"".equals(json.toString())) {
                                                    log.info("PMS返回报文：" + json);
                                                }
                                                //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                                webServiceLog = new WebServiceLog(processId, paramNews.toString(), json.toString(), 10,"1");
                                                webServiceLog.setCreateTime(new Date());
                                                webServiceLogService.save(webServiceLog);

                                                String codeNew = (String) json.get("returnCode");
                                                String busiCodeNew = (String) json.get("busiCode");

                                                if ("000".equals(codeNew)){
                                                    codeMap.put("actionType", "ADD");
                                                }else {
                                                    codeMap.put("actionType", actionTypeHave);
                                                }
                                            }
                                        }

                                    }
                                }else {
                                    //连接超时或者其他报错情况
                                    //重新下发旧数据
                                    //两次下发的支出类型都是一样的,按照原来的格式进行下发,不会有02是ADD下发的情况
                                    if (primaryTypeOld.equals(primaryType)){
                                        codeMap.clear();
                                        //失败的进行,原来的操作
                                        codeMap.put("actionType", actionTypeHave);
                                        //只有在新增时候,用新的规则
                                        if ("ADD".equals(actionTypeHave)){
                                            //使用新的规则
                                            if (requestId.contains("GLCX")) {
                                                // 替换"GLCX"为"CHNTZCP"
                                                String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                // 截取前面12位
                                                String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                requestId=truncatedRequestId+""+processId;
                                            }
                                        }
                                        codeMap.put("requestId",requestId);
                                    }else {
                                        //两次下发的情况不一样,需要先PMS进行下发上一次的数据
                                        //1. 资本01-管理02,需要进行删除操作
                                        if ("01".equals(primaryTypeOld) && "02".equals(primaryType)){
                                            codeMap.clear();
                                            codeMap.put("actionType", actionTypeHave);
                                            if ("ADD".equals(actionTypeHave)){
                                                //使用新的规则
                                                if (requestId.contains("GLCX")) {
                                                    // 替换"GLCX"为"CHNTZCP"
                                                    String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                    // 截取前面12位
                                                    String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                    requestId=truncatedRequestId+""+processId;
                                                }
                                            }
                                            codeMap.put("requestId",requestId);
                                            // 检查projectcondition是否不为null且不是空字符串
                                            if (projectSituation != null && !projectSituation.isEmpty()) {
                                                // 检查字符串长度是否大于1300
                                                if (projectSituation.length() > 1300) {
                                                    // 如果大于1300，截取前1300个字符
                                                    projectSituation = projectSituation.substring(0, 1300);
                                                }
                                            }
                                            codeMap.put("constructionContent",projectSituation);
                                            String projectform1 = (String) codeMap.get("PROJECTFORM");
                                            codeMap.put("researchType","04");
                                            if (StringUtils.isEmpty(projectform1)) {
                                                List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                                if(List.size()>0){
                                                    String projectform = (String) List.get(0).get("PROJECTFORM");
                                                    if (StringUtils.isEmpty(projectform)){
                                                        codeMap.put("researchType","04");
                                                    }else {
                                                        codeMap.put("researchType",projectform);
                                                    }
                                                }
                                            }else {
                                                codeMap.put("researchType",projectform1);
                                            }
                                            codeMap.put("sysFlg","CHNTZCP");
                                            codeMap.put("busiType","06");
                                            codeMap.put("orderType","Y");
                                            codeMap.put("builtType","01");
                                            codeMap.put("secondaryType","15");
                                            codeMap.put("budgetCode", budgetCode);
                                            codeMap.put("subjectNumber",innovativeInfo.getKey() );
                                            codeMap.put("budgetName", budgetName);
                                            codeMap.put("budgetYear", budgetYear);
                                            codeMap.put("createUnit", createUnit);
                                            codeMap.put("primaryType", primaryTypeOld);
                                            codeMap.put("developmentCost", String.valueOf(developmentCost));
                                            codeMap.put("directInputCost", String.valueOf(directInputCost));
                                            codeMap.put("laborCost", String.valueOf(laborCost));
                                            codeMap.put("otherCost", String.valueOf(otherCost));
                                            codeMap.put("isNew", isNew);
                                            codeMap.put("professionLine", professionLine);
                                            codeMap.put("remarks", remarks);
                                            codeMap.put("totalInvest", String.valueOf(totalInvest));
                                            codeMap.put("directInputCostK", String.valueOf(directInputCostCapitalAll));
                                            codeMap.put("directInputCostC", String.valueOf(directInputCostAll));
                                            codeMap.put("developmentCostK", String.valueOf(developmentCostCapitalAll));
                                            codeMap.put("developmentCostC", String.valueOf(developmentCostAll));
                                            codeMap.put("currentInvest", String.valueOf(currentInvest));
                                            codeMap.put("uesdInvest", "");
                                            codeMap.put("remainInvest", "");
                                            ArrayList<Map<String, String>> paramNewArrayList = new ArrayList<Map<String, String>>();
                                            List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                            if (innovateSiteList.size()>0){
                                                for (InnovateSite innovateSite : innovateSiteList) {
                                                    Map<String, String> targetMap = new HashMap<String, String>(codeMap);
                                                    targetMap.put("siteId",innovateSite.getSiteNumber());
                                                    if (innovateSite.getRequestId()==null){
                                                        String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                        innovateSite.setRequestId(requestIdNew);
                                                        targetMap.put("requestId",innovateSite.getRequestId());
                                                        innovateSiteService.update(innovateSite);
                                                    }else {
                                                        targetMap.put("requestId",innovateSite.getRequestId());
                                                    }
                                                    paramNewArrayList.add(targetMap);
                                                }
                                            }else {
                                                if ( innovativeInfo.getRequestId()!=null){
                                                    codeMap.put("requestId",innovativeInfo.getRequestId());
                                                }else {
                                                    String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                    innovativeInfo.setRequestId(requestIdNew);
                                                    codeMap.put("requestId",requestIdNew);
                                                    innovateBudgetInfoService.update(innovativeInfo);
                                                }
                                                paramNewArrayList.add(codeMap);
                                            }


                                            String getWay = DemandUtil.getAppUrl("getWay.url");
                                            String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                            HashMap<String, Object> param = new HashMap<String, Object>();
                                            param.put("params",paramNewArrayList);
                                            String paramNews = gson.toJson(param);
                                            System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                            //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                            String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                            net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                            if (!"".equals(json.toString())) {
                                                log.info("PMS返回报文：" + json);
                                            }
                                            //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                            webServiceLog = new WebServiceLog(processId, paramNews.toString(), json.toString(), 10,"1");
                                            webServiceLog.setCreateTime(new Date());
                                            webServiceLogService.save(webServiceLog);

                                            String codeNew = (String) json.get("returnCode");
                                            String busiCodeNew = (String) json.get("busiCode");

                                            if ("000".equals(codeNew)){
                                                codeMap.put("actionType", "DEL");
                                            }else {
                                                codeMap.put("actionType", actionTypeHave);
                                            }

                                        }
                                        //2. 管理02-资本01,需要进行新增操作
                                        else if ("02".equals(primaryTypeOld) && "01".equals(primaryType)){
                                            codeMap.clear();
                                            codeMap.put("actionType", actionTypeHave);
                                            if ("ADD".equals(actionTypeHave)){
                                                //使用新的规则
                                                if (requestId.contains("GLCX")) {
                                                    // 替换"GLCX"为"CHNTZCP"
                                                    String replacedRequestId = requestId.replaceFirst("GLCX", "CHNTZCP");

                                                    // 截取前面12位
                                                    String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                                    requestId=truncatedRequestId+""+processId;
                                                }
                                            }
                                            codeMap.put("requestId",requestId);
                                            // 检查projectcondition是否不为null且不是空字符串
                                            if (projectSituation != null && !projectSituation.isEmpty()) {
                                                // 检查字符串长度是否大于1300
                                                if (projectSituation.length() > 1300) {
                                                    // 如果大于1300，截取前1300个字符
                                                    projectSituation = projectSituation.substring(0, 1300);
                                                }
                                            }
                                            codeMap.put("constructionContent",projectSituation);
                                            String projectform1 = (String) codeMap.get("PROJECTFORM");
                                            codeMap.put("researchType","04");
                                            if (StringUtils.isEmpty(projectform1)) {
                                                List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                                if(List.size()>0){
                                                    String projectform = (String) List.get(0).get("PROJECTFORM");
                                                    if (StringUtils.isEmpty(projectform)){
                                                        codeMap.put("researchType","04");
                                                    }else {
                                                        codeMap.put("researchType",projectform);
                                                    }
                                                }
                                            }else {
                                                codeMap.put("researchType",projectform1);
                                            }
                                            codeMap.put("sysFlg","CHNTZCP");
                                            codeMap.put("busiType","06");
                                            codeMap.put("orderType","Y");
                                            codeMap.put("builtType","01");
                                            codeMap.put("secondaryType","15");
                                            codeMap.put("budgetCode", budgetCode);
                                            codeMap.put("subjectNumber",innovativeInfo.getKey() );
                                            codeMap.put("budgetName", budgetName);
                                            codeMap.put("budgetYear", budgetYear);
                                            codeMap.put("createUnit", createUnit);
                                            codeMap.put("primaryType", primaryTypeOld);
                                            codeMap.put("developmentCost", String.valueOf(developmentCost));
                                            codeMap.put("directInputCost", String.valueOf(directInputCost));
                                            codeMap.put("laborCost", String.valueOf(laborCost));
                                            codeMap.put("otherCost", String.valueOf(otherCost));
                                            codeMap.put("isNew", isNew);
                                            codeMap.put("professionLine", professionLine);
                                            codeMap.put("remarks", remarks);
                                            codeMap.put("totalInvest", String.valueOf(totalInvest));
                                            codeMap.put("directInputCostK", String.valueOf(directInputCostCapitalAll));
                                            codeMap.put("directInputCostC", String.valueOf(directInputCostAll));
                                            codeMap.put("developmentCostK", String.valueOf(developmentCostCapitalAll));
                                            codeMap.put("developmentCostC", String.valueOf(developmentCostAll));
                                            codeMap.put("currentInvest", String.valueOf(currentInvest));
                                            codeMap.put("uesdInvest", "");
                                            codeMap.put("remainInvest", "");
                                            ArrayList<Map<String, String>> paramNewArrayList = new ArrayList<Map<String, String>>();
                                            List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                            if (innovateSiteList.size()>0){
                                                for (InnovateSite innovateSite : innovateSiteList) {
                                                    Map<String, String> targetMap = new HashMap<String, String>(codeMap);
                                                    targetMap.put("siteId",innovateSite.getSiteNumber());
                                                    if (innovateSite.getRequestId()==null){
                                                        String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                        innovateSite.setRequestId(requestIdNew);
                                                        targetMap.put("requestId",innovateSite.getRequestId());
                                                        innovateSiteService.update(innovateSite);
                                                    }else {
                                                        targetMap.put("requestId",innovateSite.getRequestId());
                                                    }
                                                    paramNewArrayList.add(targetMap);
                                                }
                                            }else {
                                                if ( innovativeInfo.getRequestId()!=null){
                                                    codeMap.put("requestId",innovativeInfo.getRequestId());
                                                }else {
                                                    String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                    innovativeInfo.setRequestId(requestIdNew);
                                                    codeMap.put("requestId",requestIdNew);
                                                    innovateBudgetInfoService.update(innovativeInfo);
                                                }
                                                paramNewArrayList.add(codeMap);
                                            }

                                            String getWay = DemandUtil.getAppUrl("getWay.url");
                                            String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                            HashMap<String, Object> param = new HashMap<String, Object>();
                                            param.put("params",paramNewArrayList);
                                            String paramNews = gson.toJson(param);
                                            System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                            //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                            String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                            net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                            if (!"".equals(json.toString())) {
                                                log.info("PMS返回报文：" + json);
                                            }
                                            //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                            webServiceLog = new WebServiceLog(processId, paramNews.toString(), json.toString(), 10,"1");
                                            webServiceLog.setCreateTime(new Date());
                                            webServiceLogService.save(webServiceLog);

                                            String codeNew = (String) json.get("returnCode");
                                            String busiCodeNew = (String) json.get("busiCode");

                                            if ("000".equals(codeNew)){
                                                codeMap.put("actionType", "ADD");
                                            }else {
                                                codeMap.put("actionType", actionTypeHave);
                                            }
                                        }
                                    }
                                }

                                // 检查projectcondition是否不为null且不是空字符串
                                if (projectSituation != null && !projectSituation.isEmpty()) {
                                    // 检查字符串长度是否大于1300
                                    if (projectSituation.length() > 1300) {
                                        // 如果大于1300，截取前1300个字符
                                        projectSituation = projectSituation.substring(0, 1300);
                                    }
                                }
                                codeMap.put("constructionContent",projectSituation);
                                String projectform1 = (String) codeMap.get("PROJECTFORM");
                                codeMap.put("researchType","04");
                                if (StringUtils.isEmpty(projectform1)) {
                                    List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                    if(List.size()>0){
                                        String projectform = (String) List.get(0).get("PROJECTFORM");
                                        if (StringUtils.isEmpty(projectform)){
                                            codeMap.put("researchType","04");
                                        }else {
                                            codeMap.put("researchType",projectform);
                                        }
                                    }
                                }else {
                                    codeMap.put("researchType",projectform1);
                                }
                                codeMap.put("sysFlg","CHNTZCP");
                                codeMap.put("busiType","06");
                                codeMap.put("orderType","Y");
                                codeMap.put("builtType","01");
                                codeMap.put("secondaryType","15");
                                codeMap.put("budgetCode", budgetCode);
                                codeMap.put("subjectNumber",innovativeInfo.getKey() );
                                codeMap.put("budgetName", budgetName);
                                codeMap.put("budgetYear", budgetYear);
                                codeMap.put("createUnit", createUnit);
                                codeMap.put("primaryType", primaryType);
                                codeMap.put("developmentCost", String.valueOf(developmentCost));
                                codeMap.put("directInputCost", String.valueOf(directInputCost));
                                codeMap.put("laborCost", String.valueOf(laborCost));
                                codeMap.put("otherCost", String.valueOf(otherCost));
                                codeMap.put("isNew", isNew);
                                codeMap.put("professionLine", professionLine);
                                codeMap.put("remarks", remarks);
                                codeMap.put("totalInvest", String.valueOf(totalInvest));
                                codeMap.put("directInputCostK", String.valueOf(directInputCostCapitalAll));
                                codeMap.put("directInputCostC", String.valueOf(directInputCostAll));
                                codeMap.put("developmentCostK", String.valueOf(developmentCostCapitalAll));
                                codeMap.put("developmentCostC", String.valueOf(developmentCostAll));
                                codeMap.put("currentInvest", String.valueOf(currentInvest));
                                codeMap.put("uesdInvest", "");
                                codeMap.put("remainInvest", "");
                                //01的推送
                                if(flag){
                                    ArrayList<Map<String, String>> paramNewArrayList = new ArrayList<Map<String, String>>();
                                    List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                    if (innovateSiteList.size()>0){
                                        for (InnovateSite innovateSite : innovateSiteList) {
                                            Map<String, String> targetMap = new HashMap<String, String>(codeMap);
                                            targetMap.put("siteId",innovateSite.getSiteNumber());
                                            if (innovateSite.getRequestId()==null){
                                                String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                innovateSite.setRequestId(requestIdNew);
                                                targetMap.put("requestId",innovateSite.getRequestId());
                                                innovateSiteService.update(innovateSite);
                                            }else {
                                                targetMap.put("requestId",innovateSite.getRequestId());
                                            }
                                            paramNewArrayList.add(targetMap);
                                        }
                                    }else {
                                        if ( innovativeInfo.getRequestId()!=null){
                                            codeMap.put("requestId",innovativeInfo.getRequestId());
                                        }else {
                                            String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                            innovativeInfo.setRequestId(requestIdNew);
                                            codeMap.put("requestId",requestIdNew);
                                            innovateBudgetInfoService.update(innovativeInfo);
                                        }
                                        paramNewArrayList.add(codeMap);
                                    }

                                    String getWay = DemandUtil.getAppUrl("getWay.url");
                                    String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                    HashMap<String, Object> param = new HashMap<String, Object>();
                                    param.put("params",paramNewArrayList);
                                    String paramNews = gson.toJson(param);
                                    System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                    //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                    String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                    net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                    if (!"".equals(json.toString())) {
                                        log.info("PMS返回报文：" + json);
                                    }
                                    //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                    webServiceLog = new WebServiceLog(processId,  paramNews.toString(), json.toString(), 10,"1");
                                    webServiceLog.setCreateTime(new Date());
                                    webServiceLogService.save(webServiceLog);
                                }
                            }else {
                                ProcessInfo processInfo = processService.get(processId);
                                if (!"02".equals(primaryType) && (processInfo.getTaskId()==-1 || "发起人结题".equals(processInfo.getTaskName()))) {
                                    log.info("给pms推送日志开始1-----------------------------------------");

                                    List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                                    for (Map<String, Object> dataList : List) {
                                        String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                                        String remark = (String) dataList.get("REMARK");
                                        String request_id = (String) dataList.get("REQUEST_ID");
                                        String professionalline = (String) dataList.get("PROFESSIONALLINE");
                                        String key_ = (String) dataList.get("KEY_");
                                        BigDecimal used_invest = (BigDecimal) dataList.get("USED_INVEST");
                                        BigDecimal remaininvest = (BigDecimal) dataList.get("REMAININVEST");
                                        //研发项目形式
                                        String projectform = (String) dataList.get("PROJECTFORM");
                                        //项目情况
                                        String projectcondition = (String) dataList.get("PROJECTCONDITION");
                                        // 检查projectcondition是否不为null且不是空字符串
                                        if (projectcondition != null && !projectcondition.isEmpty()) {
                                            // 检查字符串长度是否大于1300
                                            if (projectcondition.length() > 1300) {
                                                // 如果大于1300，截取前1300个字符
                                                projectcondition = projectcondition.substring(0, 1300);
                                            }
                                            // 如果projectcondition长度不大于1300，或者已经截取，则projectcondition保持原样或截取后的值
                                        }
                                        SendPmsRequestParamNew sendPmsRequestParam = new SendPmsRequestParamNew();

                                        sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                                        sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                                        sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                                        sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
                                        sendPmsRequestParam.setCurrentInvest(currentInvest);
                                        sendPmsRequestParam.setUesdInvest(used_invest);
                                        sendPmsRequestParam.setRemainInvest(remaininvest);

                                        //使用新规则,没有给PMS推送的数据
                                        if (request_id.contains("GLCX")) {
                                            // 替换"GLCX"为"CHNTZCP"
                                            String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                                            // 截取前面12位
                                            String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                            request_id=truncatedRequestId+""+processId;
                                        }

                                        sendPmsRequestParam.setRequestId(request_id);
                                        sendPmsRequestParam.setIsNew(isNew);
                                        sendPmsRequestParam.setBudgetCode(budgetCode);
                                        sendPmsRequestParam.setBudgetName(budgetName);
                                        sendPmsRequestParam.setBudgetYear(budgetYear);
                                        if (StringUtils.isEmpty(professionalline) || professionalline==null){
                                            sendPmsRequestParam.setProfessionLine("Z0");
                                        }else {
                                            sendPmsRequestParam.setProfessionLine(professionalline);
                                        }

                                        sendPmsRequestParam.setPrimaryType(primaryType);
                                        sendPmsRequestParam.setResearchType(projectform==null?"04":projectform);
                                        String newOrOld = (String) formDataService.getProcessFieldValue(processId, "newOrOld");
                                        if (StringUtils.isNotEmpty(newOrOld)){
                                            //新流程
                                            if (StringUtils.isNotEmpty(researchanddeunit)) {
                                                sendPmsRequestParam.setCreateUnit(researchanddeunit);
                                            }
                                        }else {
                                            //旧流程
                                            if (StringUtils.isNotEmpty(researchanddeunit)) {
                                                sendPmsRequestParam.setCreateUnit(researchanddeunit);
                                            }
                                            else {
                                                String value = null;
                                                String value2 = (String) formDataService.getProcessFieldValue(processId, "researchAndDeUnit");//研发单位
                                                String value1 = (String) formDataService.getProcessFieldValue(processId, "researchAndDeUnit1");//研发单位
                                                String ifcomeFinance = (String) formDataService.getProcessFieldValue(processId, "ifcomeFinance");//是否来自财务
                                                if ("是".equals(ifcomeFinance)) {
                                                    value = value2;
                                                } else {
                                                    value = value1;
                                                }
                                                List<String> creatUnitCode = innovateBudgetSearchservice.getCreatUnitCode(value);
                                                if (creatUnitCode.size() > 0) {
                                                    for (int i = 0; i < creatUnitCode.size(); i++) {
                                                        if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).substring(creatUnitCode.get(i).length() - 1, creatUnitCode.get(i).length()).equals("1")) {
                                                            sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                                                            break;
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        sendPmsRequestParam.setActionType("ADD");
                                        sendPmsRequestParam.setSubjectNumber(key_);
                                        sendPmsRequestParam.setTotalInvest(totalInvest);
                                        sendPmsRequestParam.setLaborCost(laborCost);
                                        sendPmsRequestParam.setDirectInputCost(directInputCost);
                                        sendPmsRequestParam.setDevelopmentCost(developmentCost);
                                        sendPmsRequestParam.setOtherCost(otherCost);
                                        sendPmsRequestParam.setRemarks(remark);
                                        //主要内容
                                        sendPmsRequestParam.setConstructionContent(projectcondition);
                                        ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
                                        List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                        if (innovateSiteList.size()>0){
                                            for (InnovateSite innovateSite : innovateSiteList) {
                                                SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                                                BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                                                sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                                                if (innovateSite.getRequestId()==null){
                                                    String requestId = innovateBudgetSearchservice.createRequestId(processId);
                                                    innovateSite.setRequestId(requestId);
                                                    innovateSiteService.update(innovateSite);
                                                    sendPmsRequestParamNew.setRequestId(requestId);
                                                }else {
                                                    sendPmsRequestParamNew.setRequestId(innovateSite.getRequestId());
                                                }

                                                paramNewArrayList.add(sendPmsRequestParamNew);
                                            }
                                        }else {
                                            if ( innovativeInfo.getRequestId()!=null){
                                                sendPmsRequestParam.setRequestId(innovativeInfo.getRequestId());
                                            }else {
                                                String requestIdNew = innovateBudgetSearchservice.createRequestId(processId);
                                                innovativeInfo.setRequestId(requestIdNew);
                                                sendPmsRequestParam.setRequestId(requestIdNew);
                                                innovateBudgetInfoService.update(innovativeInfo);
                                            }
                                            paramNewArrayList.add(sendPmsRequestParam);
                                        }

                                        String getWay = DemandUtil.getAppUrl("getWay.url");
                                        String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                                        HashMap<String, Object> param = new HashMap<String, Object>();
                                        param.put("params",paramNewArrayList);
                                        String paramNews = gson.toJson(param);
                                        System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                                        //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                                        String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                                        net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                                        if (!"".equals(json.toString())) {
                                            log.info("PMS返回报文：" + json);
                                        }
                                        //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                                        WebServiceLog webServiceLogNew = new WebServiceLog(processId, paramNews.toString(), json.toString(), 10,"1");
                                        webServiceLogNew.setCreateTime(new Date());
                                        webServiceLogService.save(webServiceLogNew);
                                        log.info("给pms推送日志结束--------------------------------------------------");
                                    }
                                }
                            }
                            /**
                             * 推送商合 20250221上线
                             */
                            ProcessInfo processInfo = processService.get(processId);
                            if (processInfo.getTaskId()==-1 || "发起人结题".equals(processInfo.getTaskName())) {
                                log.info("推送商合数据开始................................................");
                                net.sf.json.JSONObject obj = new net.sf.json.JSONObject();
                                //网关地址
                                String getWay = DemandUtil.getAppUrl("getWay.url");
                                //商合地址
                                String cooperation = DemandUtil.getAppUrl("Cooperation.url");
                                String url = getWay+cooperation;
                                log.info("----------推送商合数据url----------"+url);
                                obj.put("workOrderNo",processInfo.getKey());
                                obj.put("projectName",budgetName);
                                if (innovativeInfo!=null){
                                    String researchanddeunit = innovativeInfo.getResearchanddeunit();
                                    obj.put("researchUnitCode",researchanddeunit);
                                    List<String> unitNew = innovateBudgetSearchservice.getUnit(researchanddeunit);
                                    if (unitNew.size()>0){
                                        obj.put("researchUnitName",unitNew.get(0));
                                    }
                                    if (StringUtils.isNotEmpty(vestingBusiness)){
                                        if ("一体".equals(vestingBusiness)){
                                            obj.put("enterpType","01");
                                        }
                                        if ("能源".equals(vestingBusiness)){
                                            obj.put("enterpType","02");
                                        }
                                        if ("智联".equals(vestingBusiness)){
                                            obj.put("enterpType","03");
                                        }
                                    }
                                    Date projectApprovalDate = innovativeInfo.getProjectApprovalDate();
                                    com.adobe.agl.text.SimpleDateFormat dateFormat = new com.adobe.agl.text.SimpleDateFormat("yyyy-MM-dd");
                                    String formatNew = dateFormat.format(projectApprovalDate);
                                    obj.put("projectApprovalDate",formatNew);
                                }
                                log.info("----------推送商合数据参数:----------"+obj);
                                String response = getPersonMessageService.httpUpdateGatewayPost(url, obj.toString());
                                log.info("----------推送商合数据结果----------"+response);
                                WebServiceLog webServiceLogSH = new WebServiceLog(processInfo.getId(), obj.toString(), String.valueOf(response), 14);
                                webServiceLogSH.setCreateTime(new Date());
                                webServiceLogService.save(webServiceLogSH);
                                log.info("----------推送商合数据结束----------");
                            }
                        }
                    }
                }
            } else {
                List<Innovatev4Project> list = innovatev4Projectservice.getBudCode(budgetSearchBudgetRequestParam.getBudgetCode());
                if (list.size()>0){
                    WebServiceLog webServiceLog = new WebServiceLog(0, info, new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "该预算编码已存在,无法新增").toString(), 9);
                    webServiceLogService.save(webServiceLog);
                    return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE02, "该预算编码已存在,无法新增"));
                }
                //接受
                Innovatev4Project innovatev4Project = new Innovatev4Project();
                innovatev4Project.setBudgetCoding(budgetCode);
                innovatev4Project.setProjectName(budgetName);
                //获取单位名称
                List<String> unit = innovateBudgetSearchservice.getUnit(createUnit);
                if (unit.size() > 0) {
                    innovatev4Project.setResearchUnit(unit.get(0));//创建单位researchAndDeUnit
                }
                innovatev4Project.setSelfif(createUnit);
                innovatev4Project.setFieldSumBudget(currentInvest);
                innovatev4Project.setInsertReserve(isNew);
                innovatev4Project.setPlanStartTime(planStartTime);
                innovatev4Project.setPlanEndTime(planEndTime);
                innovatev4Project.setExpendType(primaryType);
                innovatev4Project.setRemars(remarks);
                innovatev4Project.setTotalinvest(totalInvest);
                innovatev4Project.setLaborCost(laborCost);
                innovatev4Project.setDirectinputCost(directInputCost);
                innovatev4Project.setDevelopmentCost(developmentCost);
                innovatev4Project.setOtherCost(otherCost);
                innovatev4Project.setBudgetYear(budgetYear);

                innovatev4Project.setVestingBusiness(vestingBusiness);
                innovatev4Project.setProfession(professional);
                innovatev4Project.setDirectInputCostCapitalAll(directInputCostCapitalAll);
                innovatev4Project.setDirectInputCostAll(directInputCostAll);
                innovatev4Project.setDevelopmentCostCapitalAll(developmentCostCapitalAll);
                innovatev4Project.setDevelopmentCostAll(developmentCostAll);

                innovatev4Project.setLaborCostYear(laborCostYear);
                innovatev4Project.setDirectInputCostCapitalYear(directInputCostCapitalYear);
                innovatev4Project.setDirectInputCostYear(directInputCostYear);
                innovatev4Project.setDirectInputCostSubYear(directInputCostSubYear);
                innovatev4Project.setDevelopmentCostCapitalYear(developmentCostCapitalYear);
                innovatev4Project.setDevelopmentCostYear(developmentCostYear);
                innovatev4Project.setDevelopmentCostSubYear(developmentCostSubYear);
                innovatev4Project.setOtherCostYear(otherCostYear);

                innovatev4Project.setInitDept("1");//设置推送pms状态(1:未推送)
                innovatev4Project.setType("new");
                //保存数据
                innovatev4Projectservice.save(innovatev4Project);

            }

        }
        //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态、6：公共库同步信息至创新管理平台、7：同步已支付的订单信息、8：创新结题查询财务状态接口 9:预算同步
        WebServiceLog webServiceLog = new WebServiceLog(0, info, new BudgetSearchBudgetResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "").toString(), 9);
        webServiceLogService.save(webServiceLog);
        log.info("创新接受预算接口返回结果===="+new BudgetSearchBudgetResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, "").toString());
        return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.SUCCESS_CODE, OrgInnovateConstant.BUSI_CODE01, ""));
    }

    public JSONObject JudgeIsEmpty(BudgetSearchBudgetRequestParam budgetSearchBudgetRequestParam) {
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        log.info("进入字段空判断-----------------------------------------------");
        if (StringUtils.isBlank(budgetSearchBudgetRequestParam.getActionType())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "ActionType 必填字段数据推送为空"));
        }else {
            if (!("ADD".equals(budgetSearchBudgetRequestParam.getActionType()) || "UPDATE".equals(budgetSearchBudgetRequestParam.getActionType()))){
                return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "actionType 枚举值错误!!"));
            }
        }
        if (StringUtils.isBlank(budgetSearchBudgetRequestParam.getBudgetCode())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "BudgetCode 必填字段数据推送为空"));
        }
        String budgetName = budgetSearchBudgetRequestParam.getBudgetName();
        if (StringUtils.isBlank(budgetName)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "budgetName 必填字段数据推送为空"));
        }
        String createUnit = budgetSearchBudgetRequestParam.getCreateUnit();
        if (StringUtils.isBlank(createUnit)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "createUnit 必填字段数据推送为空"));
        }
        BigDecimal currentInvest = budgetSearchBudgetRequestParam.getCurrentInvest();
        if (currentInvest==null || StringUtils.isBlank(currentInvest.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "currentInvest 必填字段数据推送为空"));
        }
        String isNew = budgetSearchBudgetRequestParam.getIsNew();
        if (StringUtils.isBlank(isNew)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "isNew 必填字段数据推送为空"));
        }else {
            if (!("0".equals(isNew) || "1".equals(isNew))){
                return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "isNew 枚举值错误!!"));
            }
        }
        Date planEndTime = budgetSearchBudgetRequestParam.getPlanEndTime();
        if (planEndTime==null || StringUtils.isBlank(planEndTime.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "planEndTime 必填字段数据推送为空"));
        }
        ;
        Date planStartTime = budgetSearchBudgetRequestParam.getPlanStartTime();
        if (planStartTime==null || StringUtils.isBlank(planStartTime.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "planStartTime 必填字段数据推送为空"));
        }
        String primaryType = budgetSearchBudgetRequestParam.getPrimaryType();
        if (StringUtils.isBlank(primaryType)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "primaryType 必填字段数据推送为空"));
        }else {
            if (!("01".equals(primaryType) || "02".equals(primaryType))){
                return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "primaryType 枚举值错误!!"));
            }
        }
        BigDecimal totalInvest = budgetSearchBudgetRequestParam.getTotalInvest();
        if (totalInvest==null|| StringUtils.isBlank(totalInvest.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "totalInvest 必填字段数据推送为空"));
        }
        BigDecimal laborCostAll = budgetSearchBudgetRequestParam.getLaborCostAll();
        if (laborCostAll==null || StringUtils.isBlank(laborCostAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "laborCostAll 必填字段数据推送为空"));
        }
        BigDecimal directInputCostSubAll = budgetSearchBudgetRequestParam.getDirectInputCostSubAll();
        if (directInputCostSubAll==null || StringUtils.isBlank(directInputCostSubAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostSubAll 必填字段数据推送为空"));
        }
        BigDecimal developmentCostSubAll = budgetSearchBudgetRequestParam.getDevelopmentCostSubAll();
        if (developmentCostSubAll==null || StringUtils.isBlank(developmentCostSubAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostSubAll 必填字段数据推送为空"));
        }
        BigDecimal otherCostAll = budgetSearchBudgetRequestParam.getOtherCostAll();
        if (otherCostAll==null || StringUtils.isBlank(otherCostAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "otherCostAll 必填字段数据推送为空"));
        }
        String budgetYear = budgetSearchBudgetRequestParam.getBudgetYear();
        if (StringUtils.isBlank(budgetYear)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "budgetYear 必填字段数据推送为空"));
        }

        String vestingBusiness = budgetSearchBudgetRequestParam.getVestingBusiness();
        if (StringUtils.isBlank(vestingBusiness)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "vestingBusiness 必填字段数据推送为空"));
        }else {
            if (!(("一体").equals(vestingBusiness)|| "智联".equals(vestingBusiness) ||"能源".equals(vestingBusiness))){
                return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "vestingBusiness 枚举值错误!!"));
            }
        }

        String professional = budgetSearchBudgetRequestParam.getProfessional();
        if (StringUtils.isBlank(professional)) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "professional 必填字段数据推送为空"));
        }else {
            if (!(("铁塔及机房").equals(professional)
                    || "通信基站配套电源".equals(professional)
                    || "室分".equals(professional)
                    || "室分+信息化".equals(professional)
                    || "应急保障".equals(professional)
                    || "智能终端".equals(professional)
                    || "人工智能".equals(professional)
                    || "边缘算力网络".equals(professional)
                    || "绿色低碳".equals(professional)
                    || "物联网及两翼平台".equals(professional)
                    || "数字化".equals(professional)
                    || "大数据应用管理".equals(professional)
                    || "安全技术".equals(professional)
                    || "区块链".equals(professional)
                    || "新一代信息网络".equals(professional)
                    || "低空经济".equals(professional)
                    || "其他".equals(professional))){
                return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03,  "professional 枚举值错误!!"));
            }
        }

        BigDecimal directInputCostCapitalAll = budgetSearchBudgetRequestParam.getDirectInputCostCapitalAll();
        if (directInputCostCapitalAll==null || StringUtils.isBlank(directInputCostCapitalAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostCapitalAll 必填字段数据推送为空"));
        }

        BigDecimal directInputCostAll = budgetSearchBudgetRequestParam.getDirectInputCostAll();
        if (directInputCostAll==null || StringUtils.isBlank(directInputCostAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostAll 必填字段数据推送为空"));
        }

        BigDecimal developmentCostCapitalAll = budgetSearchBudgetRequestParam.getDevelopmentCostCapitalAll();
        if (developmentCostCapitalAll==null || StringUtils.isBlank(developmentCostCapitalAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostCapitalAll 必填字段数据推送为空"));
        }

        BigDecimal developmentCostAll = budgetSearchBudgetRequestParam.getDevelopmentCostAll();
        if (developmentCostAll==null || StringUtils.isBlank(developmentCostAll.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostAll 必填字段数据推送为空"));
        }

        BigDecimal laborCostYear = budgetSearchBudgetRequestParam.getLaborCostYear();
        if (laborCostYear==null|| StringUtils.isBlank(laborCostYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "laborCostYear 必填字段数据推送为空"));
        }

        BigDecimal directInputCostCapitalYear = budgetSearchBudgetRequestParam.getDirectInputCostCapitalYear();
        if (directInputCostCapitalYear==null || StringUtils.isBlank(directInputCostCapitalYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostCapitalYear 必填字段数据推送为空"));
        }

        BigDecimal directInputCostYear = budgetSearchBudgetRequestParam.getDirectInputCostYear();
        if (directInputCostYear==null || StringUtils.isBlank(directInputCostYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostYear 必填字段数据推送为空"));
        }

        BigDecimal directInputCostSubYear = budgetSearchBudgetRequestParam.getDirectInputCostSubYear();
        if (directInputCostSubYear==null || StringUtils.isBlank(directInputCostSubYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "directInputCostSubYear 必填字段数据推送为空"));
        }

        BigDecimal developmentCostCapitalYear = budgetSearchBudgetRequestParam.getDevelopmentCostCapitalYear();
        if (developmentCostCapitalYear==null || StringUtils.isBlank(developmentCostCapitalYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostCapitalYear 必填字段数据推送为空"));
        }

        BigDecimal developmentCostYear = budgetSearchBudgetRequestParam.getDevelopmentCostYear();
        if (developmentCostYear==null || StringUtils.isBlank(developmentCostYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostYear 必填字段数据推送为空"));
        }

        BigDecimal developmentCostSubYear = budgetSearchBudgetRequestParam.getDevelopmentCostSubYear();
        if (developmentCostSubYear==null || StringUtils.isBlank(developmentCostSubYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "developmentCostSubYear 必填字段数据推送为空"));
        }

        BigDecimal otherCostYear = budgetSearchBudgetRequestParam.getOtherCostYear();
        if (otherCostYear==null || StringUtils.isBlank(otherCostYear.toString())) {
            return (JSONObject)JSON.toJSON(new BudgetSearchBudgetResponseParam(OrgInnovateConstant.ERROR_CODE, OrgInnovateConstant.BUSI_CODE03, "otherCostYear 必填字段数据推送为空"));
        }
        log.info("结束字段空判断-----------------------------------------------无空数据");
        return new JSONObject();
    }

    public int getNum(BigDecimal data){
        return 2;

    }


    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }
}
