package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovatev2.model.Expert;
import com.ultra.uflow.extend.innovatev2.model.ExpertExtendCertificate;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardScoringExpertsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertExtCertService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardsExpertService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import net.sf.json.JSONArray;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖专家对外接口
 * </p>
 *
 * @author lsl
 */
@SuppressWarnings({ "squid:S1192", "squid:S3776", "squid:S2293" })
@Controller
@RequestMapping("/awardExpert.do")
public class AwardExpertController {
    @Autowired
    private AwardsExpertService awardExpertService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardsExpertExtCertService awardsExpertExtCertService;
    @Autowired
    private AwardsExpertFileService awardsExpertFileService;
    @Autowired
    private ExpertGroupAssignService expertGroupAssignService;
    @Autowired
    private AwardScoringExpertsService awardScoringExpertsService;

    /**
     * 综合查询专家数据
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryExpert")
    public JSONObject queryExpertPj(HttpServletRequest request) throws NotLoginException {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        String year = request.getParameter("year");
        String type = request.getParameter("type");
        String domain = request.getParameter("domain");
        String role = request.getParameter("role");
        Map<String, String> params = new HashMap<String, String>();
        params.put("year", year);
        params.put("type", type);
        params.put("domain", domain);
        params.put("role", role);
        Page page = awardExpertService.queryExpert(pageNo, pageSize, params);
        JSONObject json = new JSONObject();
        json.put("total", page.getTotalLength());
        json.put("page", page.getPageNo());
        json.put("rows", page.getData());
        return json;
    }

    /**
     * 添加专家
     * @param req
     * @param resp
     * @return
     * @throws ParseException
     */
    @ResponseBody
    @RequestMapping(params = "method=addExpertInfo")
    public HashMap<String,Object> addExpertInfo(HttpServletRequest req, HttpServletResponse resp) throws ParseException {
        HashMap<String, Object> hashMap=null;
        String params = req.getParameter("params");
        net.sf.json.JSONObject jsonObject = net.sf.json.JSONObject.fromObject(params);

        String id = jsonObject.getString("id");
        String year = jsonObject.getString("year");
        String type = jsonObject.getString("type");
        String domain = jsonObject.getString("domain");
        String role = jsonObject.getString("role");
        String expertName = jsonObject.getString("expertName");
        String company = jsonObject.getString("company");
        String phone = jsonObject.getString("phone");
        String email = jsonObject.getString("email");
        String bzsm = jsonObject.getString("bzsm");
        String zsxgxx = jsonObject.getString("zsxgxx");

        Staff staff = userCenterService.getStaff(expertName);
        //进行数据校验
        hashMap = awardExpertService.expertCheck(id,expertName, role, year, type, domain);
        String code = (String) hashMap.get("code");
        if ("200".equals(code)){
            //专家入库
            AwardsExpert awardsExpert=new AwardsExpert();
            awardsExpert.setId_(Long.valueOf(id));
            awardsExpert.setYear_(year);
            awardsExpert.setAwardsType(type);
            awardsExpert.setBusinessDomain(domain);
            awardsExpert.setExpertRole(role);
            awardsExpert.setExpertAccount(expertName);
            awardsExpert.setExpertName(staff.getName());
            awardsExpert.setDeptName(company);
            awardsExpert.setPhone_(phone);
            awardsExpert.setEmail_(email);
            awardsExpert.setRemark_(bzsm);
            awardsExpert.setIsAvail(1L);
            awardsExpert.setUpdateTime(new Date());
            //if (StringUtils.isEmpty(id)){
            //    awardsExpert=new AwardsExpert();
            //}else {
            //    awardsExpert = awardExpertService.get(Long.valueOf(id));
            //}
            awardExpertService.updateExpert(awardsExpert);
            //入库证书相关信息
            net.sf.json.JSONObject json = net.sf.json.JSONObject.fromObject(zsxgxx);
            JSONArray array = json.getJSONArray("values");
            awardsExpertExtCertService.deleteAwardsExpertExtCert(id);
            for (int i = 0; i < array.size(); i++) {
                net.sf.json.JSONObject obj = array.getJSONObject(i);
                String zsName = obj.getString("zsName");
                String zsCode = obj.getString("zsCode");
                String bz = obj.getString("bz");
                //入库专家证书
                AwardsExpertExtCert awardsExpertExtCert=new AwardsExpertExtCert();
                awardsExpertExtCert.setCertificateName(zsName);
                awardsExpertExtCert.setCertificateNo(zsCode);
                awardsExpertExtCert.setRemark_(bz);
                awardsExpert.setUpdateTime(new Date());
                awardsExpertExtCert.setExpertId(awardsExpert.getId_());

                try {
                    awardsExpertExtCertService.updateAwardsExpertExtCert(awardsExpertExtCert);

                } catch (Exception e) {
                    hashMap.put("code","500");
                    hashMap.put("message","添加证书出错,联系管理员!!!");
                    return hashMap;
                }
            }
        }
        return hashMap;
    }

