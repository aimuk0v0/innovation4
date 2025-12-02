package com.ultra.uflow.extend.innovatev4.innovateproject.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateProblemService;

/**
 * 子课题组件
 * @author lsl
 */
public class InnovateProblemUpdateComponent implements UserDefinedFieldAction {

    private final InnovateProblemService service = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateProblemService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null && processInfo.getTaskId()!=null) {
            Object cxProcessId = formDataService.getProcessFieldValue(processInfo.getId(), "cxProcessId");
            if (!"".equals(cxProcessId)){
                return service.getInnovateProblemJsons(Long.valueOf(cxProcessId.toString()));
            }

        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return "";
    }
}
