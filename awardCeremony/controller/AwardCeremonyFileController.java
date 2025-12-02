package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.app.common.RespBody;
import com.ultra.uflow.extend.app.common.RespBodyUtils;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.service.FileService;
import org.jbpm.graph.exe.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评价附件相关接口
 * </p>
 *
 * @author lsl
 */
@Controller
@RequestMapping(value = "awardCeremonyFile.do")
public class AwardCeremonyFileController {

    @Autowired
    private AuditSummaryService auditSummaryService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private AwardFileService awardFileService;
    @Autowired
    private ProcessLogService processLogService;

    //提交是将不涉诉的附件删除
    /**
     * 删除附件与流程的关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteFile")
    public void deleteProjectManageFileByProcessIdAndFileName(HttpServletRequest request, HttpServletResponse response) {
        String processId = request.getParameter("processId");
        String fileName = request.getParameter("fileName");
        awardFileService.deleteToProcessAttach(processId, fileName);
    }


    //根据流程获得有效的附件
    @ResponseBody
    @RequestMapping(params = "method=getAttachList")
    public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
        String fileName = request.getParameter("fileName");
        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileName);
        return attachList;
    }

    @ResponseBody
    @RequestMapping(params = "method=addToContractFile")
    public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String fileName = request.getParameter("fileName");
        awardFileService.addToExtProcessAttach(fileId,fileName);
    }

    @ResponseBody
    @RequestMapping(params = "method=deleteContractFile")
    public void deleteContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String fileName = request.getParameter("fileName");
        awardFileService.deleteContractFile(fileId,fileName);
    }


}
