package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ChiefEngineerDetailsService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.MessageMaintenanceService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.*;

/**
 * <p>
 * Description:总工信息维护流程-提交校验
 * </p>
 *
 * @author liZhiRong
 */
public class MessageMaintenanceBeforeSubmit implements IBeforeSubmit {

    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final MessageMaintenanceService messageMaintenanceService = Constants.WEB_APPLICATION_CONTEXT.getBean(MessageMaintenanceService.class);
    private final ChiefEngineerDetailsService chiefEngineerDetailsService = Constants.WEB_APPLICATION_CONTEXT.getBean(ChiefEngineerDetailsService.class);

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {

        String staffAccount = null;
        String staffName = null;
        try {
            staffAccount = userCenterService.getCurrentStaff().getCode();
            staffName = userCenterService.getCurrentStaff().getName();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        if (ti == null){
            ChiefEngineerDetails details = chiefEngineerDetailsService.getChiefEngineerDetailsByCode(staffAccount);
            if (details != null){
                String states = details.getStates();
                if (states.equals("失效")){
                    return "失效状态下的总工不允许发起总工库信息维护流程";
                }
            }
            List<Map<String, Object>> mapList = messageMaintenanceService.submitCheck(staffAccount);
            if (mapList.size()>0){
                String key = mapList.get(0).get("KEY_").toString();
                return "总工："+staffName+"，您发起的总工信息维护申请："+key+"，正在审批中，待审批完成后再进行提交，详情请到项目总工信息维护-总工信息审批查询中查询、操作。";
            }
        }
        //项目信息-项目名称
        String projectInformation = (String) formData.get("projectInformation");
        Map<String, Object> projectInformationMap = JSON.parseObject(projectInformation, Map.class);
        Object projectInformationValue = projectInformationMap.get("datas");
        JSONArray projectInformationArray = JSONArray.fromObject(projectInformationValue);
        List projectInformationList = new ArrayList();
        for (int i = 0; i < projectInformationArray.size(); i++) {
            JSONObject obj = projectInformationArray.getJSONObject(i);
            String subProjectLeader = obj.getString("subProjectLeader");
            projectInformationList.add(obj.getString("projectName"));
            if (StringUtils.isNotEmpty(subProjectLeader)){
                String subtopicNameValue = obj.getString("subtopicNameValue");
                if (subtopicNameValue.isEmpty()){
                    return "当您选择了“子课题负责人”时，需填写负责人对应的子课题名称";
                }
                JSONArray jsonArray = JSONArray.fromObject(subtopicNameValue);
                for (int t = 0; t < jsonArray.size(); t++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(t);
                    String topicName = jsonObject.get("topicName").toString();
                    if (StringUtils.isEmpty(topicName)){
                        return "当您选择了“子课题负责人”时，需填写负责人对应的子课题名称";
                    }
                }
            }
        }
        Set<String> projectInformationSet = new HashSet(projectInformationList);
        if (projectInformationList.size() != projectInformationSet.size()){
            //说明有重复的
            return "请检查项目信息内容，项目名称不允许重复";
        }
        //授权发明专利信息-标题
        String inventionPatent = (String) formData.get("inventionPatent");
        Map<String, Object> inventionPatentMap = JSON.parseObject(inventionPatent, Map.class);
        Object inventionPatentValue = inventionPatentMap.get("datas");
        JSONArray inventionPatentArray = JSONArray.fromObject(inventionPatentValue);
        List inventionPatentList = new ArrayList();
        for (int i = 0; i < inventionPatentArray.size(); i++) {
            JSONObject obj = inventionPatentArray.getJSONObject(i);
            inventionPatentList.add(obj.getString("projectTitle"));
        }
        Set<String> inventionPatentSet = new HashSet(inventionPatentList);
        if (inventionPatentList.size() != inventionPatentSet.size()){
            //说明有重复的
            return "请检查授权发明专利信息内容，标题不允许重复";
        }
        //获奖信息-项目名称+奖项名称不允许重复
        String awardInformation = (String) formData.get("awardInformation");
        Map<String, Object> awardInformationMap = JSON.parseObject(awardInformation, Map.class);
        Object awardInformationValue = awardInformationMap.get("datas");
        JSONArray awardInformationArray = JSONArray.fromObject(awardInformationValue);
        List awardInformationList = new ArrayList();
        for (int i = 0; i < awardInformationArray.size(); i++) {
            JSONObject obj = awardInformationArray.getJSONObject(i);
            awardInformationList.add(obj.getString("projectName")+"-"+obj.getString("awardName"));
        }
        Set<String> awardInformationSet = new HashSet(awardInformationList);
        if (awardInformationList.size() != awardInformationSet.size()){
            //说明有重复的
            return "请检查获奖信息内容，项目名称+奖项名称不允许重复";
        }
        return "";
    }
}
