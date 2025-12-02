package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.util.*;

/**
 * 形式审查表-组件表
 *
 * @author lsl
 */

public class EligibilityReviewSituationSonComponent implements UserDefinedFieldAction {

    private final FormalCollectService formalCollectService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormalCollectService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();
        String processName = processInfo.getPdName();
        List<EligibilityReviewSituation> list = formalCollectService.getDataEligibilityReviewSituationSon(processId,fieldName);
        ArrayList<Map<String, Object>> ViewList = new ArrayList<Map<String, Object>>();
        LinkedHashSet<String> strings = new LinkedHashSet<String>();
        if (list!=null){
            for (EligibilityReviewSituation eligibilityReviewSituation : list) {
                strings.add(eligibilityReviewSituation.getContentType());
            }

            for (String eligibilityReviewSituation : strings) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("contentType", eligibilityReviewSituation);
                map.put("type", list.get(0).getType());
                map.put("title", list.get(0).getTitle()+"结果");
                ViewList.add(map);
            }
            result.put("values", ViewList);
        }


        return result;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
       return null;
    }
}
