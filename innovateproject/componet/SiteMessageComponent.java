package com.ultra.uflow.extend.innovatev4.innovateproject.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateProblemService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateSiteService;

/**
 * 站址组件
 * @author lsl
 */
public class SiteMessageComponent implements UserDefinedFieldAction {

    private final InnovateSiteService service = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateSiteService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo != null && "创新项目".equals(processInfo.getPdName())) {
            return service.getInnovateSiteJsons(processInfo.getId());
        }
        return 1;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null && "创新项目".equals(processInfo.getPdName())) {
            service.addInnovateSiteTable(processInfo.getId(),(String) value);
        }
        if (processInfo != null && value != null && "创新项目变更流程".equals(processInfo.getPdName())) {
            service.addInnovateSiteTableUpdate(processInfo.getId(),(String) value);
        }
        return "";
    }
}
