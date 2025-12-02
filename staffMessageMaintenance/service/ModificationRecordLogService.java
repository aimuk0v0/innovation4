package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.DataCompareAttachDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateProblemDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.MessageMaintenanceConfirmDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ModificationRecordLogDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.SedimentSelectedExpertDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.*;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class ModificationRecordLogService extends BaseService<ModificationRecordLog> {

    @Autowired
    private ModificationRecordLogDao modificationRecordLogDao;
    @Override
    protected BaseDao<ModificationRecordLog> getDao() {
        return modificationRecordLogDao;
    }
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ChiefEngineerDetailsService chiefEngineerDetailsService;
    @Autowired
    private SedimentSelectedExpertDao sedimentSelectedExpertDao;
    @Autowired
    private ResearchDeUnitService researchDeUnitService;
    @Autowired
    private SelectedExpertService selectedExpertService;
    @Autowired
    private ZgkProjectInformationService zgkProjectInformationService;
    @Autowired
    private SubTopicInformationService subTopicInformationService;
    @Autowired
    private SedimentProjectInformationService sedimentProjectInformationService;
    @Autowired
    private SedimentTopicInformationDaoService sedimentTopicInformationDaoService;
    @Autowired
    private AwardFileService awardFileService;
    @Autowired
    private ZgkInventionPatentService zgkInventionPatentService;
    @Autowired
    private SedimentInventionPatentService sedimentInventionPatentService;
    @Autowired
    private ZgkAwardInformationService zgkAwardInformationService;
    @Autowired
    private SedimentAwardInformationService sedimentAwardInformationService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private DataCompareAttachDao dataCompareAttachDao;
    @Autowired
    private MessageMaintenanceConfirmDao messageMaintenanceConfirmDao;
    @Autowired
    private InnovateProblemDao innovateProblemDao;
    @Autowired
    private MessageMaintenanceService messageMaintenanceService;

    /**
     * 根据流程id，查询出总工进行的操作数据变化
     * @param processId
     */
    public void addModificationRecordLog(Long processId) {
        try {
            List<ModificationRecordLog> recordLogList = modificationRecordLogDao.findByProcessId(processId);
            if (recordLogList != null){
                for (ModificationRecordLog modificationRecordLog : recordLogList) {
                    modificationRecordLog.setIsDelete(Long.valueOf(1));
                    modificationRecordLogDao.update(modificationRecordLog);
                }
            }
            Map<String, Object> formMap = formDataService.getProcessData(processId);
            String staffAccount = (String) formMap.get("staffAccount");//员工账号
            ChiefEngineerDetails chiefEngineerDetails = chiefEngineerDetailsService.getChiefEngineerDetailsByCode(staffAccount);
            if (chiefEngineerDetails != null){
                Set<String> moduleSet = new LinkedHashSet<String>();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                //此时才说明这个人已经是总工了
                String staffCode = (String) formMap.get("staffCode");//员工编码
                String researchAndDeUnit = (String) formMap.get("researchAndDeUnit");//所属研发单位
                String entryTime = (String) formMap.get("entryTime");//入职时间
                String politicalStatus = (String) formMap.get("politicalStatus");//政治面貌
                String gender = (String) formMap.get("gender");//性别
                String educationalBackground = (String) formMap.get("educationalBackground");//学历
                String dateOfBirth = (String) formMap.get("dateOfBirth");//出生年月日
                String technicalTitle = (String) formMap.get("technicalTitle");//职称
                Object titleName = formMap.get("titleName");//职称名称
                String professionalField = (String) formMap.get("professionalField");//专业领域
                //比较个人基本信息是否有变化
                List<Map<String, Object>> selectedExpertList = sedimentSelectedExpertDao.getExpertsByStaffCode(staffAccount);//查询出的总工数据沉淀表的入选专家数据
                String selectedExperts = (String) formMap.get("selectedExperts");
                String[] expertsSplit = null;
                if (StringUtils.isNotEmpty(selectedExperts)) {
                    expertsSplit = selectedExperts.split(",");//入选专家
                }
                ArrayList<String> stringOne = new ArrayList<String>();//变更字段/内容-变更
                ArrayList<String> stringTwo = new ArrayList<String>();//变更字段/内容-新增
                ArrayList<String> stringThree = new ArrayList<String>();//变更字段/内容-删除

                ArrayList<String> stringFour = new ArrayList<String>();//原始值-变更
                ArrayList<String> stringSix = new ArrayList<String>();//原始值-删除

                ArrayList<String> stringSeven = new ArrayList<String>();//新值-变更
                ArrayList<String> stringEight = new ArrayList<String>();//新值-新增

                String employeeCode = chiefEngineerDetails.getEmployeeCode();
                if (StringUtils.isEmpty(employeeCode)){
                    stringTwo.add("员工编码");
                    stringEight.add("员工编码("+staffCode+")");
                    moduleSet.add("个人基本信息");
                }else {
                    if (!employeeCode.equals(staffCode)){
                        stringOne.add("员工编码");
                        stringFour.add("员工编码("+employeeCode+")");
                        stringSeven.add("员工编码("+staffCode+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                Long unitId = chiefEngineerDetails.getUnitId();
                ResearchDeUnit researchDeUnit = researchDeUnitService.get(Long.valueOf(researchAndDeUnit));
                if (unitId != null && StringUtils.isNotEmpty(unitId.toString())){
                    //说明所属研发单位不为空
                    if (!researchAndDeUnit.equals(unitId.toString())){
                        //变更
                        stringOne.add("所属研发单位");
                        ResearchDeUnit unitIdUnit = researchDeUnitService.get(unitId);
                        if (unitIdUnit != null){
                            stringFour.add("所属研发单位("+unitIdUnit.getUnitName()+")");
                        }else {
                            stringFour.add("原始研发单位id"+unitId);
                        }
                        stringSeven.add("所属研发单位("+researchDeUnit.getUnitName()+")");
                        moduleSet.add("个人基本信息");
                    }
                }else {
                    //说明所属研发单位为空
                    stringTwo.add("所属研发单位");
                    stringEight.add("所属研发单位("+researchDeUnit.getUnitName()+")");
                    moduleSet.add("个人基本信息");
                }

                Date oldEntryTime = chiefEngineerDetails.getEntryTime();
                if (oldEntryTime != null && oldEntryTime.getTime() != 0){
                    try {
                        oldEntryTime = sdf.parse(sdf.format(oldEntryTime));
                        Date parse = sdf.parse(entryTime);
                        if (!oldEntryTime.equals(parse)){
                            stringOne.add("入职时间");
                            stringFour.add("入职时间("+sdf.format(oldEntryTime)+")");
                            stringSeven.add("入职时间("+sdf.format(parse)+")");
                            moduleSet.add("个人基本信息");
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }else {
                    //入职时间为空
                    stringTwo.add("入职时间");
                    stringEight.add("入职时间("+sdf.format(sdf.parse(entryTime))+")");
                    moduleSet.add("个人基本信息");
                }

                String oldPoliticalStatus = chiefEngineerDetails.getPoliticalStatus();
                if (StringUtils.isEmpty(oldPoliticalStatus)){
                    //新增
                    stringTwo.add("政治面貌");
                    stringEight.add("政治面貌("+politicalStatus+")");
                    moduleSet.add("个人基本信息");
                }else {
                    if (!oldPoliticalStatus.equals(politicalStatus)){
                        stringOne.add("政治面貌");
                        stringFour.add("政治面貌("+oldPoliticalStatus+")");
                        stringSeven.add("政治面貌("+politicalStatus+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                String oldGender = chiefEngineerDetails.getGender();
                if (StringUtils.isEmpty(oldGender)){
                    //新增
                    stringTwo.add("性别");
                    stringEight.add("性别("+gender);
                    moduleSet.add("个人基本信息");
                }else {
                    if (!oldGender.equals(gender)){
                        stringOne.add("性别");
                        stringFour.add("性别("+oldGender+")");
                        stringSeven.add("性别("+gender+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                String oldEducationalBackground = chiefEngineerDetails.getEducationalBackground();
                if (StringUtils.isEmpty(oldEducationalBackground)){
                    //新增
                    stringTwo.add("学历");
                    stringEight.add("学历("+educationalBackground+")");
                    moduleSet.add("个人基本信息");
                }else {
                    if (!oldEducationalBackground.equals(educationalBackground)){
                        stringOne.add("学历");
                        stringFour.add("学历("+oldEducationalBackground+")");
                        stringSeven.add("学历("+educationalBackground+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                Date oldDateOfBirth = chiefEngineerDetails.getDateOfBirth();
                if (oldDateOfBirth != null && oldDateOfBirth.getTime() != 0){
                    try {
                        oldDateOfBirth = sdf.parse(sdf.format(oldDateOfBirth));
                        Date parse = sdf.parse(dateOfBirth);
                        if (!oldDateOfBirth.equals(parse)){
                            stringOne.add("出生年月日");
                            stringFour.add("出生年月日("+sdf.format(oldDateOfBirth)+")");
                            stringSeven.add("出生年月日("+sdf.format(parse)+")");
                            moduleSet.add("个人基本信息");
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                }else {
                    //新增
                    stringTwo.add("出生年月日");
                    stringEight.add("出生年月日("+sdf.format(sdf.parse(dateOfBirth))+")");
                    moduleSet.add("个人基本信息");
                }

                String oldTechnicalTitle = chiefEngineerDetails.getTechnicalTitle();
                if (StringUtils.isEmpty(oldTechnicalTitle)){
                    //新增
                    stringTwo.add("职称");
                    stringEight.add("职称("+technicalTitle+")");
                    moduleSet.add("个人基本信息");
                }else {
                    if (!oldTechnicalTitle.equals(technicalTitle)){
                        stringOne.add("职称");
                        stringFour.add("职称("+oldTechnicalTitle+")");
                        stringSeven.add("职称("+technicalTitle+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                String oldTitleName = chiefEngineerDetails.getTitleName();
                if (titleName == null && StringUtils.isEmpty(oldTitleName)){

                }else {
                    if (titleName != null && StringUtils.isNotEmpty(oldTitleName)
                            && !oldTitleName.equals(titleName.toString())){
                        //变更
                        stringOne.add("职称名称");
                        stringFour.add("职称名称("+oldTitleName+")");
                        stringSeven.add("职称名称("+titleName.toString()+")");
                        moduleSet.add("个人基本信息");
                    }else if (titleName == null && StringUtils.isNotEmpty(oldTitleName)){
                        //删除
                        stringThree.add("职称名称");
                        stringSix.add("职称名称("+oldTitleName+")");
                        moduleSet.add("个人基本信息");
                    }else if (titleName != null && StringUtils.isEmpty(oldTitleName)){
                        //新增
                        stringTwo.add("职称名称");
                        stringEight.add("职称名称("+titleName.toString()+")");
                        moduleSet.add("个人基本信息");
                    }
                }

                String oldProfessionalField = chiefEngineerDetails.getProfessionalField();
                if (StringUtils.isEmpty(oldProfessionalField)){
                    //新增
                    stringTwo.add("专业领域");
                    stringEight.add("专业领域("+professionalField+")");
                    moduleSet.add("个人基本信息");
                }else {
                    if (!oldProfessionalField.equals(professionalField)){
                        stringOne.add("专业领域");
                        stringFour.add("专业领域("+oldProfessionalField+")");
                        stringSeven.add("专业领域("+professionalField+")");
                        moduleSet.add("个人基本信息");
                    }
                }
                if (expertsSplit == null && selectedExpertList.size() == 0){
                    //说明入选专家没有变化
                }else {
                    if (expertsSplit != null && expertsSplit.length > 0 && selectedExpertList.size() == 0){
                        //说明完全是新增
                        stringTwo.add("入选专家");
                        StringBuilder stringBuilder = new StringBuilder();
                        for (int i = 0; i < expertsSplit.length; i++) {
                            SelectedExpert selectedExpert = selectedExpertService.get(Long.valueOf(expertsSplit[i].toString()));
                            if (stringBuilder.length() > 0) {
                                stringBuilder.append("、");
                            }
                            stringBuilder.append(selectedExpert.getExpertName());
                        }
                        stringEight.add("入选专家("+stringBuilder.toString()+")");
                        moduleSet.add("个人基本信息");
                    }else if (expertsSplit == null && selectedExpertList.size() > 0){
                        //说明完全是删除
                        stringThree.add("入选专家");
                        StringBuilder stringBuilder = new StringBuilder();
                        for (Map<String, Object> map : selectedExpertList) {
                            String expertName = map.get("EXPERT_NAME").toString();
                            if (stringBuilder.length() > 0) {
                                stringBuilder.append("、");
                            }
                            stringBuilder.append(expertName);
                        }
                        stringSix.add("入选专家("+stringBuilder.toString()+")");
                        moduleSet.add("个人基本信息");
                    }else {
                        //需要比较两个list是否有变化
                        //stringOne.add("入选专家");
                        if (expertsSplit.length != selectedExpertList.size()){
                            //数量不一致，说明肯定是变更
                            stringOne.add("入选专家");
                            StringBuilder oldSb = new StringBuilder();
                            for (Map<String, Object> map : selectedExpertList) {
                                String expertName = map.get("EXPERT_NAME").toString();
                                if (oldSb.length() > 0) {
                                    oldSb.append("、");
                                }
                                oldSb.append(expertName);
                            }
                            stringFour.add("入选专家("+oldSb.toString()+")");
                            StringBuilder newSb = new StringBuilder();
                            for (int i = 0; i < expertsSplit.length; i++) {
                                SelectedExpert selectedExpert = selectedExpertService.get(Long.valueOf(expertsSplit[i]));
                                if (newSb.length() > 0) {
                                    newSb.append("、");
                                }
                                newSb.append(selectedExpert.getExpertName());
                            }
                            stringSeven.add("入选专家("+newSb.toString()+")");
                            moduleSet.add("个人基本信息");
                        }else {
                            //此时就需要比较list的每一个值是否相等
                            Boolean temBoolean = false;
                            Boolean temCompareBoolean = true;
                            for (Map<String, Object> selectedExpertMap : selectedExpertList) {
                                Object idObj = selectedExpertMap.get("ID_");
                                String id = String.valueOf(idObj); // 自动处理 null 和不同类型
                                for (int i = 0; i < expertsSplit.length; i++) {
                                    String s = expertsSplit[i];
                                    if (id.equals(s)){
                                        temCompareBoolean = false;
                                    }
                                }
                                if (temCompareBoolean){
                                    temBoolean = true;
                                    break;
                                }
                            }
                            if (!temBoolean){
                                for (int i = 0; i < expertsSplit.length; i++) {
                                    String id = expertsSplit[i];
                                    Map<String, Object> processMap = sedimentSelectedExpertDao.getByStaffCodeAndId(staffAccount, Long.valueOf(id));
                                    if (processMap == null){
                                        temBoolean = true;
                                        break;
                                    }
                                }
                            }
                            if (temBoolean){
                                //说明两个list中肯定是有不一样的地方，所以是变更
                                stringOne.add("入选专家");
                                StringBuilder oldSb = new StringBuilder();
                                for (Map<String, Object> map : selectedExpertList) {
                                    String expertName = map.get("EXPERT_NAME").toString();
                                    if (oldSb.length() > 0) {
                                        oldSb.append("、");
                                    }
                                    oldSb.append(expertName);
                                }
                                stringFour.add("入选专家("+oldSb.toString()+")");
                                StringBuilder newSb = new StringBuilder();

                                for (int i = 0; i < expertsSplit.length; i++) {
                                    SelectedExpert selectedExpert = selectedExpertService.get(Long.valueOf(expertsSplit[i].toString()));
                                    if (newSb.length() > 0) {
                                        newSb.append("、");
                                    }
                                    newSb.append(selectedExpert.getExpertName());
                                }
                                stringSeven.add("入选专家("+newSb.toString()+")");
                                moduleSet.add("个人基本信息");
                            }
                        }
                    }
                }
                //比较项目信息
                List<ZgkProjectInformation> zgkProjectInformationList = zgkProjectInformationService.findZgkProjectInformationByProcess(processId);
                List<SedimentProjectInformation> sedimentProjectInformationList = sedimentProjectInformationService.getSedimentProjectInformationList(staffAccount);
                if (zgkProjectInformationList == null && sedimentProjectInformationList == null){
                    //说明没有任何变化
                }else {
                    if (sedimentProjectInformationList == null && zgkProjectInformationList != null){
                        //说明是新增
                        moduleSet.add("项目信息");
                        for (ZgkProjectInformation zgkProjectInformation : zgkProjectInformationList) {
                            String projectName = zgkProjectInformation.getProjectName();
                            stringTwo.add("项目名称为“"+projectName+"“的项目信息");
                            String projectKey = zgkProjectInformation.getProjectKey();//研发项目编号
                            StringBuilder zgkProjectInformationSb = new StringBuilder();
                            zgkProjectInformationSb.append("研发项目编号(").append(projectKey).append(")");
                            zgkProjectInformationSb.append("、项目名称(").append(projectName).append(")");
                            String companyProject = zgkProjectInformation.getCompanyProject();//是否属于公司项目
                            zgkProjectInformationSb.append("、是否属于公司项目(").append(companyProject).append(")");
                            Long researchUnitId = zgkProjectInformation.getResearchUnitId();//研发单位数据ID
                            if(researchUnitId != null){
                                ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                if (unit != null){
                                    zgkProjectInformationSb.append("、研发单位(").append(unit.getUnitName()).append(")");
                                }
                            }
                            Date projectPlanDate = zgkProjectInformation.getProjectPlanDate();//项目立项计划日期
                            if (projectPlanDate != null && projectPlanDate.getTime() != 0){
                                projectPlanDate = sdf.parse(sdf.format(projectPlanDate));
                                zgkProjectInformationSb.append("、项目立项计划日期(").append(sdf.format(projectPlanDate)).append(")");
                            }
                            Date projectCompleteDate = zgkProjectInformation.getProjectCompleteDate();//项目立项完成日期
                            if (projectCompleteDate != null && projectCompleteDate.getTime() != 0){
                                projectCompleteDate = sdf.parse(sdf.format(projectCompleteDate));
                                zgkProjectInformationSb.append("、项目立项完成日期(").append(sdf.format(projectCompleteDate)).append(")");
                            }
                            Date conclusionPlanDate = zgkProjectInformation.getConclusionPlanDate();//项目结项计划日期
                            if (conclusionPlanDate != null && conclusionPlanDate.getTime() != 0){
                                conclusionPlanDate = sdf.parse(sdf.format(conclusionPlanDate));
                                zgkProjectInformationSb.append("、项目结项计划完成日期(").append(sdf.format(conclusionPlanDate)).append(")");
                            }
                            Date conclusionCompleteDate = zgkProjectInformation.getConclusionCompleteDate();//项目结项完成日期
                            if (conclusionCompleteDate != null && conclusionCompleteDate.getTime() != 0){
                                conclusionCompleteDate = sdf.parse(sdf.format(conclusionCompleteDate));
                                zgkProjectInformationSb.append("、项目结项实际完成日期(").append(sdf.format(conclusionCompleteDate)).append(")");
                            }
                            String projectLeader = zgkProjectInformation.getProjectLeader();//项目负责人
                            if (StringUtils.isNotEmpty(projectLeader)){
                                Staff staff = userCenterService.getStaff(projectLeader);
                                if (staff != null){
                                    zgkProjectInformationSb.append("、项目负责人(").append(staff.getName()).append(")");
                                }else {
                                    zgkProjectInformationSb.append("、项目负责人账号(").append(projectLeader).append(")");
                                }
                            }
                            String subProjectLeader = zgkProjectInformation.getSubProjectLeader();//子课题负责人
                            if (StringUtils.isNotEmpty(subProjectLeader)){
                                Long id = zgkProjectInformation.getId();
                                //负责子课题名称
                                List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(id);
                                for (SubTopicInformation subTopicInformation : topicInformationList) {
                                    if (StringUtils.isNotEmpty(subTopicInformation.getSubProjectName())){
                                        zgkProjectInformationSb.append("、子课题负责人(").append(subTopicInformation.getSubProjectName()).append(")");
                                    }else {
                                        Staff staff = userCenterService.getStaff(subTopicInformation.getSubProjectCode());
                                        if (staff != null){
                                            zgkProjectInformationSb.append("、子课题负责人(").append(staff.getName()).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、子课题负责人账号(").append(subTopicInformation.getSubProjectCode()).append(")");
                                        }
                                    }
                                    zgkProjectInformationSb.append("、负责子课题名称(").append(subTopicInformation.getTopicName()).append(")");
                                }
                            }
                            String keyAreas = zgkProjectInformation.getKeyAreas();//攻关领域
                            if (StringUtils.isNotEmpty(keyAreas)){
                                zgkProjectInformationSb.append("、攻关领域(").append(keyAreas).append(")");
                            }
                            String projectType = zgkProjectInformation.getProjectType();//项目类型
                            if (StringUtils.isNotEmpty(projectType)){
                                zgkProjectInformationSb.append("、项目类型(").append(projectType).append(")");
                            }
                            String projectBusiness = zgkProjectInformation.getProjectBusiness();//项目归属业务
                            if (StringUtils.isNotEmpty(projectBusiness)){
                                zgkProjectInformationSb.append("、项目归属业务(").append(projectBusiness).append(")");
                            }
                            String fileLinkId = zgkProjectInformation.getFileLinkId();
                            if (StringUtils.isNotEmpty(fileLinkId)){
                                List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                if (attachList != null && attachList.size()>0){
                                    zgkProjectInformationSb.append("、上传附件(");
                                    for (int i = 0; i < attachList.size(); i++) {
                                        if (i == (attachList.size()-1)){
                                            zgkProjectInformationSb.append(attachList.get(i).getAttachName());
                                        }else {
                                            zgkProjectInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                        }
                                    }
                                    zgkProjectInformationSb.append(")");
                                }
                            }
                            stringEight.add(zgkProjectInformationSb.toString());
                        }
                    }else {
                        if (sedimentProjectInformationList != null && zgkProjectInformationList != null){
                            //此时就需要一个个比较
                            //先把沉淀表for循环，看是删除还是变更
                            for (SedimentProjectInformation sedimentProjectInformation : sedimentProjectInformationList) {
                                String projectName = sedimentProjectInformation.getProjectName();
                                if (StringUtils.isNotEmpty(projectName)){
                                    List<ZgkProjectInformation> newZgkProjectInformationList = zgkProjectInformationService.findByTitleProcessId(projectName, processId);
                                    if (newZgkProjectInformationList != null){
                                        ZgkProjectInformation zgkProjectInformation = newZgkProjectInformationList.get(0);
                                        //此时需要比较每一个值是否相等，如果不相等，那么就说明是变更
                                        ArrayList<String> temZgkProjectInformation = new ArrayList<String>();//具体哪些字段
                                        ArrayList<String> temZgkProjectInformationOld = new ArrayList<String>();//旧值
                                        ArrayList<String> temZgkProjectInformationNew = new ArrayList<String>();//新值
                                        String zgkProjectKey = zgkProjectInformation.getProjectKey();
                                        String projectKey = sedimentProjectInformation.getProjectKey();
                                        zgkProjectKey = transferToString(zgkProjectKey);
                                        projectKey = transferToString(projectKey);
                                        if (!projectKey.equals(zgkProjectKey)){
                                            temZgkProjectInformation.add("研发项目编号");
                                            temZgkProjectInformationOld.add("研发项目编号("+projectKey+")");
                                            temZgkProjectInformationNew.add("研发项目编号("+zgkProjectKey+")");
                                            moduleSet.add("项目信息");
                                        }
                                        String companyProject = sedimentProjectInformation.getCompanyProject();//是否属于公司项目
                                        companyProject = transferToString(companyProject);
                                        String zgkCompanyProject = zgkProjectInformation.getCompanyProject();//是否属于公司项目
                                        if (!companyProject.equals(zgkCompanyProject)){
                                            temZgkProjectInformation.add("是否属于公司项目");
                                            temZgkProjectInformationOld.add("是否属于公司项目("+companyProject+")");
                                            temZgkProjectInformationNew.add("是否属于公司项目("+zgkCompanyProject+")");
                                            moduleSet.add("项目信息");
                                        }
                                        String researchUnitId = "";//研发单位数据ID
                                        Long researchUnitId1 = sedimentProjectInformation.getResearchUnitId();
                                        if (researchUnitId1 == null){
                                            researchUnitId = "";
                                        }else {
                                            researchUnitId = researchUnitId1.toString();
                                        }
                                        researchUnitId = transferToString(researchUnitId);
                                        String zgkResearchUnitId = zgkProjectInformation.getResearchUnitId().toString();//研发单位数据ID
                                        if (!researchUnitId.equals(zgkResearchUnitId)){
                                            temZgkProjectInformation.add("研发单位");
                                            ResearchDeUnit unit = researchDeUnitService.get(Long.valueOf(zgkResearchUnitId));
                                            temZgkProjectInformationNew.add("研发单位("+unit.getUnitName()+")");
                                            if (StringUtils.isEmpty(researchUnitId)){
                                                temZgkProjectInformationOld.add("研发单位()");
                                            }else {
                                                ResearchDeUnit sediUnit = researchDeUnitService.get(Long.valueOf(researchUnitId));
                                                temZgkProjectInformationOld.add("研发单位("+sediUnit.getUnitName()+")");
                                            }
                                            moduleSet.add("项目信息");
                                        }
                                        Date projectPlanDate = sedimentProjectInformation.getProjectPlanDate();//项目立项计划日期
                                        Date zgkProjectPlanDate = zgkProjectInformation.getProjectPlanDate();//项目立项计划日期
                                        if (projectPlanDate == null) {
                                            temZgkProjectInformation.add("项目立项计划日期");
                                            temZgkProjectInformationOld.add("项目立项计划日期()");
                                            zgkProjectPlanDate = sdf.parse(sdf.format(zgkProjectPlanDate));
                                            temZgkProjectInformationNew.add("项目立项计划日期("+sdf.format(zgkProjectPlanDate)+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            projectPlanDate = sdf.parse(sdf.format(projectPlanDate));
                                            if (zgkProjectPlanDate != null){
                                                zgkProjectPlanDate = sdf.parse(sdf.format(zgkProjectPlanDate));
                                            }
                                            if (!projectPlanDate.equals(zgkProjectPlanDate)){
                                                temZgkProjectInformation.add("项目立项计划日期");
                                                temZgkProjectInformationOld.add("项目立项计划日期("+sdf.format(projectPlanDate)+")");
                                                temZgkProjectInformationNew.add("项目立项计划日期("+sdf.format(zgkProjectPlanDate)+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        Date projectCompleteDate = sedimentProjectInformation.getProjectCompleteDate();//项目立项完成日期
                                        Date zgkProjectCompleteDate = zgkProjectInformation.getProjectCompleteDate();//项目立项完成日期
                                        if (projectCompleteDate == null) {
                                            temZgkProjectInformation.add("项目立项完成日期");
                                            temZgkProjectInformationOld.add("项目立项完成日期()");
                                            zgkProjectCompleteDate = sdf.parse(sdf.format(zgkProjectCompleteDate));
                                            temZgkProjectInformationNew.add("项目立项完成日期("+sdf.format(zgkProjectCompleteDate)+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            projectCompleteDate = sdf.parse(sdf.format(projectCompleteDate));
                                            if (zgkProjectCompleteDate != null){
                                                zgkProjectCompleteDate = sdf.parse(sdf.format(zgkProjectCompleteDate));
                                            }
                                            if (!projectCompleteDate.equals(zgkProjectCompleteDate)){
                                                temZgkProjectInformation.add("项目立项完成日期");
                                                temZgkProjectInformationOld.add("项目立项完成日期("+sdf.format(projectCompleteDate)+")");
                                                temZgkProjectInformationNew.add("项目立项完成日期("+sdf.format(zgkProjectCompleteDate)+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        Date conclusionPlanDate = sedimentProjectInformation.getConclusionPlanDate();//项目结项计划完成日期
                                        Date zgkConclusionPlanDate = zgkProjectInformation.getConclusionPlanDate();//项目结项计划完成日期
                                        if (conclusionPlanDate == null) {
                                            temZgkProjectInformation.add("项目结项计划完成日期");
                                            temZgkProjectInformationOld.add("项目结项计划完成日期()");
                                            zgkConclusionPlanDate = sdf.parse(sdf.format(zgkConclusionPlanDate));
                                            temZgkProjectInformationNew.add("项目结项计划完成日期("+sdf.format(zgkConclusionPlanDate)+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            conclusionPlanDate = sdf.parse(sdf.format(conclusionPlanDate));
                                            if (zgkConclusionPlanDate != null){
                                                zgkConclusionPlanDate = sdf.parse(sdf.format(zgkConclusionPlanDate));
                                            }
                                            if (!conclusionPlanDate.equals(zgkConclusionPlanDate)){
                                                temZgkProjectInformation.add("项目结项计划完成日期");
                                                temZgkProjectInformationOld.add("项目结项计划完成日期("+sdf.format(conclusionPlanDate)+")");
                                                temZgkProjectInformationNew.add("项目结项计划完成日期("+sdf.format(zgkConclusionPlanDate)+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        Date conclusionCompleteDate = sedimentProjectInformation.getConclusionCompleteDate();//项目结项实际完成日期
                                        Date zgkConclusionCompleteDate = zgkProjectInformation.getConclusionCompleteDate();//项目结项实际完成日期
                                        if (conclusionCompleteDate == null && zgkConclusionCompleteDate == null){

                                        }else {
                                            if (conclusionCompleteDate == null && zgkConclusionCompleteDate != null){
                                                temZgkProjectInformation.add("项目结项实际完成日期");
                                                zgkConclusionCompleteDate = sdf.parse(sdf.format(zgkConclusionCompleteDate));
                                                temZgkProjectInformationOld.add("项目结项实际完成日期()");
                                                temZgkProjectInformationNew.add("项目结项实际完成日期("+sdf.format(zgkConclusionCompleteDate)+")");
                                                moduleSet.add("项目信息");
                                            }else if (conclusionCompleteDate != null && zgkConclusionCompleteDate == null){
                                                temZgkProjectInformation.add("项目结项实际完成日期");
                                                conclusionCompleteDate = sdf.parse(sdf.format(conclusionCompleteDate));
                                                temZgkProjectInformationOld.add("项目结项实际完成日期("+sdf.format(conclusionCompleteDate)+")");
                                                temZgkProjectInformationNew.add("项目结项实际完成日期()");
                                                moduleSet.add("项目信息");
                                            }else {
                                                conclusionCompleteDate = sdf.parse(sdf.format(conclusionCompleteDate));
                                                zgkConclusionCompleteDate = sdf.parse(sdf.format(zgkConclusionCompleteDate));
                                                if (!conclusionCompleteDate.equals(zgkConclusionCompleteDate)){
                                                    temZgkProjectInformation.add("项目结项实际完成日期");
                                                    temZgkProjectInformationOld.add("项目结项实际完成日期("+sdf.format(conclusionCompleteDate)+")");
                                                    temZgkProjectInformationNew.add("项目结项实际完成日期("+sdf.format(zgkConclusionCompleteDate)+")");
                                                    moduleSet.add("项目信息");
                                                }
                                            }
                                        }

                                        String projectLeader = sedimentProjectInformation.getProjectLeader();//项目负责人
                                        String zgkProjectLeader = zgkProjectInformation.getProjectLeader();//项目负责人
                                        projectLeader = transferToString(projectLeader);
                                        zgkProjectLeader = transferToString(zgkProjectLeader);
                                        if (!projectLeader.equals(zgkProjectLeader)){
                                            if (StringUtils.isEmpty(projectLeader)){
                                                temZgkProjectInformation.add("项目负责人");
                                                temZgkProjectInformationOld.add("项目负责人()");
                                                Staff staff = userCenterService.getStaff(zgkProjectLeader);
                                                if (staff != null){
                                                    temZgkProjectInformationNew.add("项目负责人("+staff.getName()+")");
                                                }else {
                                                    temZgkProjectInformationNew.add("项目负责人("+zgkProjectLeader+")");
                                                }
                                                moduleSet.add("项目信息");
                                            }else if (StringUtils.isEmpty(zgkProjectLeader)){
                                                temZgkProjectInformation.add("项目负责人");
                                                temZgkProjectInformationNew.add("项目负责人()");
                                                Staff staff = userCenterService.getStaff(projectLeader);
                                                if (staff != null){
                                                    temZgkProjectInformationOld.add("项目负责人("+staff.getName()+")");
                                                }else {
                                                    temZgkProjectInformationOld.add("项目负责人("+projectLeader+")");
                                                }
                                                moduleSet.add("项目信息");
                                            }else {
                                                moduleSet.add("项目信息");
                                                temZgkProjectInformation.add("项目负责人");
                                                Staff projectStaff = userCenterService.getStaff(projectLeader);
                                                if (projectStaff != null){
                                                    temZgkProjectInformationOld.add("项目负责人("+projectStaff.getName()+")");
                                                }else {
                                                    temZgkProjectInformationOld.add("项目负责人("+projectLeader+")");
                                                }
                                                Staff zgkProjectStaff = userCenterService.getStaff(zgkProjectLeader);
                                                if (zgkProjectStaff != null){
                                                    temZgkProjectInformationNew.add("项目负责人("+zgkProjectStaff.getName()+")");
                                                }else {
                                                    temZgkProjectInformationNew.add("项目负责人("+zgkProjectLeader+")");
                                                }
                                            }
                                        }

                                        String subProjectLeader = sedimentProjectInformation.getSubProjectLeader();//子课题负责人
                                        String zgkSubProjectLeader = zgkProjectInformation.getSubProjectLeader();//子课题负责人
                                        subProjectLeader = transferToString(subProjectLeader);
                                        zgkSubProjectLeader = transferToString(zgkSubProjectLeader);
                                        if (StringUtils.isEmpty(subProjectLeader) && StringUtils.isEmpty(zgkSubProjectLeader)){
                                            //说明都是空，没有变化
                                        }else {
                                            if (StringUtils.isEmpty(subProjectLeader) && StringUtils.isNotEmpty(zgkSubProjectLeader)){
                                                temZgkProjectInformation.add("子课题负责人、负责子课题名称");
                                                //说明有变化
                                                temZgkProjectInformationOld.add("子课题负责人、负责子课题名称()");
                                                Long id = zgkProjectInformation.getId();
                                                //负责子课题名称
                                                List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(id);
                                                StringBuilder zgkProjectInformationSb = new StringBuilder();
                                                for (int i = 0; i < topicInformationList.size(); i++) {
                                                    if (i == (topicInformationList.size()-1)){
                                                        zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName());
                                                    }else {
                                                        zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName()).append("、");
                                                    }
                                                }
                                                temZgkProjectInformationNew.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb.toString()+")");
                                                moduleSet.add("项目信息");
                                            }else if (StringUtils.isNotEmpty(subProjectLeader) && StringUtils.isEmpty(zgkSubProjectLeader)){
                                                temZgkProjectInformation.add("子课题负责人、负责子课题名称");
                                                temZgkProjectInformationNew.add("子课题负责人、负责子课题名称()");
                                                Long id = sedimentProjectInformation.getId();
                                                List<SedimentSubtopicInformation> topicInformationList = sedimentTopicInformationDaoService.getByProjectInformationId(id);
                                                StringBuilder zgkProjectInformationSb = new StringBuilder();
                                                for (int i = 0; i < topicInformationList.size(); i++) {
                                                    if (i == (topicInformationList.size()-1)){
                                                        zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName());
                                                    }else {
                                                        zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName()).append("、");
                                                    }
                                                }
                                                temZgkProjectInformationOld.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb.toString()+")");
                                                moduleSet.add("项目信息");
                                            }else {
                                                Long id = sedimentProjectInformation.getId();
                                                List<SedimentSubtopicInformation> sediTopicInformationList = sedimentTopicInformationDaoService.getByProjectInformationId(id);
                                                //负责子课题名称
                                                List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(zgkProjectInformation.getId());
                                                if (sediTopicInformationList != null && topicInformationList != null){
                                                    if (sediTopicInformationList.size() != topicInformationList.size()){
                                                        temZgkProjectInformation.add("子课题负责人、负责子课题名称");
                                                        StringBuilder zgkProjectInformationSb = new StringBuilder();
                                                        for (int i = 0; i < topicInformationList.size(); i++) {
                                                            if (i == (topicInformationList.size()-1)){
                                                                zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName());
                                                            }else {
                                                                zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName()).append("、");
                                                            }
                                                        }
                                                        temZgkProjectInformationNew.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb.toString()+")");

                                                        StringBuilder zgkProjectInformationSb2 = new StringBuilder();
                                                        for (int i = 0; i < sediTopicInformationList.size(); i++) {
                                                            if (i == (sediTopicInformationList.size()-1)){
                                                                zgkProjectInformationSb2.append(sediTopicInformationList.get(i).getSubProjectName()).append(",").append(sediTopicInformationList.get(i).getTopicName());
                                                            }else {
                                                                zgkProjectInformationSb2.append(sediTopicInformationList.get(i).getSubProjectName()).append(",").append(sediTopicInformationList.get(i).getTopicName()).append("、");
                                                            }
                                                        }
                                                        temZgkProjectInformationOld.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb2.toString()+")");
                                                        moduleSet.add("项目信息");
                                                    }else {
                                                        Boolean temBl1 = false;
                                                        for (SedimentSubtopicInformation sedimentSubtopicInformation : sediTopicInformationList) {
                                                            String subProjectCode = sedimentSubtopicInformation.getSubProjectCode();
                                                            String topicName = sedimentSubtopicInformation.getTopicName();
                                                            List<SubTopicInformation> list = subTopicInformationService.getByProjectInformationIdCodeName(zgkProjectInformation.getId(), subProjectCode, topicName);
                                                            if (list == null){
                                                                //说明有变化
                                                                temBl1 = true;
                                                                break;
                                                            }
                                                        }
                                                        if (temBl1){
                                                            StringBuilder zgkProjectInformationSb = new StringBuilder();
                                                            for (int i = 0; i < topicInformationList.size(); i++) {
                                                                if (i == (topicInformationList.size()-1)){
                                                                    zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName());
                                                                }else {
                                                                    zgkProjectInformationSb.append(topicInformationList.get(i).getSubProjectName()).append(",").append(topicInformationList.get(i).getTopicName()).append("、");
                                                                }
                                                            }
                                                            temZgkProjectInformationNew.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb.toString()+")");

                                                            StringBuilder zgkProjectInformationSb2 = new StringBuilder();
                                                            for (int i = 0; i < sediTopicInformationList.size(); i++) {
                                                                if (i == (sediTopicInformationList.size()-1)){
                                                                    zgkProjectInformationSb2.append(sediTopicInformationList.get(i).getSubProjectName()).append(",").append(sediTopicInformationList.get(i).getTopicName());
                                                                }else {
                                                                    zgkProjectInformationSb2.append(sediTopicInformationList.get(i).getSubProjectName()).append(",").append(sediTopicInformationList.get(i).getTopicName()).append("、");
                                                                }
                                                            }
                                                            temZgkProjectInformationOld.add("子课题负责人、负责子课题名称("+zgkProjectInformationSb2.toString()+")");
                                                            moduleSet.add("项目信息");
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        String keyAreas = sedimentProjectInformation.getKeyAreas();//攻关领域
                                        keyAreas = transferToString(keyAreas);
                                        String zgkKeyAreas = zgkProjectInformation.getKeyAreas();//攻关领域
                                        zgkKeyAreas = transferToString(zgkKeyAreas);
                                        if (StringUtils.isEmpty(keyAreas)){
                                            temZgkProjectInformation.add("攻关领域");
                                            temZgkProjectInformationOld.add("攻关领域()");
                                            temZgkProjectInformationNew.add("攻关领域("+zgkKeyAreas+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            if (!keyAreas.equals(zgkKeyAreas)){
                                                temZgkProjectInformation.add("攻关领域");
                                                temZgkProjectInformationOld.add("攻关领域("+keyAreas+")");
                                                temZgkProjectInformationNew.add("攻关领域("+zgkKeyAreas+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        String projectType = sedimentProjectInformation.getProjectType();//项目类型
                                        String zgkProjectType = zgkProjectInformation.getProjectType();//项目类型
                                        projectType = transferToString(projectType);
                                        zgkProjectType = transferToString(zgkProjectType);
                                        if (StringUtils.isEmpty(projectType)){
                                            temZgkProjectInformation.add("项目类型");
                                            temZgkProjectInformationOld.add("项目类型()");
                                            temZgkProjectInformationNew.add("项目类型("+zgkProjectType+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            if (!projectType.equals(zgkProjectType)){
                                                temZgkProjectInformation.add("项目类型");
                                                temZgkProjectInformationOld.add("项目类型("+projectType+")");
                                                temZgkProjectInformationNew.add("项目类型("+zgkProjectType+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        String projectBusiness = sedimentProjectInformation.getProjectBusiness();//项目归属业务
                                        String zgkProjectBusiness = zgkProjectInformation.getProjectBusiness();//项目归属业务
                                        projectBusiness = transferToString(projectBusiness);
                                        zgkProjectBusiness = transferToString(zgkProjectBusiness);
                                        if (StringUtils.isEmpty(projectBusiness)){
                                            temZgkProjectInformation.add("项目归属业务");
                                            temZgkProjectInformationOld.add("项目归属业务()");
                                            temZgkProjectInformationNew.add("项目归属业务("+zgkProjectType+")");
                                            moduleSet.add("项目信息");
                                        }else {
                                            if (!projectBusiness.equals(zgkProjectBusiness)){
                                                temZgkProjectInformation.add("项目归属业务");
                                                temZgkProjectInformationOld.add("项目归属业务("+projectBusiness+")");
                                                temZgkProjectInformationNew.add("项目归属业务("+zgkProjectBusiness+")");
                                                moduleSet.add("项目信息");
                                            }
                                        }

                                        String fileLinkId = sedimentProjectInformation.getFileLinkId();
                                        String zgkFileLinkId = zgkProjectInformation.getFileLinkId();
                                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                        List<Attach> zgkAttachList = awardFileService.getAttachByProcessInfo(zgkFileLinkId);
                                        if (attachList.size() == 0 && zgkAttachList.size()==0){

                                        }else {
                                            if (attachList.size() != zgkAttachList.size()){
                                                temZgkProjectInformation.add("上传附件");
                                                StringBuilder attachSb = new StringBuilder();
                                                for (int i = 0; i < attachList.size(); i++) {
                                                    if (i == (attachList.size()-1)){
                                                        attachSb.append(attachList.get(i).getAttachName());
                                                    }else {
                                                        attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                if (attachSb.length()>0){
                                                    temZgkProjectInformationOld.add("上传附件("+attachSb.toString()+")");
                                                }else {
                                                    temZgkProjectInformationOld.add("上传附件()");
                                                }
                                                if (zgkAttachSb.length()>0){
                                                    temZgkProjectInformationNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                }else {
                                                    temZgkProjectInformationNew.add("上传附件()");
                                                }
                                                moduleSet.add("项目信息");
                                            }else if (attachList.size() >0 && zgkAttachList.size()>0 && attachList.size() == zgkAttachList.size()){
                                                Boolean temBl = false;
                                                for (Attach attach : zgkAttachList) {
                                                    Long attachId = attach.getAttachId();
                                                    //fileLinkId zgkFileLinkId
                                                    DataCompareAttach dataCompareAttach = dataCompareAttachDao.getFileByAttachIdFileName(attachId, fileLinkId);
                                                    if (dataCompareAttach == null){
                                                        temBl = true;
                                                        break;
                                                    }
                                                }
                                                if (temBl){
                                                    temZgkProjectInformation.add("上传附件");
                                                    StringBuilder attachSb = new StringBuilder();
                                                    for (int i = 0; i < attachList.size(); i++) {
                                                        if (i == (attachList.size()-1)){
                                                            attachSb.append(attachList.get(i).getAttachName());
                                                        }else {
                                                            attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    StringBuilder zgkAttachSb = new StringBuilder();
                                                    for (int i = 0; i < zgkAttachList.size(); i++) {
                                                        if (i == (zgkAttachList.size()-1)){
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                        }else {
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    if (attachSb.length()>0){
                                                        temZgkProjectInformationOld.add("上传附件("+attachSb.toString()+")");
                                                    }else {
                                                        temZgkProjectInformationOld.add("上传附件()");
                                                    }
                                                    if (zgkAttachSb.length()>0){
                                                        temZgkProjectInformationNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                    }else {
                                                        temZgkProjectInformationNew.add("上传附件()");
                                                    }
                                                    moduleSet.add("项目信息");
                                                }
                                            }
                                        }


                                        if (temZgkProjectInformation.size()>0){
                                            moduleSet.add("项目信息");
                                            StringBuilder temZgkProjectInformationSb = new StringBuilder();
                                            temZgkProjectInformationSb.append("项目名称为“"+projectName+"“的项目信息中");
                                            for (int i = 0; i < temZgkProjectInformation.size(); i++) {
                                                if (i == (temZgkProjectInformation.size()-1)){
                                                    temZgkProjectInformationSb.append(temZgkProjectInformation.get(i)).append("字段");
                                                }else {
                                                    temZgkProjectInformationSb.append(temZgkProjectInformation.get(i)).append("、");
                                                }
                                            }
                                            stringOne.add(temZgkProjectInformationSb.toString());
                                            StringBuilder temZgkProjectInformationOldSb = new StringBuilder();
                                            temZgkProjectInformationOldSb.append("项目名称为“"+projectName+"“的项目信息中");
                                            for (int i = 0; i < temZgkProjectInformationOld.size(); i++) {
                                                if (i == (temZgkProjectInformationOld.size()-1)){
                                                    temZgkProjectInformationOldSb.append(temZgkProjectInformationOld.get(i));
                                                }else {
                                                    temZgkProjectInformationOldSb.append(temZgkProjectInformationOld.get(i)).append("、");
                                                }
                                            }
                                            stringFour.add(temZgkProjectInformationOldSb.toString());

                                            StringBuilder temZgkProjectInformationNewSb = new StringBuilder();
                                            temZgkProjectInformationNewSb.append("项目名称为“"+projectName+"“的项目信息中");
                                            for (int i = 0; i < temZgkProjectInformationNew.size(); i++) {
                                                if (i == (temZgkProjectInformationNew.size()-1)){
                                                    temZgkProjectInformationNewSb.append(temZgkProjectInformationNew.get(i));
                                                }else {
                                                    temZgkProjectInformationNewSb.append(temZgkProjectInformationNew.get(i)).append("、");
                                                }
                                            }
                                            stringSeven.add(temZgkProjectInformationNewSb.toString());
                                        }


                                    }else {
                                        moduleSet.add("项目信息");
                                        //说明这个项目在此次流程中被删除了
                                        stringThree.add("项目名称为“"+projectName+"“的项目信息");
                                        StringBuilder zgkProjectInformationSb = new StringBuilder();
                                        projectName = transferToString(projectName);
                                        String projectKey = sedimentProjectInformation.getProjectKey();
                                        projectKey = transferToString(projectKey);
                                        zgkProjectInformationSb.append("研发项目编号(").append(projectKey).append(")");
                                        zgkProjectInformationSb.append("、项目名称(").append(projectName).append(")");
                                        String companyProject = sedimentProjectInformation.getCompanyProject();//是否属于公司项目
                                        companyProject = transferToString(companyProject);
                                        zgkProjectInformationSb.append("、是否属于公司项目(").append(companyProject).append(")");
                                        Long researchUnitId = sedimentProjectInformation.getResearchUnitId();//研发单位数据ID
                                        if(researchUnitId != null){
                                            ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                            if (unit != null){
                                                zgkProjectInformationSb.append("、研发单位(").append(unit.getUnitName()).append(")");
                                            }else {
                                                zgkProjectInformationSb.append("、研发单位()");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、研发单位()");
                                        }
                                        Date projectPlanDate = sedimentProjectInformation.getProjectPlanDate();//项目立项计划日期
                                        if (projectPlanDate != null && projectPlanDate.getTime() != 0){
                                            projectPlanDate = sdf.parse(sdf.format(projectPlanDate));
                                            zgkProjectInformationSb.append("、项目立项计划日期(").append(sdf.format(projectPlanDate)).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目立项计划日期()");
                                        }
                                        Date projectCompleteDate = sedimentProjectInformation.getProjectCompleteDate();//项目立项完成日期
                                        if (projectCompleteDate != null && projectCompleteDate.getTime() != 0){
                                            projectCompleteDate = sdf.parse(sdf.format(projectCompleteDate));
                                            zgkProjectInformationSb.append("、项目立项完成日期(").append(sdf.format(projectCompleteDate)).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目立项完成日期()");
                                        }
                                        Date conclusionPlanDate = sedimentProjectInformation.getConclusionPlanDate();//项目结项计划日期
                                        if (conclusionPlanDate != null && conclusionPlanDate.getTime() != 0){
                                            conclusionPlanDate = sdf.parse(sdf.format(conclusionPlanDate));
                                            zgkProjectInformationSb.append("、项目结项计划完成日期(").append(sdf.format(conclusionPlanDate)).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目结项计划完成日期()");
                                        }
                                        Date conclusionCompleteDate = sedimentProjectInformation.getConclusionCompleteDate();//项目结项完成日期
                                        if (conclusionCompleteDate != null && conclusionCompleteDate.getTime() != 0){
                                            conclusionCompleteDate = sdf.parse(sdf.format(conclusionCompleteDate));
                                            zgkProjectInformationSb.append("、项目结项实际完成日期(").append(sdf.format(conclusionCompleteDate)).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目结项实际完成日期()");
                                        }
                                        String projectLeader = sedimentProjectInformation.getProjectLeader();//项目负责人
                                        if (StringUtils.isNotEmpty(projectLeader)){
                                            Staff staff = userCenterService.getStaff(projectLeader);
                                            if (staff != null){
                                                zgkProjectInformationSb.append("、项目负责人(").append(staff.getName()).append(")");
                                            }else {
                                                zgkProjectInformationSb.append("、项目负责人账号(").append(projectLeader).append(")");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、项目负责人()");
                                        }
                                        String subProjectLeader = sedimentProjectInformation.getSubProjectLeader();//子课题负责人
                                        if (StringUtils.isNotEmpty(subProjectLeader)){
                                            Long id = sedimentProjectInformation.getId();
                                            //负责子课题名称
                                            List<SedimentSubtopicInformation> topicInformationList = sedimentTopicInformationDaoService.getByProjectInformationId(id);
                                            for (SedimentSubtopicInformation subTopicInformation : topicInformationList) {
                                                if (StringUtils.isNotEmpty(subTopicInformation.getSubProjectName())){
                                                    zgkProjectInformationSb.append("、子课题负责人(").append(subTopicInformation.getSubProjectName()).append(")");
                                                }else {
                                                    Staff staff = userCenterService.getStaff(subTopicInformation.getSubProjectCode());
                                                    if (staff != null){
                                                        zgkProjectInformationSb.append("、子课题负责人(").append(staff.getName()).append(")");
                                                    }else {
                                                        zgkProjectInformationSb.append("、子课题负责人账号(").append(subTopicInformation.getSubProjectCode()).append(")");
                                                    }
                                                }
                                                zgkProjectInformationSb.append("、负责子课题名称(").append(subTopicInformation.getTopicName()).append(")");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、子课题负责人()").append("、负责子课题名称()");
                                        }
                                        String keyAreas = sedimentProjectInformation.getKeyAreas();//攻关领域
                                        if (StringUtils.isNotEmpty(keyAreas)){
                                            zgkProjectInformationSb.append("、攻关领域(").append(keyAreas).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、攻关领域()");
                                        }
                                        String projectType = sedimentProjectInformation.getProjectType();//项目类型
                                        if (StringUtils.isNotEmpty(projectType)){
                                            zgkProjectInformationSb.append("、项目类型(").append(projectType).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目类型()");
                                        }
                                        String projectBusiness = sedimentProjectInformation.getProjectBusiness();//项目归属业务
                                        if (StringUtils.isNotEmpty(projectBusiness)){
                                            zgkProjectInformationSb.append("、项目归属业务(").append(projectBusiness).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目归属业务()");
                                        }
                                        String fileLinkId = sedimentProjectInformation.getFileLinkId();
                                        if (StringUtils.isNotEmpty(fileLinkId)){
                                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                            if (attachList != null && attachList.size()>0){
                                                zgkProjectInformationSb.append("、上传附件(");
                                                for (int i = 0; i < attachList.size(); i++) {
                                                    if (i == (attachList.size()-1)){
                                                        zgkProjectInformationSb.append(attachList.get(i).getAttachName());
                                                    }else {
                                                        zgkProjectInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                                    }
                                                }
                                                zgkProjectInformationSb.append(")");
                                            }else {
                                                zgkProjectInformationSb.append("、上传附件()");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、上传附件()");
                                        }
                                        stringSix.add(zgkProjectInformationSb.toString());
                                        moduleSet.add("项目信息");
                                    }
                                }
                            }
                            //循环遍历，只看是否能通过项目名称查到，如果查不到，就说明是新增，其余的可能性都在以上中包含了
                            for (ZgkProjectInformation zgkProjectInformation : zgkProjectInformationList) {
                                String projectName = zgkProjectInformation.getProjectName();
                                if (StringUtils.isNotEmpty(projectName)){
                                    List<SedimentProjectInformation> sedimentPiList = sedimentProjectInformationService.findByTitleProcessId(projectName, staffAccount);
                                    if (sedimentPiList == null){
                                        moduleSet.add("项目信息");
                                        //说明是新增
                                        stringTwo.add("项目名称为“"+projectName+"“的项目信息");
                                        StringBuilder zgkProjectInformationSb = new StringBuilder();
                                        String projectKey = zgkProjectInformation.getProjectKey();
                                        zgkProjectInformationSb.append("研发项目编号(").append(projectKey).append(")");
                                        zgkProjectInformationSb.append("、项目名称(").append(projectName).append(")");
                                        String companyProject = zgkProjectInformation.getCompanyProject();//是否属于公司项目
                                        zgkProjectInformationSb.append("、是否属于公司项目(").append(companyProject).append(")");
                                        Long researchUnitId = zgkProjectInformation.getResearchUnitId();//研发单位数据ID
                                        if(researchUnitId != null){
                                            ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                            if (unit != null){
                                                zgkProjectInformationSb.append("、研发单位(").append(unit.getUnitName()).append(")");
                                            }
                                        }
                                        Date projectPlanDate = zgkProjectInformation.getProjectPlanDate();//项目立项计划日期
                                        if (projectPlanDate != null && projectPlanDate.getTime() != 0){
                                            projectPlanDate = sdf.parse(sdf.format(projectPlanDate));
                                            zgkProjectInformationSb.append("、项目立项计划日期(").append(sdf.format(projectPlanDate)).append(")");
                                        }
                                        Date projectCompleteDate = zgkProjectInformation.getProjectCompleteDate();//项目立项完成日期
                                        if (projectCompleteDate != null && projectCompleteDate.getTime() != 0){
                                            projectCompleteDate = sdf.parse(sdf.format(projectCompleteDate));
                                            zgkProjectInformationSb.append("、项目立项完成日期(").append(sdf.format(projectCompleteDate)).append(")");
                                        }
                                        Date conclusionPlanDate = zgkProjectInformation.getConclusionPlanDate();//项目结项计划日期
                                        if (conclusionPlanDate != null && conclusionPlanDate.getTime() != 0){
                                            conclusionPlanDate = sdf.parse(sdf.format(conclusionPlanDate));
                                            zgkProjectInformationSb.append("、项目结项计划完成日期(").append(sdf.format(conclusionPlanDate)).append(")");
                                        }
                                        Date conclusionCompleteDate = zgkProjectInformation.getConclusionCompleteDate();//项目结项完成日期
                                        if (conclusionCompleteDate != null && conclusionCompleteDate.getTime() != 0){
                                            conclusionCompleteDate = sdf.parse(sdf.format(conclusionCompleteDate));
                                            zgkProjectInformationSb.append("、项目结项实际完成日期(").append(sdf.format(conclusionCompleteDate)).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目结项实际完成日期()");
                                        }
                                        String projectLeader = zgkProjectInformation.getProjectLeader();//项目负责人
                                        if (StringUtils.isNotEmpty(projectLeader)){
                                            Staff staff = userCenterService.getStaff(projectLeader);
                                            if (staff != null){
                                                zgkProjectInformationSb.append("、项目负责人(").append(staff.getName()).append(")");
                                            }else {
                                                zgkProjectInformationSb.append("、项目负责人账号(").append(projectLeader).append(")");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、项目负责人()");
                                        }
                                        String subProjectLeader = zgkProjectInformation.getSubProjectLeader();//子课题负责人
                                        if (StringUtils.isNotEmpty(subProjectLeader)){
                                            Long id = zgkProjectInformation.getId();
                                            //负责子课题名称
                                            List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(id);
                                            for (SubTopicInformation subTopicInformation : topicInformationList) {
                                                if (StringUtils.isNotEmpty(subTopicInformation.getSubProjectName())){
                                                    zgkProjectInformationSb.append("、子课题负责人(").append(subTopicInformation.getSubProjectName()).append(")");
                                                }else {
                                                    Staff staff = userCenterService.getStaff(subTopicInformation.getSubProjectCode());
                                                    if (staff != null){
                                                        zgkProjectInformationSb.append("、子课题负责人(").append(staff.getName()).append(")");
                                                    }else {
                                                        zgkProjectInformationSb.append("、子课题负责人账号(").append(subTopicInformation.getSubProjectCode()).append(")");
                                                    }
                                                }
                                                zgkProjectInformationSb.append("、负责子课题名称(").append(subTopicInformation.getTopicName()).append(")");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、子课题负责人()").append("、负责子课题名称()");
                                        }
                                        String keyAreas = zgkProjectInformation.getKeyAreas();//攻关领域
                                        if (StringUtils.isNotEmpty(keyAreas)){
                                            zgkProjectInformationSb.append("、攻关领域(").append(keyAreas).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、攻关领域()");
                                        }
                                        String projectType = zgkProjectInformation.getProjectType();//项目类型
                                        if (StringUtils.isNotEmpty(projectType)){
                                            zgkProjectInformationSb.append("、项目类型(").append(projectType).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目类型()");
                                        }
                                        String projectBusiness = zgkProjectInformation.getProjectBusiness();//项目归属业务
                                        if (StringUtils.isNotEmpty(projectBusiness)){
                                            zgkProjectInformationSb.append("、项目归属业务(").append(projectBusiness).append(")");
                                        }else {
                                            zgkProjectInformationSb.append("、项目归属业务()");
                                        }
                                        String fileLinkId = zgkProjectInformation.getFileLinkId();
                                        if (StringUtils.isNotEmpty(fileLinkId)){
                                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                            if (attachList != null && attachList.size()>0){
                                                zgkProjectInformationSb.append("、上传附件(");
                                                for (int i = 0; i < attachList.size(); i++) {
                                                    if (i == (attachList.size()-1)){
                                                        zgkProjectInformationSb.append(attachList.get(i).getAttachName());
                                                    }else {
                                                        zgkProjectInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                                    }
                                                }
                                                zgkProjectInformationSb.append(")");
                                            }else {
                                                zgkProjectInformationSb.append("、上传附件()");
                                            }
                                        }else {
                                            zgkProjectInformationSb.append("、上传附件()");
                                        }
                                        stringEight.add(zgkProjectInformationSb.toString());
                                    }
                                }
                            }
                        }
                    }
                }
                //比较授权发明专利信息
                List<ZgkInventionPatent> ZgkInventionPatentList = zgkInventionPatentService.findZgkInventionPatentByProcess(processId);
                List<SedimentInventionPatent> sedimentInventionPatentList = sedimentInventionPatentService.getSedimentInventionPatentList(staffAccount);
                if (ZgkInventionPatentList == null && sedimentInventionPatentList == null){
                    //说明没有任何变化
                }else {
                    if (sedimentInventionPatentList == null && ZgkInventionPatentList != null){
                        //说明是新增
                        for (ZgkInventionPatent inventionPatent : ZgkInventionPatentList) {
                            moduleSet.add("授权发明专利信息");
                            String projectTitle = inventionPatent.getProjectTitle();//标题
                            stringTwo.add("标题为“"+projectTitle+"“的授权发明专利信息");
                            StringBuilder zgkInventionPatentSb = new StringBuilder();
                            String applicationNumber = inventionPatent.getApplicationNumber();
                            zgkInventionPatentSb.append("申请号(").append(applicationNumber).append(")");
                            zgkInventionPatentSb.append("、标题(").append(projectTitle).append(")");
                            String originalApplicant = inventionPatent.getOriginalApplicant();
                            zgkInventionPatentSb.append("、原始申请(专利权)人(").append(originalApplicant).append(")");
                            Date filingDate = inventionPatent.getFilingDate();
                            if (filingDate != null && filingDate.getTime() != 0){
                                filingDate = sdf.parse(sdf.format(filingDate));
                                zgkInventionPatentSb.append("、申请日(").append(sdf.format(filingDate)).append(")");
                            }
                            String firstApplicant = inventionPatent.getFirstApplicant();//当前第一申请(专利权)人
                            zgkInventionPatentSb.append("、当前第一申请(专利权)人(").append(firstApplicant).append(")");
                            String inventor = inventionPatent.getInventor();
                            zgkInventionPatentSb.append("、发明人(").append(inventor).append(")");
                            String inventorRanking = inventionPatent.getInventorRanking();
                            if (StringUtils.isEmpty(inventorRanking)){
                                zgkInventionPatentSb.append("、发明人排序()");
                            }else {
                                zgkInventionPatentSb.append("、发明人排序(").append(inventorRanking).append(")");
                            }
                            Date grantDate = inventionPatent.getGrantDate();
                            if (grantDate != null && grantDate.getTime() != 0){
                                grantDate = sdf.parse(sdf.format(grantDate));
                                zgkInventionPatentSb.append("、授权日(").append(sdf.format(grantDate)).append(")");
                            }
                            String simpleLegalStatus = inventionPatent.getSimpleLegalStatus();
                            zgkInventionPatentSb.append("、简单法律状态(").append(simpleLegalStatus).append(")");
                            String fileLinkId = inventionPatent.getFileLinkId();
                            if (StringUtils.isNotEmpty(fileLinkId)){
                                List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                if (attachList != null && attachList.size()>0){
                                    zgkInventionPatentSb.append("、上传附件(");
                                    for (int i = 0; i < attachList.size(); i++) {
                                        if (i == (attachList.size()-1)){
                                            zgkInventionPatentSb.append(attachList.get(i).getAttachName());
                                        }else {
                                            zgkInventionPatentSb.append(attachList.get(i).getAttachName()).append("、");
                                        }
                                    }
                                    zgkInventionPatentSb.append(")");
                                }
                            }
                            stringEight.add(zgkInventionPatentSb.toString());
                        }
                    }else if (sedimentInventionPatentList != null && ZgkInventionPatentList == null){
                        //说明是把原来的数据完全删除了
                        for (SedimentInventionPatent sedimentInventionPatent : sedimentInventionPatentList) {
                            moduleSet.add("授权发明专利信息");
                            String projectTitle = sedimentInventionPatent.getProjectTitle();//标题
                            stringThree.add("标题为“"+projectTitle+"“的授权发明专利信息");
                            StringBuilder zgkSedimentInventionPatentSb = new StringBuilder();
                            String applicationNumber = sedimentInventionPatent.getApplicationNumber();
                            zgkSedimentInventionPatentSb.append("申请号(").append(applicationNumber).append(")");
                            zgkSedimentInventionPatentSb.append("、标题(").append(projectTitle).append(")");
                            String originalApplicant = sedimentInventionPatent.getOriginalApplicant();
                            zgkSedimentInventionPatentSb.append("、原始申请(专利权)人(").append(originalApplicant).append(")");
                            Date filingDate = sedimentInventionPatent.getFilingDate();
                            if (filingDate != null && filingDate.getTime() != 0){
                                filingDate = sdf.parse(sdf.format(filingDate));
                                zgkSedimentInventionPatentSb.append("、申请日(").append(sdf.format(filingDate)).append(")");
                            }
                            String firstApplicant = sedimentInventionPatent.getFirstApplicant();//当前第一申请(专利权)人
                            zgkSedimentInventionPatentSb.append("、当前第一申请(专利权)人(").append(firstApplicant).append(")");
                            String inventor = sedimentInventionPatent.getInventor();
                            zgkSedimentInventionPatentSb.append("、发明人(").append(inventor).append(")");
                            String inventorRanking = sedimentInventionPatent.getInventorRanking();
                            if (StringUtils.isEmpty(inventorRanking)){
                                zgkSedimentInventionPatentSb.append("、发明人排序()");
                            }else {
                                zgkSedimentInventionPatentSb.append("、发明人排序(").append(inventorRanking).append(")");
                            }
                            Date grantDate = sedimentInventionPatent.getGrantDate();
                            if (grantDate != null && grantDate.getTime() != 0){
                                grantDate = sdf.parse(sdf.format(grantDate));
                                zgkSedimentInventionPatentSb.append("、授权日(").append(sdf.format(grantDate)).append(")");
                            }
                            String simpleLegalStatus = sedimentInventionPatent.getSimpleLegalStatus();
                            zgkSedimentInventionPatentSb.append("、简单法律状态(").append(simpleLegalStatus).append(")");
                            String fileLinkId = sedimentInventionPatent.getFileLinkId();
                            if (StringUtils.isNotEmpty(fileLinkId)){
                                List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                if (attachList != null && attachList.size()>0){
                                    zgkSedimentInventionPatentSb.append("、上传附件(");
                                    for (int i = 0; i < attachList.size(); i++) {
                                        if (i == (attachList.size()-1)){
                                            zgkSedimentInventionPatentSb.append(attachList.get(i).getAttachName());
                                        }else {
                                            zgkSedimentInventionPatentSb.append(attachList.get(i).getAttachName()).append("、");
                                        }
                                    }
                                    zgkSedimentInventionPatentSb.append(")");
                                }
                            }
                            stringSix.add(zgkSedimentInventionPatentSb.toString());
                        }
                    }else if (sedimentInventionPatentList != null && ZgkInventionPatentList != null){
                        //先把沉淀表for循环，看是删除还是变更
                        for (SedimentInventionPatent sedimentInventionPatent : sedimentInventionPatentList) {
                            String projectTitle = sedimentInventionPatent.getProjectTitle();
                            if (StringUtils.isNotEmpty(projectTitle)){
                                List<ZgkInventionPatent> newZgkInventionPatentList = zgkInventionPatentService.findByProcessIdTitle(processId, projectTitle);
                                if (newZgkInventionPatentList != null){
                                    ZgkInventionPatent zgkInventionPatent = newZgkInventionPatentList.get(0);
                                    //此时需要比较每一个值是否相等，如果不相等，那么就说明是变更
                                    ArrayList<String> temZgkInventionPatent = new ArrayList<String>();//具体哪些字段
                                    ArrayList<String> temZgkInventionOld = new ArrayList<String>();//旧值
                                    ArrayList<String> temZgkInventionNew = new ArrayList<String>();//新值
                                    String applicationNumber = sedimentInventionPatent.getApplicationNumber();
                                    String zgkApplicationNumber = zgkInventionPatent.getApplicationNumber();
                                    applicationNumber = transferToString(applicationNumber);
                                    zgkApplicationNumber = transferToString(zgkApplicationNumber);
                                    if (!applicationNumber.equals(zgkApplicationNumber)){
                                        temZgkInventionPatent.add("申请号");
                                        temZgkInventionOld.add("申请号("+applicationNumber+")");
                                        temZgkInventionNew.add("申请号("+zgkApplicationNumber+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    String originalApplicant = sedimentInventionPatent.getOriginalApplicant();
                                    String zgkOriginalApplicant = zgkInventionPatent.getOriginalApplicant();
                                    originalApplicant = transferToString(originalApplicant);
                                    zgkOriginalApplicant = transferToString(zgkOriginalApplicant);
                                    if (!originalApplicant.equals(zgkOriginalApplicant)){
                                        temZgkInventionPatent.add("原始申请(专利权)人");
                                        temZgkInventionOld.add("原始申请(专利权)人("+originalApplicant+")");
                                        temZgkInventionNew.add("原始申请(专利权)人("+zgkOriginalApplicant+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    Date filingDate = sedimentInventionPatent.getFilingDate();
                                    Date zgkFilingDate = zgkInventionPatent.getFilingDate();
                                    if (filingDate == null){
                                        temZgkInventionPatent.add("申请日");
                                        temZgkInventionOld.add("申请日()");
                                        zgkFilingDate = sdf.parse(sdf.format(zgkFilingDate));
                                        temZgkInventionNew.add("申请号("+sdf.format(zgkFilingDate)+")");
                                        moduleSet.add("授权发明专利信息");
                                    }else {
                                        filingDate = sdf.parse(sdf.format(filingDate));
                                        zgkFilingDate = sdf.parse(sdf.format(zgkFilingDate));
                                        if (!filingDate.equals(zgkFilingDate)){
                                            temZgkInventionPatent.add("申请日");
                                            temZgkInventionOld.add("申请号("+sdf.format(filingDate)+")");
                                            temZgkInventionNew.add("申请号("+sdf.format(zgkFilingDate)+")");
                                            moduleSet.add("授权发明专利信息");
                                        }
                                    }
                                    String firstApplicant = sedimentInventionPatent.getFirstApplicant();
                                    String zgkFirstApplicant = zgkInventionPatent.getFirstApplicant();
                                    firstApplicant = transferToString(firstApplicant);
                                    zgkFirstApplicant = transferToString(zgkFirstApplicant);
                                    if (!firstApplicant.equals(zgkFirstApplicant)){
                                        temZgkInventionPatent.add("当前第一申请(专利权)人");
                                        temZgkInventionOld.add("当前第一申请(专利权)人("+firstApplicant+")");
                                        temZgkInventionNew.add("当前第一申请(专利权)人("+zgkFirstApplicant+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    String inventor = sedimentInventionPatent.getInventor();
                                    String zgkInventor = zgkInventionPatent.getInventor();
                                    inventor = transferToString(inventor);
                                    zgkInventor = transferToString(zgkInventor);
                                    if (!inventor.equals(zgkInventor)){
                                        temZgkInventionPatent.add("发明人");
                                        temZgkInventionOld.add("发明人("+inventor+")");
                                        temZgkInventionNew.add("发明人("+zgkInventor+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    String inventorRanking = sedimentInventionPatent.getInventorRanking();
                                    String zgkInventorRanking = zgkInventionPatent.getInventorRanking();
                                    inventorRanking = transferToString(inventorRanking);
                                    zgkInventorRanking = transferToString(zgkInventorRanking);
                                    if (!inventorRanking.equals(zgkInventorRanking)){
                                        temZgkInventionPatent.add("发明人排序");
                                        temZgkInventionOld.add("发明人排序("+inventorRanking+")");
                                        temZgkInventionNew.add("发明人排序("+zgkInventorRanking+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    Date grantDate = sedimentInventionPatent.getGrantDate();
                                    Date zgkGrantDate = zgkInventionPatent.getGrantDate();
                                    zgkGrantDate = sdf.parse(sdf.format(zgkGrantDate));
                                    if (grantDate == null){
                                        temZgkInventionPatent.add("授权日");
                                        temZgkInventionOld.add("授权日()");
                                        temZgkInventionNew.add("授权日("+sdf.format(zgkGrantDate)+")");
                                        moduleSet.add("授权发明专利信息");
                                    }else {
                                        grantDate = sdf.parse(sdf.format(grantDate));
                                        if (!grantDate.equals(zgkGrantDate)){
                                            temZgkInventionPatent.add("授权日");
                                            temZgkInventionOld.add("授权日("+sdf.format(grantDate)+")");
                                            temZgkInventionNew.add("授权日("+sdf.format(zgkGrantDate)+")");
                                            moduleSet.add("授权发明专利信息");
                                        }
                                    }
                                    String simpleLegalStatus = sedimentInventionPatent.getSimpleLegalStatus();
                                    String zgkSimpleLegalStatus = zgkInventionPatent.getSimpleLegalStatus();
                                    simpleLegalStatus = transferToString(simpleLegalStatus);
                                    zgkSimpleLegalStatus = transferToString(zgkSimpleLegalStatus);
                                    if (!simpleLegalStatus.equals(zgkSimpleLegalStatus)){
                                        temZgkInventionPatent.add("简单法律状态");
                                        temZgkInventionOld.add("简单法律状态("+simpleLegalStatus+")");
                                        temZgkInventionNew.add("简单法律状态("+zgkSimpleLegalStatus+")");
                                        moduleSet.add("授权发明专利信息");
                                    }
                                    String fileLinkId = sedimentInventionPatent.getFileLinkId();
                                    String zgkFileLinkId = zgkInventionPatent.getFileLinkId();
                                    List<Attach> zgkAttachList = awardFileService.getAttachByProcessInfo(zgkFileLinkId);
                                    if (StringUtils.isEmpty(fileLinkId) && zgkAttachList.size()==0){

                                    }else {
                                        if (StringUtils.isEmpty(fileLinkId)){
                                            if (zgkAttachList.size()>0){
                                                temZgkInventionPatent.add("上传附件");
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                temZgkInventionOld.add("上传附件()");
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                temZgkInventionNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                moduleSet.add("授权发明专利信息");
                                            }
                                        }else {
                                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                            if (attachList.size()==0 && zgkAttachList.size()>0){
                                                temZgkInventionPatent.add("上传附件");
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                temZgkInventionOld.add("上传附件()");
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                temZgkInventionNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                moduleSet.add("授权发明专利信息");
                                            }else if (attachList.size() != zgkAttachList.size()){
                                                moduleSet.add("授权发明专利信息");
                                                temZgkInventionPatent.add("上传附件");
                                                StringBuilder attachSb = new StringBuilder();
                                                for (int i = 0; i < attachList.size(); i++) {
                                                    if (i == (attachList.size()-1)){
                                                        attachSb.append(attachList.get(i).getAttachName());
                                                    }else {
                                                        attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                if (attachSb.length()>0){
                                                    temZgkInventionOld.add("上传附件("+attachSb.toString()+")");
                                                }else {
                                                    temZgkInventionOld.add("上传附件()");
                                                }
                                                if (zgkAttachSb.length()>0){
                                                    temZgkInventionNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                }else {
                                                    temZgkInventionNew.add("上传附件()");
                                                }
                                            }else if (attachList.size() >0 && zgkAttachList.size()>0 && attachList.size() == zgkAttachList.size()){
                                                Boolean temBl = false;
                                                for (Attach attach : zgkAttachList) {
                                                    Long attachId = attach.getAttachId();
                                                    //fileLinkId zgkFileLinkId
                                                    DataCompareAttach dataCompareAttach = dataCompareAttachDao.getFileByAttachIdFileName(attachId, fileLinkId);
                                                    if (dataCompareAttach == null){
                                                        temBl = true;
                                                        break;
                                                    }
                                                }
                                                if (temBl){
                                                    moduleSet.add("授权发明专利信息");
                                                    temZgkInventionPatent.add("上传附件");
                                                    StringBuilder attachSb = new StringBuilder();
                                                    for (int i = 0; i < attachList.size(); i++) {
                                                        if (i == (attachList.size()-1)){
                                                            attachSb.append(attachList.get(i).getAttachName());
                                                        }else {
                                                            attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    StringBuilder zgkAttachSb = new StringBuilder();
                                                    for (int i = 0; i < zgkAttachList.size(); i++) {
                                                        if (i == (zgkAttachList.size()-1)){
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                        }else {
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    if (attachSb.length()>0){
                                                        temZgkInventionOld.add("上传附件("+attachSb.toString()+")");
                                                    }else {
                                                        temZgkInventionOld.add("上传附件()");
                                                    }
                                                    if (zgkAttachSb.length()>0){
                                                        temZgkInventionNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                    }else {
                                                        temZgkInventionNew.add("上传附件()");
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (temZgkInventionPatent.size()>0){
                                        moduleSet.add("授权发明专利信息");
                                        StringBuilder temZgkInventionPatentSb = new StringBuilder();
                                        temZgkInventionPatentSb.append("标题为“"+projectTitle+"“的授权发明专利信息中");
                                        for (int i = 0; i < temZgkInventionPatent.size(); i++) {
                                            if (i == (temZgkInventionPatent.size()-1)){
                                                temZgkInventionPatentSb.append(temZgkInventionPatent.get(i)).append("字段");
                                            }else {
                                                temZgkInventionPatentSb.append(temZgkInventionPatent.get(i)).append("、");
                                            }
                                        }
                                        stringOne.add(temZgkInventionPatentSb.toString());
                                        StringBuilder temZgkInventionOldSb = new StringBuilder();
                                        temZgkInventionOldSb.append("标题为“"+projectTitle+"“的授权发明专利信息中");
                                        for (int i = 0; i < temZgkInventionOld.size(); i++) {
                                            if (i == (temZgkInventionOld.size()-1)){
                                                temZgkInventionOldSb.append(temZgkInventionOld.get(i));
                                            }else {
                                                temZgkInventionOldSb.append(temZgkInventionOld.get(i)).append("、");
                                            }
                                        }
                                        stringFour.add(temZgkInventionOldSb.toString());

                                        StringBuilder temZgkInventionNewSb = new StringBuilder();
                                        temZgkInventionNewSb.append("标题为“"+projectTitle+"“的授权发明专利信息中");
                                        for (int i = 0; i < temZgkInventionNew.size(); i++) {
                                            if (i == (temZgkInventionNew.size()-1)){
                                                temZgkInventionNewSb.append(temZgkInventionNew.get(i));
                                            }else {
                                                temZgkInventionNewSb.append(temZgkInventionNew.get(i)).append("、");
                                            }
                                        }
                                        stringSeven.add(temZgkInventionNewSb.toString());
                                    }

                                }else {
                                    moduleSet.add("授权发明专利信息");
                                    //说明这个项目在此次流程中被删除了
                                    stringThree.add("标题为“"+projectTitle+"“的授权发明专利信息");
                                    String applicationNumber = sedimentInventionPatent.getApplicationNumber();
                                    StringBuilder zgkInventionPatentSb = new StringBuilder();
                                    zgkInventionPatentSb.append("申请号(").append(applicationNumber).append(")");
                                    zgkInventionPatentSb.append("、标题(").append(projectTitle).append(")");
                                    String originalApplicant = sedimentInventionPatent.getOriginalApplicant();
                                    zgkInventionPatentSb.append("、原始申请(专利权)人(").append(originalApplicant).append(")");
                                    Date filingDate = sedimentInventionPatent.getFilingDate();
                                    filingDate = sdf.parse(sdf.format(filingDate));
                                    zgkInventionPatentSb.append("、申请日(").append(sdf.format(filingDate)).append(")");
                                    String firstApplicant = sedimentInventionPatent.getFirstApplicant();
                                    zgkInventionPatentSb.append("、当前第一申请(专利权)人(").append(firstApplicant).append(")");
                                    String inventor = sedimentInventionPatent.getInventor();
                                    zgkInventionPatentSb.append("、发明人(").append(inventor).append(")");
                                    String inventorRanking = sedimentInventionPatent.getInventorRanking();
                                    inventorRanking = transferToString(inventorRanking);
                                    zgkInventionPatentSb.append("、发明人排序(").append(inventorRanking).append(")");
                                    Date grantDate = sedimentInventionPatent.getGrantDate();
                                    grantDate = sdf.parse(sdf.format(grantDate));
                                    zgkInventionPatentSb.append("、授权日(").append(sdf.format(grantDate)).append(")");
                                    String simpleLegalStatus = sedimentInventionPatent.getSimpleLegalStatus();
                                    zgkInventionPatentSb.append("、简单法律状态(").append(simpleLegalStatus).append(")");
                                    String fileLinkId = sedimentInventionPatent.getFileLinkId();
                                    if (StringUtils.isNotEmpty(fileLinkId)){
                                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                        if (attachList != null && attachList.size()>0){
                                            zgkInventionPatentSb.append("、上传附件(");
                                            for (int i = 0; i < attachList.size(); i++) {
                                                if (i == (attachList.size()-1)){
                                                    zgkInventionPatentSb.append(attachList.get(i).getAttachName());
                                                }else {
                                                    zgkInventionPatentSb.append(attachList.get(i).getAttachName()).append("、");
                                                }
                                            }
                                            zgkInventionPatentSb.append(")");
                                        }
                                    }
                                    stringSix.add(zgkInventionPatentSb.toString());
                                }
                            }
                        }
                        //循环遍历，只看是否能通过项目名称查到，如果查不到，就说明是新增，其余的可能性都在以上中包含了
                        for (ZgkInventionPatent inventionPatent : ZgkInventionPatentList) {
                            String projectTitle = inventionPatent.getProjectTitle();
                            if (StringUtils.isNotEmpty(projectTitle)){
                                List<SedimentInventionPatent> sedimentIpList = sedimentInventionPatentService.getByStaffCodeTitle(staffAccount, projectTitle);
                                if (sedimentIpList == null){
                                    moduleSet.add("授权发明专利信息");
                                    //说明是新增
                                    stringTwo.add("标题为“"+projectTitle+"“的授权发明专利信息");
                                    String applicationNumber = inventionPatent.getApplicationNumber();
                                    StringBuilder inventionPatentSb = new StringBuilder();
                                    inventionPatentSb.append("申请号(").append(applicationNumber).append(")");
                                    inventionPatentSb.append("、标题(").append(projectTitle).append(")");
                                    String originalApplicant = inventionPatent.getOriginalApplicant();
                                    inventionPatentSb.append("、原始申请(专利权)人(").append(originalApplicant).append(")");
                                    Date filingDate = inventionPatent.getFilingDate();
                                    filingDate = sdf.parse(sdf.format(filingDate));
                                    inventionPatentSb.append("、申请日(").append(sdf.format(filingDate)).append(")");
                                    String firstApplicant = inventionPatent.getFirstApplicant();
                                    inventionPatentSb.append("、当前第一申请(专利权)人(").append(firstApplicant).append(")");
                                    String inventor = inventionPatent.getInventor();
                                    inventionPatentSb.append("、发明人(").append(inventor).append(")");
                                    String inventorRanking = inventionPatent.getInventorRanking();
                                    inventorRanking = transferToString(inventorRanking);
                                    inventionPatentSb.append("、发明人排序(").append(inventorRanking).append(")");
                                    Date grantDate = inventionPatent.getGrantDate();
                                    grantDate = sdf.parse(sdf.format(grantDate));
                                    inventionPatentSb.append("、授权日(").append(sdf.format(grantDate)).append(")");
                                    String simpleLegalStatus = inventionPatent.getSimpleLegalStatus();
                                    inventionPatentSb.append("、简单法律状态(").append(simpleLegalStatus).append(")");
                                    String fileLinkId = inventionPatent.getFileLinkId();
                                    if (StringUtils.isNotEmpty(fileLinkId)){
                                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                        if (attachList != null && attachList.size()>0){
                                            inventionPatentSb.append("、上传附件(");
                                            for (int i = 0; i < attachList.size(); i++) {
                                                if (i == (attachList.size()-1)){
                                                    inventionPatentSb.append(attachList.get(i).getAttachName());
                                                }else {
                                                    inventionPatentSb.append(attachList.get(i).getAttachName()).append("、");
                                                }
                                            }
                                            inventionPatentSb.append(")");
                                        }
                                    }
                                    stringEight.add(inventionPatentSb.toString());
                                }
                            }
                        }
                    }
                }

                //比较获奖信息
                List<ZgkAwardInformation> zgkAwardInformationList = zgkAwardInformationService.findZgkAwardInformationByProcess(processId);
                List<SedimentAwardInformation> sedimentAwardInformationList = sedimentAwardInformationService.getSedimentAwardInformationList(staffAccount);
                if (zgkAwardInformationList == null && sedimentAwardInformationList == null){
                    //说明没有任何变化
                }else {
                    if (sedimentAwardInformationList == null && zgkAwardInformationList != null){
                        //说明是新增
                        for (ZgkAwardInformation awardInformation : zgkAwardInformationList) {
                            moduleSet.add("获奖信息");
                            String projectName = awardInformation.getProjectName();
                            String awardName = awardInformation.getAwardName();
                            stringTwo.add("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息");
                            StringBuilder zgkAwardInformationSb = new StringBuilder();
                            Long researchUnitId = awardInformation.getResearchUnitId();
                            if(researchUnitId != null){
                                ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                zgkAwardInformationSb.append("研发单位(").append(unit.getUnitName()).append(")");
                            }
                            String categorys = awardInformation.getCategorys();
                            zgkAwardInformationSb.append("、所属类别(").append(categorys).append(")");
                            zgkAwardInformationSb.append("、项目名称(").append(projectName).append(")");
                            String awardLevel = awardInformation.getAwardLevel();
                            zgkAwardInformationSb.append("、奖项级别(").append(awardLevel).append(")");
                            String awardDepartment = awardInformation.getAwardDepartment();
                            zgkAwardInformationSb.append("、奖项颁发部门(").append(awardDepartment).append(")");
                            Date awardTime = awardInformation.getAwardTime();
                            if (awardTime != null && awardTime.getTime() != 0){
                                awardTime = sdf.parse(sdf.format(awardTime));
                                zgkAwardInformationSb.append("、获奖时间(").append(sdf.format(awardTime)).append(")");
                            }
                            zgkAwardInformationSb.append("、奖项名称(").append(awardName).append(")");
                            String awardGrade = awardInformation.getAwardGrade();
                            zgkAwardInformationSb.append("、奖项等级(").append(awardGrade).append(")");
                            String additionalRemarks = awardInformation.getAdditionalRemarks();
                            if (StringUtils.isNotEmpty(additionalRemarks)){
                                zgkAwardInformationSb.append("、获奖等级补充说明(").append(additionalRemarks).append(")");
                            }
                            String awardee = awardInformation.getAwardee();
                            zgkAwardInformationSb.append("、获奖人(").append(awardee).append(")");
                            String awardeeSort = awardInformation.getAwardeeSort();
                            if (StringUtils.isNotEmpty(awardeeSort)){
                                zgkAwardInformationSb.append("、获奖人排序(").append(awardeeSort).append(")");
                            }
                            String fileLinkId = awardInformation.getFileLinkId();
                            if (StringUtils.isNotEmpty(fileLinkId)){
                                List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                if (attachList != null && attachList.size()>0){
                                    zgkAwardInformationSb.append("、上传附件(");
                                    for (int i = 0; i < attachList.size(); i++) {
                                        if (i == (attachList.size()-1)){
                                            zgkAwardInformationSb.append(attachList.get(i).getAttachName());
                                        }else {
                                            zgkAwardInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                        }
                                    }
                                    zgkAwardInformationSb.append(")");
                                }
                            }
                            stringEight.add(zgkAwardInformationSb.toString());
                        }
                    }else if (sedimentAwardInformationList != null && zgkAwardInformationList == null){
                        //说明是把原来的数据完全删除了
                        for (SedimentAwardInformation sedimentAwardInformation : sedimentAwardInformationList) {
                            String projectName = sedimentAwardInformation.getProjectName();
                            String awardName = sedimentAwardInformation.getAwardName();
                            stringThree.add("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息");

                            StringBuilder zgkSedimentAwardInformationSb = new StringBuilder();
                            Long researchUnitId = sedimentAwardInformation.getResearchUnitId();
                            if(researchUnitId != null){
                                ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                if (unit != null){
                                    zgkSedimentAwardInformationSb.append("研发单位(").append(unit.getUnitName()).append(")");
                                }
                            }
                            if (zgkSedimentAwardInformationSb.length() == 0){
                                zgkSedimentAwardInformationSb.append("研发单位()");
                            }
                            String categorys = sedimentAwardInformation.getCategorys();
                            zgkSedimentAwardInformationSb.append("、所属类别(").append(categorys).append(")");
                            zgkSedimentAwardInformationSb.append("、项目名称(").append(projectName).append(")");
                            String awardLevel = sedimentAwardInformation.getAwardLevel();
                            zgkSedimentAwardInformationSb.append("、奖项级别(").append(awardLevel).append(")");
                            String awardDepartment = sedimentAwardInformation.getAwardDepartment();
                            zgkSedimentAwardInformationSb.append("、奖项颁发部门(").append(awardDepartment).append(")");
                            Date awardTime = sedimentAwardInformation.getAwardTime();
                            if (awardTime != null && awardTime.getTime() != 0){
                                awardTime = sdf.parse(sdf.format(awardTime));
                                zgkSedimentAwardInformationSb.append("、获奖时间(").append(sdf.format(awardTime)).append(")");
                            }
                            zgkSedimentAwardInformationSb.append("、奖项名称(").append(awardName).append(")");
                            String awardGrade = sedimentAwardInformation.getAwardGrade();
                            zgkSedimentAwardInformationSb.append("、奖项等级(").append(awardGrade).append(")");
                            String additionalRemarks = sedimentAwardInformation.getAdditionalRemarks();
                            if (StringUtils.isNotEmpty(additionalRemarks)){
                                zgkSedimentAwardInformationSb.append("、获奖等级补充说明(").append(additionalRemarks).append(")");
                            }
                            String awardee = sedimentAwardInformation.getAwardee();
                            zgkSedimentAwardInformationSb.append("、获奖人(").append(awardee).append(")");
                            String awardeeSort = sedimentAwardInformation.getAwardeeSort();
                            if (StringUtils.isNotEmpty(awardeeSort)){
                                zgkSedimentAwardInformationSb.append("、获奖人排序(").append(awardeeSort).append(")");
                            }
                            String fileLinkId = sedimentAwardInformation.getFileLinkId();
                            if (StringUtils.isNotEmpty(fileLinkId)){
                                List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                if (attachList != null && attachList.size()>0){
                                    zgkSedimentAwardInformationSb.append("、上传附件(");
                                    for (int i = 0; i < attachList.size(); i++) {
                                        if (i == (attachList.size()-1)){
                                            zgkSedimentAwardInformationSb.append(attachList.get(i).getAttachName());
                                        }else {
                                            zgkSedimentAwardInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                        }
                                    }
                                    zgkSedimentAwardInformationSb.append(")");
                                }
                            }
                            stringSix.add(zgkSedimentAwardInformationSb.toString());
                        }
                    }else if (sedimentAwardInformationList != null && zgkAwardInformationList != null){
                        //先把沉淀表for循环，看是删除还是变更
                        for (SedimentAwardInformation sedimentAwardInformation : sedimentAwardInformationList) {
                            String projectName = sedimentAwardInformation.getProjectName();
                            String awardName = sedimentAwardInformation.getAwardName();
                            if (StringUtils.isNotEmpty(projectName) && StringUtils.isNotEmpty(awardName)){
                                List<ZgkAwardInformation> newZgkAwardInformationList = zgkAwardInformationService.findByProcessProjectAwardName(processId, projectName, awardName);
                                if (newZgkAwardInformationList != null){
                                    ZgkAwardInformation zgkAwardInformation = newZgkAwardInformationList.get(0);
                                    //此时需要比较每一个值是否相等，如果不相等，那么就说明是变更
                                    ArrayList<String> temZgkAwardInformation = new ArrayList<String>();//具体哪些字段
                                    ArrayList<String> temZgkAwardOld = new ArrayList<String>();//旧值
                                    ArrayList<String> temZgkAwardNew = new ArrayList<String>();//新值
                                    Long researchUnitId = sedimentAwardInformation.getResearchUnitId();
                                    Long zgkResearchUnitId = zgkAwardInformation.getResearchUnitId();
                                    if (researchUnitId == null && zgkResearchUnitId == null){

                                    }else if (researchUnitId == null && zgkResearchUnitId != null){
                                        ResearchDeUnit unit = researchDeUnitService.get(zgkResearchUnitId);
                                        if (unit != null){
                                            temZgkAwardInformation.add("研发单位");
                                            temZgkAwardOld.add("研发单位()");
                                            temZgkAwardNew.add("研发单位("+unit.getUnitName()+")");
                                            moduleSet.add("获奖信息");
                                        }
                                    }else if (researchUnitId != null && zgkResearchUnitId != null && !(researchUnitId.equals(zgkResearchUnitId))){
                                        ResearchDeUnit sediUnit = researchDeUnitService.get(researchUnitId);
                                        ResearchDeUnit unit = researchDeUnitService.get(zgkResearchUnitId);
                                        if (sediUnit == null && unit != null){
                                            temZgkAwardInformation.add("研发单位");
                                            temZgkAwardOld.add("研发单位()");
                                            temZgkAwardNew.add("研发单位("+unit.getUnitName()+")");
                                        }else {
                                            temZgkAwardInformation.add("研发单位");
                                            temZgkAwardOld.add("研发单位("+sediUnit.getUnitName()+")");
                                            temZgkAwardNew.add("研发单位("+unit.getUnitName()+")");
                                        }
                                        moduleSet.add("获奖信息");
                                    }
                                    String categorys = sedimentAwardInformation.getCategorys();
                                    String zgkCategorys = zgkAwardInformation.getCategorys();
                                    categorys = transferToString(categorys);
                                    zgkCategorys = transferToString(zgkCategorys);
                                    if (!categorys.equals(zgkCategorys)){
                                        temZgkAwardInformation.add("所属类别");
                                        temZgkAwardOld.add("所属类别("+categorys+")");
                                        temZgkAwardNew.add("所属类别("+zgkCategorys+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String zgkProjectName = zgkAwardInformation.getProjectName();
                                    zgkProjectName = transferToString(zgkProjectName);
                                    if (!projectName.equals(zgkProjectName)){
                                        temZgkAwardInformation.add("项目名称");
                                        temZgkAwardOld.add("项目名称("+projectName+")");
                                        temZgkAwardNew.add("项目名称("+zgkProjectName+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String awardLevel = sedimentAwardInformation.getAwardLevel();
                                    String zgkAwardLevel = zgkAwardInformation.getAwardLevel();
                                    awardLevel = transferToString(awardLevel);
                                    zgkAwardLevel = transferToString(zgkAwardLevel);
                                    if (!awardLevel.equals(zgkAwardLevel)){
                                        temZgkAwardInformation.add("奖项级别");
                                        temZgkAwardOld.add("奖项级别("+awardLevel+")");
                                        temZgkAwardNew.add("奖项级别("+zgkAwardLevel+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String awardDepartment = sedimentAwardInformation.getAwardDepartment();
                                    String zgkAwardDepartment = zgkAwardInformation.getAwardDepartment();
                                    awardDepartment = transferToString(awardDepartment);
                                    zgkAwardDepartment = transferToString(zgkAwardDepartment);
                                    if (!awardDepartment.equals(zgkAwardDepartment)){
                                        temZgkAwardInformation.add("奖项颁发部门");
                                        temZgkAwardOld.add("奖项颁发部门("+awardDepartment+")");
                                        temZgkAwardNew.add("奖项颁发部门("+zgkAwardDepartment+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    Date awardTime = sedimentAwardInformation.getAwardTime();
                                    Date zgkAwardTime = zgkAwardInformation.getAwardTime();
                                    zgkAwardTime = sdf.parse(sdf.format(zgkAwardTime));
                                    if (awardTime == null){
                                        temZgkAwardInformation.add("获奖时间");
                                        temZgkAwardOld.add("获奖时间()");
                                        temZgkAwardNew.add("获奖时间("+sdf.format(zgkAwardTime)+")");
                                        moduleSet.add("获奖信息");
                                    }else {
                                        awardTime = sdf.parse(sdf.format(awardTime));
                                        if (!awardTime.equals(zgkAwardTime)){
                                            temZgkAwardInformation.add("获奖时间");
                                            temZgkAwardOld.add("获奖时间("+sdf.format(awardTime)+")");
                                            temZgkAwardNew.add("获奖时间("+sdf.format(zgkAwardTime)+")");
                                            moduleSet.add("获奖信息");
                                        }
                                    }
                                    String zgkAwardName = zgkAwardInformation.getAwardName();
                                    zgkAwardName = transferToString(zgkAwardName);
                                    if (!awardName.equals(zgkAwardName)){
                                        temZgkAwardInformation.add("奖项名称");
                                        temZgkAwardOld.add("奖项名称("+awardName+")");
                                        temZgkAwardNew.add("奖项名称("+zgkAwardName+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String awardGrade = sedimentAwardInformation.getAwardGrade();
                                    String zgkAwardGrade = zgkAwardInformation.getAwardGrade();
                                    awardGrade = transferToString(awardGrade);
                                    zgkAwardGrade = transferToString(zgkAwardGrade);
                                    if (!awardGrade.equals(zgkAwardGrade)){
                                        temZgkAwardInformation.add("奖项等级");
                                        temZgkAwardOld.add("奖项等级("+awardGrade+")");
                                        temZgkAwardNew.add("奖项等级("+zgkAwardGrade+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String additionalRemarks = sedimentAwardInformation.getAdditionalRemarks();
                                    String zgkAdditionalRemarks = zgkAwardInformation.getAdditionalRemarks();
                                    additionalRemarks = transferToString(additionalRemarks);
                                    zgkAdditionalRemarks = transferToString(zgkAdditionalRemarks);
                                    if (!additionalRemarks.equals(zgkAdditionalRemarks)){
                                        temZgkAwardInformation.add("获奖等级补充说明");
                                        temZgkAwardOld.add("获奖等级补充说明("+additionalRemarks+")");
                                        temZgkAwardNew.add("获奖等级补充说明("+zgkAdditionalRemarks+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String awardee = sedimentAwardInformation.getAwardee();
                                    String zgkAwardee = zgkAwardInformation.getAwardee();
                                    awardee = transferToString(awardee);
                                    zgkAwardee = transferToString(zgkAwardee);
                                    if (!awardee.equals(zgkAwardee)){
                                        temZgkAwardInformation.add("获奖人");
                                        temZgkAwardOld.add("获奖人("+awardee+")");
                                        temZgkAwardNew.add("获奖人("+zgkAwardee+")");
                                        moduleSet.add("获奖信息");
                                    }
                                    String awardeeSort = sedimentAwardInformation.getAwardeeSort();
                                    String zgkAwardeeSort = zgkAwardInformation.getAwardeeSort();
                                    awardeeSort = transferToString(awardeeSort);
                                    zgkAwardeeSort = transferToString(zgkAwardeeSort);
                                    if (!awardeeSort.equals(zgkAwardeeSort)){
                                        temZgkAwardInformation.add("获奖人排序");
                                        temZgkAwardOld.add("获奖人排序("+awardeeSort+")");
                                        temZgkAwardNew.add("获奖人排序("+zgkAwardeeSort+")");
                                        moduleSet.add("获奖信息");
                                    }

                                    String fileLinkId = sedimentAwardInformation.getFileLinkId();
                                    String zgkFileLinkId = zgkAwardInformation.getFileLinkId();
                                    List<Attach> zgkAttachList = awardFileService.getAttachByProcessInfo(zgkFileLinkId);
                                    if (StringUtils.isEmpty(fileLinkId) && zgkAttachList.size()==0){

                                    }else {
                                        if (StringUtils.isEmpty(fileLinkId)){
                                            if (zgkAttachList.size()>0){
                                                temZgkAwardInformation.add("上传附件");
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                temZgkAwardOld.add("上传附件()");
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                temZgkAwardNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                moduleSet.add("获奖信息");
                                            }
                                        }else {
                                            List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                            if (attachList.size()==0 && zgkAttachList.size()>0){
                                                temZgkAwardInformation.add("上传附件");
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                temZgkAwardOld.add("上传附件()");
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                temZgkAwardNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                moduleSet.add("获奖信息");
                                            }else if (attachList.size() != zgkAttachList.size()){
                                                temZgkAwardInformation.add("上传附件");
                                                StringBuilder attachSb = new StringBuilder();
                                                for (int i = 0; i < attachList.size(); i++) {
                                                    if (i == (attachList.size()-1)){
                                                        attachSb.append(attachList.get(i).getAttachName());
                                                    }else {
                                                        attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                StringBuilder zgkAttachSb = new StringBuilder();
                                                for (int i = 0; i < zgkAttachList.size(); i++) {
                                                    if (i == (zgkAttachList.size()-1)){
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                    }else {
                                                        zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                    }
                                                }
                                                if (attachSb.length()>0){
                                                    temZgkAwardOld.add("上传附件("+attachSb.toString()+")");
                                                }else {
                                                    temZgkAwardOld.add("上传附件()");
                                                }
                                                if (zgkAttachSb.length()>0){
                                                    temZgkAwardNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                }else {
                                                    temZgkAwardNew.add("上传附件()");
                                                }
                                                moduleSet.add("获奖信息");
                                            }else if (attachList.size() >0 && zgkAttachList.size()>0 && attachList.size() == zgkAttachList.size()){
                                                Boolean temBl = false;
                                                for (Attach attach : zgkAttachList) {
                                                    Long attachId = attach.getAttachId();
                                                    //fileLinkId zgkFileLinkId
                                                    DataCompareAttach dataCompareAttach = dataCompareAttachDao.getFileByAttachIdFileName(attachId, fileLinkId);
                                                    if (dataCompareAttach == null){
                                                        temBl = true;
                                                        break;
                                                    }
                                                }
                                                if (temBl){
                                                    temZgkAwardInformation.add("上传附件");
                                                    StringBuilder attachSb = new StringBuilder();
                                                    for (int i = 0; i < attachList.size(); i++) {
                                                        if (i == (attachList.size()-1)){
                                                            attachSb.append(attachList.get(i).getAttachName());
                                                        }else {
                                                            attachSb.append(attachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    StringBuilder zgkAttachSb = new StringBuilder();
                                                    for (int i = 0; i < zgkAttachList.size(); i++) {
                                                        if (i == (zgkAttachList.size()-1)){
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName());
                                                        }else {
                                                            zgkAttachSb.append(zgkAttachList.get(i).getAttachName()).append(",");
                                                        }
                                                    }
                                                    if (attachSb.length()>0){
                                                        temZgkAwardOld.add("上传附件("+attachSb.toString()+")");
                                                    }else {
                                                        temZgkAwardOld.add("上传附件()");
                                                    }
                                                    if (zgkAttachSb.length()>0){
                                                        temZgkAwardNew.add("上传附件("+zgkAttachSb.toString()+")");
                                                    }else {
                                                        temZgkAwardNew.add("上传附件()");
                                                    }
                                                    moduleSet.add("获奖信息");
                                                }
                                            }
                                        }
                                    }
                                    if (temZgkAwardInformation.size()>0){
                                        moduleSet.add("获奖信息");
                                        StringBuilder temZgkAwardInformationSb = new StringBuilder();
                                        temZgkAwardInformationSb.append("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息中");
                                        for (int i = 0; i < temZgkAwardInformation.size(); i++) {
                                            if (i == (temZgkAwardInformation.size()-1)){
                                                temZgkAwardInformationSb.append(temZgkAwardInformation.get(i)).append("字段");
                                            }else {
                                                temZgkAwardInformationSb.append(temZgkAwardInformation.get(i)).append("、");
                                            }
                                        }
                                        stringOne.add(temZgkAwardInformationSb.toString());
                                        StringBuilder temZgkAwardOldSb = new StringBuilder();
                                        temZgkAwardOldSb.append("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息中");
                                        for (int i = 0; i < temZgkAwardOld.size(); i++) {
                                            if (i == (temZgkAwardOld.size()-1)){
                                                temZgkAwardOldSb.append(temZgkAwardOld.get(i));
                                            }else {
                                                temZgkAwardOldSb.append(temZgkAwardOld.get(i)).append("、");
                                            }
                                        }
                                        stringFour.add(temZgkAwardOldSb.toString());

                                        StringBuilder temZgkAwardNewSb = new StringBuilder();
                                        temZgkAwardNewSb.append("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息中");
                                        for (int i = 0; i < temZgkAwardNew.size(); i++) {
                                            if (i == (temZgkAwardNew.size()-1)){
                                                temZgkAwardNewSb.append(temZgkAwardNew.get(i));
                                            }else {
                                                temZgkAwardNewSb.append(temZgkAwardNew.get(i)).append("、");
                                            }
                                        }
                                        stringSeven.add(temZgkAwardNewSb.toString());
                                    }
                                }else {
                                    moduleSet.add("获奖信息");
                                    //说明这条获奖信息在此次流程中被删除了
                                    stringThree.add("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息");
                                    StringBuilder sediAwardInformationSb = new StringBuilder();
                                    Long researchUnitId = sedimentAwardInformation.getResearchUnitId();
                                    if (researchUnitId != null){
                                        ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                        if (unit != null){
                                            sediAwardInformationSb.append("研发单位(").append(unit.getUnitName()).append(")");
                                        }else {
                                            sediAwardInformationSb.append("研发单位()");
                                        }
                                    }else {
                                        sediAwardInformationSb.append("研发单位()");
                                    }
                                    String categorys = sedimentAwardInformation.getCategorys();
                                    if (StringUtils.isNotEmpty(categorys)){
                                        sediAwardInformationSb.append("、所属类别(").append(categorys).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、所属类别()");
                                    }
                                    sediAwardInformationSb.append("、项目名称(").append(projectName).append(")");
                                    String awardLevel = sedimentAwardInformation.getAwardLevel();
                                    if (StringUtils.isNotEmpty(awardLevel)){
                                        sediAwardInformationSb.append("、奖项级别(").append(awardLevel).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、奖项级别()");
                                    }
                                    String awardDepartment = sedimentAwardInformation.getAwardDepartment();
                                    if (StringUtils.isNotEmpty(awardDepartment)){
                                        sediAwardInformationSb.append("、奖项颁发部门(").append(awardDepartment).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、奖项颁发部门()");
                                    }
                                    Date awardTime = sedimentAwardInformation.getAwardTime();
                                    if (awardTime != null){
                                        awardTime = sdf.parse(sdf.format(awardTime));
                                        sediAwardInformationSb.append("、获奖时间(").append(sdf.format(awardTime)).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、获奖时间()");
                                    }
                                    sediAwardInformationSb.append("、奖项名称(").append(awardName).append(")");
                                    String awardGrade = sedimentAwardInformation.getAwardGrade();
                                    if (StringUtils.isNotEmpty(awardGrade)){
                                        sediAwardInformationSb.append("、奖项等级(").append(awardGrade).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、奖项等级()");
                                    }
                                    String additionalRemarks = sedimentAwardInformation.getAdditionalRemarks();
                                    if (StringUtils.isNotEmpty(additionalRemarks)){
                                        sediAwardInformationSb.append("、获奖等级补充说明(").append(additionalRemarks).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、获奖等级补充说明()");
                                    }
                                    String awardee = sedimentAwardInformation.getAwardee();
                                    if (StringUtils.isNotEmpty(awardee)){
                                        sediAwardInformationSb.append("、获奖人(").append(awardee).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、获奖人()");
                                    }
                                    String awardeeSort = sedimentAwardInformation.getAwardeeSort();
                                    if (StringUtils.isNotEmpty(awardeeSort)){
                                        sediAwardInformationSb.append("、获奖人排序(").append(awardeeSort).append(")");
                                    }else {
                                        sediAwardInformationSb.append("、获奖人排序()");
                                    }
                                    String fileLinkId = sedimentAwardInformation.getFileLinkId();
                                    if (StringUtils.isNotEmpty(fileLinkId)){
                                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                        if (attachList != null && attachList.size()>0){
                                            sediAwardInformationSb.append("、上传附件(");
                                            for (int i = 0; i < attachList.size(); i++) {
                                                if (i == (attachList.size()-1)){
                                                    sediAwardInformationSb.append(attachList.get(i).getAttachName());
                                                }else {
                                                    sediAwardInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                                }
                                            }
                                            sediAwardInformationSb.append(")");
                                        }
                                    }
                                    stringSix.add(sediAwardInformationSb.toString());
                                }
                            }
                        }
                        //循环遍历，只看是否能通过项目名称查到，如果查不到，就说明是新增，其余的可能性都在以上中包含了
                        for (ZgkAwardInformation zgkAwardInformation : zgkAwardInformationList) {
                            String projectName = zgkAwardInformation.getProjectName();
                            String awardName = zgkAwardInformation.getAwardName();
                            if (StringUtils.isNotEmpty(projectName) && StringUtils.isNotEmpty(awardName)){
                                List<SedimentAwardInformation> sedimentAiList = sedimentAwardInformationService.getByStaffCodeProjectAwardName(staffAccount, projectName, awardName);
                                if (sedimentAiList == null){
                                    //说明是新增
                                    moduleSet.add("获奖信息");
                                    stringTwo.add("项目名称为“"+projectName+"“、奖项名称为“"+awardName+"“的获奖信息");
                                    StringBuilder awardInformationSb = new StringBuilder();
                                    Long researchUnitId = zgkAwardInformation.getResearchUnitId();
                                    if (researchUnitId != null){
                                        ResearchDeUnit unit = researchDeUnitService.get(researchUnitId);
                                        if (unit != null){
                                            awardInformationSb.append("研发单位(").append(unit.getUnitName()).append(")");
                                        }else {
                                            awardInformationSb.append("研发单位()");
                                        }
                                    }else {
                                        awardInformationSb.append("研发单位()");
                                    }
                                    String categorys = zgkAwardInformation.getCategorys();
                                    if (StringUtils.isNotEmpty(categorys)){
                                        awardInformationSb.append("、所属类别(").append(categorys).append(")");
                                    }else {
                                        awardInformationSb.append("、所属类别()");
                                    }
                                    awardInformationSb.append("、项目名称(").append(projectName).append(")");
                                    String awardLevel = zgkAwardInformation.getAwardLevel();
                                    if (StringUtils.isNotEmpty(awardLevel)){
                                        awardInformationSb.append("、奖项级别(").append(awardLevel).append(")");
                                    }else {
                                        awardInformationSb.append("、奖项级别()");
                                    }
                                    String awardDepartment = zgkAwardInformation.getAwardDepartment();
                                    if (StringUtils.isNotEmpty(awardDepartment)){
                                        awardInformationSb.append("、奖项颁发部门(").append(awardDepartment).append(")");
                                    }else {
                                        awardInformationSb.append("、奖项颁发部门()");
                                    }
                                    Date awardTime = zgkAwardInformation.getAwardTime();
                                    if (awardTime != null){
                                        awardTime = sdf.parse(sdf.format(awardTime));
                                        awardInformationSb.append("、获奖时间(").append(sdf.format(awardTime)).append(")");
                                    }else {
                                        awardInformationSb.append("、获奖时间()");
                                    }
                                    awardInformationSb.append("、奖项名称(").append(awardName).append(")");
                                    String awardGrade = zgkAwardInformation.getAwardGrade();
                                    if (StringUtils.isNotEmpty(awardGrade)){
                                        awardInformationSb.append("、奖项等级(").append(awardGrade).append(")");
                                    }else {
                                        awardInformationSb.append("、奖项等级()");
                                    }
                                    String additionalRemarks = zgkAwardInformation.getAdditionalRemarks();
                                    if (StringUtils.isNotEmpty(additionalRemarks)){
                                        awardInformationSb.append("、获奖等级补充说明(").append(additionalRemarks).append(")");
                                    }else {
                                        awardInformationSb.append("、获奖等级补充说明()");
                                    }
                                    String awardee = zgkAwardInformation.getAwardee();
                                    if (StringUtils.isNotEmpty(awardee)){
                                        awardInformationSb.append("、获奖人(").append(awardee).append(")");
                                    }else {
                                        awardInformationSb.append("、获奖人()");
                                    }
                                    String awardeeSort = zgkAwardInformation.getAwardeeSort();
                                    if (StringUtils.isNotEmpty(awardeeSort)){
                                        awardInformationSb.append("、获奖人排序(").append(awardeeSort).append(")");
                                    }else {
                                        awardInformationSb.append("、获奖人排序()");
                                    }
                                    String fileLinkId = zgkAwardInformation.getFileLinkId();
                                    if (StringUtils.isNotEmpty(fileLinkId)){
                                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                                        if (attachList != null && attachList.size()>0){
                                            awardInformationSb.append("、上传附件(");
                                            for (int i = 0; i < attachList.size(); i++) {
                                                if (i == (attachList.size()-1)){
                                                    awardInformationSb.append(attachList.get(i).getAttachName());
                                                }else {
                                                    awardInformationSb.append(attachList.get(i).getAttachName()).append("、");
                                                }
                                            }
                                            awardInformationSb.append(")");
                                        }
                                    }
                                    stringEight.add(awardInformationSb.toString());
                                }
                            }
                        }
                    }
                }
                System.out.println("moduleSet = " + moduleSet);
                System.out.println("oldProfessionalField = " + oldProfessionalField);
                if (moduleSet.size()>0){
                    //说明此时是有变化的
                    StringBuilder involvingModulesSb = new StringBuilder();
                    for (String module : moduleSet) {
                        involvingModulesSb.append(module).append("\n");
                    }
                    // 去掉最后一个多余的换行符
                    if (involvingModulesSb.length() > 0) {
                        involvingModulesSb.deleteCharAt(involvingModulesSb.length() - 1);
                    }

                    StringBuilder modifyActionSb = new StringBuilder();
                    StringBuilder modifyContentSb = new StringBuilder();
                    Boolean ifOnlyOne = false;
                    if ((stringOne.size()+stringTwo.size()+stringThree.size()) == 1){
                        ifOnlyOne = true;
                    }
                    if (stringOne.size()>0){
                        modifyActionSb.append("变更").append("\n");
                        if (!ifOnlyOne){
                            modifyContentSb.append("变更:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringOne) {
                            if (ifOnlyOne){
                                modifyContentSb.append(s);
                            }else {
                                modifyContentSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }
                    if (stringTwo.size()>0){
                        modifyActionSb.append("新增").append("\n");
                        if (!ifOnlyOne){
                            modifyContentSb.append("新增:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringTwo) {
                            if (ifOnlyOne){
                                modifyContentSb.append(s);
                            }else {
                                modifyContentSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }
                    if (stringThree.size()>0){
                        modifyActionSb.append("删除").append("\n");
                        if (!ifOnlyOne){
                            modifyContentSb.append("删除:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringThree) {
                            if (ifOnlyOne){
                                modifyContentSb.append(s);
                            }else {
                                modifyContentSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }
                    if (modifyActionSb.length() > 0) {
                        modifyActionSb.deleteCharAt(modifyActionSb.length() - 1);
                    }

                    StringBuilder oldValueSb = new StringBuilder();
                    if (stringFour.size()>0){
                        if (!ifOnlyOne){
                            oldValueSb.append("变更:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringFour) {
                            if (ifOnlyOne){
                                oldValueSb.append(s);
                            }else {
                                oldValueSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }
                    if (stringTwo.size()>0){
                        if (!ifOnlyOne){
                            oldValueSb.append("新增:/");
                        }else {
                            oldValueSb.append("/");
                        }
                    }
                    if (stringSix.size()>0){
                        if (!ifOnlyOne){
                            oldValueSb.append("删除:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringSix) {
                            if (ifOnlyOne){
                                oldValueSb.append(s);
                            }else {
                                oldValueSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }

                    StringBuilder newValueSb = new StringBuilder();
                    if (stringSeven.size()>0){
                        if (!ifOnlyOne){
                            newValueSb.append("变更:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringSeven) {
                            if (ifOnlyOne){
                                newValueSb.append(s);
                            }else {
                                newValueSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }

                    if (stringEight.size()>0){
                        if (!ifOnlyOne){
                            newValueSb.append("新增:");
                        }
                        int counter = 1;  // 初始化计数器
                        for (String s : stringEight) {
                            if (ifOnlyOne){
                                newValueSb.append(s);
                            }else {
                                newValueSb.append(counter++).append(".").append(s).append("; ");
                            }
                        }
                    }
                    if (stringThree.size()>0){
                        if (!ifOnlyOne){
                            newValueSb.append("删除:/");
                        }else {
                            newValueSb.append("/");
                        }
                    }

                    ModificationRecordLog modificationRecordLog = new ModificationRecordLog();
                    Staff currentStaff = userCenterService.getCurrentStaff();
                    modificationRecordLog.setChiefEngineerCode(staffAccount);
                    modificationRecordLog.setProcessId(processId);
                    modificationRecordLog.setInsertTime(new Date());
                    modificationRecordLog.setHandlerAccount(currentStaff.getCode());
                    modificationRecordLog.setHandlerName(currentStaff.getName());
                    modificationRecordLog.setInvolvingModules(involvingModulesSb.toString());
                    modificationRecordLog.setModifyAction(modifyActionSb.toString());
                    modificationRecordLog.setModifyContent(modifyContentSb.toString());
                    modificationRecordLog.setOldValue(oldValueSb.toString());
                    modificationRecordLog.setNewValue(newValueSb.toString());
                    modificationRecordLog.setCurrentState("审批中");
                    modificationRecordLog.setIsDelete(Long.valueOf(0));
                    SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                    modificationRecordLog.setInsertTimeString(sdf1.format(new Date()));
                    modificationRecordLogDao.save(modificationRecordLog);
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public String transferToString(String param){
        if (StringUtils.isEmpty(param)){
            return "";
        }else {
            return param;
        }
    }

    public List<ModificationRecordLog> findByChiefEngineerCode(String chiefEngineerCode, int pageNumber, int pageSize) {
        List<ModificationRecordLog> list = modificationRecordLogDao.findByChiefEngineerCode(chiefEngineerCode,pageNumber,pageSize);
        return list;
    }

    public List<ModificationRecordLog> findByProcessId(Long processId) {
        List<ModificationRecordLog> list = modificationRecordLogDao.findByProcessId(processId);
        return list;
    }

    public void updateInStock(Long processId) {
        modificationRecordLogDao.updateInStock(processId);
    }

    public String rightSubTopic() {
        List<SedimentProjectInformation> list = sedimentProjectInformationService.findSubNotNull();
        if (list != null){
            for (SedimentProjectInformation sedimentProjectInformation : list) {
                Long id = sedimentProjectInformation.getId();
                List<SedimentSubtopicInformation> subtopicInformationList = sedimentTopicInformationDaoService.getByProjectInformationId(id);
                if (subtopicInformationList == null){
                    List<SubTopicInformation> subTopicInformationList = subTopicInformationService.getByProjectInformationId(id);
                    if (subTopicInformationList != null){
                        for (SubTopicInformation topicInformation : subTopicInformationList) {
                            SedimentSubtopicInformation sedi = new SedimentSubtopicInformation();
                            sedi.setProjectInformationId(topicInformation.getProjectInformationId());
                            sedi.setSubProjectCode(topicInformation.getSubProjectCode());
                            sedi.setSubProjectName(topicInformation.getSubProjectName());
                            sedi.setTopicName(topicInformation.getTopicName());
                            sedi.setNumber(topicInformation.getNumber());
                            sedimentTopicInformationDaoService.save(sedi);
                        }
                    }
                }
            }
            return "success";
        }else {
            return "noData";
        }
    }

    /**
     * 刷在途单
     * @param pageParam
     * @return
     */
    public int brushCount(Long pageParam) {
        List<Map<Object, Object>> brushSediCountList = modificationRecordLogDao.brushCount(pageParam);
        if (brushSediCountList.size()>0){
            for (int i = 0; i < brushSediCountList.size(); i++) {
                String piId = String.valueOf(brushSediCountList.get(i).get("PIID"));
                List<Map<String, Object>> list = messageMaintenanceConfirmDao.queryInnovateProjectByProcessId(Long.valueOf(piId));
                String sediId = String.valueOf(brushSediCountList.get(i).get("SEDIID"));
                ZgkProjectInformation projectInformation = zgkProjectInformationService.get(Long.valueOf(sediId));
                Object KEY_ = brushSediCountList.get(i).get("KEY_");
                if (KEY_ != null && StringUtils.isNotEmpty(KEY_.toString())){
                    projectInformation.setProjectKey(KEY_.toString());
                }
                if (list.size()>0){
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    //先要查看沉淀表有没有对应数据，没有的去查，然后赋值上
                    Long researchUnitId = projectInformation.getResearchUnitId();
                    if (researchUnitId == null || StringUtils.isEmpty(researchUnitId.toString())){
                        //说明沉淀表没有研发单位
                        Object researchUnit = list.get(0).get("RESEARCHUNIT");
                        if (researchUnit != null && StringUtils.isNotEmpty(researchUnit.toString())){
                            projectInformation.setResearchUnitId(Long.valueOf(researchUnit.toString()));
                        }
                    }
                    Date conclusionPlanDate = projectInformation.getConclusionPlanDate();//项目结项计划日期
                    if (conclusionPlanDate == null){
                        Object xmjxPlanDate = list.get(0).get("XMJX_PLAN_DATE");
                        if (xmjxPlanDate != null && StringUtils.isNotEmpty(xmjxPlanDate.toString())){
                            try {
                                projectInformation.setConclusionPlanDate(sdf.parse(xmjxPlanDate.toString()));
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    Date conclusionCompleteDate = projectInformation.getConclusionCompleteDate();//项目结项完成日期
                    if (conclusionCompleteDate == null){
                        Object xmjxAntualEndDate = list.get(0).get("XMJX_ANTUAL_END_DATE");
                        if (xmjxAntualEndDate != null && StringUtils.isNotEmpty(xmjxAntualEndDate.toString())){
                            try {
                                projectInformation.setConclusionCompleteDate(sdf.parse(xmjxAntualEndDate.toString()));
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    String keyAreas = projectInformation.getKeyAreas();//攻关领域
                    if (StringUtils.isEmpty(keyAreas)){
                        Object profession = list.get(0).get("PROFESSION");
                        if (profession != null && StringUtils.isNotEmpty(profession.toString())){
                            String professionStr = profession.toString();
                            // 判断是否以 "领域" 结尾，如果不是则拼接
                            if (!professionStr.endsWith("领域")) {
                                professionStr = professionStr + "领域";
                            }
                            projectInformation.setKeyAreas(professionStr);
                        }
                    }
                    String projectType = projectInformation.getProjectType();//项目类型
                    if (StringUtils.isEmpty(projectType)){
                        Object projectType1 = list.get(0).get("PROJECT_TYPE");
                        if (projectType1 != null){
                            projectInformation.setProjectType(projectType1.toString());
                        }
                    }
                    String projectBusiness = projectInformation.getProjectBusiness();//项目归属业务
                    if (StringUtils.isEmpty(projectBusiness)){
                        Object vestingBusiness = list.get(0).get("VESTING_BUSINESS");
                        if (vestingBusiness != null){
                            projectInformation.setProjectBusiness(vestingBusiness.toString());
                        }
                    }
                    String projectLeader = projectInformation.getProjectLeader();//项目负责人
                    if (StringUtils.isEmpty(projectLeader)){
                        Object projectmanager = list.get(0).get("PROJECTMANAGER");
                        if (projectmanager != null){
                            projectInformation.setProjectLeader(projectmanager.toString());
                        }
                    }
                    String subProjectLeader = projectInformation.getSubProjectLeader();//子课题负责人
                    if (StringUtils.isEmpty(subProjectLeader)){
                        List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(Long.valueOf(piId));
                        if (workloadInfos != null && workloadInfos.size()>0) {
                            StringBuilder stringBuilder = new StringBuilder();
                            Long projectInformationId = projectInformation.getId();
                            for (int t = 0; t < workloadInfos.size(); t++) {
                                String staffAccount = workloadInfos.get(t).getStaffAccount();
                                if (t==(workloadInfos.size()-1)){
                                    stringBuilder.append(staffAccount);
                                }else {
                                    stringBuilder.append(staffAccount).append(",");
                                }
                                Staff staffAccountStaff = userCenterService.getStaff(staffAccount);
                                SubTopicInformation subtopicInformation = new SubTopicInformation();
                                subtopicInformation.setProjectInformationId(projectInformationId);
                                subtopicInformation.setSubProjectCode(staffAccountStaff.getCode());
                                subtopicInformation.setSubProjectName(staffAccountStaff.getName());
                                subtopicInformation.setTopicName(workloadInfos.get(t).getProblemName());
                                subtopicInformation.setNumber(Long.valueOf(t+1));
                                subTopicInformationService.save(subtopicInformation);
                            }
                            projectInformation.setSubProjectLeader(stringBuilder.toString());
                        }
                    }
                    String fileLinkId = projectInformation.getFileLinkId();
                    if (StringUtils.isEmpty(fileLinkId)){
                        //生成随机数14位
                        Random random = new Random();
                        StringBuilder sb = new StringBuilder();
                        // 首位 1-9（避免 0 开头），后续 13 位 0-9
                        sb.append(random.nextInt(9) + 1); // 第一位 1-9
                        for (int q = 0; q < 13; q++) {
                            sb.append(random.nextInt(10)); // 后续位 0-9
                        }
                        messageMaintenanceService.sedimentData(piId, sb.toString());
                        projectInformation.setFileLinkId(sb.toString());
                    }else {
                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                        if (attachList == null || attachList.size() == 0){
                            messageMaintenanceService.sedimentData(piId, fileLinkId);
                        }
                    }
                }
                zgkProjectInformationService.update(projectInformation);
            }
            return brushSediCountList.size();
        }
        return 0;
    }


    /**
     * 刷存量数据
     * @param pageParam
     * @return
     */
    public int brushSediCount(Long pageParam) {
        List<Map<Object, Object>> brushSediCountList = modificationRecordLogDao.brushSediCount(pageParam);
        if (brushSediCountList.size()>0){
            for (int i = 0; i < brushSediCountList.size(); i++) {
                String piId = String.valueOf(brushSediCountList.get(i).get("PIID"));
                List<Map<String, Object>> list = messageMaintenanceConfirmDao.queryInnovateProjectByProcessId(Long.valueOf(piId));
                String sediId = String.valueOf(brushSediCountList.get(i).get("SEDIID"));
                SedimentProjectInformation projectInformation = sedimentProjectInformationService.get(Long.valueOf(sediId));
                Object KEY_ = brushSediCountList.get(i).get("KEY_");
                if (KEY_ != null && StringUtils.isNotEmpty(KEY_.toString())){
                    projectInformation.setProjectKey(KEY_.toString());
                }
                if (list.size()>0){
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    //先要查看沉淀表有没有对应数据，没有的去查，然后赋值上
                    Long researchUnitId = projectInformation.getResearchUnitId();
                    if (researchUnitId == null || StringUtils.isEmpty(researchUnitId.toString())){
                        //说明沉淀表没有研发单位
                        Object researchUnit = list.get(0).get("RESEARCHUNIT");
                        if (researchUnit != null && StringUtils.isNotEmpty(researchUnit.toString())){
                            projectInformation.setResearchUnitId(Long.valueOf(researchUnit.toString()));
                        }
                    }
                    Date conclusionPlanDate = projectInformation.getConclusionPlanDate();//项目结项计划日期
                    if (conclusionPlanDate == null){
                        Object xmjxPlanDate = list.get(0).get("XMJX_PLAN_DATE");
                        if (xmjxPlanDate != null && StringUtils.isNotEmpty(xmjxPlanDate.toString())){
                            try {
                                projectInformation.setConclusionPlanDate(sdf.parse(xmjxPlanDate.toString()));
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    Date conclusionCompleteDate = projectInformation.getConclusionCompleteDate();//项目结项完成日期
                    if (conclusionCompleteDate == null){
                        Object xmjxAntualEndDate = list.get(0).get("XMJX_ANTUAL_END_DATE");
                        if (xmjxAntualEndDate != null && StringUtils.isNotEmpty(xmjxAntualEndDate.toString())){
                            try {
                                projectInformation.setConclusionCompleteDate(sdf.parse(xmjxAntualEndDate.toString()));
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    String keyAreas = projectInformation.getKeyAreas();//攻关领域
                    if (StringUtils.isEmpty(keyAreas)){
                        Object profession = list.get(0).get("PROFESSION");
                        if (profession != null && StringUtils.isNotEmpty(profession.toString())){
                            String professionStr = profession.toString();
                            // 判断是否以 "领域" 结尾，如果不是则拼接
                            if (!professionStr.endsWith("领域")) {
                                professionStr = professionStr + "领域";
                            }
                            projectInformation.setKeyAreas(professionStr);
                        }
                    }
                    String projectType = projectInformation.getProjectType();//项目类型
                    if (StringUtils.isEmpty(projectType)){
                        Object projectType1 = list.get(0).get("PROJECT_TYPE");
                        if (projectType1 != null){
                            projectInformation.setProjectType(projectType1.toString());
                        }
                    }
                    String projectBusiness = projectInformation.getProjectBusiness();//项目归属业务
                    if (StringUtils.isEmpty(projectBusiness)){
                        Object vestingBusiness = list.get(0).get("VESTING_BUSINESS");
                        if (vestingBusiness != null){
                            projectInformation.setProjectBusiness(vestingBusiness.toString());
                        }
                    }
                    String projectLeader = projectInformation.getProjectLeader();//项目负责人
                    if (StringUtils.isEmpty(projectLeader)){
                        Object projectmanager = list.get(0).get("PROJECTMANAGER");
                        if (projectmanager != null){
                            projectInformation.setProjectLeader(projectmanager.toString());
                        }
                    }
                    String subProjectLeader = projectInformation.getSubProjectLeader();//子课题负责人
                    if (StringUtils.isEmpty(subProjectLeader)){
                        List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(Long.valueOf(piId));
                        if (workloadInfos != null && workloadInfos.size()>0) {
                            StringBuilder stringBuilder = new StringBuilder();
                            Long projectInformationId = projectInformation.getId();
                            for (int t = 0; t < workloadInfos.size(); t++) {
                                String staffAccount = workloadInfos.get(t).getStaffAccount();
                                if (t==(workloadInfos.size()-1)){
                                    stringBuilder.append(staffAccount);
                                }else {
                                    stringBuilder.append(staffAccount).append(",");
                                }
                                Staff staffAccountStaff = userCenterService.getStaff(staffAccount);
                                SedimentSubtopicInformation subtopicInformation = new SedimentSubtopicInformation();
                                subtopicInformation.setProjectInformationId(projectInformationId);
                                subtopicInformation.setSubProjectCode(staffAccountStaff.getCode());
                                subtopicInformation.setSubProjectName(staffAccountStaff.getName());
                                subtopicInformation.setTopicName(workloadInfos.get(t).getProblemName());
                                subtopicInformation.setNumber(Long.valueOf(t+1));
                                sedimentTopicInformationDaoService.save(subtopicInformation);
                            }
                            projectInformation.setSubProjectLeader(stringBuilder.toString());
                        }
                    }
                    String fileLinkId = projectInformation.getFileLinkId();
                    if (StringUtils.isEmpty(fileLinkId)){
                        //生成随机数14位
                        Random random = new Random();
                        StringBuilder sb = new StringBuilder();
                        // 首位 1-9（避免 0 开头），后续 13 位 0-9
                        sb.append(random.nextInt(9) + 1); // 第一位 1-9
                        for (int q = 0; q < 13; q++) {
                            sb.append(random.nextInt(10)); // 后续位 0-9
                        }
                        messageMaintenanceService.sedimentData(piId, sb.toString());
                        projectInformation.setFileLinkId(sb.toString());
                    }else {
                        List<Attach> attachList = awardFileService.getAttachByProcessInfo(fileLinkId);
                        if (attachList == null || attachList.size() == 0){
                            messageMaintenanceService.sedimentData(piId, fileLinkId);
                        }
                    }
                }
                sedimentProjectInformationService.update(projectInformation);
            }
            return brushSediCountList.size();
        }
        return 0;
    }
}
