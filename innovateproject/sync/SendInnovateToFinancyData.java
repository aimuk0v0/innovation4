package com.ultra.uflow.extend.innovatev4.innovateproject.sync;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateThreeCommonService;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.BudgetSearchBudgetResponseParam;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.SendPmsRequestParam;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateChildInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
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
 * Description: 给财务推送数据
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
 * 2022年 12 月 5日   18:25         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@SuppressWarnings({"squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776"})
public class SendInnovateToFinancyData implements ActionHandler {
    private static final long serialVersionUID = -6773024193356350489L;
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final InnovateBudgetSearchdao innovateBudgetSearchdao = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchdao.class);
    private final InnovateChildInfoService innovateChildInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateChildInfoService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    private static final Logger log = Logger.getLogger(SendInnovateToFinancyData.class);

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        log.info("----------------------------给财务管理系统推送日志开始1-------------------------------------");
        //获取表单编号
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        Map<String, Object> map = new HashMap<String, Object>();//数据map集合
        Date create = processInfo.getCreate();//创建时间
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String Createtime = format.format(create);
        String SubjectCityNum = processInfo.getKey();//创新项目编码
        InnovateChildInfo childInfo = innovateChildInfoService.findInnovateInfoByProcessId(processInfo.getId());
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(childInfo.getPrimaryProcessId());
        String SubjectCityName = innovativeInfo.getProjectname();//创新项目名称
        String creator = processInfo.getCreator();//发起人
        String RegionalCode=null;//地域编码
        Staff staff = userCenterService.getStaff(creator);
        if (staff!=null){
            String province=staff.getProvince();
            if (StringUtils.isNotEmpty(province)){
                List<String> list = innovateBudgetInfoService.getRegionalCodeByProvince(province);
                if (list.size()>0){
                    RegionalCode=list.get(0);
                }
            }
        }
        map.put("SysCode","CX");
        map.put("RegionalCode",RegionalCode);
        map.put("SubjectCityNum",SubjectCityNum);
        map.put("SubjectCityName",SubjectCityName);
        map.put("Createtime",Createtime);
        String json = new Gson().toJson(map);
        String getWay = DemandUtil.getAppUrl("getWay.url");
        String ReveUrl = DemandUtil.getAppUrl("pushDataInnovateProInfoReve.url");
        //String jsonParam=JSON.toJSONString(map);//参数
        log.info("推送财务管理系统json数据"+json);
        String s = getPersonMessageService.httpUpdateGatewayPost(getWay+ReveUrl, json);
        log.info("给财务管理系统推送日志链接返回----------");
        log.info("财务管理系统返回的报文"+s);
        WebServiceLog webServiceLog=null;
        webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByProcessId(processInfo.getId());
        if (webServiceLog==null){
            webServiceLog = innovateBudgetSearchdao.getPushToFinaceFailByParentProcessId(processInfo.getId());
        }
        if (webServiceLog!=null) {
            webServiceLog.setCreateTime(new Date());
            webServiceLog.setRequest(json);
            webServiceLog.setRespose(s);
            webServiceLogService.update(webServiceLog);
        }else {
            //WebService接口日志   type --> 0:财务成本性预算同步发送、1:同步结项状态发送、2:财务成本性预算同步接收、3:通过站址编码获取站址资源、4:站址资源数据发送给PMS、5:获取站址编码项目状态、6：公共库同步信息至创新管理平台、7：同步已支付的订单信息、8：创新结题查询财务状态接口 9:预算同步
            //11: hr推送数据到创新平台   12:创新数据推送人力  13:创新数据推送财务
            webServiceLog = new WebServiceLog(processInfo.getId(),json , s, 13);
            webServiceLogService.save(webServiceLog);
        }

        log.info("----------------------------给财务管理系统推送日志结束1--------------------------------------");

    }


}
