package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.adobe.agl.text.SimpleDateFormat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import com.ultra.uflow.util.DemandUtil;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * Description: 创新项目变更结束
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2025年 06 月 02日   14:26         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class SaveInnovateUpdateSendDataActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    private ExecutionContext executionContext;

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //推送商合
        //获取表单编号
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        String cxProcessId = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxProcessId");
        logger.info("推送商合数据开始................................................");
        JSONObject obj = new JSONObject();
        //网关地址
        String getWaySh = DemandUtil.getAppUrl("getWay.url");
        //商合地址
        String cooperation = DemandUtil.getAppUrl("Cooperation.url");
        String url = getWaySh+cooperation;
        logger.info("----------推送商合数据url----------"+url);
        obj.put("workOrderNo",processInfo.getKey());
        obj.put("projectName",processInfo.getTitle());
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
        if (innovativeInfo!=null){
            String researchanddeunit = innovativeInfo.getResearchanddeunit();
            obj.put("researchUnitCode",researchanddeunit);
            List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunit);
            if (unit.size()>0){
                obj.put("researchUnitName",unit.get(0));
            }
            String vestingBusiness = innovativeInfo.getVestingBusiness();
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
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String format = dateFormat.format(projectApprovalDate);
            obj.put("projectApprovalDate",format);
        }
        logger.info("----------推送商合数据参数:----------"+obj);
        String response = getPersonMessageService.httpUpdateGatewayPost(url, obj.toString());
        logger.info("----------推送商合数据结果----------"+response);
        WebServiceLog webServiceLog = new WebServiceLog(processInfo.getId(), obj.toString(), String.valueOf(response), 14);
        webServiceLog.setCreateTime(new Date());
        webServiceLogService.save(webServiceLog);
        logger.info("----------推送商合数据结束----------");

        //推送pms
        HashMap<String, Object> data = formDataService.getProcessData(processInfo.getId());


        String expendType = (String) data.get("expendType");

        //给PMS推送数据
        if (!"02".equals(expendType)) {
            logger.info("给pms推送日志开始1-----------------------------------------");
            List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(Long.valueOf(cxProcessId));
            for (Map<String, Object> dataList : List) {
                String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                BigDecimal direct_input_cost = (BigDecimal) dataList.get("DIRECT_INPUT_COST");
                String remark = (String) dataList.get("REMARK");
                String projectname = (String) dataList.get("PROJECTNAME");
                String insertreserve = (String) dataList.get("INSERTRESERVE");
                String request_id = (String) dataList.get("REQUEST_ID");
                BigDecimal labor_cost = (BigDecimal) dataList.get("LABOR_COST");
                BigDecimal other_cost = (BigDecimal) dataList.get("OTHER_COST");
                BigDecimal remaininvest = (BigDecimal) dataList.get("REMAININVEST");
                BigDecimal development_cost = (BigDecimal) dataList.get("DEVELOPMENT_COST");
                String budgetcoding = (String) dataList.get("BUDGETCODING");//预算编码
                String professionalline = (String) dataList.get("PROFESSIONALLINE");
                String key_ = (String) dataList.get("KEY_");
                String create_date = (String) dataList.get("CREATE_DATE");
                BigDecimal used_invest = (BigDecimal) dataList.get("USED_INVEST");
                BigDecimal fieldsumbudget = (BigDecimal) dataList.get("FIELDSUMBUDGET");
                BigDecimal total_invest = (BigDecimal) dataList.get("TOTAL_INVEST");
                String expendtype = (String) dataList.get("EXPENDTYPE");

                BigDecimal directInputCostCapitalAll = (BigDecimal) dataList.get("DIRECT_INPUT_COST_CAPITAL_ALL");
                BigDecimal directInputCostAll = (BigDecimal) dataList.get("DIRECT_INPUT_COST_ALL");
                BigDecimal developmentCostAll = (BigDecimal) dataList.get("DEVELOPMENT_COST_ALL");
                BigDecimal developmentCostCapitalAll = (BigDecimal) dataList.get("DEVELOPMENT_COST_CAPITAL_ALL");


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
                sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                sendPmsRequestParam.setUesdInvest(used_invest);
                sendPmsRequestParam.setRemainInvest(remaininvest);
                sendPmsRequestParam.setRequestId(request_id);
                sendPmsRequestParam.setIsNew(insertreserve);
                sendPmsRequestParam.setBudgetCode(budgetcoding);
                sendPmsRequestParam.setBudgetName(projectname);
                sendPmsRequestParam.setBudgetYear(create_date);
                if (StringUtils.isEmpty(professionalline) || professionalline==null){
                    sendPmsRequestParam.setProfessionLine("Z0");
                }else {
                    sendPmsRequestParam.setProfessionLine(professionalline);
                }

                sendPmsRequestParam.setPrimaryType(expendtype);
                sendPmsRequestParam.setResearchType(projectform==null?"04":projectform);
                sendPmsRequestParam.setCreateUnit(innovativeInfo.getResearchanddeunit());
                //推送冻结
                sendPmsRequestParam.setActionType("UPD");
                sendPmsRequestParam.setSubjectNumber(key_);
                sendPmsRequestParam.setTotalInvest(total_invest);
                sendPmsRequestParam.setLaborCost(labor_cost);
                sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                sendPmsRequestParam.setDevelopmentCost(development_cost);
                sendPmsRequestParam.setOtherCost(other_cost);
                sendPmsRequestParam.setRemarks(remark);
                //主要内容
                sendPmsRequestParam.setConstructionContent(projectcondition);

                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processInfo.getId(), "");
                ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
                if (innovateSiteList.size()>0){
                    //有站址
                    for (InnovateSite innovateSite : innovateSiteList) {
                        SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                        BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                        if (innovateSite.getRequestId()==null){
                            //需求编码是空,需要add(如果删除,就不用)
                            if ("1".equals(innovateSite.getDelStatus())){
                                sendPmsRequestParamNew.setActionType("ADD");
                                String requestId = createRequestId(processInfo.getId());
                                sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                                sendPmsRequestParamNew.setRequestId(requestId);
                                innovateSite.setRequestId(requestId);
                                innovateSiteService.update(innovateSite);
                            }
                        }else{
                            //删除状态
                            if ("2".equals(innovateSite.getDelStatus())){
                                sendPmsRequestParamNew.setActionType("DEL");
                                sendPmsRequestParamNew.setRequestId(innovateSite.getRequestId());
                                sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                            }else {
                                sendPmsRequestParamNew.setActionType("UPD");
                                sendPmsRequestParamNew.setRequestId(innovateSite.getRequestId());
                                sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                            }
                        }
                        paramNewArrayList.add(sendPmsRequestParamNew);
                    }
                }else {
                    //没有站址,创新项目需求编号不为空
                    if (innovativeInfo.getRequestId()!=null){
                        if ( innovativeInfo.getRequestId()!=null){
                            sendPmsRequestParam.setActionType("UPD");
                            sendPmsRequestParam.setRequestId(innovativeInfo.getRequestId());
                        }else {
                            String requestId = createRequestId(processInfo.getId());
                            innovativeInfo.setRequestId(requestId);
                            innovateBudgetInfoService.save(innovativeInfo);
                            sendPmsRequestParam.setActionType("ADD");
                            sendPmsRequestParam.setRequestId(requestId);
                        }

                    }else {
                        //没有站址,创新项目需求编号为空
                        sendPmsRequestParam.setActionType("ADD");
                        String requestId = createRequestId(processInfo.getId());
                        innovativeInfo.setRequestId(requestId);
                        innovateBudgetInfoService.save(innovativeInfo);
                        sendPmsRequestParam.setRequestId(requestId);
                    }
                    paramNewArrayList.add(sendPmsRequestParam);
                }

                String getWay = DemandUtil.getAppUrl("getWay.url");
                String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
                HashMap<String, Object> param = new HashMap<String, Object>();
                param.put("params",paramNewArrayList);
                String paramNews = gson.toJson(param);
                System.out.println("推送创新数据到PMS请求报文------->" + paramNews.toString());
                //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                String responsePms = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(responsePms);
                if (!"".equals(json.toString())) {
                    logger.info("PMS返回报文：" + json);
                }
                //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                WebServiceLog webServiceLogPms = new WebServiceLog(processInfo.getId(), paramNews.toString(), json.toString(), 20,"1");
                webServiceLogPms.setCreateTime(new Date());
                webServiceLogService.save(webServiceLogPms);
                logger.info("给pms推送日志结束--------------------------------------------------");

                //创新项目站址数据进行修改
                if (innovateSiteList.size() > 0) {
                    for (InnovateSite innovateSite : innovateSiteList) {
                        if (innovateSite.getSiteId() != null) {
                            InnovateSite innovateSiteCx = innovateSiteService.get(innovateSite.getSiteId());
                            innovateSiteCx.setSiteNumber(innovateSite.getSiteNumber());
                            innovateSiteCx.setSiteType(innovateSite.getSiteType());
                            innovateSiteCx.setRequestId(innovateSite.getRequestId());
                            innovateSiteCx.setDelStatus(innovateSite.getDelStatus());
                            innovateSiteService.update(innovateSiteCx);
                        } else {
                            InnovateSite innovateSiteCx = new InnovateSite();
                            innovateSiteCx.setSiteNumber(innovateSite.getSiteNumber());
                            innovateSiteCx.setSiteType(innovateSite.getSiteType());
                            innovateSiteCx.setProcessId(Long.valueOf(cxProcessId));
                            innovateSiteCx.setRequestId(innovateSite.getRequestId());
                            innovateSiteCx.setDelStatus("1");
                            innovateSiteService.save(innovateSiteCx);
                        }
                    }
                }
            }
        }
    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }
    public String createRequestId(Long processId) {
        StringBuffer code = new StringBuffer();
        code.append("CHNTZCP");
        String number = innovateBudgetInfoService.generate14DigitFast();
        code.append(number);
        code.append(String.valueOf(processId));
        return code.toString();
    }

}
