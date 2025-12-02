package com.ultra.uflow.extend.innovatev4.innovateproject.extend;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;

/**
 * <p>
 * Description: 自定义组件
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2022年 05 月 26日   15:55         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
public class OrgInnovBudgetSumCompent  implements UserDefinedFieldAction {
    private final Innovatev4Projectservice innovatev4Projectservice = Constants.WEB_APPLICATION_CONTEXT.getBean(Innovatev4Projectservice.class);
    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        if (processInfo!=null){
            return innovatev4Projectservice.getDataBudget(processInfo.getId());
        }
       return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        return null;
    }
}
