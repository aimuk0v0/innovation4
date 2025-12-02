package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.*;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SedimentAwardInformationService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ZgkAwardInformationService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:总工信息维护-获奖信息
 * </p>
 *
 * @author liZhiRong
 */
public class zgkAwardInformationComponent implements UserDefinedFieldAction {

    private final ZgkAwardInformationService zgkAwardInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(ZgkAwardInformationService.class);
    private final ResearchDeUnitService researchDeUnitService = Constants.WEB_APPLICATION_CONTEXT.getBean(ResearchDeUnitService.class);
    private final SedimentAwardInformationService sedimentAwardInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(SedimentAwardInformationService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        if (processInfo.getTaskId() != null && (processInfo.getTaskName()==null || !processInfo.getTaskName().equals("总工信息预发起"))) {
            List<ZgkAwardInformation> list = zgkAwardInformationService.findZgkAwardInformationByProcess(processInfo.getId());
            if (list != null && list.size()>0){
                for (ZgkAwardInformation awardInformation : list) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    String unitName = awardInformation.getUnitName();
                    Long researchUnitId = awardInformation.getResearchUnitId();
                    ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                    String categorys = awardInformation.getCategorys();
                    String projectName = awardInformation.getProjectName();
                    String awardLevel = awardInformation.getAwardLevel();
                    String awardAwardingDepartment = awardInformation.getAwardDepartment();
                    Date awardTime = awardInformation.getAwardTime();
                    String awardName = awardInformation.getAwardName();
                    String awardGrade = awardInformation.getAwardGrade();
                    String additionalRemarks = awardInformation.getAdditionalRemarks();
                    String awardee = awardInformation.getAwardee();
                    String remark = awardInformation.getRemark();
                    String fileLinKId = awardInformation.getFileLinkId();
                    map.put("unitName",unitName);
                    map.put("researchUnitName","");
                    map.put("researchUnit","");
                    if (unit != null){
                        if (unit.getStates().equals("生效")){
                            map.put("researchUnit",researchUnitId);
                        }
                        map.put("researchUnitName",unit.getUnitName());
                    }
                    map.put("category",categorys);
                    map.put("projectName",projectName);
                    map.put("awardLevel",awardLevel);
                    map.put("awardAwardingDepartment",awardAwardingDepartment);
                    map.put("awardTime",awardTime);
                    map.put("awardName",awardName);
                    map.put("awardGrade",awardGrade);
                    map.put("additionalRemarks",additionalRemarks);
                    map.put("awardee",awardee);
                    map.put("remark",remark);
                    map.put("fileLinkId",fileLinKId);
                    result.add(map);
                }
            }
            if (result != null && result.size()>0){
                return JSON.toJSONString(result);
            }
        }else {
            String currentStaffAccount = null;
            try {
                currentStaffAccount = userCenterService.getCurrentStaffAccount();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
            List<SedimentAwardInformation> list = sedimentAwardInformationService.getSedimentAwardInformationList(currentStaffAccount);
            if (list != null && list.size()>0){
                for (SedimentAwardInformation sedimentAwardInformation : list) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    String unitName = sedimentAwardInformation.getUnitName();
                    Long researchUnitId = sedimentAwardInformation.getResearchUnitId();
                    String categorys = sedimentAwardInformation.getCategorys();
                    String projectName = sedimentAwardInformation.getProjectName();
                    String awardLevel = sedimentAwardInformation.getAwardLevel();
                    String awardAwardingDepartment = sedimentAwardInformation.getAwardDepartment();
                    Date awardTime = sedimentAwardInformation.getAwardTime();
                    String awardName = sedimentAwardInformation.getAwardName();
                    String awardGrade = sedimentAwardInformation.getAwardGrade();
                    String additionalRemarks = sedimentAwardInformation.getAdditionalRemarks();
                    String awardee = sedimentAwardInformation.getAwardee();
                    String remark = sedimentAwardInformation.getRemark();
                    String fileLinKId = sedimentAwardInformation.getFileLinkId();
                    map.put("unitName",unitName);
                    map.put("researchUnitName","");
                    if (researchUnitId != null){
                        ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
//                        map.put("researchUnit",researchUnitId);
                        if (unit != null){
                            if (unit.getStates().equals("生效")){
                                map.put("researchUnit",researchUnitId);
                            }
                            map.put("researchUnitName",unit.getUnitName());
                        }
                    }
                    map.put("category",categorys);
                    map.put("projectName",projectName);
                    map.put("awardLevel",awardLevel);
                    map.put("awardAwardingDepartment",awardAwardingDepartment);
                    map.put("awardTime",awardTime);
                    map.put("awardName",awardName);
                    map.put("awardGrade",awardGrade);
                    map.put("additionalRemarks",additionalRemarks);
                    map.put("awardee",awardee);
                    map.put("remark",remark);
                    map.put("fileLinkId",fileLinKId);
                    result.add(map);
                }
            }
            if (result != null && result.size()>0){
                return JSON.toJSONString(result);
            }
        }
        return null;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        JSONObject json = JSONObject.fromObject(value);
        JSONArray array = json.getJSONArray("datas");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        zgkAwardInformationService.deleteOldData(processInfo.getId());
        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.isEmpty()) {
            } else {
                String unitName = obj.getString("unitName");
                String researchUnit = obj.getString("researchUnit");
                String category = obj.getString("category");
                String projectName = obj.getString("projectName");
                String awardLevel = obj.getString("awardLevel");
                String awardAwardingDepartment = obj.getString("awardAwardingDepartment");
                String awardTime = obj.getString("awardTime");
                String awardName = obj.getString("awardName");
                String awardGrade = obj.getString("awardGrade");
                String additionalRemarks = obj.getString("additionalRemarks");
                String awardee = obj.getString("awardee");
                String remark = obj.getString("remark");
                String fileLinKId = obj.getString("fileLinkId");
                ZgkAwardInformation awardInformation = new ZgkAwardInformation();
                awardInformation.setProcessId(processInfo.getId());
                awardInformation.setUnitName(unitName);
                awardInformation.setResearchUnitId(Long.valueOf(researchUnit));
                awardInformation.setCategorys(category);
                awardInformation.setProjectName(projectName);
                awardInformation.setAwardLevel(awardLevel);
                awardInformation.setAwardDepartment(awardAwardingDepartment);
                try {
                    if (StringUtils.isNotEmpty(awardTime)){
                        awardInformation.setAwardTime(sdf.parse(awardTime));
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                awardInformation.setAwardName(awardName);
                awardInformation.setAwardGrade(awardGrade);
                awardInformation.setAdditionalRemarks(additionalRemarks);
                awardInformation.setAwardee(awardee);
                awardInformation.setRemark(remark);
                awardInformation.setFileLinkId(fileLinKId);
                awardInformation.setSortOrder(Long.valueOf(i+1));
                zgkAwardInformationService.save(awardInformation);
            }
        }
        return null;
    }
}
