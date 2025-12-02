package com.ultra.uflow.extend.innovatev4.awardCeremony.beforesubmit;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.beforesubmit.IBeforeSubmit;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardFileService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AwardTaskDeclareService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.jbpm.taskmgmt.exe.TaskInstance;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:组织创新奖申报提交校验
 * </p>
 *
 * @author lsl
 */
public class OrgInnovateAwardBeforeSubmit implements IBeforeSubmit {
    private final AwardFileService awardFileService = (AwardFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFileService");
    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {
        String LastYearPolicySituation = (String) formData.get("LastYearPolicySituation");
        if ("已出台".equals(LastYearPolicySituation)){
            List<ProcessAttach> judicialJudgmentFile = awardFileService.getAttachByProcess(pi.getId().toString(), "policyFile");
            if (judicialJudgmentFile.size()==0){
                return "请上传附件:科技创新激励政策文件!!!";
            }
        }

        //项目信息
        String innovateProtMessage = (String) formData.get("innovateProtMessage");

        Map<String, Object>  innovateProtMessageMap = JSON.parseObject(innovateProtMessage, Map.class);
        List<Map> innovateProtMessagevalues =(List) innovateProtMessageMap.get("datas");
        HashSet<String> contractMessageSet = new HashSet<String>();
        for (Map value : innovateProtMessagevalues) {
            String projectName = value.get("projectName").toString();
            contractMessageSet.add(projectName);
            String fileLinkIdSB = (String) value.get("fileLinkIdSB");
            String fileLinkIdLX = (String) value.get("fileLinkIdLX");
            String fileLinkIdJX = (String) value.get("fileLinkIdJX");
            String isZbCreate = (String) value.get("isZbCreate");
            if ("是".equals(isZbCreate)){
                List<Attach> attachByProcessInfoSB = awardFileService.getAttachByProcessInfo(fileLinkIdSB);
                if (attachByProcessInfoSB.size() == 0 ) {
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

        }
        if (innovateProtMessagevalues.size()!=contractMessageSet.size()){
            return "项目信息表格中项目名称请勿重复!!!";
        }
        //  本单位上年省部级课题清单
        String undertakeTaskList = (String) formData.get("undertakeTaskList");
        Map<String, Object>  undertakeTaskListMap = JSON.parseObject(undertakeTaskList, Map.class);
        List<Map> undertakeTaskListValues =(List) undertakeTaskListMap.get("datas");
        HashSet<String> undertakeTaskListSet = new HashSet<String>();
        for (Map value : undertakeTaskListValues) {
            String taskName = value.get("taskName").toString();
            undertakeTaskListSet.add(taskName);
        }
        if (undertakeTaskListValues.size()!=undertakeTaskListSet.size()){
            return "本单位上年省部级课题清单中课题名称请勿重复!!!";
        }
        //合同信息附件
        String contractMessage = (String) formData.get("contractMessage");
        Map<String, Object>  map = JSON.parseObject(contractMessage, Map.class);
        List<Map> values =(List) map.get("datas");
        if (values.size()>0){
            for (int i = 0; i < values.size(); i++) {
                Map value = values.get(i);
                String fileLinKId = value.get("fileLinkId").toString();
                String recordFinish = value.get("recordFinish").toString();
                List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
                int num=i+1;
                if (attachByProcessInfo.size()==0 && "是".equals(recordFinish)){
                    return "3.技术开发（委托）合同备案完成率中第"+num+"行合同信息表请上传相关合同扫描附件!!!";
                }
            }
        }



        //  专利清单
        String patentList = (String) formData.get("patentList");
        Map<String, Object>  patentListMap = JSON.parseObject(patentList, Map.class);
        List<Map> patentListValues =(List) patentListMap.get("datas");
        HashSet<String> patentListSet = new HashSet<String>();
        for (Map value : patentListValues) {
            String applyNumber = value.get("applyNumber").toString();
            String title = value.get("title").toString();
            patentListSet.add(applyNumber+"-"+title);
        }
        if (patentListValues.size()!=patentListSet.size()){
            return "专利清单中申请号与标题请勿重复!!!";
        }

        //本单位上年获得国家及省部级奖项的情况
        String couProAwardSituation = (String) formData.get("couProAwardSituation");

        Map<String, Object>  map1 = JSON.parseObject(couProAwardSituation, Map.class);
        List<Map> values1 =(List) map1.get("datas");
        HashSet<String> couProAwardSituationSet = new HashSet<String>();
        for (Map value : values1) {
            String fileLinKId = value.get("fileLinKId").toString();
            String awardName = value.get("awardName").toString();
            couProAwardSituationSet.add(awardName);
            List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size()==0){
                return "5. 国家及省部级奖项中本单位上年获得国家及省部级奖项的情况表请上传相关项目扫描附件!!!";
            }
        }
        if (values1.size()!=couProAwardSituationSet.size()){
            return "本单位上年获得国家及省部级奖项的情况中奖项名称请勿重复!!!";
        }


        //本单位上年获得公司奖项的情况
        String comAwardSituation = (String) formData.get("comAwardSituation");

        Map<String, Object>  map2 = JSON.parseObject(comAwardSituation, Map.class);
        List<Map> values2 =(List) map2.get("datas");
        HashSet<String> comAwardSituationSet = new HashSet<String>();
        for (Map value : values2) {
            String fileLinKId = value.get("fileLinKId").toString();
            String awardName = value.get("awardName").toString();
            comAwardSituationSet.add(awardName);
            List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size()==0){
                return "6. 公司奖项中本单位上年获得公司奖项的情况表请上传相关项目扫描附件!!!";
            }
        }
        if (values2.size()!=comAwardSituationSet.size()){
            return "本单位上年获得公司奖项的情况中奖项名称请勿重复!!!";
        }

        //本单位上年科技成果产出清单及得分
        String lastYearTechAchieveList = (String) formData.get("lastYearTechAchieveList");

        Map<String, Object>  lastYearTechAchieveListMap = JSON.parseObject(lastYearTechAchieveList, Map.class);
        List<Map> lastYearTechAchieveListValues =(List) lastYearTechAchieveListMap.get("datas");
        HashSet<String> lastYearTechAchieveListSet = new HashSet<String>();
        for (Map value : lastYearTechAchieveListValues) {
            String achieveName = value.get("achieveName").toString();
            lastYearTechAchieveListSet.add(achieveName);
        }
        if (lastYearTechAchieveListValues.size()!=lastYearTechAchieveListSet.size()){
            return "本单位上年科技成果产出清单及得分中成果名称请勿重复!!!";
        }

        //成果应用清单:
        String achieveApplyListFont = (String) formData.get("achieveApplyListFont");

        Map<String, Object>  achieveApplyListFontMap = JSON.parseObject(achieveApplyListFont, Map.class);
        List<Map> achieveApplyListFontValues =(List) achieveApplyListFontMap.get("datas");
        HashSet<String> achieveApplyListFontSet = new HashSet<String>();
        for (Map value : achieveApplyListFontValues) {
            String title = value.get("title").toString();
            achieveApplyListFontSet.add(title);
        }
        if (achieveApplyListFontValues.size()!=achieveApplyListFontSet.size()){
            return "成果应用清单中应用的成果名称请勿重复!!!";
        }

        //项目人员信息:
        String projecMessageList = (String) formData.get("projecMessageList");

        Map<String, Object>  projecMessageListMap = JSON.parseObject(projecMessageList, Map.class);
        List<Map> projecMessageListValues =(List) projecMessageListMap.get("datas");
        HashSet<String> projecMessageListSet = new HashSet<String>();
        for (Map value : projecMessageListValues) {
            String staffAccount = value.get("staffAccount").toString();
            projecMessageListSet.add(staffAccount);
        }
        if (projecMessageListValues.size()!=projecMessageListSet.size()){
            return "项目人员信息中研发项目参与人员请勿重复!!!";
        }


        //附件信息
        String fileMessage = (String) formData.get("fileMessage");
        Map<String, Object>  fileMessageMap = JSON.parseObject(fileMessage, Map.class);
        List<Map> fileMessageValues =(List) fileMessageMap.get("datas");
        for (Map fileMessageValue : fileMessageValues) {
            if (!fileMessageValue.isEmpty()) {
                String fileLinKId = fileMessageValue.get("fileLinKId").toString();
                String attachType = fileMessageValue.get("attachType").toString().replace("*","");
                List<Attach> attachByProcessInfo = awardTaskDeclareService.getAttachByProcessInfo(fileLinKId);
                if (attachByProcessInfo.size() == 0) {
                    return "请上传相关" + attachType + "附件!!!";
                }
            }
        }
        return null;
    }
}
