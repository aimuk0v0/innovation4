package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.controller;

import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectManageFileService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Controller
@RequestMapping(value = "/projectManageFile.do")
public class ProjectManageFileController {
    @Autowired
    private ProjectManageFileService projectManageFileService;

    /**
     * 添加附件与流程的关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=addToProjectManageFile")
    public void addToExtProcessAttach(HttpServletRequest request, HttpServletResponse response) {
        String processId = request.getParameter("processId");
        String fileName = request.getParameter("fileName");
        String attachId = request.getParameter("attachId");
        String attachName = request.getParameter("attachName");
        String uploadStaffName = request.getParameter("uploadStaffName");
        String taskId = request.getParameter("taskId");
        projectManageFileService.addToProjectManageFile(processId, fileName, attachId, attachName, uploadStaffName, taskId);
    }

    //根据流程id查询附件信息
    @ResponseBody
    @RequestMapping(params = "method=getProjectManageFileByProcessId")
    public List<ProjectManageFile> getProjectManageFileByProcessId(HttpServletRequest request, HttpServletResponse response) {
        String processId = request.getParameter("processId");
        if (StringUtils.isNotEmpty(processId)) {
            return projectManageFileService.getProjectManageFileByProcessId(Long.valueOf(processId));
        }
        return null;
    }

    /**
     * 删除附件与流程的关系
     * @param request
     * @param response
     */
    @ResponseBody
    @RequestMapping(params = "method=deleteProjectManageFileByProcessIdAndFileName")
    public void deleteProjectManageFileByProcessIdAndFileName(HttpServletRequest request, HttpServletResponse response) {
        String processId = request.getParameter("processId");
        String fileName = request.getParameter("fileName");
        projectManageFileService.deleteProjectManageFileByProcessIdAndFileName(processId,fileName);
    }
}
