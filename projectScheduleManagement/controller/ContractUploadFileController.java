package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.controller;

import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ContractFileService;
import com.ultra.uflow.module.file.model.Attach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Controller
@RequestMapping(value = "contractUploadFile.do")
public class ContractUploadFileController {

    @Autowired
    private ContractFileService contractFileService;

    //根据流程获得有效的附件
    @ResponseBody
    @RequestMapping(params = "method=getAttachList")
    public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
        String contractId = request.getParameter("contractId");
        List<Attach> attachList = contractFileService.getAttachByProcessInfo(contractId);
        return attachList;
    }

    @ResponseBody
    @RequestMapping(params = "method=addToContractFile")
    public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String contractId = request.getParameter("contractId");
        String fileName = request.getParameter("fileName");
        contractFileService.addToExtProcessAttach(fileId,contractId,fileName);
    }

    @ResponseBody
    @RequestMapping(params = "method=deleteContractFile")
    public void deleteContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        contractFileService.deleteContractFile(fileId);
    }
}
