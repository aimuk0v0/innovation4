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

import java.util.*;

/**
 * <p>
 * Description:优秀专利奖申报流程--申报流程上传文件校验
 * </p>
 *
 * @author lsl
 */
public class AwardTaskDeclareFileBeforeSubmit implements IBeforeSubmit {
    private final AwardFileService awardFileService = (AwardFileService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardFileService");
    private final AwardTaskDeclareService awardTaskDeclareService = (AwardTaskDeclareService) Constants.WEB_APPLICATION_CONTEXT.getBean("awardTaskDeclareService");

    @Override
    public String execute(ProcessInfo pi, TaskInstance ti, Map<String, Object> formData) {

        String winningSituation = (String) formData.get("winningSituation");
        if ("已胜诉".equals(winningSituation)){
            List<ProcessAttach> judicialJudgmentFile = awardFileService.getAttachByProcess(pi.getId().toString(), "judicialJudgmentFile");
            if (judicialJudgmentFile.size()==0){
                return "请上传附件:司法判决书或行政裁定书!!!";
            }
        }
       //数据对比判断
        String dataComparison = (String) formData.get("dataComparison");
        String dataComparisonDescribe = (String) formData.get("dataComparisonDescribe");

        if ("不完全一致".equals(dataComparison)){
            Map<String, Object>  map = JSON.parseObject(dataComparisonDescribe, Map.class);
            List<Map> values =(List) map.get("datas");
            List typeList = new ArrayList();
            for (Map value : values) {
                String indexData = (String) value.get("indexData");
                typeList.add(indexData);
            }
            Set<Integer> typeHashList = new HashSet(typeList);
            if (typeList.size() != typeHashList.size()){
                //说明奖项类别有重复的
                System.out.println("奖项类别ArrayList = " + typeList);
                return "专利质量评价材料中数据对比说明表中指标数据请勿重复!!!";
            }
        }

        //专利获奖情况
        String patentAwardSituation = (String) formData.get("patentAwardSituation");

        Map<String, Object>  map = JSON.parseObject(patentAwardSituation, Map.class);
        List<Map> values =(List) map.get("datas");
        HashSet<String> patentAwardSituationSet = new HashSet<String>();
        for (Map value : values) {
            String fileLinKId = value.get("fileLinKId").toString();
            String awardName = value.get("awardName").toString();
            patentAwardSituationSet.add(awardName);
            List<Attach> attachByProcessInfo = awardFileService.getAttachByProcessInfo(fileLinKId);
            if (attachByProcessInfo.size()==0){
                return "专利获奖情况表请上传相关获奖证书附件!!!";
            }
        }
        if (values.size()!=patentAwardSituationSet.size()){
            return "专利获奖情况表中奖项名称请勿重复!!";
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


        String dataCompare = (String) formData.get("dataCompare");
        String dataCompareComponent = (String) formData.get("dataCompareComponent");

        if ("不完全一致".equals(dataCompare)){
            Map<String, Object>  mapNew = JSON.parseObject(dataCompareComponent, Map.class);
            List<Map> values1 =(List) mapNew.get("datas");
            List typeList = new ArrayList();
            for (Map value : values1) {
                String indexData = (String) value.get("indexData");
                typeList.add(indexData);
            }
            Set<Integer> typeHashList = new HashSet(typeList);
            if (typeList.size() != typeHashList.size()){
                //说明奖项类别有重复的
                System.out.println("奖项类别ArrayList = " + typeList);
                return "技术先进性评价材料中数据对比说明表中指标数据请勿重复!!";
            }
        }

        //专利成熟度证明附件
        List<ProcessAttach> patentMaturityProve = awardFileService.getAttachByProcess(pi.getId().toString(), "patentMaturityProve");
        if (patentMaturityProve.size()==0){
            return "请上传附件:专利成熟度证明!!!";
        }

        //总部部门、直属单位申报的专利应用范围清单
        String zbListRange = (String) formData.get("zbListRange");
        if (zbListRange!=null){
            Map<String, Object>  zbListRangeMap = JSON.parseObject(zbListRange, Map.class);
            List<Map> zbListRangeValues =(List) zbListRangeMap.get("datas");
            HashSet<String> zbListRangeSet = new HashSet<String>();
            if (zbListRangeValues.size()>0){
                for (Map value : zbListRangeValues) {
                    String applicationUnit = value.get("applicationUnit").toString();
                    zbListRangeSet.add(applicationUnit);
                }
                if (zbListRangeValues.size()!=zbListRangeSet.size()){
                    return "应用范围中总部级应用单位请勿重复!!";
                }
            }
        }


        //省分公司申报的专利应用范围清单（省内地市分公司应用情况）
        String provinceListRange = (String) formData.get("provinceListRange");
        if (provinceListRange!=null){
            Map<String, Object>  provinceListRangeMap = JSON.parseObject(provinceListRange, Map.class);
            List<Map> provinceListRangeValues =(List) provinceListRangeMap.get("datas");
            HashSet<String> provinceListRangeSet = new HashSet<String>();
            if (provinceListRangeValues.size()>0){
                for (Map value : provinceListRangeValues) {
                    String applicationUnit = value.get("applicationUnit").toString();
                    provinceListRangeSet.add(applicationUnit);
                }
                if (provinceListRangeValues.size()!=provinceListRangeSet.size()){
                    return "应用范围中地市级应用单位请勿重复!!";
                }
            }
        }


        //省分公司申报的专利应用范围清单（全国省级分公司应用情况）
        String provinceNational = (String) formData.get("provinceNational");
        if (provinceNational!=null){
            Map<String, Object>  provinceNationalMap = JSON.parseObject(provinceNational, Map.class);
            List<Map> provinceNationalValues =(List) provinceNationalMap.get("datas");
            HashSet<String> provinceNationalSet = new HashSet<String>();
            if (provinceNationalValues.size()>0){
                for (Map value : provinceNationalValues) {
                    String applicationUnit = value.get("applicationUnit").toString();
                    provinceNationalSet.add(applicationUnit);
                }
                if (provinceNationalValues.size()!=provinceNationalSet.size()){
                    return "应用范围中省分级应用单位请勿重复!!";
                }
            }
        }



        //对外转化取得的经济收益一览表
        String outBenefitsList = (String) formData.get("outBenefitsList");
        Map<String, Object>  outBenefitsListMap = JSON.parseObject(outBenefitsList, Map.class);
        List<Map> outBenefitsListValues =(List) outBenefitsListMap.get("datas");
        HashSet<String> outBenefitsListSet = new HashSet<String>();
        if (outBenefitsListValues.size()>0){
            for (Map value : outBenefitsListValues) {
                String contractNumber = value.get("contractNumber").toString();
                outBenefitsListSet.add(contractNumber);
            }
            if (outBenefitsListValues.size()!=outBenefitsListSet.size()){
                return "对外转化取得的经济收益一览表中合同编号请勿重复!!";
            }
        }

        //专利发明人名单
        String patentInventor = (String) formData.get("patentInventor");
        Map<String, Object>  patentInventorMap = JSON.parseObject(patentInventor, Map.class);
        List<Map> patentInventorValues =(List) patentInventorMap.get("datas");
        HashSet<String> patentInventorSet = new HashSet<String>();
        if (patentInventorValues.size()>0){
            for (Map value : patentInventorValues) {
                String staffAccount = value.get("staffAccount").toString();
                patentInventorSet.add(staffAccount);
            }
            if (patentInventorValues.size()!=patentInventorSet.size()){
                return "专利发明人名单中人员请勿重复!!";
            }
        }


        //专利授权证书
        List<ProcessAttach> patentCertificate = awardFileService.getAttachByProcess(pi.getId().toString(), "patentCertificate");
        if (patentCertificate.size()==0){
            return "请上传附件:专利授权证书!!!";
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
