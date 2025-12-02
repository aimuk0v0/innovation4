package com.ultra.uflow.extend.innovatev4.achievementBase.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchieveMessageFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardScoringExpertsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertExtCertService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import net.sf.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:成果附件
 * </p>
 *
 * @author lsl
 */
@SuppressWarnings({ "squid:S1192", "squid:S3776", "squid:S2293" })
@Controller
@RequestMapping("/achieveBaseFile.do")
public class AchieveBaseFileController {
    @Autowired
    private AchieveMessageFileService achieveMessageFileService;

    /**
     * 添加附件关联关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=addToContractFile")
    public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String pjExpertId = request.getParameter("pjExpertId");
        String fileName = request.getParameter("fileName");
        achieveMessageFileService.addToExtProcessAttach(fileId,pjExpertId,fileName);
    }

    /**
     * 通过专家id删除附件-新增取消按钮调用
     * @param id
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteFile")
    public void deleteFile(String id){
        achieveMessageFileService.deleteAwardFileByExpertId(id);
    }

    /**
     * 通过附件id删除附件关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteAwardFile")
    public void deleteAwardFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        achieveMessageFileService.deleteAwardFile(fileId);
    }

    //根据流程获得有效的附件
    @ResponseBody
    @RequestMapping(params = "method=getAttachList")
    public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
        String awardExpertId = request.getParameter("awardExpertId");
        List<Attach> attachList = achieveMessageFileService.getAttachByProcessInfo(awardExpertId);
        return attachList;
    }

}
