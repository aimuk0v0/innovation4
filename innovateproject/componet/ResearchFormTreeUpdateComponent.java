package com.ultra.uflow.extend.innovatev4.innovateproject.componet;

import com.google.gson.Gson;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PatentApplicationMaterialDSService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateUpdateService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.codehaus.jackson.JsonProcessingException;
import org.codehaus.jackson.map.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目变更研发单位
 * </p>
 *
 * @author lsl
 */
public class ResearchFormTreeUpdateComponent implements UserDefinedFieldAction {

    private final InnovateBudgetInfoService innovateBudgetInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);
    private final InnovateUpdateService innovateUpdateService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateUpdateService.class);


    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Map<String, String> stringStirngMap = new HashMap<String, String>();

        stringStirngMap.put("ID",null);
        stringStirngMap.put("DW",null);
        if (processInfo != null && processInfo.getTaskId()!=null) {
            InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(processInfo.getId());
                if (innovateUpdateServiceData != null){
                    String researchanddeunit = innovateUpdateServiceData.getResearchUnit();
                    List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunit);
                    stringStirngMap.put("ID",researchanddeunit);
                    stringStirngMap.put("DW",unit.get(0));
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

        return json;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        if (processInfo != null && value != null) {
            JSONObject json = JSONObject.fromObject(value);
            Object id = json.get("id");
            Object cxProcessId = json.get("cxProcessId");
            InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(processInfo.getId());
            InnovativeInfo mainInfoByProcessId = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(cxProcessId.toString()));
            //如果已经有了变更流程业务数据
            if (innovateUpdateServiceData!=null ){
                //因为第一次加载,如果不选择项目,没有id
                if (id!=null && !"".equals(id)){
                    innovateUpdateServiceData.setResearchUnit(id.toString());
                }else {
                    //如果创新项目变了
                   if (!mainInfoByProcessId.getProcessId().equals(innovateUpdateServiceData.getCxProcessId())){
                       innovateUpdateServiceData.setResearchUnit(mainInfoByProcessId.getResearchanddeunit());
                   }else {
                       if ((innovateUpdateServiceData.getResearchUnit() == null || innovateUpdateServiceData.getResearchUnit().isEmpty())) {
                           innovateUpdateServiceData.setResearchUnit(mainInfoByProcessId.getResearchanddeunit());
                       }
                   }

                }
                innovateUpdateService.update(innovateUpdateServiceData);
            }
            //没有变更流程业务数据
            else {
                innovateUpdateServiceData=new InnovateUpdate();
                innovateUpdateServiceData.setProcessId(processInfo.getId());
                if (id!=null && !"".equals(id)){
                    innovateUpdateServiceData.setResearchUnit(id.toString());
                }else {
                    if ((innovateUpdateServiceData.getResearchUnit() == null || innovateUpdateServiceData.getResearchUnit().isEmpty())) {
                        innovateUpdateServiceData.setResearchUnit(mainInfoByProcessId.getResearchanddeunit());
                    }
                }
                innovateUpdateService.save(innovateUpdateServiceData);

            }

        }
        return value;
    }
}
