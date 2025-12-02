package com.ultra.uflow.extend.innovatev4.innovateproject.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.WebServiceLogService;
import com.ultra.uflow.extend.innovate.unifiedauthentication.util.ThreeDESUuidUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.constant.OrgInnovateConstant;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetSearchdao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.service.GetPersonMessageService;
import com.ultra.uflow.extend.towerPortal.dao.SecretDao;
import com.ultra.uflow.extend.towerPortal.model.Secret;
import com.ultra.uflow.util.DemandUtil;
import org.apache.axis.AxisFault;
import org.apache.axis.Message;
import org.apache.axis.MessageContext;
import org.apache.axis.client.Call;
import org.apache.axis.message.SOAPHeaderElement;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.xml.namespace.QName;
import javax.xml.rpc.ServiceException;
import javax.xml.soap.SOAPElement;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.InetAddress;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.*;

/***
 * <p>
 * Description: 公共库查询接口
 * </p>
 *
 * @author LiuSL
 *

 * <p>
 * History:
 *
 * Date                     Author            Description
 * ---------------------------------------------------------------------------------
 * 年月日         liuSL        4.1         To create
 * </p>
 *
 * @since
 * @see
 */
@Service
@Transactional
public class PublicLibraryInterfaceService extends BaseService<Serializable> {
    private final static Log log = LogFactory.getLog(PublicLibraryInterfaceService.class);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    SimpleDateFormat sdfOther = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
    @Autowired
    private WebServiceLogService webServiceLogService;
    @Autowired
    private GetPersonMessageService getPersonMessageService;
    @Autowired
    private SecretDao secretDao;


