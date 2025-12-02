package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.component;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.*;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service.*;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.jbpm.util.StringUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:总工信息维护-项目信息
 * </p>
 *
 * @author liZhiRong
 */
public class ZgkProjectInformationComponent implements UserDefinedFieldAction {

    private final ZgkProjectInformationService zgkProjectInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(ZgkProjectInformationService.class);
    private final ResearchDeUnitService researchDeUnitService = Constants.WEB_APPLICATION_CONTEXT.getBean(ResearchDeUnitService.class);
    private final SubTopicInformationService subTopicInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(SubTopicInformationService.class);
    private final SedimentProjectInformationService sedimentProjectInformationService = Constants.WEB_APPLICATION_CONTEXT.getBean(SedimentProjectInformationService.class);
    private final UserCenterService userCenterService = Constants.WEB_APPLICATION_CONTEXT.getBean(UserCenterService.class);
    private final SedimentTopicInformationDaoService sedimentTopicInformationDaoService = Constants.WEB_APPLICATION_CONTEXT.getBean(SedimentTopicInformationDaoService.class);
    private final AwardFileService awardFileService = Constants.WEB_APPLICATION_CONTEXT.getBean(AwardFileService.class);
    private final FormDataService formDataService = (FormDataService) Constants.WEB_APPLICATION_CONTEXT.getBean("formDataService");

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        List<ZgkProjectInformation> list = zgkProjectInformationService.findZgkProjectInformationByProcess(processInfo.getId());
        if (list != null && list.size()>0){
            for (ZgkProjectInformation zgkProjectInformation : list) {
                HashMap<String, Object> map = new HashMap<String, Object>();
                String projectKey = zgkProjectInformation.getProjectKey();
                String projectName = zgkProjectInformation.getProjectName();
                String companyProject = zgkProjectInformation.getCompanyProject();
                Date projectPlanDate = zgkProjectInformation.getProjectPlanDate();
                Date projectCompleteDate = zgkProjectInformation.getProjectCompleteDate();
                Date conclusionPlanDate = zgkProjectInformation.getConclusionPlanDate();
                Date conclusionCompleteDate = zgkProjectInformation.getConclusionCompleteDate();
                String projectLeader = zgkProjectInformation.getProjectLeader();
                String subProjectLeader = zgkProjectInformation.getSubProjectLeader();
                String keyAreas = zgkProjectInformation.getKeyAreas();
                String projectType = zgkProjectInformation.getProjectType();
                String projectOwnershipBusiness = zgkProjectInformation.getProjectBusiness();
                String fileLinkId = zgkProjectInformation.getFileLinkId();
                Long id = zgkProjectInformation.getId();
                List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(id);
                if (topicInformationList != null && topicInformationList.size()>0){
                    List<Map<String, Object>> result1 = new ArrayList<Map<String, Object>>();
                    for (SubTopicInformation subTopicInformation : topicInformationList) {
                        Map<String, Object> map1 = new HashMap<String, Object>();
                        map1.put("personInChargeCode",subTopicInformation.getSubProjectCode());
                        map1.put("personInCharge",subTopicInformation.getSubProjectName());
                        map1.put("topicName",subTopicInformation.getTopicName());
                        result1.add(map1);
                    }
                    map.put("subtopicNameValue",result1);
                }
                map.put("projectKey",projectKey);
                map.put("projectName",projectName);
                map.put("companyProject",companyProject);
                map.put("researchUnitName","");
                map.put("researchUnit","");
                Long researchUnitId = zgkProjectInformation.getResearchUnitId();
                if(researchUnitId != null){
                    ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                    if (unit != null){
                        if (unit.getStates().equals("生效")){
                            map.put("researchUnit",researchUnitId);
                        }
                        map.put("researchUnitName",unit.getUnitName());
                    }
                }
                map.put("projectPlanDate",projectPlanDate);
                map.put("projectCompleteDate",projectCompleteDate);
                map.put("conclusionPlanDate",conclusionPlanDate);
                map.put("conclusionCompleteDate",conclusionCompleteDate);
                map.put("projectLeader",projectLeader);
                map.put("subProjectLeader",subProjectLeader);
                map.put("keyResearchAreas",keyAreas);
                map.put("projectType",projectType);
                map.put("projectOwnershipBusiness",projectOwnershipBusiness);
                map.put("fileLinkId",fileLinkId);
                map.put("projectInformationId",id);
                map.put("states",true);//表示可编辑、可删除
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
                List<SedimentProjectInformation> sedimentProjectInformationList = sedimentProjectInformationService.getSedimentProjectInformationList(currentStaffAccount);
                if (sedimentProjectInformationList != null && sedimentProjectInformationList.size()>0){
                    for (SedimentProjectInformation sedimentProjectInformation : sedimentProjectInformationList) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
                        String projectKey = sedimentProjectInformation.getProjectKey();
                        String projectName = sedimentProjectInformation.getProjectName();
                        String companyProject = sedimentProjectInformation.getCompanyProject();
                        Date projectPlanDate = sedimentProjectInformation.getProjectPlanDate();
                        Date projectCompleteDate = sedimentProjectInformation.getProjectCompleteDate();
                        Date conclusionPlanDate = sedimentProjectInformation.getConclusionPlanDate();
                        Date conclusionCompleteDate = sedimentProjectInformation.getConclusionCompleteDate();
                        String projectLeader = sedimentProjectInformation.getProjectLeader();
                        String subProjectLeader = sedimentProjectInformation.getSubProjectLeader();
                        String keyAreas = sedimentProjectInformation.getKeyAreas();
                        String projectType = sedimentProjectInformation.getProjectType();
                        String projectOwnershipBusiness = sedimentProjectInformation.getProjectBusiness();
                        String fileLinkId = sedimentProjectInformation.getFileLinkId();
                        Long id = sedimentProjectInformation.getId();
                        List<SedimentSubtopicInformation> topicInformationList = sedimentTopicInformationDaoService.getByProjectInformationId(id);
                        if (topicInformationList != null && topicInformationList.size()>0){
                            List<Map<String, Object>> result1 = new ArrayList<Map<String, Object>>();
                            for (SedimentSubtopicInformation subTopicInformation : topicInformationList) {
                                Map<String, Object> map1 = new HashMap<String, Object>();
                                map1.put("personInChargeCode",subTopicInformation.getSubProjectCode());
                                map1.put("personInCharge",subTopicInformation.getSubProjectName());
                                map1.put("topicName",subTopicInformation.getTopicName());
                                result1.add(map1);
                            }
                            map.put("subtopicNameValue",result1);
                        }
                        map.put("projectKey",projectKey);
                        map.put("projectName",projectName);
                        map.put("companyProject",companyProject);
                        map.put("states",false);//表示不可删除
                        Long researchUnitId = sedimentProjectInformation.getResearchUnitId();
                        if (researchUnitId != null){
                            ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                            if (unit != null){
                                if (unit.getStates().equals("生效")){
                                    map.put("researchUnit",researchUnitId);
                                }
                                map.put("researchUnitName",unit.getUnitName());
                            }
                        }
                        map.put("projectPlanDate",projectPlanDate);
                        map.put("projectCompleteDate",projectCompleteDate);
                        map.put("conclusionPlanDate",conclusionPlanDate);
                        map.put("conclusionCompleteDate",conclusionCompleteDate);
                        map.put("projectLeader",projectLeader);
                        map.put("subProjectLeader",subProjectLeader);
                        map.put("keyResearchAreas",keyAreas);
                        map.put("projectType",projectType);
                        map.put("projectOwnershipBusiness",projectOwnershipBusiness);
                        if (StringUtils.isEmpty(fileLinkId)){
                            map.put("fileLinkId",fileLinkId);
                        }else {
                            //又生成了一个fileLinkId，是因为如果不这么做，和信息沉淀的fileLinkId一致，导致没法判断附件是新增还是如何
                            StringBuilder sb = new StringBuilder(12);
                            for (int i = 0; i < 12; i++) {
                                int digit = (int)(Math.random() * 10);
                                sb.append(digit);
                            }
                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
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
        subTopicInformationService.deleteOldData(processInfo.getId());
        zgkProjectInformationService.deleteOldData(processInfo.getId());
        for (int i = 0; i < array.size(); i++) {
            JSONObject obj = array.getJSONObject(i);
            if (obj.isEmpty()) {
            } else {
                String subProjectLeader = obj.getString("subProjectLeader");
                Map<String, Object> map = new HashMap<String, Object>();
                if(StringUtils.isNotEmpty(obj.getString("projectKey"))){
                    map.put("projectKey",obj.getString("projectKey"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectName"))){
                    map.put("projectName",obj.getString("projectName"));
                }
                if(StringUtils.isNotEmpty(obj.getString("companyProject"))){
                    map.put("companyProject",obj.getString("companyProject"));
                }
                if(StringUtils.isNotEmpty(obj.getString("researchUnit"))){
                    map.put("researchUnit",obj.getString("researchUnit"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectPlanDate"))){
                    map.put("projectPlanDate",obj.getString("projectPlanDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectCompleteDate"))){
                    map.put("projectCompleteDate",obj.getString("projectCompleteDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("conclusionPlanDate"))){
                    map.put("conclusionPlanDate",obj.getString("conclusionPlanDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("conclusionCompleteDate"))){
                    map.put("conclusionCompleteDate",obj.getString("conclusionCompleteDate"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectLeader"))){
                    map.put("projectLeader",obj.getString("projectLeader"));
                }
                if(StringUtils.isNotEmpty(subProjectLeader)){
                    map.put("subProjectLeader",subProjectLeader);
                }
                if(StringUtils.isNotEmpty(obj.getString("keyResearchAreas"))){
                    map.put("keyResearchAreas",obj.getString("keyResearchAreas"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectType"))){
                    map.put("projectType",obj.getString("projectType"));
                }
                if(StringUtils.isNotEmpty(obj.getString("projectOwnershipBusiness"))){
                    map.put("projectOwnershipBusiness",obj.getString("projectOwnershipBusiness"));
                }
                List<Attach> attachList = awardFileService.getAttachByProcessInfo(obj.getString("fileLinKId"));
                if(attachList != null && attachList.size()>0){
                    map.put("fileLinKId",obj.getString("fileLinKId"));
                }

                ZgkProjectInformation information = new ZgkProjectInformation();
                if(map != null && map.size()>0){
                    information.setProcessId(processInfo.getId());
                    information.setProjectKey((String)map.get("projectKey"));
                    information.setProjectName((String)map.get("projectName"));
                    information.setCompanyProject((String)map.get("companyProject"));
                    if(StringUtils.isNotEmpty((String)map.get("researchUnit"))){
                        information.setResearchUnitId(Long.valueOf((String)map.get("researchUnit")));
                    }
                    try {
                        if (StringUtils.isNotEmpty((String)map.get("projectPlanDate"))){
                            information.setProjectPlanDate(sdf.parse((String)map.get("projectPlanDate")));
                        }
                        if (StringUtils.isNotEmpty((String)map.get("projectCompleteDate"))){
                            information.setProjectCompleteDate(sdf.parse((String)map.get("projectCompleteDate")));
                        }
                        if (StringUtils.isNotEmpty((String)map.get("conclusionPlanDate"))){
                            information.setConclusionPlanDate(sdf.parse((String)map.get("conclusionPlanDate")));
                        }
                        if (StringUtils.isNotEmpty((String)map.get("conclusionCompleteDate"))){
                            information.setConclusionCompleteDate(sdf.parse((String)map.get("conclusionCompleteDate")));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    information.setProjectLeader((String)map.get("projectLeader"));
                    information.setSubProjectLeader((String)map.get("subProjectLeader"));
                    information.setKeyAreas((String)map.get("keyResearchAreas"));
                    information.setProjectType((String)map.get("projectType"));
                    information.setProjectBusiness((String)map.get("projectOwnershipBusiness"));
                    information.setFileLinkId((String)map.get("fileLinKId"));
                    information.setSortOrder(Long.valueOf(i+1));
                    zgkProjectInformationService.save(information);
                }
                Long id = information.getId();
                if (StringUtils.isNotEmpty(subProjectLeader)){
                    String subtopicNameValue = obj.getString("subtopicNameValue");
                    if(StringUtils.isNotEmpty(subtopicNameValue)){
                        JSONArray jsonArray = JSONArray.fromObject(subtopicNameValue);
                        for (int t = 0; t < jsonArray.size(); t++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(t);
                            if(StringUtils.isNotEmpty(jsonObject.get("topicName").toString())){
                                SubTopicInformation subTopicInformation = new SubTopicInformation();
                                String personInChargeCode = jsonObject.get("personInChargeCode").toString();
                                String personInCharge = jsonObject.get("personInCharge").toString();
                                String topicName = jsonObject.get("topicName").toString();
                                subTopicInformation.setProjectInformationId(id);
                                subTopicInformation.setSubProjectCode(personInChargeCode);
                                subTopicInformation.setSubProjectName(personInCharge);
                                subTopicInformation.setTopicName(topicName);
                                subTopicInformation.setNumber(Long.valueOf(t+1));
                                subTopicInformationService.save(subTopicInformation);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
}
