package com.ultra.uflow.extend.innovatev4.researchQuery.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.unifiedauthentication.model.SsoTokenInfo;
import com.ultra.uflow.extend.innovate.unifiedauthentication.service.AuthenticationService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * <p>
 * Description: 研发支出查询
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
 * 2023年 02 月 20日   10:32         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Controller
@RequestMapping(value = "innovate/researchQuery.do")
public class ResearchQueryController {
    protected static Logger logger = Logger.getLogger(ResearchQueryController.class);
    @Autowired
    private AuthenticationService unifyAuthorityService;

    @Autowired
    private UserCenterService userCenterService;
    public static final Properties PROP = new Properties();
    static {
        InputStream is = null;
        try {
            is = new FileInputStream(new File(Constants.PROPERTIES_PATH + "extends.properties"));
            PROP.load(is);
        } catch (IOException e) {
        }
        IOUtils.closeQuietly(is);
    }
    @ResponseBody
    @RequestMapping(params = "method=accountDetailsSSO")
    public Map<String,String> accountDetailsSSO(HttpServletRequest request, HttpServletResponse response) throws Exception {
        logger.info("进入系统+++++++++++++++++++++++++++++++++++");
        //被访问系统的编码(如申请本系统token，与申请系统编码一致)
        String syscode = request.getParameter("syscode");
        logger.info("syscode-----------------------"+syscode);
        //当前登录账号
        String loginacct = userCenterService.getCurrentStaffAccount();
        //申请系统编码
        String applysyscode = DemandUtil.getAppUrl("unifyAuthority.encrypt.serviceId");
        logger.info("applysyscode-----------------------"+applysyscode);
        //String applysyscode = "CHNTZCP";
        String action = DemandUtil.getAppUrl("unifyAuthority.encrypt.action");
        logger.info("action-----------------------"+action);
        //String action = "http://10.180.12.54:7001/uac_oa/ssoMidPost";
        SsoTokenInfo ssoTokenInfo = new SsoTokenInfo();
        ssoTokenInfo.setSyscode(syscode);
        ssoTokenInfo.setLoginacct(loginacct);
        ssoTokenInfo.setApplysyscode(applysyscode);
        logger.info("+++++++++++++++++++++"+ssoTokenInfo);
        ssoTokenInfo = unifyAuthorityService.createProwadaToken(ssoTokenInfo);
        logger.info("ssoTokenInfo-----------------------"+ssoTokenInfo);
        Map<String,String> resMap = new HashMap<String,String>();
        if(ssoTokenInfo != null){
            resMap.put("fromSyscode",ssoTokenInfo.getApplysyscode());
            resMap.put("token",ssoTokenInfo.getToken());
            resMap.put("acctId",ssoTokenInfo.getAcctid());
            resMap.put("appAcctId",ssoTokenInfo.getLoginacct());
            resMap.put("action",action);
            resMap.put("AccountDetailsUrl",DemandUtil.getAppUrl("accountDetails.url"));
            //resMap.put("AccountDetailsUrl","http://10.180.56.237:18181/ctb_thematic_web/newTowerSkip/fineReport?reportPath=inno/MKT_DTL_INNO_COST_PRJ_DAY.cpt&version=10");
        }
        return resMap;
    }
    @ResponseBody
    @RequestMapping(params = "method=projectInspectionSSO")
    public Map<String,String> projectInspectionSSO(HttpServletRequest request, HttpServletResponse response) throws Exception {
        //被访问系统的编码(如申请本系统token，与申请系统编码一致)

        String syscode = request.getParameter("syscode");
        //当前登录账号
        String loginacct = userCenterService.getCurrentStaffAccount();
        //申请系统编码
        String applysyscode = DemandUtil.getAppUrl("unifyAuthority.encrypt.serviceId");
        //String applysyscode = "CHNTZCP";
        String action = DemandUtil.getAppUrl("unifyAuthority.encrypt.action");
        //String action = "http://10.180.12.54:7001/uac_oa/ssoMidPost";

        SsoTokenInfo ssoTokenInfo = new SsoTokenInfo();
        ssoTokenInfo.setSyscode(syscode);
        ssoTokenInfo.setLoginacct(loginacct);
        ssoTokenInfo.setApplysyscode(applysyscode);
        ssoTokenInfo = unifyAuthorityService.createProwadaToken(ssoTokenInfo);

        Map<String,String> resMap = new HashMap<String,String>();
        if(ssoTokenInfo != null){
            resMap.put("fromSyscode",ssoTokenInfo.getApplysyscode());
            resMap.put("token",ssoTokenInfo.getToken());
            resMap.put("acctId",ssoTokenInfo.getAcctid());
            resMap.put("appAcctId",ssoTokenInfo.getLoginacct());
            resMap.put("action",action);
            resMap.put("ProjectInspection",DemandUtil.getAppUrl("projectInspection.url"));
            //resMap.put("ProjectInspection","http://10.180.56.237:18181/ctb_thematic_web/newTowerSkip/fineReport?reportPath=inno/MKT_DTL_INNO_INVE_PRJ_INSP_DAY.cpt&version=10");
        }
        return resMap;
    }
    @ResponseBody
    @RequestMapping(params = "method=receivingProjectMaterialsSSO")
    public Map<String,String> receivingProjectMaterialsSSO(HttpServletRequest request, HttpServletResponse response) throws Exception {
        //被访问系统的编码(如申请本系统token，与申请系统编码一致)
        String syscode = request.getParameter("syscode");
        //当前登录账号
        String loginacct = userCenterService.getCurrentStaffAccount();
        //申请系统编码
        String applysyscode = DemandUtil.getAppUrl("unifyAuthority.encrypt.serviceId");
        //String applysyscode = "CHNTZCP";

        String action = DemandUtil.getAppUrl("unifyAuthority.encrypt.action");
        //String action = "http://10.180.12.54:7001/uac_oa/ssoMidPost";

        SsoTokenInfo ssoTokenInfo = new SsoTokenInfo();
        ssoTokenInfo.setSyscode(syscode);
        ssoTokenInfo.setLoginacct(loginacct);
        ssoTokenInfo.setApplysyscode(applysyscode);
        ssoTokenInfo = unifyAuthorityService.createProwadaToken(ssoTokenInfo);

        Map<String,String> resMap = new HashMap<String,String>();
        if(ssoTokenInfo != null){
            resMap.put("fromSyscode",ssoTokenInfo.getApplysyscode());
            resMap.put("token",ssoTokenInfo.getToken());
            resMap.put("acctId",ssoTokenInfo.getAcctid());
            resMap.put("appAcctId",ssoTokenInfo.getLoginacct());
            resMap.put("action",action);
            resMap.put("ReceivingProjectMaterialsUrl",DemandUtil.getAppUrl("receivingProjectMaterials.url"));
            //resMap.put("ReceivingProjectMaterialsUrl","http://10.180.56.237:18181/ctb_thematic_web/newTowerSkip/fineReport?reportPath=inno/MKT_DTL_INNO_INVE_PRJ_CATE_DAY.cpt&version=10&isReport=true");
        }
        return resMap;
    }

}

