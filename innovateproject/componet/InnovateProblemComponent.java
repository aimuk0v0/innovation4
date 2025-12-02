package com.ultra.uflow.extend.innovatev4.innovateproject.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateProblemService;

/**
 * 子课题组件
 * @author lsl
 */
public class InnovateProblemComponent implements UserDefinedFieldAction {

    private final InnovateProblemService service = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateProblemService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null) {
            return service.getInnovateProblemJsons(processInfo.getId());
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            service.addInnovateProblemTable(processInfo.getId(),(String) value);
        }
        return "";
    }
}
