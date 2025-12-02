package com.ultra.uflow.extend.innovatev4.awardCeremony.component;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.TaskCheckTableService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 材料内容及质量审核-组件表
 */

public class TaskCheckMassTableComponent implements UserDefinedFieldAction {

    private final TaskCheckTableService taskCheckTableService = Constants.WEB_APPLICATION_CONTEXT.getBean(TaskCheckTableService.class);
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();
        String processName=processInfo.getPdName();
        List<TaskCheckTable> list =  taskCheckTableService.getTaskCheckTable(processId,"2");
        ArrayList<Map<String, Object> > List = new ArrayList<Map<String, Object>>();
        if ("优秀专利奖申报流程".equals(processName)){
            if (list == null || list.size() == 0) {
                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("type","2");
                map1.put("ID","");
                map1.put("orderNumber","1");
                map1.put("autidExplain","");
                map1.put("autidResult","");
                map1.put("contentType","申报专利基本信息");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("type","2");
                map2.put("ID","");
                map2.put("orderNumber","2");
                map2.put("autidExplain","");
                map2.put("autidResult","");
                map2.put("contentType","专利质量评价材料");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("type","2");
                map3.put("ID","");
                map3.put("orderNumber","3");
                map3.put("autidExplain","");
                map3.put("autidResult","");
                map3.put("contentType","技术先进性评价材料");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("type","2");
                map4.put("ID","");
                map4.put("orderNumber","4");
                map4.put("autidExplain","");
                map4.put("autidResult","");
                map4.put("contentType","专利运用情况评价材料");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("type","2");
                map5.put("ID","");
                map5.put("orderNumber","5");
                map5.put("autidExplain","");
                map5.put("autidResult","");
                map5.put("contentType","社会效益评价材料");
                List.add(map5);
                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("type","2");
                map6.put("ID","");
                map6.put("orderNumber","6");
                map6.put("autidExplain","");
                map6.put("autidResult","");
                map6.put("contentType","专利发明人");
                List.add(map6);
                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("type","2");
                map7.put("ID","");
                map7.put("orderNumber","7");
                map7.put("autidExplain","");
                map7.put("autidResult","");
                map7.put("contentType","支撑材料清单");
                List.add(map7);
                result.put("values",List);
            } else {
                JSONArray array = new JSONArray();
                ArrayList<Map<String, Object> > ViewList = new ArrayList<Map<String, Object>>();
                for (TaskCheckTable taskCheckTable : list) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("type",taskCheckTable.getType());
                    map.put("ID",taskCheckTable.getId_());
                    map.put("orderNumber",taskCheckTable.getOrderNumber());
                    map.put("autidExplain",taskCheckTable.getAutidExplain());
                    map.put("autidResult",taskCheckTable.getAutidResult());
                    map.put("contentType", StringUtils.isNotEmpty(taskCheckTable.getContentType()) ? taskCheckTable.getContentType() :"");
                    ViewList.add(map);
                }
                result.put("values", ViewList);
            }
        }

        if ("创新组织奖申报流程".equals(processName)){
            String interfaceName = (String) formDataService.getProcessFieldValue(processId, "interfaceName");
            Staff staff = userCenterService.getStaff(interfaceName);
            String province="";
            if (staff!=null){
                province=staff.getProvince();
            }
            if (list == null || list.size() == 0) {
                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("type","2");
                map1.put("ID","");
                map1.put("orderNumber","1");
                map1.put("autidExplain","");
                map1.put("autidResult","");
                map1.put("contentType","申报单位基本信息");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("type","2");
                map2.put("ID","");
                map2.put("orderNumber","2");
                map2.put("autidExplain","");
                map2.put("autidResult","");
                map2.put("contentType","科技投入情况");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("type","2");
                map3.put("ID","");
                map3.put("orderNumber","3");
                map3.put("autidExplain","");
                map3.put("autidResult","");
                map3.put("contentType","组织管理情况");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("type","2");
                map4.put("ID","");
                map4.put("orderNumber","4");
                map4.put("autidExplain","");
                map4.put("autidResult","");
                map4.put("contentType","成果推广情况");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("type","2");
                map5.put("ID","");
                map5.put("orderNumber","5");
                map5.put("autidExplain","");
                map5.put("autidResult","");
                map5.put("contentType","人才培养情况");
                List.add(map5);
                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("type","2");
                map6.put("ID","");
                map6.put("orderNumber","6");
                map6.put("autidExplain","");
                map6.put("autidResult","");
                map6.put("contentType",province+"省科技创新指标清单");
                List.add(map6);
                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("type","2");
                map7.put("ID","");
                map7.put("orderNumber","7");
                map7.put("autidExplain","");
                map7.put("autidResult","");
                map7.put("contentType","支撑材料清单");
                List.add(map7);
                result.put("values",List);
            } else {
                JSONArray array = new JSONArray();
                ArrayList<Map<String, Object> > ViewList = new ArrayList<Map<String, Object>>();
                for (TaskCheckTable taskCheckTable : list) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("type",taskCheckTable.getType());
                    map.put("ID",taskCheckTable.getId_());
                    map.put("orderNumber",taskCheckTable.getOrderNumber());
                    map.put("autidExplain",taskCheckTable.getAutidExplain());
                    map.put("autidResult",taskCheckTable.getAutidResult());
                    map.put("contentType", StringUtils.isNotEmpty(taskCheckTable.getContentType()) ? taskCheckTable.getContentType() :"");
                    ViewList.add(map);
                }
                result.put("values", ViewList);
            }
        }

        if ("科学技术进步奖申报流程".equals(processName)){
            if (list == null || list.size() == 0) {
                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("type","2");
                map1.put("ID","");
                map1.put("orderNumber","1");
                map1.put("autidExplain","");
                map1.put("autidResult","");
                map1.put("contentType","申报项目基本信息");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("type","2");
                map2.put("ID","");
                map2.put("orderNumber","2");
                map2.put("autidExplain","");
                map2.put("autidResult","");
                map2.put("contentType","技术价值评价材料");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("type","2");
                map3.put("ID","");
                map3.put("orderNumber","3");
                map3.put("autidExplain","");
                map3.put("autidResult","");
                map3.put("contentType","经济价值评价材料");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("type","2");
                map4.put("ID","");
                map4.put("orderNumber","4");
                map4.put("autidExplain","");
                map4.put("autidResult","");
                map4.put("contentType","社会价值评价材料");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("type","2");
                map5.put("ID","");
                map5.put("orderNumber","5");
                map5.put("autidExplain","");
                map5.put("autidResult","");
                map5.put("contentType","战略价值评价材料");
                List.add(map5);
                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("type","2");
                map6.put("ID","");
                map6.put("orderNumber","6");
                map6.put("autidExplain","");
                map6.put("autidResult","");
                map6.put("contentType","项目完成人");
                List.add(map6);
                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("type","2");
                map7.put("ID","");
                map7.put("orderNumber","7");
                map7.put("autidExplain","");
                map7.put("autidResult","");
                map7.put("contentType","支撑材料清单");
                List.add(map7);
                result.put("values",List);
            } else {
                JSONArray array = new JSONArray();
                ArrayList<Map<String, Object> > ViewList = new ArrayList<Map<String, Object>>();
                for (TaskCheckTable taskCheckTable : list) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("type",taskCheckTable.getType());
                    map.put("ID",taskCheckTable.getId_());
                    map.put("orderNumber",taskCheckTable.getOrderNumber());
                    map.put("autidExplain",taskCheckTable.getAutidExplain());
                    map.put("autidResult",taskCheckTable.getAutidResult());
                    map.put("contentType", StringUtils.isNotEmpty(taskCheckTable.getContentType()) ? taskCheckTable.getContentType() :"");
                    ViewList.add(map);
                }
                result.put("values", ViewList);
            }
        }
        ArrayList<Map<String, Object> > ViewList = new ArrayList<Map<String, Object>>();
        if (list.size()>0){
            for (TaskCheckTable taskCheckTable : list) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("type",taskCheckTable.getType());
                map.put("ID",taskCheckTable.getId_());
                map.put("orderNumber",taskCheckTable.getOrderNumber());
                map.put("autidExplain",taskCheckTable.getAutidExplain());
                map.put("autidResult",taskCheckTable.getAutidResult());
                map.put("contentType", StringUtils.isNotEmpty(taskCheckTable.getContentType()) ? taskCheckTable.getContentType() :"");
                ViewList.add(map);
            }
            result.put("values", ViewList);
        }
        
        return result;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        String taskName = processInfo.getTaskName();
        if (!"接口人审核".equals(taskName)){
            return null;
        }else {
            if (value == null) {
                return "value is null";
            }
            List<TaskCheckTable> list =  taskCheckTableService.getTaskCheckTable(processInfo.getId(),"2");
            if (list.size()>0){
                for (TaskCheckTable taskCheckTable : list) {
                    taskCheckTableService.delete(taskCheckTable.getId_());
                }
            }
            JSONObject json = JSONObject.fromObject(value);
            JSONArray array = json.getJSONArray("datas");
            taskCheckTableService.save(processInfo,array,"2");
            return "1";
        }
    }
}
