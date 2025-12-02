package com.ultra.uflow.extend.innovatev4.awardCeremony.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.commons.collections.MapUtils;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author lizhancheng
 * @date 2024 11 25 下午 02:34
 * @description 科学技术进步奖申报提交校验
 */
public class ScientificProgressBeforeSubmit implements IBeforeSubmit {
    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");
    private final AuditSummaryService auditSummaryService = (AuditSummaryService) Constants.WEB_APPLICATION_CONTEXT.getBean("auditSummaryService");
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final AwardFileService awardFileService = (AwardFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFileService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {

        /**
         * 研发项目清单中研发项目名称
         */
        String researchProjectList = (String) formData.get("researchProjectList");
        Map<String, Object> researchProjectListMap = JSON.parseObject(researchProjectList, Map.class);
        List<Map> researchProjectListValues = (List) researchProjectListMap.get("values");
        HashSet<String> projectNameSet = new HashSet<String>();
        for (Map pro : researchProjectListValues) {
            String projectName = (String) pro.get("projectName");
            String fileLinkIdSB = (String) pro.get("fileLinkIdSB");
            String fileLinkIdLX = (String) pro.get("fileLinkIdLX");
            String fileLinkIdJX = (String) pro.get("fileLinkIdJX");
            projectNameSet.add(projectName);
            List<Attach> attachByProcessInfoSB = awardFileService.getAttachByProcessInfo(fileLinkIdSB);
            if (attachByProcessInfoSB.size() == 0) {
                return "请上传项目:"+projectName+"的申报材料相关附件!!!";
            }
            List<Attach> attachByProcessInfoLX = awardFileService.getAttachByProcessInfo(fileLinkIdLX);
            if (attachByProcessInfoLX.size() == 0) {
                return "请上传项目:"+projectName+"的立项材料相关附件!!!";
            }
            List<Attach> attachByProcessInfoJX = awardFileService.getAttachByProcessInfo(fileLinkIdJX);
            if (attachByProcessInfoJX.size() == 0) {
                return "请上传项目:"+projectName+"的结项材料相关附件!!!";
            }

        }
        if (researchProjectListValues.size()!=projectNameSet.size()){
            return "研发项目清单中研发项目名称请勿重复!!";
        }


        /**
         * 项目完成人表格中项目完成人
         */
        String projectFinishPeople = (String) formData.get("projectFinishPeople");
        Map<String, Object> projectFinishPeopleMap = JSON.parseObject(projectFinishPeople, Map.class);
        List<Map> projectFinishPeopleValues = (List) projectFinishPeopleMap.get("datas");


        Set<String> uniqueCombinations = new HashSet<String>();
        Set<String> duplicateCombinations = new HashSet<String>();

        for (Map pro : projectFinishPeopleValues) {
            String staffCode = (String) pro.get("staffCode");
            String projectName = (String) pro.get("projectName");
            String combination = staffCode + "-" + projectName; // 创建一个唯一标识符

            if (!uniqueCombinations.add(combination)) {
                // 如果 add 方法返回 false，说明 combination 已经存在于 set 中，即存在重复
                duplicateCombinations.add(combination);
            }
        }

        if (!duplicateCombinations.isEmpty()) {
            System.out.println("存在重复的 staffCode 和 projectName 组合:");
            for (String duplicate : duplicateCombinations) {
                String[] parts = duplicate.split("-");
                String staffCode = parts[0];
                String projectName = parts[1];
                return "项目完成人表格中项目:" + projectName + "人员重复!!!";
            }
        } else {
            System.out.println("不存在重复的 staffCode 和 projectName 组合。");
        }



        String outcomeOutput = (String) formData.get("OutcomeOutput");
        Map<String, Object> outcomeOutputMap = JSON.parseObject(outcomeOutput, Map.class);
        List<Map> outcomeOutputValues = (List) outcomeOutputMap.get("datas");
        Set<String> uniqueCombinationsNew = new HashSet<String>();
        Set<String> duplicateCombinationsNew = new HashSet<String>();

        for (Map outcomeOutputValue : outcomeOutputValues) {
            if (!outcomeOutputValue.isEmpty() && "清单外".equals(outcomeOutputValue.get("listInputOut").toString())) {
                String fileLinKId = outcomeOutputValue.get("fileLinKId").toString();
                String achieveName = outcomeOutputValue.get("achieveName").toString();
                List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
                if (attachByProcessInfo.size() == 0) {
                    return "请上传成果名称为【" + achieveName + "】的成果产出证明材料附件!!!";
                }
            }
            String projectName1 = (String) outcomeOutputValue.get("projectName");
            String achieveSmall = (String) outcomeOutputValue.get("achieveSmall");
            String achieveBig = (String) outcomeOutputValue.get("achieveBig");
            String achieveName = (String) outcomeOutputValue.get("achieveName");
            String combinationNew = projectName1+"-"+achieveName + "-" + achieveBig+"_"+achieveSmall; // 创建一个唯一标识符

            if (!uniqueCombinationsNew.add(combinationNew)) {
                // 如果 add 方法返回 false，说明 combination 已经存在于 set 中，即存在重复
                duplicateCombinationsNew.add(combinationNew);
            }
            if (!duplicateCombinationsNew.isEmpty()) {
                return "成果产出表格中项目:同一个项目成果名称,成果大类,成果小类请勿重复!!!";
            }

        }


        //自主性证明材料
        String researchProjectCost = (String) formData.get("ResearchProjectCost");
        Map<String, Object> researchProjectCostMap = JSON.parseObject(researchProjectCost, Map.class);
        List<Map> researchProjectCostValues = (List) researchProjectCostMap.get("datas");
        for (Map researchProjectCostValue : researchProjectCostValues) {
            String fileLinKId = researchProjectCostValue.get("fileLinKId").toString();
            List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size() == 0) {
                return "请上传自主性证明材料相关附件!!!";
            }
        }


        List<ProcessAttach> judicialJudgmentFile = awardFileService.getAttachByProcess(pi.getId().toString(), "techMaturityFile");
        if (judicialJudgmentFile.size() == 0) {
            return "请上传附件:技术成熟度证明!!!";
        }

        /**
         * 获奖情况
         */
        String awardSituation = (String) formData.get("awardSituation");
        Map<String, Object> awardSituationMap = JSON.parseObject(awardSituation, Map.class);
        List<Map> awardSituationValues = (List) awardSituationMap.get("datas");


        Set<String> awardUniqueCombinations = new HashSet<String>();
        Set<String> awardDuplicateCombinations = new HashSet<String>();

        for (Map awardSituationValue : awardSituationValues) {
            String awardName = (String) awardSituationValue.get("awardName");
            String staffAccount = (String) awardSituationValue.get("staffAccount");
            String[] split = staffAccount.split(",");
            for (String s : split) {
                String combination = awardName + "-" + s; // 创建一个唯一标识符
                if (!awardUniqueCombinations.add(combination)) {
                    // 如果 add 方法返回 false，说明 combination 已经存在于 set 中，即存在重复
                    awardDuplicateCombinations.add(combination);
                }
            }
            String fileLinKId = awardSituationValue.get("fileLinKId").toString();
            List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size() == 0) {
                return "请上传获奖证书扫描件相关附件!!!";
            }
        }
        if (!awardDuplicateCombinations.isEmpty()) {
            for (String duplicate : awardDuplicateCombinations) {
                String[] parts = duplicate.split("-");
                String awardName = parts[0];
                String staffAccount = parts[1];
                return "获奖情况表中,奖项名称为:" + awardName + ",获奖人员名单重复!!!";
            }
        }

