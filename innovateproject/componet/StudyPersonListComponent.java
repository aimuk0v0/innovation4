package com.ultra.uflow.extend.innovatev4.innovateproject.componet;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateStudyPerson;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateStudyPersonService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudyPersonListComponent implements UserDefinedFieldAction {

    private final InnovateStudyPersonService innovateStudyPersonService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateStudyPersonService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Long processId = processInfo.getId();
        JSONObject result = new JSONObject();
        List<InnovateStudyPerson> list = innovateStudyPersonService.getByprocessId(processId);
        if (list.size() == 0) {
            return null;
        }else {
            JSONArray array = new JSONArray();
            for (InnovateStudyPerson innovateStudyPerson : list) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("staffName", innovateStudyPerson.getStaffName());
                map.put("staffAccount",innovateStudyPerson.getStaffAccount());
                map.put("province",innovateStudyPerson.getProvince());
                map.put("major",innovateStudyPerson.getMajor());
                array.add(map);
            }
            result.put("values", array);
        }
        return result;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        JSONObject json = JSONObject.fromObject(value);
        JSONArray array = json.getJSONArray("values");
        Long processId = processInfo.getId();
        try{
            List<InnovateStudyPerson> list = innovateStudyPersonService.getByprocessId(processId);
            if(list != null && list.size()>0){
                innovateStudyPersonService.deleteByprocessId(processId);
            }
            for (int i = 0; i < array.size(); i++) {
                JSONObject obj = array.getJSONObject(i);
                InnovateStudyPerson innovateStudyPerson = new InnovateStudyPerson();
                innovateStudyPerson.setProcessId(processId);
                innovateStudyPerson.setStaffName(obj.getString("staffName"));
                innovateStudyPerson.setStaffAccount(obj.getString("staffAccount"));
                innovateStudyPerson.setProvince(obj.getString("province"));
                innovateStudyPerson.setMajor(obj.getString("major"));
                innovateStudyPersonService.save(innovateStudyPerson);
            }
        }catch (Exception e){
            e.printStackTrace();

        }
        return processInfo.getId().toString();
    }
}
