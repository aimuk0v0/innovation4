package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author lizhancheng
 * @date 2024 11 15 上午 10:53
 */
@Controller
@RequestMapping(value = "awardTaskCeremonyFile.do")
public class AwardTaskDeclareController {

    @Autowired
    private AwardTaskDeclareService awardTaskDeclareService;


    @ResponseBody
    @RequestMapping(params = "method=addAwardTaskFile")
    public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        String fileName = request.getParameter("fileName");
        awardTaskDeclareService.addToExtProcessAttach(fileId,fileName);
    }

    @ResponseBody
    @RequestMapping(params = "method=deleteAwardTaskFile")
    public void deleteContractFile(HttpServletRequest request, HttpServletResponse response) {
        String fileId = request.getParameter("fileId");
        awardTaskDeclareService.deleteContractFile(fileId);
    }


}
