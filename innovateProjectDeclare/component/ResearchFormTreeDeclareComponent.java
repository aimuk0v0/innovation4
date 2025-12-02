package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service.InnovateDeclareInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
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
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目变更研发单位
 * </p>
 *
 * @author lsl
 */
public class ResearchFormTreeDeclareComponent implements UserDefinedFieldAction {

    private final InnovateDeclareInfoService innovateDeclareInfoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateDeclareInfoService.class);
    private final InnovateBudgetSearchservice innovateBudgetSearchservice = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetSearchservice.class);



    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Map<String, String> stringStirngMap = new HashMap<String, String>();

        stringStirngMap.put("ID",null);
        stringStirngMap.put("DW",null);
            InnovateDeclareInfo innovateDeclareInfo = innovateDeclareInfoService.getDataOne(processInfo.getId());
            if (innovateDeclareInfo != null){
                    String researchanddeunit = innovateDeclareInfo.getResearchanddeunit();
                    List<String> unit = innovateBudgetSearchservice.getUnit(researchanddeunit);
                    stringStirngMap.put("ID",researchanddeunit);
                    stringStirngMap.put("DW",unit.get(0));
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
            InnovateDeclareInfo innovateDeclareInfo = innovateDeclareInfoService.getDataOne(processInfo.getId());
            if (innovateDeclareInfo!=null){
                if (!"".equals(id)){
                    innovateDeclareInfo.setResearchanddeunit(id.toString());
                }
                innovateDeclareInfoService.update(innovateDeclareInfo);
            }else {
                InnovateDeclareInfo innovateDeclareInfoNew = new InnovateDeclareInfo();
                if (!"".equals(id)){
                    innovateDeclareInfoNew.setResearchanddeunit(id.toString());
                }
                innovateDeclareInfoNew.setProcessId(processInfo.getId());
                innovateDeclareInfoService.save(innovateDeclareInfoNew);
            }

        }
        return value;
    }
}
