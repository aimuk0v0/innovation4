package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ProjectManageFileDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import com.ultra.uflow.jbpm.impl.JbpmTiService;
import org.apache.commons.lang.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ProjectManageFileService extends BaseService<ProjectManageFile> {

    @Autowired
    private JbpmTiService tiService;

    @Autowired
    private ProjectManageFileDao projectManageFileDao;

    @Override
    protected BaseDao<ProjectManageFile> getDao() {
        return null;
    }

    /**
     * 添加附件与流程的关系
     * @param processId
     * @param fileName
     * @param attachId
     * @param taskId
     */
    public void addToProjectManageFile(String processId, String fileName, String attachId, String attachName, String uploadStaffName, String taskId) {
        if(StringUtils.isNotEmpty(processId) && StringUtils.isNotEmpty(fileName) && StringUtils.isNotEmpty(attachId)
                && StringUtils.isNotEmpty(attachName) && StringUtils.isNotEmpty(uploadStaffName) && StringUtils.isNotEmpty(taskId)){
            String taskName = "";
            Long task = Long.valueOf(taskId);
            TaskInstance ti = tiService.get(task);
            if(ti != null){
                taskName = ti.getName();
            }
            int index = fileName.indexOf("_");
            String attachType = fileName.substring(0,index);
            String serialNum = fileName.substring(index+1);

            ProjectManageFile projectManageFile = new ProjectManageFile();
            projectManageFile.setProcessId(Long.valueOf(processId));
            projectManageFile.setSerialNum(Long.valueOf(serialNum));
            projectManageFile.setAttachType(attachType);
            projectManageFile.setFileName(fileName);
            projectManageFile.setAttachId(Long.valueOf(attachId));
            projectManageFile.setAttachName(attachName);
            projectManageFile.setUploadStaffName(uploadStaffName);
            projectManageFile.setTaskId(task);
            projectManageFile.setTaskName(taskName);
            projectManageFile.setStatus("1");
            projectManageFileDao.save(projectManageFile);
        }
    }

    //根据流程id查询附件列表
    public List<ProjectManageFile> getProjectManageFileByProcessId(Long processId) {
        return projectManageFileDao.getProjectManageFileByProcessId(processId);
    }

    //根据流程id、附件类型删除附件与流程的关系
    public void deleteProjectManageFileByProcessIdAndFileName(String processId,String fileName) {
        if (StringUtils.isNotEmpty(processId) && StringUtils.isNotEmpty(fileName)) {
            ProjectManageFile projectManageFile = projectManageFileDao.getProjectManageFileByProcessIdAndFileName(Long.valueOf(processId),fileName);
            if(projectManageFile != null){
                projectManageFile.setStatus("2");
                projectManageFileDao.update(projectManageFile);
            }
        }
    }

    public ProjectManageFile getProjectManageFileByProcessIdAndAttachType(Long processId,String attachType) {
        ProjectManageFile pm = projectManageFileDao.getProjectManageFileByProcessIdAndAttachType(processId, attachType);
        return pm;
    }
}
