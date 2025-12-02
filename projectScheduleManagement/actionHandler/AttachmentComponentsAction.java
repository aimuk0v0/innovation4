package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectManageFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectManageFileService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttachmentComponentsAction implements UserDefinedFieldAction {
    private final ProjectManageFileService projectManageFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(ProjectManageFileService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();

        List<ProjectManageFile> list =  projectManageFileService.getProjectManageFileByProcessId(processId);
        if (list == null || list.size() == 0) {
            return null;
        } else {
            JSONArray array = new JSONArray();
            for (ProjectManageFile projectManageFile : list) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("serialNum", projectManageFile.getSerialNum());
                map.put("attachType",projectManageFile.getAttachType());
                map.put("attachId",projectManageFile.getAttachId());
                map.put("attachName", projectManageFile.getAttachName());
                map.put("uploadStaffName",projectManageFile.getUploadStaffName());
                result.put(projectManageFile.getAttachType(), map);
            }
        }
        return result;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return null;
    }
}
