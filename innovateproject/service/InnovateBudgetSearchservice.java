package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParam;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParamNew;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.axis.AxisFault;
import org.apache.axis.Message;
import org.apache.axis.MessageContext;
import org.apache.axis.client.Call;
import org.apache.axis.message.SOAPHeaderElement;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.xml.namespace.QName;
import javax.xml.rpc.ServiceException;
import javax.xml.soap.SOAPElement;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新项目service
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
 * 2022年 05 月 30日   18:13         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
public class InnovateBudgetSearchservice {
    private final static Log log = LogFactory.getLog(InnovateBudgetSearchservice.class);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    private static int sequence = 0;
    private static final int MAX_SEQUENCE = 9999;

    @Autowired
    private InnovateBudgetSearchdao innovateBudgetSearchdao;
    @Autowired
    private WebServiceLogService webServiceLogService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private GetPersonMessageService getPersonMessageService;
    @Autowired
    private InnovateSiteService innovateSiteService;


    /**
     * @author lsl
     *
     * 创新项目查询
     * @param params     -->参数map
     * @param pageNo     -->当前页数
     * @param pageSize   -->一页展示多少条
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public Page<HashMap<String, Object>> InnovateBudget(Map<String, String> params, int pageNo, int pageSize) {
        int totalCount = innovateBudgetSearchdao.InnovateBudgetCount(params);
        List<Map<Object, Object>> list = innovateBudgetSearchdao.InnovateBudgetRearch(params, pageNo, pageSize);
        return new Page(pageNo, pageSize, totalCount, list);
    }
    /**
     * @author power
     *
     * 获取数字字典list
     */
    public List<String> getDomainValueList(String domainCode) {
        return innovateBudgetSearchdao.getDomainValueList(domainCode);
    }

    /**
     * 通过编码查询单位名称
     * @param code
     * @return
     */
    public List<String> getUnit(String code) {
        return innovateBudgetSearchdao.getCreatUnit(code);
    }
    public List<String> getUnit() {
        return innovateBudgetSearchdao.getCreatUnit();
    }
    public List<String> getUnitByOrgName(String orgName) {
        return innovateBudgetSearchdao.getCreatUnitByOrgName(orgName);
    }

    /**
     * 通过单位名称查询单位编码
     * @param code
     * @return
     */
    public List<String> getCreatUnitCode(String code) {
        return innovateBudgetSearchdao.getCreatUnitCode(code);
    }





    public List<Map<String,Object>> getCreatUnitSuPid(String id) {
        return innovateBudgetSearchdao.getCreatUnitSuPid(id);
    }


