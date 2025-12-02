package com.ultra.uflow.extend.innovatev4.achievementBase.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.service.AchievementStatisticsService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateService;
import net.sf.json.JSONObject;
import org.codehaus.jackson.JsonProcessingException;
import org.codehaus.jackson.map.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 修改后业务部门
 * </p>
 *
 * @author lsl
 */
public class UpdateDeptComponent implements UserDefinedFieldAction {

    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final AchievementStatisticsService achievementStatisticsService = Constants.WEB_APPLICATION_CONTEXT.getBean(AchievementStatisticsService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Map<String, String> stringStirngMap = new HashMap<String, String>();

        stringStirngMap.put("bizDepartmentUpdate","");
        List<AchievementStatistics> list = achievementStatisticsService.getInnovateDataZbWorkProcessId(processInfo.getId().toString());
        if (list!=null && list.size()>0){
            stringStirngMap.put("bizDepartmentUpdate",list.get(0).getBizDepartmentUpdate());
            if (list.get(0).getBizDepartmentUpdate()!=null){
                List<String> unit = innovateBudgetSearchservice.getUnit(list.get(0).getBizDepartmentUpdate());
                stringStirngMap.put("bizDepartmentUpdateName",unit.get(0));
            }
        }

        String json=null;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            json= objectMapper.writeValueAsString(stringStirngMap);
            System.out.println(json);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if ( list.size()==0 || list==null){
            return null;
        }
        return json;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            JSONObject json = JSONObject.fromObject(value);

            List<Map> values = (List) json.get("datas");
            HashSet<String> hashSet = new HashSet<String>();
            if(values.size()>0){
                for (Map valueNew : values) {
                    String bizDepartmentUpdate =  valueNew.get("bizDepartmentUpdate")+"";
                    Object people =  valueNew.get("people")+"";
                    List<AchievementStatistics> list = achievementStatisticsService.getInnovateDataZbWorkProcessId(processInfo.getId().toString());
                    if (list.size()>0){
                        list.get(0).setBizDepartmentUpdate(bizDepartmentUpdate.toString());
                    }
                    achievementStatisticsService.batchUpdate(list);


                }
            }






        }
        return value;
    }
}
