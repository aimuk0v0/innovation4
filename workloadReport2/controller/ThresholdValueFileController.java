package com.ultra.uflow.extend.innovatev4.workloadReport2.controller;

import com.ultra.uflow.extend.innovatev4.workloadReport2.model.ThresholdValueFile;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.ThresholdValueFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Controller
@RequestMapping(value = "thresholdValueFile.do")
public class ThresholdValueFileController {

    @Autowired
    private ThresholdValueFileService thresholdValueFileService;
    /**
     * 添加附件信息
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=addToThresholdValueFile")
    public String addToThresholdValueFile(HttpServletRequest request, HttpServletResponse response) {
        String fileName = request.getParameter("fileName");
        String attachId = request.getParameter("attachId");
        String attachName = request.getParameter("attachName");
        String uploadStaffAccount = request.getParameter("uploadStaffAccount");
        String uploadStaffName = request.getParameter("uploadStaffName");
        try{
            thresholdValueFileService.save(fileName, attachId, attachName, uploadStaffAccount, uploadStaffName);
            return "success";
        }catch (Exception e){
            e.printStackTrace();
            return "error";
        }
    }

    /**
     * 获取最新的附件
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=getNewestThresholdValueFile")
    public ThresholdValueFile getNewestThresholdValueFile(HttpServletRequest request, HttpServletResponse response) {
        return thresholdValueFileService.getNewestThresholdValueFile();
    }
}
