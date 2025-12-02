package com.ultra.uflow.extend.innovatev4.achievementBase.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AchieveApplyListFontService;

/**
 * @author lsl
 * @date 2024 11 19 下午 03:41
 */
public class AchieveBaseWriteComponent implements UserDefinedFieldAction {

    private final AchievementStatisticsService achievementStatisticsService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchievementStatisticsService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        if ("成果基础信息登记派发流程".equals(processInfo.getPdName()) || "成果基础流程预发起".equals(processInfo.getPdName()) || processInfo.getPdName()==null){
            return null;
        }
        return "1";
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            if (processInfo.getPdName().equals("成果基础信息登记填报流程") && "填报人处理".equals(processInfo.getTaskName())){
                achievementStatisticsService.saveMaterial(processInfo.getId(),(String) value);
            }
        }
        return null;
    }

}