        Staff staff = null;
        try {
            staff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        Map<String, String> map = auditSummaryService.selectUserCity(staff.getUsername());

        if (MapUtils.isNotEmpty(map) && !"总部".equals(map.get("data"))) {
            HashSet<String> set1 = new HashSet<String>();
            String sfProjectRateListFile = (String) formData.get("sfProjectRateList");
            Map<String, Object> sfProjectRateListFileMap = JSON.parseObject(sfProjectRateListFile, Map.class);
            List<Map> sfProjectRateListFileValues = (List) sfProjectRateListFileMap.get("datas");
            for (Map sfProjectRateListFileValue : sfProjectRateListFileValues) {
                if (!sfProjectRateListFileValue.isEmpty()) {
                    String fileLinKId = sfProjectRateListFileValue.get("fileLinKId").toString();
                    String title = sfProjectRateListFileValue.get("title").toString();
                    String applicationUnit = sfProjectRateListFileValue.get("applicationUnit").toString();
                    set1.add(title+applicationUnit);
                    List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
                    if (attachByProcessInfo.size() == 0) {
                        return "请上传应用范围地市级证明材料相关附件!!!";
                    }
                }
            }
            if (set1.size()!=sfProjectRateListFileValues.size()){
                return "应用范围地市级:应用的成果名称和应用单位请勿重复!!";
            }

            HashSet<String> set2 = new HashSet<String>();
            String sfProjectRateListProvinceFile = (String) formData.get("sfProjectRateListProvince");
            Map<String, Object> sfProjectRateListProvinceMap = JSON.parseObject(sfProjectRateListProvinceFile, Map.class);
            List<Map> sfProjectRateListProvinceValues = (List) sfProjectRateListProvinceMap.get("datas");
            for (Map sfProjectRateListProvinceValue : sfProjectRateListProvinceValues) {
                if (!sfProjectRateListProvinceValue.isEmpty()) {
                    String fileLinKId = sfProjectRateListProvinceValue.get("fileLinKId").toString();
                    String title = sfProjectRateListProvinceValue.get("title").toString();
                    String applicationUnit = sfProjectRateListProvinceValue.get("applicationUnit").toString();
                    set2.add(title+applicationUnit);
                    List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
                    if (attachByProcessInfo.size() == 0) {
                        return "请上传应用范围省级证明材料相关附件!!!";
                    }
                }
            }
            if (set2.size()!=sfProjectRateListProvinceValues.size()){
                return "应用范围省级:应用的成果名称和应用单位请勿重复!!";
            }
        } else {
            HashSet<String> set3 = new HashSet<String>();
            String zbProjectRateListFile = (String) formData.get("zbProjectRateList");
            Map<String, Object> zbProjectRateListMap = JSON.parseObject(zbProjectRateListFile, Map.class);
            List<Map> zbProjectRateListValues = (List) zbProjectRateListMap.get("datas");
            for (Map zbProjectRateListValue : zbProjectRateListValues) {
                if (!zbProjectRateListValue.isEmpty()) {
                    String fileLinKId = zbProjectRateListValue.get("fileLinKId").toString();
                    String title = zbProjectRateListValue.get("title").toString();
                    String applicationUnit = zbProjectRateListValue.get("applicationUnit").toString();
                    set3.add(title+applicationUnit);
                    List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
                    if (attachByProcessInfo.size() == 0) {
                        return "请上传应用范围总部级证明材料相关附件!!!";
                    }
                }
            }
            if (set3.size()!=zbProjectRateListValues.size()){
                return "应用范围总部级:应用的成果名称和应用单位请勿重复!!";
            }
        }

        //附件信息
        String fileMessage = (String) formData.get("fileMessage");
        Map<String, Object> fileMessageMap = JSON.parseObject(fileMessage, Map.class);
        List<Map> fileMessageValues = (List) fileMessageMap.get("datas");
        for (Map fileMessageValue : fileMessageValues) {
            if (!fileMessageValue.isEmpty()) {
                String fileLinKId = fileMessageValue.get("fileLinKId").toString();
                String attachType = fileMessageValue.get("attachType").toString().replace("*", "");
                List<Attach> attachByProcessInfo = awardTaskDeclareService.getAttachByProcessInfo(fileLinKId);
                if (attachByProcessInfo.size() == 0) {
                    return "请上传相关" + attachType + "附件!!!";
                }
            }
        }


        return null;
    }
}
