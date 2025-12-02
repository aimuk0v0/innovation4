package com.ultra.uflow.extend.innovatev4.newinnovateproject.sync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParamNew;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateSiteService;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.axis.AxisFault;
import org.apache.axis.Message;
import org.apache.axis.MessageContext;
import org.apache.axis.client.Call;
import org.apache.axis.client.Service;
import org.apache.axis.message.SOAPHeaderElement;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.springframework.beans.BeanUtils;

import javax.xml.namespace.QName;
import javax.xml.rpc.ServiceException;
import javax.xml.soap.SOAPElement;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 给PMS推送数据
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
 * 2022年 05 月 24日   18:25         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@SuppressWarnings({"squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776"})
public class NewSendSTIProjectBudgetData implements ActionHandler {
    private static final long serialVersionUID = -6773024193356350489L;
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    private static final Logger log = Logger.getLogger(NewSendSTIProjectBudgetData.class);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //获取表单编号
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processInfo.getId());//当前单子
        String expendType = (String) formDataService.getProcessFieldValue(processInfo.getId(), "expendType");
        String newOrOld = (String) formDataService.getProcessFieldValue(processInfo.getId(), "newOrOld");
        if (!"02".equals(expendType)) {
            log.info("给pms推送日志开始1-----------------------------------------");
            List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processInfo.getId());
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
                        String value2 = (String) formDataService.getProcessFieldValue(processInfo.getId(), "researchAndDeUnit");//研发单位
                        String value1 = (String) formDataService.getProcessFieldValue(processInfo.getId(), "researchAndDeUnit1");//研发单位
                        String ifcomeFinance = (String) formDataService.getProcessFieldValue(processInfo.getId(), "ifcomeFinance");//是否来自财务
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
                sendPmsRequestParam.setTotalInvest(total_invest);
                sendPmsRequestParam.setLaborCost(labor_cost);
                sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                sendPmsRequestParam.setDevelopmentCost(development_cost);
                sendPmsRequestParam.setOtherCost(other_cost);
                sendPmsRequestParam.setRemarks(remark);
                //主要内容
                sendPmsRequestParam.setConstructionContent(projectcondition);

                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processInfo.getId(), "1");
                ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
                if (innovateSiteList.size()>0){
                    for (InnovateSite innovateSite : innovateSiteList) {
                        SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                        BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                        sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                        String requestId = createRequestId(processInfo.getId());
                        sendPmsRequestParamNew.setRequestId(requestId);
                        paramNewArrayList.add(sendPmsRequestParamNew);
                        //站址表里面保存需求编码
                        innovateSite.setRequestId(requestId);
                    }
                }else {
                    String requestId = createRequestId(processInfo.getId());
                    innovativeInfo.setRequestId(requestId);
                    innovateBudgetInfoService.save(innovativeInfo);
                    sendPmsRequestParam.setRequestId(requestId);
                    paramNewArrayList.add(sendPmsRequestParam);
                }
                innovateSiteService.batchUpdate(innovateSiteList);

                String getWay = DemandUtil.getAppUrl("getWay.url");
                String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
                Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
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
                WebServiceLog webServiceLog = new WebServiceLog(processInfo.getId(), paramNews.toString(), json.toString(), 10,"1");
                webServiceLog.setCreateTime(new Date());
                webServiceLogService.save(webServiceLog);
                log.info("给pms推送日志结束--------------------------------------------------");
            }
        }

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
