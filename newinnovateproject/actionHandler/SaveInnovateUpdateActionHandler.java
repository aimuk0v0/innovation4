package com.ultra.uflow.extend.innovatev4.newinnovateproject.actionHandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.demandFlow.actionhandler.DemandInfoZyHandler;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateGroupmemberInfoService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateUpdateDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.sync.NewSendSTIProjectBudgetData;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import com.ultra.uflow.util.DemandUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新项目变更流程入库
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
public class SaveInnovateUpdateActionHandler implements ActionHandler {
    private static final String DEPT_LEADER = "部门领导审批";
    private static final long serialVersionUID = 4207071446365527983L;
    protected static Logger logger = Logger.getLogger(DemandInfoZyHandler.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = (InnovateBudgetInfoService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateBudgetInfoService");
    private final InnovateUpdateService innovateUpdateService = (InnovateUpdateService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");
    private final InnovateSiteService innovateSiteService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    private final InnovateUpdateFileService innovateUpdateFileService = (InnovateUpdateFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateUpdateFileService");
    private ExecutionContext executionContext;
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    private static final Logger log = Logger.getLogger(SaveInnovateUpdateActionHandler.class);
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);



    @Override
    public void execute(ExecutionContext executionContext) throws Exception {

        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        HashMap<String, Object> data = formDataService.getProcessData(processInfo.getId());
        String cxProcessId = (String) formDataService.getProcessFieldValue(processInfo.getId(), "cxProcessId");
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId));
        String expendType = (String) data.get("expendType");

        //给PMS推送冻结
        if (!"02".equals(expendType)) {
            log.info("给pms推送日志开始444-----------------------------------------");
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
                sendPmsRequestParam.setActionType("FRZ");
                sendPmsRequestParam.setSubjectNumber(key_);
                sendPmsRequestParam.setTotalInvest(total_invest);
                sendPmsRequestParam.setLaborCost(labor_cost);
                sendPmsRequestParam.setDirectInputCost(direct_input_cost);
                sendPmsRequestParam.setDevelopmentCost(development_cost);
                sendPmsRequestParam.setOtherCost(other_cost);
                sendPmsRequestParam.setRemarks(remark);
                //主要内容
                sendPmsRequestParam.setConstructionContent(projectcondition);

                //所有的站址,包含删除的都推送冻结
                List<InnovateSite> innovateSiteList = innovateSiteService.getDataByProcessId(processInfo.getId(), "");
                ArrayList<SendPmsRequestParamNew> paramNewArrayList = new ArrayList<SendPmsRequestParamNew>();
                if (innovateSiteList.size()>0){
                    //有站址
                    for (InnovateSite innovateSite : innovateSiteList) {
                        SendPmsRequestParamNew sendPmsRequestParamNew = new SendPmsRequestParamNew();
                        BeanUtils.copyProperties(sendPmsRequestParam, sendPmsRequestParamNew);
                        if (innovateSite.getRequestId()==null){
                            //如果需求单号为空,不需求冻结
                            continue;
                        }else{
                            sendPmsRequestParamNew.setSiteId(innovateSite.getSiteNumber());
                            sendPmsRequestParamNew.setRequestId(innovateSite.getRequestId());
                            paramNewArrayList.add(sendPmsRequestParamNew);
                        }
                    }
                }else {
                    //没有站址,创新需求编码不为空
                    if (innovativeInfo.getRequestId()!=null ){
                        if ( innovativeInfo.getRequestId()!=null){
                            sendPmsRequestParam.setRequestId(innovativeInfo.getRequestId());
                        }else {
                            String requestId = createRequestId(processInfo.getId());
                            innovativeInfo.setRequestId(requestId);
                            innovateBudgetInfoService.save(innovativeInfo);
                            sendPmsRequestParam.setRequestId(requestId);
                        }

                    }else {
                        //没有站址,创新需求编码为空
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
                String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, paramNews.toString());

                net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(response);
                if (!"".equals(json.toString())) {
                    log.info("PMS返回报文：" + json);
                }
                //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态 10:预算数据推送给pms
                WebServiceLog webServiceLog = new WebServiceLog(processInfo.getId(), paramNews.toString(), json.toString(), 20,"1");
                webServiceLog.setCreateTime(new Date());
                webServiceLogService.save(webServiceLog);
                log.info("给pms推送日志结束--------------------------------------------------");
            }
        }



        String taskName = processInfo.getTaskName();
        //创新项目

        //变更流程
        InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(processInfo.getId());

        InnovateUpdate innovationUpdate = null;
        //修改变更流程编号,当前流程添加标题
        String title = innovativeInfo.getProjectname() + "-变更";

        String num = "1";

        //修改标题
        String keyNew=null;
        if ("变更申请".equals(taskName)){
            //已经有了编号,如果修改了创新项目,需要重新编号,如果没有修改创新项目,不需要修改编号
            if (!innovateUpdateServiceData.getCxProcessId().equals(innovativeInfo.getProcessId())){
                List<InnovateUpdate> innovateUpdateList = innovateUpdateService.getInnovateUpdate(Long.valueOf(cxProcessId));
                if (innovateUpdateList.size()>0){
                    ProcessInfo processInfoBGSq = processService.get(innovateUpdateList.get(0).getProcessId());
                    if(processInfoBGSq!=null ){
                        String key = processInfoBGSq.getKey();
                        String result = key.substring(key.lastIndexOf('-') + 1);
                        num = (Long.valueOf(result) + 1) + "";

                         keyNew = "BG-" + innovativeInfo.getKey() + "-" + num;
                    }
                }else {
                    keyNew = "BG-" + innovativeInfo.getKey() + "-1";
                }
            }else {
                keyNew=processInfo.getKey();
            }


        }else {
            //发起环节
            //创新已有最新的变更流程
            List<InnovateUpdate> innovateUpdateList = innovateUpdateService.getInnovateUpdate(Long.valueOf(cxProcessId));
            if (innovateUpdateList.size()>0){
                //在之前已经发起了变更流程
                ProcessInfo processInfoBGSq = processService.get(innovateUpdateList.get(0).getProcessId());
                if(processInfoBGSq!=null ){
                    String key = processInfoBGSq.getKey();
                    String result = key.substring(key.lastIndexOf('-') + 1);
                    num = (Long.valueOf(result) + 1) + "";

                    keyNew = "BG-" + innovativeInfo.getKey() + "-" + num;
                }
            }else {
                keyNew = "BG-" + innovativeInfo.getKey() + "-1";
            }
            //附件进行修改
            List<InnovationUpdateFile> attachByUpdateList = innovateUpdateFileService.getAttachByUpdateList(cxProcessId,processInfo.getId());
            if (attachByUpdateList != null) {
                for (InnovationUpdateFile innovationUpdateFile : attachByUpdateList) {
                    innovationUpdateFile.setProcessId(processInfo.getId());
                    innovationUpdateFile.setStatus("2");
                }
                innovateUpdateFileService.batchUpdate(attachByUpdateList);
            }
        }


        processInfo.setKey(keyNew);
        processInfo.setTitle(title);
        processService.update(processInfo);


        //保存变更业务表
        innovationUpdate = innovateUpdateServiceData;
        innovationUpdate.setCreateTime(new Date());
        innovationUpdate.setCxProcessId(Long.valueOf(cxProcessId));
        innovationUpdate.setProcessId(processInfo.getId());
        innovationUpdate.setProjectStatus("1");
        innovateUpdateService.save(innovationUpdate);

        //为了让页面回显组件
        formDataService.setProcessFieldValue(processInfo.getId(), "cxInnovateMessage", "1");
        formDataService.setProcessFieldValue(processInfo.getId(), "innovateFile", "1");
        formDataService.setProcessFieldValue(processInfo.getId(), "sonProblem", "1");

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