    /**
     * <p>
     * Description: 公共库查询站址接口
     * </p>
     *
     */
    public String queryStationByCodeDistrict(String code, String unit){
        //{
        //	"DATA": {
        //        "ENUM": "1002",
        //        "SERVCODE": "queryStationInfo",
        //        "MSG_ID": "1002.201812310002003386786124",
        //         系统标识4位 + “.” + 日期14位（年月日时分秒） + 10位序号
        //        "TIME":"2019/07/09 13:59:23",
        //		"CODE": "510107908000000126",
        //		"CHINA_NAME": "骆驼搬运对面"
        //		"TYPE_ID": "01",
        //		"BUSINESS_TYPE": "01",
        //		"BUSINESS_SUBCLASS": "02",
        //		"DISTRICT_ID": "625100"
        //	}
        //}
        JSONObject jsonObject = new JSONObject();
        JSONObject param = new JSONObject();
        jsonObject.put("ENUM","30.3012");
        //  String syscode = DemandUtil.getAppUrl("weaver.sysCode");//异构系统标识
        jsonObject.put("SERVCODE","queryStationByCodeDistrict");

        //消息ID
        StringBuffer msgId = new StringBuffer();
        msgId.append("30.3012.");
        Date date = new Date();
        String formattedDate = sdf.format(date);
        //十位时间
        msgId.append(formattedDate);
        //十位序号
        String randomNumber = generateSecureUniqueRandomNumber();
        msgId.append(randomNumber);
        jsonObject.put("MSG_ID",msgId.toString());
        jsonObject.put("TYPE_ID","");
        jsonObject.put("BUSINESS_TYPE","");
        jsonObject.put("BUSINESS_SUBCLASS","");
        //请求时间
        jsonObject.put("TIME",sdfOther.format(new Date()));
        //站址编码
        jsonObject.put("CODE",code);
        //所属组织
        jsonObject.put("DISTRICT_ID",unit);
        param.put("DATA",jsonObject);

        // PMS的地址
        //String getWay = "http://10.180.22.22:8097";
        //String pmsUrl = "/CHINATOWER-PDSS-STATION-QUERY/queryStationByCodeDistrict";
        String getWay = DemandUtil.getAppUrl("getWay.url");
        String pmsUrl = DemandUtil.getAppUrl("pushPublic.url");

        // 拼接请求公共库的参数
        log.info("推送创新数据到公共库请求报文==================" + param.toJSONString());
        String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, param.toJSONString());
        WebServiceLog webServiceLog = new WebServiceLog(0, param.toJSONString(), response.toString(), 15);
        webServiceLog.setCreateTime(new Date());
        webServiceLogService.save(webServiceLog);
        return response;
    }

    /**
     * <p>
     * Description: 研发预算需求单领单立项情况问询接口
     * </p>
     *
     */
    public String getProjectAcceptanceStatus(String requestId){
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put("requestId",requestId);

        // PMS的地址
        //String getWay = "http://10.180.22.22:8097";
        //String pmsUrl = "/CHNTPMS-DESIGN/getProjectAcceptanceStatus";
        String getWay = DemandUtil.getAppUrl("getWay.url");
        String pmsUrl = DemandUtil.getAppUrl("pmsQuery.url");
        log.info("推送创新数据到PMS查询请求报文==================" + param.toString());
        String response = this.httpUpdateGatewayPost(getWay+pmsUrl, param);
        WebServiceLog webServiceLog = new WebServiceLog(0, param.toString(), response.toString(), 16);
        webServiceLog.setCreateTime(new Date());
        webServiceLogService.save(webServiceLog);
        return response;
    }

    public String getProjectAcceptanceStatus1111(){
        HashMap<String, Object> param = new HashMap<String, Object>();
        param.put("appId","CHNTZCP");
        param.put("appSecret","E7AFF92C4A9E36CD");
        param.put("appSecretOld","6AE6334763CD1F40");
        param.put("updateTime","2021-01-15 17:51:45");

        // PMS的地址
        String getWay = "http://10.190.26.191:8097/";
        String pmsUrl = "CHNTCXGL-API/ReceiveProjectCost";
        //String getWay = DemandUtil.getAppUrl("getWay.url");
        //String pmsUrl = DemandUtil.getAppUrl("pmsQuery.url");
        log.info("推送创新数据到PMS查询请求报文==================" + param.toString());
        String response = getPersonMessageService.httpUpdateGatewayPost(getWay+pmsUrl, param.toString());
        WebServiceLog webServiceLog = new WebServiceLog(0, param.toString(), response.toString(), 16);
        webServiceLog.setCreateTime(new Date());
        webServiceLogService.save(webServiceLog);
        return response;
    }





    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public static String generateSecureUniqueRandomNumber() {
        List<Integer> digits = new ArrayList<Integer>();
        for (int i = 0; i < 10; i++) {
            digits.add(i);
        }

        SecureRandom secureRandom = new SecureRandom();
        Collections.shuffle(digits, secureRandom);

        // 确保第一位不是 0
        if (digits.get(0) == 0) {
            int swapIndex = secureRandom.nextInt(9) + 1;
            Collections.swap(digits, 0, swapIndex);
        }

        StringBuilder sb = new StringBuilder();
        for (int digit : digits) {
            sb.append(digit);
        }

        return sb.toString();
    }

    public String httpUpdateGatewayPost(String url, HashMap<String,Object> param) {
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
            //获取最新的密钥信息
            Secret secret = secretDao.getNewestSecret();
            //密钥
            String key = secret.getToken();
            String APPUUID = UUID.randomUUID().toString();
            String applyuuidcrpt = ThreeDESUuidUtil.encode(APPUUID, key);
            String ACCESSIPADDR = InetAddress.getLocalHost().getHostAddress();

            //系统编码
            String sysCode = DemandUtil.getAppUrl("weaver.sysCode");

            logger.info("-----------uuid加密key-------"+key);
            logger.info("ACCESSIPADDR:{}"+ACCESSIPADDR);
            logger.info("url:{}"+url);
            httpPost.addHeader("ACCESSIPADDR", ACCESSIPADDR);
            httpPost.addHeader("APPUUID", APPUUID);
            httpPost.addHeader("APPUUIDCRPT", applyuuidcrpt);
            httpPost.addHeader("APPID", sysCode);

            // 构建multipart/form-data请求体
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            for (Map.Entry<String, Object> entry : param.entrySet()) {
                builder.addTextBody(entry.getKey(), entry.getValue().toString(), ContentType.TEXT_PLAIN);
            }
            HttpEntity entity = builder.build();


            httpPost.setEntity(entity);

            response = client.execute(httpPost);
            //判断识别码200说明请求连接成功
            responseString = new StringBuffer();
            logger.info("returncode:{}"+response.getStatusLine().getStatusCode());
            if (response.getStatusLine().getStatusCode() == 200) {
                reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
                String inputLine;
                while ((inputLine = reader.readLine()) != null) {
                    responseString.append(inputLine);
                }
            }

            result = responseString.toString();

        } catch (Exception e) {
            logger.info("报错了--");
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
        logger.info("result:{}"+result);
        return result;
    }
}
