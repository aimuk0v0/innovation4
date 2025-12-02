package com.ultra.uflow.extend.innovatev4.newinnovateproject.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.extend.innovate.unifiedauthentication.model.SsoTokenInfo;
import com.ultra.uflow.extend.innovate.unifiedauthentication.service.AuthenticationService;
import com.ultra.uflow.extend.innovate.unifiedauthentication.util.ThreeDESUuidUtil;
import com.ultra.uflow.extend.innovate.utils.PropertiesUtil;
import com.ultra.uflow.extend.innovatev4.newinnovateproject.controller.NewInnovateBudgetController;
import com.ultra.uflow.extend.towerPortal.dao.SecretDao;
import com.ultra.uflow.extend.towerPortal.model.Secret;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import com.ultra.uflow.util.HttpAPIUtils;
import com.ultra.uflow.util.ThreeDESUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * <p>
 * Description: 从4A获取人员信息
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
 * 2024年 05 月 23日   13:53         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional
public class GetPersonMessageService {
    static Logger logger = Logger.getLogger(GetPersonMessageService.class);
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AuthenticationService unifyAuthorityService;
    @Autowired
    private SecretDao secretDao;

    public Map<String, Object> getBwdaToken(String account, String queryPerson) throws Exception {
        Map<String, Object> result = new HashMap<String, Object>();
        Staff staff = userCenterService.getStaff(queryPerson);
        if (staff != null) {
            SsoTokenInfo ssoTokenInfo = new SsoTokenInfo();
            ssoTokenInfo.setSyscode(DemandUtil.getAppUrl("weaver.sysCode"));
            ssoTokenInfo.setLoginacct(account);
            ssoTokenInfo.setApplysyscode(DemandUtil.getAppUrl("weaver.sysCode"));
            ssoTokenInfo = unifyAuthorityService.createProwadaToken(ssoTokenInfo);
            if (ssoTokenInfo!=null){
                logger.info("获取到的token:"+ssoTokenInfo.getToken());
                Map<String, Object> map = new HashMap<String, Object>();
                // 应用标识，由4A统一分配
                map.put("SERVICEID", DemandUtil.getAppUrl("weaver.sysCode"));
                map.put("TOKEN", ssoTokenInfo.getToken());
                map.put("USERNAME", "");
                map.put("USERCODE", staff.getCode());
                map.put("MOBILE", "");
                map.put("EMAIL", "");
                map.put("STATUS", "0");
                map.put("ROLECODE", "");
                map.put("ORGCODE", "");
                map.put("CURRENTPAGE", "1");
                map.put("PAGESIZE", "200");

                JSONObject jsonObject = JSONObject.fromObject(map);
                logger.info("人员信息查询接口调用传入参数值（加密前）========" + jsonObject.toString());
                String encodeParam = ThreeDESUuidUtil.encode(jsonObject.toString(), "6#dPz>3F");
                // 请求参数
                Map<String, String> maps = new HashMap<String, String>();
                maps.put("args", encodeParam);
                // 请求地址
                String httpUrl = DemandUtil.getAppUrl("queryBwdaUsers.url");
                // 调用4A获取人员信息接口
                String users = HttpAPIUtils.sendHttpGet(httpUrl, maps);
                logger.info("人员信息查询接口调用返回值========" + users);
                JSONObject obj = JSONObject.fromObject(users);
                String data = obj.getString("data");
                JSONObject dataObj = JSONObject.fromObject(data);
                JSONArray arry = (JSONArray) dataObj.get("USERS");
                result.put("status","500");
                result.put("message","4A无人员信息");
                for (Object user : arry) {
                    JSONObject us = (JSONObject) user;
                    if (staff.getCode().equals(us.get("USERCODE"))){
                        result.put("USERCODE",us.get("USERCODE"));
                        result.put("USERNAME",us.get("USERNAME"));
                        result.put("EMAIL",us.get("EMAIL"));
                        String orgnamepath = us.get("ORGNAMEPATH")+"";
                        String path = orgnamepath.replace("-", ".");
                        result.put("ORGNAMEPATH", path);
                        result.put("MOBILE",us.get("MOBILE"));
                        result.put("status","200");
                        result.put("message","成功");
                        break;
                    }
                }
            }else {
                result.put("status","500");
                result.put("message","申请token失败");
            }

        }
        return result;
    }

    /**
     * post请求传输json参数
     * 通过网关鉴权访问微服务
     * @param url
     *            url地址
     *            参数
     * @return
     */
    public String httpUpdateGatewayPost(String url, String jsonObject) {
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

            httpPost.setEntity(new StringEntity(jsonObject, "utf-8"));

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



    public String httpUpdateGatewayPostRl(String url, String jsonObject) {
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
            httpPost.addHeader("Content-Type", "application/json");
            String token = PropertiesUtil.getExtendsValByKey("pushDataHrToken.url");
            httpPost.addHeader("Authorization", "Bearer " + token);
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

            httpPost.setEntity(new StringEntity(jsonObject, "utf-8"));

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
