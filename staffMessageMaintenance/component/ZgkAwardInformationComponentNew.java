package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentAwardInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkAwardInformation;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ResearchDeUnitService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.SedimentAwardInformationService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.ZgkAwardInformationService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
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
 * @author minghui
 */
public class ZgkAwardInformationComponentNew implements UserDefinedFieldAction {
    private final ZgkAwardInformationService zgkAwardInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(ZgkAwardInformationService.class);
    private final ResearchDeUnitService researchDeUnitService = Constants.WEB_APPLICATION_CONTEXT.getBean(ResearchDeUnitService.class);
    private final SedimentAwardInformationService sedimentAwardInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(SedimentAwardInformationService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final AwardFileService awardFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFileService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<ZgkAwardInformation> list = zgkAwardInformationService.findZgkAwardInformationByProcess(processInfo.getId());
        if (list != null && list.size()>0){
            for (ZgkAwardInformation awardInformation : list) {
                HashMap<String, Object> map = new HashMap<String, Object>();
                String categorys = awardInformation.getCategorys();
                String projectName = awardInformation.getProjectName();
                String awardLevel = awardInformation.getAwardLevel();
                String awardAwardingDepartment = awardInformation.getAwardDepartment();
                Date awardTime = awardInformation.getAwardTime();
                String awardName = awardInformation.getAwardName();
                String awardGrade = awardInformation.getAwardGrade();
                String additionalRemarks = awardInformation.getAdditionalRemarks();
                String awardee = awardInformation.getAwardee();
                String awardeeSort = awardInformation.getAwardeeSort();
                String fileLinKId = awardInformation.getFileLinkId();
                map.put("researchUnitName","");
                map.put("researchUnit","");
                Long researchUnitId = awardInformation.getResearchUnitId();
                if(researchUnitId != null){
                    ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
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
                map.put("awardeeSort",awardeeSort);
                map.put("fileLinkId",fileLinKId);
                result.add(map);
            }
        }else{
            if(StringUtils.isNotEmpty(processInfo.getPdName())){
                Object field0 = formDataService.getProcessFieldValue(processInfo.getId(), "field0");//员工账号
                if(field0 != null && "1".equals(field0)){
                    return null;
                }
            }

            if (processInfo.getTaskId() == null || "总工信息预发起".equals(processInfo.getTaskName())) {
                String currentStaffAccount = null;
                try {
                    currentStaffAccount = userCenterService.getCurrentStaffAccount();
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
                List<SedimentAwardInformation> sedimentAwardInformationList = sedimentAwardInformationService.getSedimentAwardInformationList(currentStaffAccount);
                if (sedimentAwardInformationList != null && sedimentAwardInformationList.size()>0){
                    for (SedimentAwardInformation sedimentAwardInformation : sedimentAwardInformationList) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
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
                        String fileLinKId = sedimentAwardInformation.getFileLinkId();
                        String awardeeSort = sedimentAwardInformation.getAwardeeSort();
                        map.put("researchUnitName","");
                        if (researchUnitId != null){
                            ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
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
                        map.put("awardeeSort",awardeeSort);
                        if (StringUtils.isEmpty(fileLinKId)){
                            map.put("fileLinkId",fileLinKId);
                        }else {
                            StringBuilder sb = new StringBuilder(12);
                            for (int i = 0; i < 12; i++) {
                                int digit = (int)(Math.random() * 10);
                                sb.append(digit);
                            }
                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinKId);
                            if (attachList != null && attachList.size()>0){
                                for (Attach attach : attachList) {
                                    Long attachId = attach.getAttachId();
                                    awardFileService.addToExtProcessAttach(attachId.toString(),sb.toString());
                                }
                            }
                            map.put("fileLinkId",sb.toString());
                        }
                        result.add(map);
                    }
                }
            }
        }
        if (result != null && result.size()>0){
            return JSON.toJSONString(result);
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
                Map<String, Object> map = new HashMap<String, Object>();
                if(StringUtils.isNotEmpty(obj.getString("researchUnit"))){
                    map.put("researchUnit",obj.getString("researchUnit"));
                }
                if(StringUtils.isNotEmpty(obj.getString("category"))){
                    map.put("category",obj.getString("category"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectName"))){
                    map.put("projectName",obj.getString("projectName"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardLevel"))){
                    map.put("awardLevel",obj.getString("awardLevel"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardAwardingDepartment"))){
                    map.put("awardAwardingDepartment",obj.getString("awardAwardingDepartment"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardTime"))){
                    map.put("awardTime",obj.getString("awardTime"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardName"))){
                    map.put("awardName",obj.getString("awardName"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardGrade"))){
                    map.put("awardGrade",obj.getString("awardGrade"));
                }
                if(StringUtils.isNotEmpty(obj.getString("additionalRemarks"))){
                    map.put("additionalRemarks",obj.getString("additionalRemarks"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardee"))){
                    map.put("awardee",obj.getString("awardee"));
                }
                if(StringUtils.isNotEmpty(obj.getString("awardeeSort"))){
                    map.put("awardeeSort",obj.getString("awardeeSort"));
                }
                List<Attach> attachList = awardFileService.getAttachByProcessInfo(obj.getString("fileLinkId"));
                if(attachList != null && attachList.size()>0){
                    map.put("fileLinkId",obj.getString("fileLinkId"));
                }
                if(map != null && map.size()>0){
                    ZgkAwardInformation awardInformation = new ZgkAwardInformation();
                    awardInformation.setProcessId(processInfo.getId());
                    if(StringUtils.isNotEmpty((String)map.get("researchUnit"))){
                        awardInformation.setResearchUnitId(Long.valueOf((String)map.get("researchUnit")));
                    }
                    awardInformation.setCategorys((String)map.get("category"));
                    awardInformation.setProjectName((String)map.get("projectName"));
                    awardInformation.setAwardLevel((String)map.get("awardLevel"));
                    awardInformation.setAwardDepartment((String)map.get("awardAwardingDepartment"));
                    try {
                        if (StringUtils.isNotEmpty((String)map.get("awardTime"))){
                            awardInformation.setAwardTime(sdf.parse((String)map.get("awardTime")));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    awardInformation.setAwardName((String)map.get("awardName"));
                    awardInformation.setAwardGrade((String)map.get("awardGrade"));
                    awardInformation.setAdditionalRemarks((String)map.get("additionalRemarks"));
                    awardInformation.setAwardee((String)map.get("awardee"));
                    awardInformation.setAwardeeSort((String)map.get("awardeeSort"));
                    awardInformation.setFileLinkId((String)map.get("fileLinkId"));
                    awardInformation.setSortOrder(Long.valueOf(i+1));
                    zgkAwardInformationService.save(awardInformation);
                }
            }
        }
        return null;
    }
}
