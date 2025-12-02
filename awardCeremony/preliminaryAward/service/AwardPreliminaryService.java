package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalInterfaceService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.AwardPreliminaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.ExpertGroupAssignDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:初评
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardPreliminaryService extends BaseService<Serializable> {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardPreliminaryDao awardPreliminaryDao;
    @Autowired
    private FormalInterfaceService formalInterfaceService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ExpertGroupAssignDao expertGroupAssignDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private ExpertApproveTableService expertApproveTableService;
    @Autowired
    private ExpertReviewCollectService expertReviewCollectService;
    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    public List<Map<String, Object>> queryAwardPreliminary(Long processId) {
        List<Map<String, Object>> list = awardPreliminaryDao.queryAwardPreliminary(processId);
        return list;
    }

    public  HashMap<String, Object> queryAwardPreliminaryAssign(Long processId) {
        List<Map<String, Object>> list = awardPreliminaryDao.queryAwardPreliminaryAssign(processId);
        HashMap<String, Object> hashMap2 = new HashMap<String, Object>();
        List<Map<String, Object>> list1 = new ArrayList<Map<String, Object>>();
        if(list!=null){
            for (Map<String, Object> map : list) {
                HashMap<String, Object> hashMap1 = new HashMap<String, Object>();
                String awardType = (String) map.get("AWARD_TYPE");
                BigDecimal awardProcessIdSon = (BigDecimal) map.get("AWARD_PROCESS_ID_SON");

                //scienceAwardDeclare--评奖
                //scienceAwardDeclareInFa --接口人
                //scienceAwardDecl--申报人
                if ("科学技术进步奖".equals(awardType)){
                    String dominicalDirection="";
                    String subalternDirection="";
                    String year="";
                    String awardProcessId="";
                    FormalInterfaceTable interfaceTable = formalInterfaceService.findMainInfoByProcessId(Long.valueOf(awardProcessIdSon.toString()));
                    if (interfaceTable!=null){
                        //证明有不通过的数据,进行补充了
                        if ("自行补充".equals(interfaceTable.getSupplementWay())){
                            HashMap<String, Object> hashMap = awardPreliminaryDao.queryAwardDataDetail("scienceAwardDeclareInFa", interfaceTable.getInterfaceNewId());

                            if (hashMap != null) {
                                // 处理 DOMINICALDIRECTION
                                Object dominicalDirectionObj = hashMap.get("DOMINICALDIRECTION");
                                dominicalDirection = dominicalDirectionObj != null ? dominicalDirectionObj.toString() : null;

                                // 处理 SUBALTERNDIRECTION
                                Object subalternDirectionObj = hashMap.get("SUBALTERNDIRECTION");
                                subalternDirection = subalternDirectionObj != null ? subalternDirectionObj.toString() : null;

                                Object year_ = hashMap.get("YEAR_");
                                year = year_ != null ? year_.toString() : null;

                                Object process_id = hashMap.get("PROCESS_ID");
                                awardProcessId = process_id != null ? process_id.toString() : null;


                            }

                        }else {
                            HashMap<String, Object> hashMap = awardPreliminaryDao.queryAwardDataDetail("scienceAwardDecl", interfaceTable.getInterfaceNewId());
                            if (hashMap != null) {
                                // 处理 DOMINICALDIRECTION
                                Object dominicalDirectionObj = hashMap.get("DOMINICALDIRECTION");
                                dominicalDirection = dominicalDirectionObj != null ? dominicalDirectionObj.toString() : null;

                                // 处理 SUBALTERNDIRECTION
                                Object subalternDirectionObj = hashMap.get("SUBALTERNDIRECTION");
                                subalternDirection = subalternDirectionObj != null ? subalternDirectionObj.toString() : null;

                                Object year_ = hashMap.get("YEAR_");
                                year = year_ != null ? year_.toString() : null;

                                Object process_id = hashMap.get("PROCESS_ID");
                                awardProcessId = process_id != null ? process_id.toString() : null;
                            }
                        }
                    }else {
                        HashMap<String, Object> hashMap = awardPreliminaryDao.queryAwardDataDetail("scienceAwardDeclare", Long.valueOf(awardProcessIdSon.toString()));
                        if (hashMap != null) {
                            // 处理 DOMINICALDIRECTION
                            Object dominicalDirectionObj = hashMap.get("DOMINICALDIRECTION");
                            dominicalDirection = dominicalDirectionObj != null ? dominicalDirectionObj.toString() : null;

                            // 处理 SUBALTERNDIRECTION
                            Object subalternDirectionObj = hashMap.get("SUBALTERNDIRECTION");
                            subalternDirection = subalternDirectionObj != null ? subalternDirectionObj.toString() : null;

                            Object year_ = hashMap.get("YEAR_");
                            year = year_ != null ? year_.toString() : null;

                            Object process_id = hashMap.get("PROCESS_ID");
                            awardProcessId = process_id != null ? process_id.toString() : null;
                        }
                    }
                    //查询专家
                    AwardsExpert expert = this.getExpertByCondition("组长", "科学技术进步奖", dominicalDirection, year);

                    if (expert==null){
                        hashMap2.put("code",500);
                        hashMap2.put("data",null);
                        hashMap2.put("message",year+"年科学技术进步奖,业务领域为"+dominicalDirection+"没有配置专家组长,请去评奖专家组管理配置完成,再发起评奖初评申请");
                        return hashMap2;
                    }

                    hashMap1.put("awardType","科学技术进步奖");
                    hashMap1.put("dominicaldirection",dominicalDirection);
                    hashMap1.put("subalternDirection",subalternDirection);
                    hashMap1.put("expertCode",expert.getExpertAccount());
                    hashMap1.put("expertName",expert.getExpertName());
                    hashMap1.put("expertDept",expert.getDeptName());
                    hashMap1.put("processId",awardProcessId);
                    hashMap1.put("oldAwardProcessId",awardProcessIdSon.toString());
                    hashMap1.put("pjAwardProcessId",processId.toString());
                    list1.add(hashMap1);
                    hashMap2.put("code",200);
                    hashMap2.put("data",list1);
                    hashMap2.put("message",null);

                }


                if ("优秀专利奖".equals(awardType)){
                    String awardTaskYearText = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessIdSon.toString()), "awardTaskYearText");
                    FormalInterfaceTable interfaceTable = formalInterfaceService.findMainInfoByProcessId(Long.valueOf(awardProcessIdSon.toString()));
                    AwardsExpert expert = this.getExpertByCondition("组长", "优秀专利奖", "优秀专利", awardTaskYearText);
                    if (expert==null){
                        hashMap2.put("code",500);
                        hashMap2.put("data",null);
                        hashMap2.put("message",awardTaskYearText+"年优秀专利奖,没有配置专家组长,请去评奖专家组管理配置完成,再发起评奖初评申请");
                        return hashMap2;
                    }

                    hashMap1.put("awardType","优秀专利奖");
                    hashMap1.put("dominicaldirection",null);
                    hashMap1.put("subalternDirection",null);
                    hashMap1.put("expertCode",expert.getExpertAccount());
                    hashMap1.put("expertName",expert.getExpertName());
                    hashMap1.put("expertDept",expert.getDeptName());
                    if (interfaceTable!=null){
                        hashMap1.put("processId",interfaceTable.getInterfaceNewId());
                    }else {
                        hashMap1.put("processId",awardProcessIdSon.toString());
                    }
                    hashMap1.put("oldAwardProcessId",awardProcessIdSon.toString());
                    hashMap1.put("pjAwardProcessId",processId.toString());
                    list1.add(hashMap1);
                    hashMap2.put("code",200);
                    hashMap2.put("data",list1);
                    hashMap2.put("message",null);
                }

                if ("创新组织奖".equals(awardType)){
                    String awardTaskYearText = (String) formDataService.getProcessFieldValue(Long.valueOf(awardProcessIdSon.toString()), "awardTaskYearText");
                    FormalInterfaceTable interfaceTable = formalInterfaceService.findMainInfoByProcessId(Long.valueOf(awardProcessIdSon.toString()));
                    AwardsExpert expert = this.getExpertByCondition("组长", "创新组织奖", "创新组织", awardTaskYearText);
                    if (expert==null){
                        hashMap2.put("code",500);
                        hashMap2.put("data",null);
                        hashMap2.put("message",awardTaskYearText+"年创新组织奖,没有配置专家组长,请去评奖专家组管理配置完成,再发起评奖初评申请");
                        return hashMap2;
                    }

                    hashMap1.put("awardType","创新组织奖");
                    hashMap1.put("dominicaldirection",null);
                    hashMap1.put("subalternDirection",null);
                    hashMap1.put("expertCode",expert.getExpertAccount());
                    hashMap1.put("expertName",expert.getExpertName());
                    hashMap1.put("expertDept",expert.getDeptName());
                    if (interfaceTable!=null){
                        hashMap1.put("processId",interfaceTable.getInterfaceNewId());
                    }else {
                        hashMap1.put("processId",awardProcessIdSon.toString());
                    }
                    hashMap1.put("oldAwardProcessId",awardProcessIdSon.toString());
                    hashMap1.put("pjAwardProcessId",processId.toString());
                    list1.add(hashMap1);
                    hashMap2.put("code",200);
                    hashMap2.put("data",list1);
                    hashMap2.put("message",null);
                }

            }
        }
        return hashMap2;
    }

    public AwardsExpert getExpertByCondition(String role, String awardType, String businessDomain, String year) {
        return awardPreliminaryDao.getExpertByCondition(role, awardType, businessDomain, year);
    }

    /**
     * 优秀奖专家组长分配汇总表
     * @param
     * @return
     * @throws NotLoginException
     */
    public List<HashMap<String, Object>> queryFineAwardExpertGroup(Long processId,String type) {
        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        if ("1".equals(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,null);

            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey", processInfo.getKey());
                    String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareName");
                    String patentNumber = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentNumber");
                    String patentName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentName");
                    Staff staff = userCenterService.getStaff(declareName);
                    if (staff!=null){
                        map.put("declareName", staff.getName());
                    }
                    map.put("title",processInfo.getTitle());
                    map.put("patentNumber",patentNumber);
                    map.put("patentName",patentName);
                    list.add(map);
                }
            }
        }else if ("2".equals(type)){
            ExpertApproveTable expertApproveTable = expertApproveTableService.getApproveData(processId);
            if (expertApproveTable!=null){
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(expertApproveTable.getPProcessId(),null);
                if (workloadInfos != null) {
                    for (ExpertGroupAssign workloadInfo : workloadInfos) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
                        map.put("id", workloadInfo.getId_().toString());
                        map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                        ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                        map.put("processKey", processInfo.getKey());
                        String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareName");
                        String patentNumber = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentNumber");
                        String patentName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentName");
                        Staff staff = userCenterService.getStaff(declareName);
                        if (staff!=null){
                            map.put("declareName", staff.getName());
                        }
                        map.put("title",processInfo.getTitle());
                        map.put("patentNumber",patentNumber);
                        map.put("patentName",patentName);
                        list.add(map);
                    }
                }
            }


        }
        return list;
    }


    public List<HashMap<String, Object>> queryInnovateAwardExpertGroup(Long processId,String type) {
        //专家创新组织评审流程
        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        if ("1".equals(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,null);
            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey", processInfo.getKey());
                    String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareName");
                    Staff staff = userCenterService.getStaff(declareName);
                    if(staff!=null){
                        map.put("dept", staff.getUserOrgs());
                        map.put("declareName", staff.getName());
                    }
                    list.add(map);
                }
            }
        }
        if ("2".equals(type)){
            ExpertApproveTable expertApproveTable = expertApproveTableService.getApproveData(processId);
            if (expertApproveTable!=null){
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(expertApproveTable.getPProcessId(),null);
                if (workloadInfos != null) {
                    for (ExpertGroupAssign workloadInfo : workloadInfos) {
                        HashMap<String, Object> map = new HashMap<String, Object>();
                        map.put("id", workloadInfo.getId_().toString());
                        map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                        ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                        map.put("processKey", processInfo.getKey());
                        String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareName");
                        Staff staff = userCenterService.getStaff(declareName);
                        if(staff!=null){
                            map.put("dept", staff.getUserOrgs());
                            map.put("declareName", staff.getName());
                        }
                        list.add(map);
                    }
                }
            }


        }
        return list;

    }

    public List<HashMap<String, Object>> queryScieAwardExpertGroup(Long processId,String type) {
        //专家创新组织评审流程
        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        if ("1".equals(type)){
            ExpertApproveTable expertApproveTable = expertApproveTableService.getApproveData(processId);
            if (expertApproveTable!=null){
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(expertApproveTable.getPProcessId(),null);
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id",workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon",workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey",processInfo.getKey());
                    Object declareProjectName = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareProjectName");
                    Object dominicalDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "dominicalDirection");
                    Object subalternDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "subalternDirection");
                    map.put("declareProjectName",declareProjectName != null ? declareProjectName.toString() : null);
                    map.put("dominicalDirection",dominicalDirection != null ? dominicalDirection.toString() : null);
                    map.put("subalternDirection",subalternDirection != null? subalternDirection.toString() : null);
                    map.put("applicationArea", "主方向".equals(workloadInfo.getApplicationArea()) ? "是":"否");
                    map.put("subArea",workloadInfo.getSubArea());
                    map.put("title",processInfo.getTitle());
                    list.add(map);
                }
            }

        }

        if ("2".equals(type)){
                List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getData(processId,null);
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id",workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon",workloadInfo.getAwardProcessIdSon());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey",processInfo.getKey());
                    Object declareProjectName = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareProjectName");
                    Object dominicalDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "dominicalDirection");
                    Object subalternDirection = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "subalternDirection");
                    map.put("declareProjectName",declareProjectName != null ? declareProjectName.toString() : null);
                    map.put("dominicalDirection",dominicalDirection != null ? dominicalDirection.toString() : null);
                    map.put("subalternDirection",subalternDirection != null? subalternDirection.toString() : null);
                    map.put("applicationArea", "主方向".equals(workloadInfo.getApplicationArea()) ? "是":"否");
                    map.put("subArea",workloadInfo.getSubArea());
                    map.put("title",processInfo.getTitle());
                    map.put("subExplain",workloadInfo.getSubArea());
                    list.add(map);
                }
        }
        return list;

    }


    public List<HashMap<String, Object>> queryDetail(Long processId,String type) {
        ArrayList<HashMap<String, Object>> list = new ArrayList<HashMap<String, Object>>();
        //优秀
        if ("1".equals(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getDataByCpProcessId(processId,"优秀专利");

            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                    map.put("newProcessId", workloadInfo.getNewProcessId());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey", processInfo.getKey());
                    String patentNumber = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentNumber");
                    map.put("title",processInfo.getTitle());
                    map.put("avgScore",workloadInfo.getAvgScore());
                    map.put("patentNumber",patentNumber);
                    map.put("awardName",workloadInfo.getAwardName());
                    map.put("awardReason",workloadInfo.getAwardReason());
                    List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(workloadInfo.getNewProcessId()));
                    if (pointData != null && !pointData.isEmpty()) {
                        StringBuffer expert = new StringBuffer();
                        for (int i = 0; i < pointData.size(); i++) {
                            HashMap<String, Object> pointDatum = pointData.get(i);
                            String expert_code = (String) pointDatum.get("EXPERT");

                            if (expert_code != null) {
                                expert.append(expert_code);
                                if (i < pointData.size() - 1) {
                                    expert.append(",");
                                }
                            }
                        }
                        if (expert.length()>0){
                            map.put("expert",expert);
                        }
                    }

                    list.add(map);
                }
            }
        }
        //创新组织
        if ("2".equals(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getDataByCpProcessId(processId,"创新组织");

            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                    map.put("newProcessId", workloadInfo.getNewProcessId());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey", processInfo.getKey());
                    String patentNumber = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentNumber");
                    map.put("title",processInfo.getTitle());
                    map.put("avgScore",workloadInfo.getAvgScore());
                    String declareName = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "interfaceName");
                    Staff staff = userCenterService.getStaff(declareName);
                    if(staff!=null){
                        map.put("dept", staff.getUserOrgs());
                        map.put("declareName", staff.getName());
                    }
                    map.put("awardName",workloadInfo.getAwardName());
                    map.put("awardReason",workloadInfo.getAwardReason());
                    List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(workloadInfo.getNewProcessId()));
                    if (pointData != null && !pointData.isEmpty()) {
                        StringBuffer expert = new StringBuffer();
                        for (int i = 0; i < pointData.size(); i++) {
                            HashMap<String, Object> pointDatum = pointData.get(i);
                            String expert_code = (String) pointDatum.get("EXPERT");

                            if (expert_code != null) {
                                expert.append(expert_code);
                                if (i < pointData.size() - 1) {
                                    expert.append(",");
                                }
                            }
                        }
                        if (expert.length()>0){
                            map.put("expert",expert);
                        }
                    }

                    list.add(map);
                }
            }
        }

        if ("3".equals(type)){
            List<ExpertGroupAssign> workloadInfos = expertGroupAssignDao.getDataBySciCpProcessId(processId,"科学");

            if (workloadInfos != null) {
                for (ExpertGroupAssign workloadInfo : workloadInfos) {
                    HashMap<String, Object> map = new HashMap<String, Object>();
                    map.put("id", workloadInfo.getId_().toString());
                    map.put("awardProcessIdSon", workloadInfo.getAwardProcessIdSon());
                    map.put("newProcessId", workloadInfo.getNewProcessId());
                    ProcessInfo processInfo = processService.get(Long.valueOf(workloadInfo.getAwardProcessIdSon()));
                    map.put("processKey", processInfo.getKey());
                    String patentNumber = (String) formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "patentNumber");
                    map.put("title",processInfo.getTitle());
                    map.put("avgScore",workloadInfo.getAvgScore());
                    Object declareProjectName = formDataService.getProcessFieldValue(Long.valueOf(workloadInfo.getNewProcessId()), "declareProjectName");
                    map.put("declareProjectName",declareProjectName != null ? declareProjectName.toString() : null);
                    map.put("awardName",workloadInfo.getAwardName());
                    map.put("awardReason",workloadInfo.getAwardReason());
                    List<HashMap<String, Object>> pointData = expertReviewCollectService.getPointData(Long.valueOf(workloadInfo.getNewProcessId()));
                    if (pointData != null && !pointData.isEmpty()) {
                        StringBuffer expert = new StringBuffer();
                        for (int i = 0; i < pointData.size(); i++) {
                            HashMap<String, Object> pointDatum = pointData.get(i);
                            String expert_code = (String) pointDatum.get("EXPERT");

                            if (expert_code != null) {
                                expert.append(expert_code);
                                if (i < pointData.size() - 1) {
                                    expert.append(",");
                                }
                            }
                        }
                        if (expert.length()>0){
                            map.put("expert",expert);
                        }
                    }

                    list.add(map);
                }
            }
        }

        return list;
    }




}
