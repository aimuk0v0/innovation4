package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ModificationRecordLog;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ModificationRecordLogService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
public class modificationRecordLogComponent implements UserDefinedFieldAction {

    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");
    private final ModificationRecordLogService modificationRecordLogService = (ModificationRecordLogService) Constants.WEB_APPLICATION_CONTEXT.getBean("modificationRecordLogService");
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        String pdName = processInfo.getPdName();
        String staffAccount = "";
        if (StringUtils.isEmpty(pdName)){
            //说明是还未发起总工流程
            try {
                staffAccount = userCenterService.getCurrentStaffAccount();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }

        }else {
            staffAccount = formDataService.getProcessFieldValue(processInfo.getId(), "staffAccount").toString();//员工账号
        }
        List<ModificationRecordLog> list = modificationRecordLogService.findByChiefEngineerCode(staffAccount,1,5);
        if (list != null  && list.size()>0) {
            return JSON.toJSONString(list);
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return null;
    }
}
