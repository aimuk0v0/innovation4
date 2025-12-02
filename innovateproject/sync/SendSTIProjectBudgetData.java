package com.ultra.uflow.extend.innovatev4.innovateproject.sync;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParam;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParamNew;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateSiteService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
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
public class SendSTIProjectBudgetData implements ActionHandler {
    private static final long serialVersionUID = -6773024193356350489L;
    private static final Logger log = Logger.getLogger(SendSTIProjectBudgetData.class);
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final InnovateBudgetSearchdao innovateBudgetSearchdao = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchdao.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");


    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        log.info("给pms推送日志开始1----------");
        //获取表单编号
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        log.info("给pms推送日志开始2----------");
        List<Map<String, Object>> List = innovateBudgetInfoService.getData(processInfo.getId());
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

            //使用新规则,没有给PMS推送的数据
            if (request_id.contains("GLCX")) {
                // 替换"GLCX"为"CHNTZCP"
                String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                // 截取前面12位
                String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                request_id=truncatedRequestId+""+processInfo.getId();
            }
            sendPmsRequestParam.setActionType("ADD");
            sendPmsRequestParam.setRequestId(request_id);
            sendPmsRequestParam.setIsNew(insertreserve);
            sendPmsRequestParam.setBudgetCode(budgetcoding);
            sendPmsRequestParam.setBudgetName(projectname);
            sendPmsRequestParam.setBudgetYear(create_date);
            sendPmsRequestParam.setProfessionLine(professionalline);
            sendPmsRequestParam.setPrimaryType(expendtype);
            sendPmsRequestParam.setResearchType(projectform==null?"04":projectform);
            if (StringUtils.isNotEmpty(researchanddeunit)) {
                sendPmsRequestParam.setCreateUnit(researchanddeunit);
            } else {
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
                        if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                            sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                            break;
                        }
                    }
                }
            }
            //sendPmsRequestParam.setSecondaryType("15");
            sendPmsRequestParam.setSubjectNumber(key_);
            sendPmsRequestParam.setTotalInvest(total_invest);
            sendPmsRequestParam.setLaborCost(labor_cost);
            sendPmsRequestParam.setDirectInputCost(direct_input_cost);
            sendPmsRequestParam.setDevelopmentCost(development_cost);
            sendPmsRequestParam.setOtherCost(other_cost);
            sendPmsRequestParam.setRemarks(remark);
            //主要内容
            sendPmsRequestParam.setConstructionContent(projectcondition);
            sendPmsRequestParam.setSiteId("");
            String requestId = createRequestId(processInfo.getId());
            sendPmsRequestParam.setRequestId(requestId);

            ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
            paramNewArrayList.add(sendPmsRequestParam);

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


            log.info("给pms推送日志结束----------");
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

    public static Map<String, String> callInterfaceByEsb(String callInfo, String sender, String servCode,
                                                         String joinedNode, String methodName, String nameSpace,
                                                         String targetEndPoint) throws ServiceException {
        // callInterfaceByEsb方法的返回值
        Map<String, String> resMap = new HashMap<String, String>();
        // 通过esb调用接口后的返回值
        String retMsg = null;
        // esb地址
        String url = targetEndPoint;
        log.info(url + "url");
        // 创建服务
        Service service = new Service();
        // 创建调用句柄
        Call call;
        call = (Call) service.createCall();
        if ("".equals(nameSpace)) {
            call.setOperationName(methodName);
        } else {
            call.setSOAPActionURI(nameSpace + methodName);
            call.setOperationName(new QName(nameSpace, methodName));
        }
        // 增加ESB调用所需要的报文头(发送方、提供方以及方法名)
        SOAPHeaderElement header = getHeader(sender, servCode);
        // 通过esb调用外部接口要保存的：msgId
        try {
            call.addHeader(header);
            // 设置请求地址
            call.setTargetEndpointAddress(url);

            if (!"".equals(joinedNode)) {

                call.addParameter(joinedNode, org.apache.axis.encoding.XMLType.XSD_STRING,
                        javax.xml.rpc.ParameterMode.IN);// 操作的参数
                call.setReturnType(org.apache.axis.encoding.XMLType.XSD_STRING);// 设置返回类型
                call.setUseSOAPAction(true);
            }
            try {

                retMsg = (String) call.invoke(new Object[]{callInfo});
                log.info("retmsg" + retMsg);
            } catch (AxisFault e) {
                e.printStackTrace();
                log.info("报错" + e);
            }
            resMap.put("retMsg", retMsg);
            MessageContext msgContext = call.getMessageContext();
            Message reqMsg = msgContext.getRequestMessage();
            System.out.println("请求报文:" + reqMsg.getSOAPPartAsString());
            log.info("请求报文:" + reqMsg.getSOAPPartAsString());
            System.out.println("响应报文:" + retMsg);
            log.info("响应报文:" + retMsg);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return resMap;
    }

    public static SOAPHeaderElement getHeader(String sender, String servCode) {
        SOAPHeaderElement element = null;
        try {
            QName qname = new QName(null, "Esb");
            element = new SOAPHeaderElement(qname);

            SOAPElement route = element.addChildElement("Route");
            SOAPElement senderElem = route.addChildElement("Sender");
            senderElem.addTextNode(sender);
            SOAPElement servCodeElem = route.addChildElement("ServCode");
            servCodeElem.addTextNode(servCode);
            long current = System.currentTimeMillis();
            Date date = new Date(current);
            SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyyMMddHHmmssSSS");

            SOAPElement time = route.addChildElement("Time");
            time.addTextNode(sdf1.format(date));
            SOAPElement msgId = route.addChildElement("MsgId");
            msgId.addTextNode(sender + "_" + sdf2.format(date));
            SOAPElement esbId = route.addChildElement("EsbId");
            esbId.addTextNode(UUID.randomUUID().toString().replace("-", ""));
            log.info("element信息：" + element);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return null;
        }
        return element;
    }


}
