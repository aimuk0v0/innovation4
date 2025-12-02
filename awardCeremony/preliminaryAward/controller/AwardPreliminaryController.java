package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.AwardPreliminaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AttentionProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.ReserchProjectListService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.jbpm.graph.exe.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

/**
 * <p>
 * Description:评奖初评
 * </p>
 *
 * @author lsl
 */
@Controller
@RequestMapping(value = "awardPreliminary.do")
public class AwardPreliminaryController {

    @Autowired
    private AuditSummaryService auditSummaryService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private AwardPreliminaryService awardPreliminaryService;
    @Autowired
    private ExpertReviewCollectService expertReviewCollectService;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ExpertGroupAssignService expertGroupAssignService;
    @Autowired
    private ProcessLogService processLogService;


    /**
     * 查询形式审查流程
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardPreliminary")
    public  List<Map<String, Object>> queryAwardFormal(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return awardPreliminaryService.queryAwardPreliminary(Long.valueOf(processId));
    }

    /**
     * 初评发起分配数据
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryAwardPreliminaryAssign")
    public   HashMap<String, Object> queryAwardPreliminaryAssign(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("awardProcessId");
        return awardPreliminaryService.queryAwardPreliminaryAssign(Long.valueOf(processId));
    }

    /**
     * 优秀奖专家组长分配汇总表
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryFineAwardExpertGroup")
    public   List<HashMap<String, Object>> queryFineAwardExpertGroup(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardPreliminaryService.queryFineAwardExpertGroup(Long.valueOf(processId),type);
    }

    /**
     * 组织创新奖专家组长分配汇总表
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryInnovateAwardExpertGroup")
    public   List<HashMap<String, Object>> queryInnovateAwardExpertGroup(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardPreliminaryService.queryInnovateAwardExpertGroup(Long.valueOf(processId),type);
    }

    /**
     * 主方向专家科学技术进步奖评审流程汇总
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=queryScieAwardExpertGroup")
    public   List<HashMap<String, Object>> queryScieAwardExpertGroup(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardPreliminaryService.queryScieAwardExpertGroup(Long.valueOf(processId),type);
    }

    /**
     * 专家评分表
     * @param request
     * @return
     * @throws NotLoginException
     */

    @ResponseBody
    @RequestMapping(params = "method=queryExpertReviewPoint")
    public   List<HashMap<String, Object>> queryExpertReviewPoint(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return expertReviewCollectService.getPointData(Long.valueOf(processId));

    }

    @ResponseBody
    @RequestMapping(params = "method=createAwardCountersign")
    public String createAwardCountersign(HttpServletRequest request, HttpServletResponse response, Long processId) throws Exception {
        String mode = request.getParameter("mode");
        Map<String, Object> formData = new HashMap<String, Object>();
        ProcessInfo processInfo = processService.get(processId);
        formData.put("hq_opinion", mode);
        formData.put("&title", processInfo.getTitle()+"-会签");
        formData.put("expertNumber", processInfo.getKey());
        formData.put("biaozhu", "点击上面蓝色链接查看详情");
        formData.put("processId", processId + "");
        ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processId);
        reviewCollect.setCountersignStatus("处理中");
        reviewCollect.setCountersignResult("");
        reviewCollect.setCountersignExplain("");
        //回退专家时需先给评奖管理员发起会签
        InnovateConfigRole innovateConfigRole = projectScheduleManagementService.getInnovateConfigRoleByFlow("总部", "总部", "总部科创部评奖管理员", "评奖流程");
        if (innovateConfigRole!=null){
            String staffAccount = userCenterService.getCurrentStaffAccount();
            String account = innovateConfigRole.getAccount();
            String accountName = innovateConfigRole.getAccountName();
            String[] nameSplit = accountName.split(",");
            String[] accountSplit = account.split(",");
            if (accountSplit.length>0){
                formData.put("countersignPer", accountSplit[0]);
            }else {
                formData.put("countersignPer", "root");
            }

        }

        Long signProcessId = processService.create("评奖会签流程", -1L, formData);
        reviewCollect.setCountersignProcessId(signProcessId);
        expertReviewCollectService.update(reviewCollect);
        return "success";
    }

    /**
     * 回退初评相关的单子
     * @param request
     * @param response
     * @param processId
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=fallBackAward")
    public String fallBackAward(HttpServletRequest request, HttpServletResponse response, Long processId) throws Exception {
        String mode = request.getParameter("mode");
        ProcessInfo processInfo = processService.get(processId);
        ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processId);
        Long pProcessId = reviewCollect.getPProcessId();
        reviewCollect.setReviewStatus("处理中");
        reviewCollect.setAnnotation(mode);
        expertReviewCollectService.update(reviewCollect);
        //回退专家审批流程
        processService.signal(pProcessId, "回退重新打分");
        //添加一行日志
        ProcessInfo processInfoPa = processService.get(pProcessId);
        ProcessLog processLog = new ProcessLog();
        processLog.setProcessInfo(processInfoPa);
        processLog.setTime(new Date());
        //当前处理人
        Staff currentStaff = userCenterService.getCurrentStaff();
        if (currentStaff!=null){
            processLog.setOperator(currentStaff.getCode());
        }
        processLog.setOpt(10L);
        processLog.setOptMsg("专家组长在【专家组长核准确认】环节进行了回退操作,回退原因:"+mode);
        processLogService.save(processLog);
        //专家组长在专家组长核准确认环节进行了回退操作,回退原因:
        //回退专家打分审批流程
        processService.signal(processId, "回退重新打分");

        ProcessInfo processInfoChild = processService.get(processId);
        ProcessLog processLogChild = new ProcessLog();
        processLogChild.setProcessInfo(processInfoChild);
        processLogChild.setTime(new Date());
        //当前处理人
        if (currentStaff!=null){
            processLogChild.setOperator(currentStaff.getCode());
        }
        processLogChild.setOpt(10L);
        processLogChild.setOptMsg("专家组长在【专家组长核准确认】环节进行了回退操作,回退原因:"+mode);
        processLogService.save(processLogChild);
        return "success";
    }


    @ResponseBody
    @RequestMapping(params = "method=queryDetail")
    public   List<HashMap<String, Object>> query(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        String type = request.getParameter("type");
        return awardPreliminaryService.queryDetail(Long.valueOf(processId),type);
    }

    @ResponseBody
    @RequestMapping(params = "method=createFormalCheck")
    public  HashMap<String, Object> createFormalCheck(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        return  expertGroupAssignService.createFormalCheck(processId);
    }

    /**
     * 查询总分
     * @param request
     * @param response
     * @param processId
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping(params = "method=getTotalScore")
    public String getTotalScore(HttpServletRequest request, HttpServletResponse response, Long processId) throws Exception {
        ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processId);
        if (reviewCollect!=null){
            return reviewCollect.getReviewTotalSocre()==null? "0" :reviewCollect.getReviewTotalSocre();
        }else {
            return "0";
        }

    }


}
