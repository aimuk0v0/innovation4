package com.ultra.uflow.extend.innovatev4.newinnovateproject.sync;

import com.adobe.agl.text.SimpleDateFormat;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.unifiedauthentication.util.ThreeDESUuidUtil;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.towerPortal.dao.SecretDao;
import com.ultra.uflow.extend.towerPortal.model.Secret;
import com.ultra.uflow.util.DemandUtil;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.log4j.Logger;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import webservices.ofs.weaver.com.cn.OfsTodoDataWebServiceImpl;

import javax.persistence.Transient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * <p>
 * Description: 推送数据-商合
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
 * 2025年 02 月 10日   18:25         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@SuppressWarnings({"squid:S1118", "squid:S1149", "squid:S00108", "squid:S1192", "squid:S1181", "squid:S3776"})
public class SendCooperationInnovateData implements ActionHandler {
    private static final long serialVersionUID = -6773024193356350489L;
    private final WebServiceLogService webServiceLogService = Constants.WEB_APPLICATION_CONTEXT.getBean(WebServiceLogService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final GetPersonMessageService getPersonMessageService = Constants.WEB_APPLICATION_CONTEXT.getBean(GetPersonMessageService.class);
    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private static final Logger log = Logger.getLogger(SendCooperationInnovateData.class);

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        //获取表单编号
        ProcessInfo processInfo = executionContext.getProcessInstance().getProcessInfo();
        log.info("推送商合数据开始................................................");
        JSONObject obj = new JSONObject();
        //网关地址
        String getWay = DemandUtil.getAppUrl("getWay.url");
        //商合地址
        String cooperation = DemandUtil.getAppUrl("Cooperation.url");
        String url = getWay+cooperation;
        log.info("----------推送商合数据url----------"+url);
        obj.put("workOrderNo",processInfo.getKey());
        obj.put("projectName",processInfo.getTitle());
        InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(processInfo.getId());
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
        log.info("----------推送商合数据参数:----------"+obj);
        String response = getPersonMessageService.httpUpdateGatewayPost(url, obj.toString());
        log.info("----------推送商合数据结果----------"+response);
        WebServiceLog webServiceLog = new WebServiceLog(processInfo.getId(), obj.toString(), String.valueOf(response), 14);
        webServiceLog.setCreateTime(new Date());
        webServiceLogService.save(webServiceLog);
        log.info("----------推送商合数据结束----------");
    }

    public static void main(String[] args) {
        String getWay = "http://10.180.22.22:8097/";
        //商合地址
        String cooperation = "CHNTOBP-MAIN-PURMAG/v1/innovate/project";
        String url=getWay+cooperation;
        String obj="{\n" +
                "  \"workOrderNo\": \"CX-ZZ-20250211-0-07137\",         \n" +
                "  \"projectName\": \"基于结构检测的拉线塔加固技术研究ces-20250206\",   \n" +
                "  \"researchUnitCode\": \"110001\",          \n" +
                "  \"researchUnitName\": \"北京市分公司\",     \n" +
                "  \"projectApprovalDate\": \"2025-02-07\", \n" +
                "  \"enterpType\": \"01\"                 \n" +
                "}";
        String response = httpUpdateGatewayPost(url, obj.toString());
        //log.info(response);
    }
    public static String httpUpdateGatewayPost(String url, String jsonObject) {
        String result = "";
        //创建一个http连接
        CloseableHttpClient client = HttpClients.createDefault();
        //结果返回response
        CloseableHttpResponse response = null;
        //请求流返回内容读取
        BufferedReader reader = null;
        //返回值格式化
        StringBuffer responseString = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.addHeader("Content-Type", "application/json");
            //获取最新的密钥信息
            Secret secret =null;
            //密钥
            String key = "A9e1c*!b";
            String APPUUID = UUID.randomUUID().toString();
            String applyuuidcrpt = ThreeDESUuidUtil.encode(APPUUID, key);
            String ACCESSIPADDR = InetAddress.getLocalHost().getHostAddress();

            //系统编码
            String sysCode ="CHNTZCP";

            log.info("-----------uuid加密key-------"+key);
            log.info("ACCESSIPADDR:{}"+ACCESSIPADDR);
            log.info("url:{}"+url);
            httpPost.addHeader("ACCESSIPADDR", ACCESSIPADDR);
            httpPost.addHeader("APPUUID", APPUUID);
            httpPost.addHeader("APPUUIDCRPT", applyuuidcrpt);
            httpPost.addHeader("APPID", sysCode);

            httpPost.setEntity(new StringEntity(jsonObject, "utf-8"));

            response = client.execute(httpPost);
            //判断识别码200说明请求连接成功
            responseString = new StringBuffer();
            log.info("returncode:{}"+response.getStatusLine().getStatusCode());
            if (response.getStatusLine().getStatusCode() == 200) {
                reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
                String inputLine;
                while ((inputLine = reader.readLine()) != null) {
                    responseString.append(inputLine);
                }
            }

            result = responseString.toString();

        } catch (Exception e) {
            log.info("报错了--");
            e.printStackTrace();
        } finally {
            if (client != null) {
                try {
                    client.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        log.info("result:{}"+result);
        return result;
    }
}