    /**
     * 查询最新的id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getNewId")
    public String getNewId(){
        long newId = awardExpertService.getNewId();
        return String.valueOf(newId);
    }




    /**
     * 根据id获取到专家信息
     */
    @ResponseBody
    @RequestMapping(params = "method=getExpertInfo")
    public Map<String, Object> getExpertInfo(HttpServletRequest req, HttpServletResponse response) {
        String id = req.getParameter("id");
        return  awardExpertService.getExpertInfo(Long.valueOf(id));
    }

    /**
     * 通过专家ID获取到证书信息
     * @param request
     * @param response
     * @param id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getExtCertById")
    public List<AwardsExpertExtCert> getExtCertById(HttpServletRequest request, HttpServletResponse response, String id) {
        return awardsExpertExtCertService.getExpertExtCertListById(id);
    }

    @ResponseBody
    @RequestMapping(params = "method=deleteAwardExpert")
    public RespBody<HashMap<String, Object>> deleteAwardExpert(String id) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        try {
            AwardsExpert expertListById = awardExpertService.getExpertListById(id);
            if ("组长".equals(expertListById.getExpertRole())){
                List<ExpertGroupAssign> list = expertGroupAssignService.
                        getDataByCondition(expertListById.getExpertAccount(), expertListById.getBusinessDomain(),expertListById.getYear_(),"1"
                );
                if (list.size()>0){
                    return RespBodyUtils.setErrorRespBody(hashMap,"删除失败,该专家已经参与评奖初评!");
                }
                List<ExpertGroupAssign> list2 = expertGroupAssignService.
                        getDataByCondition(expertListById.getExpertAccount(), expertListById.getBusinessDomain(),expertListById.getYear_(),"2"
                        );
                if (list2.size()>0){
                    return RespBodyUtils.setErrorRespBody(hashMap,"删除失败,该专家已经参与评奖初评!");
                }
            }

            AwardScoringExperts approveData = awardScoringExpertsService.getApproveData(expertListById.getId_());
            if (approveData!=null){
                return RespBodyUtils.setErrorRespBody(hashMap,"删除失败,该专家已经参与评奖初评!");
            }

            if (expertListById!=null){
                expertListById.setUpdateTime(new Date());
                expertListById.setIsAvail(0L);
                awardExpertService.updateExpert(expertListById);
                hashMap.put("message","删除成功");
            }
            return RespBodyUtils.setSuccessRespBody(hashMap);
        } catch (Exception e) {
            return RespBodyUtils.setErrorRespBody(e);
        }
    }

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
        awardsExpertFileService.addToExtProcessAttach(fileId,pjExpertId,fileName);
    }

    /**
     * 通过专家id删除附件-新增取消按钮调用
     * @param id
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteFile")
    public void deleteFile(String id){
        awardsExpertFileService.deleteAwardFileByExpertId(id);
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
        awardsExpertFileService.deleteAwardFile(fileId);
    }

    //根据流程获得有效的附件
    @ResponseBody
    @RequestMapping(params = "method=getAttachList")
    public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
        String awardExpertId = request.getParameter("awardExpertId");
        List<Attach> attachList = awardsExpertFileService.getAttachByProcessInfo(awardExpertId);
        return attachList;
    }

    /**
     * 查询专家是否可以进行修改
     * @param id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardExpert")
    public boolean queryAwardExpert(String id) {
        boolean flag=true;
        try {
            AwardsExpert expertListById = awardExpertService.getExpertListById(id);
            if ("组长".equals(expertListById.getExpertRole())){
                List<ExpertGroupAssign> list = expertGroupAssignService.
                        getDataByCondition(expertListById.getExpertAccount(), expertListById.getBusinessDomain(),expertListById.getYear_(),"1"
                        );
                if (list.size()>0){
                    flag=false;
                }
                List<ExpertGroupAssign> list2 = expertGroupAssignService.
                        getDataByCondition(expertListById.getExpertAccount(), expertListById.getBusinessDomain(),expertListById.getYear_(),"2"
                        );
                if (list2.size()>0){
                    flag=false;
                }
            }

            AwardScoringExperts approveData = awardScoringExpertsService.getApproveData(expertListById.getId_());
            if (approveData!=null){
                flag=false;
            }
            return flag;
        } catch (Exception e) {
            return flag;
        }
    }
}