    public Integer getPushToPmsFailByProcessId(Long  processId) throws ServiceException {
        WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByProcessId(processId);
        if (webServiceLog==null){
            webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByPatentProcessId(processId);
        }
        if (webServiceLog!=null){
            //新版本(数组格式)
            String dataPMs = webServiceLog.getRequest();
            String paramNews=dataPMs;
            List<String> listParams=new ArrayList<String>();
            if (!"1".equals(webServiceLog.getVersion())){
                listParams.add(dataPMs);
                Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
                HashMap<String, Object> param = new HashMap<String, Object>();
                param.put("params",listParams);
                 paramNews = gson.toJson(param);
            }


            String getWay = DemandUtil.getAppUrl("getWay.url");
            String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
            System.out.println("推送创新数据到PMS请求报文------->" + paramNews);
            //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
            String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews);

            net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
            if (!"".equals(json.toString())) {
                log.info("PMS返回报文：" + json);
            }
            webServiceLog.setCreateTime(new Date());
            webServiceLog.setRequest(dataPMs);
            webServiceLog.setRespose(json.toString());
            webServiceLog.setVersion("1");
            webServiceLogService.update(webServiceLog);
            return 1;//推送成功
        }else{
            return 2;//没有数据
        }
    }

    public  Map<String, String> callInterfaceByEsb(String callInfo, String sender, String servCode,
                                                         String joinedNode, String methodName, String nameSpace,
                                                         String targetEndPoint) throws ServiceException {
        // callInterfaceByEsb方法的返回值
        Map<String, String> resMap = new HashMap<String, String>();
        // 通过esb调用接口后的返回值
        String retMsg = null;
        // esb地址
        String url = targetEndPoint;
        log.info(url+"url");
        // 创建服务
        org.apache.axis.client.Service service = new org.apache.axis.client.Service();
        // 创建调用句柄
        Call call;
        log.info(methodName+"地址+++++++++2222++++++++++++++++++++++");
        if (StringUtils.isNotEmpty(methodName)&&methodName.contains("?")){
            int index = methodName.indexOf("?");
            methodName=methodName.substring(0,index);
        }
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
                log.info(methodName+"地址++++++++++34444+++++++++++++++++++++");
                retMsg = (String) call.invoke(new Object[]{callInfo});
                log.info("retmsg"+retMsg);
            } catch (AxisFault e) {
                e.printStackTrace();
                log.info("报错"+e);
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

    /**
     * 推送PMS点击事件
     * @param processId
     * @return
     * @throws ServiceException
     */
    public Integer pushToPmsFailByProcessIdClick(Long  processId) throws ServiceException {

        WebServiceLog webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByProcessId(processId);
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processId);
        if (webServiceLog == null) {
            webServiceLog = innovateBudgetSearchdao.getPushToPmsFailByPatentProcessId(processId);
        }
        Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
        if (webServiceLog != null) {

            List<Map<String, String>> listParams=new ArrayList<Map<String, String>>();
            String dataPMs = webServiceLog.getRequest();//推送的数据old
            String respose = webServiceLog.getRespose();
            Map<String, String> map = new HashMap<String, String>();
            if (!"1".equals(webServiceLog.getVersion())){
                Map<String, String> codeMapParams = new Gson().fromJson(dataPMs, new TypeToken<HashMap<String, String>>() {
                }.getType());
                map=codeMapParams;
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
                listParams = params;
            }
            if (listParams.size()>0){
                map=listParams.get(0);
            }

            String actionTypeOld = (String) map.get("actionType");//已经推送的原始数据
            if ("UPDATE".equals(actionTypeOld)) {
                actionTypeOld="UPD";
            }
            ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
            String request_id = (String) map.get("requestId");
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
                    if ("00".equals(busiCode)) {
                        if("ADD".equals(actionTypeOld)){
                            actionTypeOld="UPD";
                        }
                            List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                            for (Map<String, Object> dataList : List) {
                                String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                                BigDecimal direct_input_cost = (BigDecimal) dataList.get("DIRECT_INPUT_COST");
                                String remark = (String) dataList.get("REMARK");
                                String projectname = (String) dataList.get("PROJECTNAME");
                                String insertreserve = (String) dataList.get("INSERTRESERVE");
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
                                sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                                sendPmsRequestParam.setUesdInvest(used_invest);
                                sendPmsRequestParam.setRemainInvest(remaininvest);
                                sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                                sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                                sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                                sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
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
                                if ("02".equals(expendtype)){
                                    actionTypeOld="DEL";
                                }
                                sendPmsRequestParam.setPrimaryType(expendtype);
                                sendPmsRequestParam.setResearchType(StringUtils.isEmpty(projectform)? "04" : projectform);
                                if (StringUtils.isNotEmpty(researchanddeunit)) {
                                    sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                                    List<String> creatUnitCode = this.getCreatUnitCode(value);
                                    if (creatUnitCode.size() > 0) {
                                        for (int i = 0; i < creatUnitCode.size(); i++) {
                                            if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                                                sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                                                break;
                                            }
                                        }
                                    }
                                }
                                sendPmsRequestParam.setActionType(actionTypeOld);
                                sendPmsRequestParam.setSubjectNumber(key_);
                                sendPmsRequestParam.setTotalInvest(total_invest);
                                sendPmsRequestParam.setLaborCost(labor_cost);
                                sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                                sendPmsRequestParam.setDevelopmentCost(development_cost);
                                sendPmsRequestParam.setOtherCost(other_cost);
                                sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
                                //主要内容
                                sendPmsRequestParam.setConstructionContent(projectcondition);
                                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                                if (innovateSiteList.size()>0){
                                    for (InnovateSite innovateSite : innovateSiteList) {
                                        SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                                        BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                                        sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                                        if (innovateSite.getRequestId()==null){
                                            String requestId = createRequestId(processId);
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
                                        String requestIdNew = createRequestId(processId);
                                        innovativeInfo.setRequestId(requestIdNew);
                                        sendPmsRequestParam.setRequestId(requestIdNew);
                                        innovateBudgetInfoService.update(innovativeInfo);
                                    }
                                    paramNewArrayList.add(sendPmsRequestParam);
                                }
                            }
                    }else {
                        //01情况,重复推送,证明已经推送过了
                        List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);

                        for (Map<String, Object> dataList : List) {
                            String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                            BigDecimal direct_input_cost = (BigDecimal) dataList.get("DIRECT_INPUT_COST");
                            String remark = (String) dataList.get("REMARK");
                            String projectname = (String) dataList.get("PROJECTNAME");
                            String insertreserve = (String) dataList.get("INSERTRESERVE");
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
                            sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                            sendPmsRequestParam.setUesdInvest(used_invest);
                            sendPmsRequestParam.setRemainInvest(remaininvest);
                            sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                            sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                            sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                            sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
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
                            if ("02".equals(expendtype)){
                                actionTypeOld="DEL";
                            }else {
                                actionTypeOld="UPD";
                            }
                            sendPmsRequestParam.setPrimaryType(expendtype);
                            sendPmsRequestParam.setResearchType(StringUtils.isEmpty(projectform)? "04" : projectform);
                            if (StringUtils.isNotEmpty(researchanddeunit)) {
                                sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                                List<String> creatUnitCode = this.getCreatUnitCode(value);
                                if (creatUnitCode.size() > 0) {
                                    for (int i = 0; i < creatUnitCode.size(); i++) {
                                        if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                                            sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                                            break;
                                        }
                                    }
                                }
                            }
                            sendPmsRequestParam.setActionType(actionTypeOld);
                            sendPmsRequestParam.setSubjectNumber(key_);
                            sendPmsRequestParam.setTotalInvest(total_invest);
                            sendPmsRequestParam.setLaborCost(labor_cost);
                            sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                            sendPmsRequestParam.setDevelopmentCost(development_cost);
                            sendPmsRequestParam.setOtherCost(other_cost);
                            sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
                            //主要内容
                            sendPmsRequestParam.setConstructionContent(projectcondition);
                            List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                            if (innovateSiteList.size()>0){
                                for (InnovateSite innovateSite : innovateSiteList) {
                                    SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                                    BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                                    sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                                    if (innovateSite.getRequestId()==null){
                                        String requestId = createRequestId(processId);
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
                                    String requestIdNew = createRequestId(processId);
                                    innovativeInfo.setRequestId(requestIdNew);
                                    sendPmsRequestParam.setRequestId(requestIdNew);
                                    innovateBudgetInfoService.update(innovativeInfo);
                                }
                                paramNewArrayList.add(sendPmsRequestParam);
                            }
                        }
                    }
                    }else {
                    //999的情况
                        List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                    for (Map<String, Object> dataList : List) {
                            String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                            BigDecimal direct_input_cost = (BigDecimal) dataList.get("DIRECT_INPUT_COST");
                            String remark = (String) dataList.get("REMARK");
                            String projectname = (String) dataList.get("PROJECTNAME");
                            String insertreserve = (String) dataList.get("INSERTRESERVE");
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
                            sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                            sendPmsRequestParam.setUesdInvest(used_invest);
                            sendPmsRequestParam.setRemainInvest(remaininvest);
                            sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                            sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                            sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                            sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
                            //使用新规则,没有给PMS推送的数据
                            if (request_id.contains("GLCX") && "ADD".equals(actionTypeOld)) {
                                // 替换"GLCX"为"CHNTZCP"
                                String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                                // 截取前面12位
                                String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                                request_id=truncatedRequestId+""+processId;
                            }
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
                            if (StringUtils.isNotEmpty(researchanddeunit)) {
                                sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                                List<String> creatUnitCode = this.getCreatUnitCode(value);
                                if (creatUnitCode.size() > 0) {
                                    for (int i = 0; i < creatUnitCode.size(); i++) {
                                        if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                                            sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                                            break;
                                        }
                                    }
                                }
                            }
                            if ("02".equals(expendtype)){
                                actionTypeOld="DEL";
                            }else {
                                actionTypeOld="UPD";
                            }
                            sendPmsRequestParam.setActionType(actionTypeOld);
                            sendPmsRequestParam.setSubjectNumber(key_);
                            sendPmsRequestParam.setTotalInvest(total_invest);
                            sendPmsRequestParam.setLaborCost(labor_cost);
                            sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                            sendPmsRequestParam.setDevelopmentCost(development_cost);
                            sendPmsRequestParam.setOtherCost(other_cost);
                            sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
                            //主要内容
                            sendPmsRequestParam.setConstructionContent(projectcondition);
                            List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                            if (innovateSiteList.size()>0){
                                for (InnovateSite innovateSite : innovateSiteList) {
                                    SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                                    BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                                    sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                                    if (innovateSite.getRequestId()==null){
                                        String requestId = createRequestId(processId);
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
                                    String requestIdNew = createRequestId(processId);
                                    innovativeInfo.setRequestId(requestIdNew);
                                    sendPmsRequestParam.setRequestId(requestIdNew);
                                    innovateBudgetInfoService.update(innovativeInfo);
                                }
                                paramNewArrayList.add(sendPmsRequestParam);
                            }
                    }
                }
            }else {
                //推送失败的
                List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
                for (Map<String, Object> dataList : List) {
                    String researchanddeunit = (String) dataList.get("RESEARCHANDDEUNIT");
                    BigDecimal direct_input_cost = (BigDecimal) dataList.get("DIRECT_INPUT_COST");
                    String remark = (String) dataList.get("REMARK");
                    String projectname = (String) dataList.get("PROJECTNAME");
                    String insertreserve = (String) dataList.get("INSERTRESERVE");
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
                    sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                    sendPmsRequestParam.setUesdInvest(used_invest);
                    sendPmsRequestParam.setRemainInvest(remaininvest);
                    sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                    sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                    sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                    sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
                    //使用新规则,没有给PMS推送的数据
                    if (request_id.contains("GLCX") && "ADD".equals(actionTypeOld)) {
                        // 替换"GLCX"为"CHNTZCP"
                        String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                        // 截取前面12位
                        String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                        request_id = truncatedRequestId + "" + processId;
                    }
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
                    sendPmsRequestParam.setResearchType(StringUtils.isEmpty(projectform)? "04" : projectform);
                    if (StringUtils.isNotEmpty(researchanddeunit)) {
                        sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                        List<String> creatUnitCode = this.getCreatUnitCode(value);
                        if (creatUnitCode.size() > 0) {
                            for (int i = 0; i < creatUnitCode.size(); i++) {
                                if (creatUnitCode.get(i).length() == 6 && creatUnitCode.get(i).startsWith("1", creatUnitCode.get(i).length() - 1)) {
                                    sendPmsRequestParam.setCreateUnit(creatUnitCode.get(i));
                                    break;
                                }
                            }
                        }
                    }
                    if ("02".equals(expendtype)){
                        actionTypeOld="DEL";
                    }else {
                        actionTypeOld="UPD";
                    }
                    sendPmsRequestParam.setActionType(actionTypeOld);
                    sendPmsRequestParam.setSubjectNumber(key_);
                    sendPmsRequestParam.setTotalInvest(total_invest);
                    sendPmsRequestParam.setLaborCost(labor_cost);
                    sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                    sendPmsRequestParam.setDevelopmentCost(development_cost);
                    sendPmsRequestParam.setOtherCost(other_cost);
                    sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
                    //主要内容
                    sendPmsRequestParam.setConstructionContent(projectcondition);
                    List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processId, "1");
                    if (innovateSiteList.size()>0){
                        for (InnovateSite innovateSite : innovateSiteList) {
                            SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                            BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                            sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                            if (innovateSite.getRequestId()==null){
                                String requestId = createRequestId(processId);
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
                            String requestIdNew = createRequestId(processId);
                            innovativeInfo.setRequestId(requestIdNew);
                            sendPmsRequestParam.setRequestId(requestIdNew);
                            innovateBudgetInfoService.update(innovativeInfo);
                        }
                        paramNewArrayList.add(sendPmsRequestParam);
                    }
                }
                }


            String getWay = DemandUtil.getAppUrl("getWay.url");
            String pmsUrl = DemandUtil.getAppUrl("pushDataPms.url");
            HashMap<String, Object> param = new HashMap<String, Object>();
            param.put("params",paramNewArrayList);
            String paramNews = gson.toJson(param);
            System.out.println("推送创新数据到PMS请求报文------->" + paramNews);
            //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
            String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews);

            net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
            if (!"".equals(json.toString())) {
                log.info("PMS返回报文：" + json);
            }
            WebServiceLog webServiceLogNew= new WebServiceLog(processId, paramNews, response.toString(), 10,"1");
            webServiceLogNew.setCreateTime(new Date());
            webServiceLogService.save(webServiceLogNew);
            if (!"".equals(json.toString()) && json.toString().contains("busiCode")) {
                String returnCodeNew = (String) json.get("returnCode");
                String busiCodeNew= (String) json.get("busiCode");
                if ("000".equals(returnCodeNew) && "00".equals(busiCodeNew)) {
                    //推送成功
                    return 1;
                } else {
                    //推送失败
                    return 2;
                }
            } else {
                //推送失败
                return 2;
            }

        } else {
            //查询数据
            List<Map<String, Object>> List = innovateBudgetInfoService.getSendPmsDataNew(processId);
            if (List != null) {
                for (Map<String, Object> dataList : List) {
                    boolean flag = true;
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
                    sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                    sendPmsRequestParam.setUesdInvest(used_invest);
                    sendPmsRequestParam.setRemainInvest(remaininvest);
                    sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                    sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                    sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                    sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
                    //使用新规则,没有给PMS推送的数据
                    if (request_id.contains("GLCX")) {
                        // 替换"GLCX"为"CHNTZCP"
                        String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                        // 截取前面12位
                        String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                        request_id=truncatedRequestId+""+processId;
                    }
                    sendPmsRequestParam.setActionType("ADD");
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
                    sendPmsRequestParam.setResearchType(StringUtils.isEmpty(projectform)?"04":projectform);
                    if("02".equals(expendtype)){
                        //管理类型,不推送
                        return 3;
                    }
                    if (StringUtils.isNotEmpty(researchanddeunit)) {
                        sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                        List<String> creatUnitCode = this.getCreatUnitCode(value);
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
                    sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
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
                                String requestId = createRequestId(processId);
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
                            String requestIdNew = createRequestId(processId);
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
                    System.out.println("推送创新数据到PMS请求报文------->" + paramNews);
                    //Map<String, String> responseMap = callInterfaceByEsb(json, sender, servCode, joinedNode, methodName, nameSpace, esbUrl);
                    String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews);

                    net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                    if (!"".equals(json.toString())) {
                        log.info("PMS返回报文：" + json);
                    }
                    WebServiceLog webServiceLogNew= new WebServiceLog(processId, paramNews.toString(), response.toString(), 10,"1");
                    webServiceLogService.save(webServiceLogNew);
                    log.info("给pms推送日志结束--------------------------------------------------");
                    if (!"".equals(json.toString()) && json.toString().contains("busiCode")) {
                        String returnCode = (String) json.get("returnCode");
                        String busiCode = (String) json.get("busiCode");
                        if ("000".equals(returnCode) && "00".equals(busiCode)) {
                            //推送成功
                            return 1;
                        } else {
                            //推送失败
                            return 2;
                        }
                    } else {
                        //推送失败
                        return 2;
                    }
                }
                return 1;
            } else {
                List<Map<String, Object>> ListOld = innovateBudgetInfoService.getSendPmsDataNew(processId);
                for (Map<String, Object> dataList : ListOld) {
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
                    
                    if("02".equals(expendtype)){
                        //管理类型,不推送
                        return 2;
                    }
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
                    sendPmsRequestParam.setCurrentInvest(fieldsumbudget);
                    sendPmsRequestParam.setUesdInvest(used_invest);
                    sendPmsRequestParam.setRemainInvest(remaininvest);
                    sendPmsRequestParam.setDevelopmentCostK(developmentCostCapitalAll);
                    sendPmsRequestParam.setDevelopmentCostC(developmentCostAll);
                    sendPmsRequestParam.setDirectInputCostK(directInputCostCapitalAll);
                    sendPmsRequestParam.setDirectInputCostC(directInputCostAll);
                    //使用新规则,没有给PMS推送的数据
                    if (request_id.contains("GLCX")) {
                        // 替换"GLCX"为"CHNTZCP"
                        String replacedRequestId = request_id.replaceFirst("GLCX", "CHNTZCP");

                        // 截取前面12位
                        String truncatedRequestId = replacedRequestId.substring(0, Math.min(replacedRequestId.length(), 15));
                        request_id=truncatedRequestId+""+processId;
                    }
                    sendPmsRequestParam.setActionType("ADD");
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
                    if (StringUtils.isNotEmpty(researchanddeunit)) {
                        sendPmsRequestParam.setCreateUnit(researchanddeunit);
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
                        List<String> creatUnitCode = this.getCreatUnitCode(value);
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
                    sendPmsRequestParam.setRemarks(remark==null ? "" : remark);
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
                                String requestId = createRequestId(processId);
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
                            String requestIdNew = createRequestId(processId);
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
                    WebServiceLog webServiceLogNew= new WebServiceLog(processId, paramNews.toString(), response.toString(), 10,"1");
                    webServiceLogService.save(webServiceLogNew);
                    log.info("给pms推送日志结束--------------------------------------------------");
                    if (!"".equals(json.toString()) && json.toString().contains("busiCode")) {
                        String returnCode = (String) json.get("returnCode");
                        String busiCode = (String) json.get("busiCode");
                        if ("000".equals(returnCode) && "00".equals(busiCode)) {
                            //推送成功
                            return 1;
                        } else {
                            //推送失败
                            return 2;
                        }
                    } else {
                        //推送失败
                        return 2;
                    }
                }
                return 1;
            }
        }
    }

    public List<String> getFlowNodeValueList(Long pid) {
        return innovateBudgetSearchdao.getFlowNodeValueList(pid);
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
