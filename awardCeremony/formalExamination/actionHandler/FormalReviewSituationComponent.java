package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.TaskCheckTableService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 形式审查情况-组件表
 *
 * @author lsl
 */

public class FormalReviewSituationComponent implements UserDefinedFieldAction {

    private final FormalCollectService formalCollectService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormalCollectService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();
        String processName = processInfo.getPdName();
        List<FormalReviewSituation> list = formalCollectService.getDataFormalReviewSituation(processId);
        ArrayList<Map<String, Object>> List = new ArrayList<Map<String, Object>>();

        if (list == null || list.size() == 0) {
            if ("优秀专利奖形式审查流程".equals(processName)) {

                Map<String, Object> map0 = new HashMap<String, Object>();
                map0.put("orderNumber", "0");
                map0.put("formalModuleName", "资格审查情况");
                map0.put("autidResult", "通过");
                map0.put("type", "titleExamination");
                map0.put("flowName", processName);
                map0.put("processId", processId);
                map0.put("id", "");
                List.add(map0);

                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("orderNumber", "1");
                map1.put("formalModuleName", "优秀专利奖申报项目基本信息");
                map1.put("autidResult", "通过");
                map1.put("type", "baseMessageTable");
                map1.put("flowName", processName);
                map1.put("processId", processId);
                map1.put("id", "");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("orderNumber", "2");
                map2.put("formalModuleName", "专利质量评价材料-权利要求");
                map2.put("autidResult", "通过");
                map2.put("type", "powerFormalTable");
                map2.put("flowName", processName);
                map2.put("processId", processId);
                map2.put("id", "");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("orderNumber", "3");
                map3.put("formalModuleName", "专利质量评价材料-专利稳定性");
                map3.put("autidResult", "通过");
                map3.put("type", "patentStabilityTable");
                map3.put("flowName", processName);
                map3.put("processId", processId);
                map3.put("id", "");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("orderNumber", "4");
                map4.put("formalModuleName", "专利质量评价材料-专利维持年限");
                map4.put("autidResult", "通过");
                map4.put("type", "patentMaintenPeriodTable");
                map4.put("flowName", processName);
                map4.put("processId", processId);
                map4.put("id", "");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("orderNumber", "5");
                map5.put("formalModuleName", "专利质量评价材料-相似专利");
                map5.put("autidResult", "通过");
                map5.put("type", "similarPatentsTable");
                map5.put("flowName", processName);
                map5.put("processId", processId);
                map5.put("id", "");
                List.add(map5);

                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("orderNumber", "6");
                map6.put("formalModuleName", "专利质量评价材料-专利所有权属性");
                map6.put("autidResult", "通过");
                map6.put("type", "patentAttributeTable");
                map6.put("flowName", processName);
                map6.put("id", "");
                map6.put("processId", processId);
                List.add(map6);
                //专利质量评价材料-数据对比
                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("orderNumber", "7");
                map7.put("formalModuleName", "专利质量评价材料-数据对比");
                map7.put("autidResult", "通过");
                map7.put("type", "dataComparisonTable");
                map7.put("flowName", processName);
                map7.put("id", "");
                map7.put("processId", processId);
                List.add(map7);
                //专利质量评价材料-专利获奖情况
                Map<String, Object> map8 = new HashMap<String, Object>();
                map8.put("orderNumber", "8");
                map8.put("formalModuleName", "专利质量评价材料-专利获奖情况");
                map8.put("autidResult", "通过");
                map8.put("type", "patentAwardSituationTable");
                map8.put("flowName", processName);
                map8.put("id", "");
                map8.put("processId", processId);
                List.add(map8);
                //专利质量评价材料-自主性
                Map<String, Object> map81 = new HashMap<String, Object>();
                map81.put("orderNumber", "9");
                map81.put("formalModuleName", "专利质量评价材料-自主性");
                map81.put("autidResult", "通过");
                map81.put("type", "autonomyTable");
                map81.put("flowName", processName);
                map81.put("id", "");
                map81.put("processId", processId);
                List.add(map81);
                //技术先进性评价材料-战新专利
                Map<String, Object> map9 = new HashMap<String, Object>();
                map9.put("orderNumber", "10");
                map9.put("formalModuleName", "技术先进性评价材料-战新专利");
                map9.put("autidResult", "通过");
                map9.put("type", "fightPatentTable");
                map9.put("flowName", processName);
                map9.put("id", "");
                map9.put("processId", processId);
                List.add(map9);
                //技术先进性评价材料-被引用情况
                Map<String, Object> map10 = new HashMap<String, Object>();
                map10.put("orderNumber", "11");
                map10.put("formalModuleName", "技术先进性评价材料-被引用情况");
                map10.put("autidResult", "通过");
                map10.put("type", "referenceSituationTable");
                map10.put("flowName", processName);
                map10.put("id", "");
                map10.put("processId", processId);
                List.add(map10);
                //技术先进性评价材料-专利宽度
                Map<String, Object> map11 = new HashMap<String, Object>();
                map11.put("orderNumber", "12");
                map11.put("formalModuleName", "技术先进性评价材料-专利宽度");
                map11.put("autidResult", "通过");
                map11.put("type", "patentWidthTable");
                map11.put("flowName", processName);
                map11.put("id", "");
                map11.put("processId", processId);
                List.add(map11);
                //技术先进性评价材料-数据对比
                Map<String, Object> map12 = new HashMap<String, Object>();
                map12.put("orderNumber", "13");
                map12.put("formalModuleName", "技术先进性评价材料-数据对比");
                map12.put("autidResult", "通过");
                map12.put("type", "dataCompareTable");
                map12.put("flowName", processName);
                map12.put("id", "");
                map12.put("processId", processId);
                List.add(map12);
                //技术先进性评价材料-标准必要专利
                Map<String, Object> map13 = new HashMap<String, Object>();
                map13.put("orderNumber", "14");
                map13.put("formalModuleName", "技术先进性评价材料-标准必要专利");
                map13.put("autidResult", "通过");
                map13.put("type", "patentProveTable");
                map13.put("flowName", processName);
                map13.put("id", "");
                map13.put("processId", processId);
                List.add(map13);
                //技术先进性评价材料-专利技术水平
                Map<String, Object> map14 = new HashMap<String, Object>();
                map14.put("orderNumber", "15");
                map14.put("formalModuleName", "技术先进性评价材料-专利技术水平");
                map14.put("autidResult", "通过");
                map14.put("type", "patentLevelTable");
                map14.put("flowName", processName);
                map14.put("id", "");
                map14.put("processId", processId);
                List.add(map14);
                //技术先进性评价材料-专利实用性
                Map<String, Object> map15 = new HashMap<String, Object>();
                map15.put("orderNumber", "16");
                map15.put("formalModuleName", "技术先进性评价材料-专利实用性");
                map15.put("autidResult", "通过");
                map15.put("type", "patentPracticalityTable");
                map15.put("flowName", processName);
                map15.put("id", "");
                map15.put("processId", processId);
                List.add(map15);
                //技术先进性评价材料-专利原创性
                Map<String, Object> map16 = new HashMap<String, Object>();
                map16.put("orderNumber", "17");
                map16.put("formalModuleName", "技术先进性评价材料-专利原创性");
                map16.put("autidResult", "通过");
                map16.put("type", "patentOriginalityTable");
                map16.put("flowName", processName);
                map16.put("id", "");
                map16.put("processId", processId);
                List.add(map16);
                //技术先进性评价材料-专利成熟度
                Map<String, Object> map17 = new HashMap<String, Object>();
                map17.put("orderNumber", "18");
                map17.put("formalModuleName", "技术先进性评价材料-专利成熟度");
                map17.put("autidResult", "通过");
                map17.put("type", "patentMaturityTable");
                map17.put("flowName", processName);
                map17.put("id", "");
                map17.put("processId", processId);
                List.add(map17);
                //专利运用情况评价材料-应用范围
                Map<String, Object> map18 = new HashMap<String, Object>();
                map18.put("orderNumber", "19");
                map18.put("formalModuleName", "专利运用情况评价材料-应用范围");
                map18.put("autidResult", "通过");
                map18.put("type", "applyRangeTable");
                map18.put("flowName", processName);
                map18.put("id", "");
                map18.put("processId", processId);
                List.add(map18);
                //专利运用情况评价材料-对内应用取得的经济收益
                Map<String, Object> map19 = new HashMap<String, Object>();
                map19.put("orderNumber", "20");
                map19.put("formalModuleName", "专利运用情况评价材料-对内应用取得的经济收益");
                map19.put("autidResult", "通过");
                map19.put("type", "economicBenefitsTable");
                map19.put("flowName", processName);
                map19.put("id", "");
                map19.put("processId", processId);
                List.add(map19);
                //专利运用情况评价材料-对外转化取得的经济收益
                Map<String, Object> map20 = new HashMap<String, Object>();
                map20.put("orderNumber", "21");
                map20.put("formalModuleName", "专利运用情况评价材料-对外转化取得的经济收益");
                map20.put("autidResult", "通过");
                map20.put("type", "externalConversionTable");
                map20.put("flowName", processName);
                map20.put("processId", processId);
                map20.put("id", "");
                List.add(map20);
                //专利运用情况评价材料-市场前景
                Map<String, Object> map21 = new HashMap<String, Object>();
                map21.put("orderNumber", "22");
                map21.put("formalModuleName", "专利运用情况评价材料-市场前景");
                map21.put("autidResult", "通过");
                map21.put("type", "marketProspectTable");
                map21.put("flowName", processName);
                map21.put("processId", processId);
                map21.put("id", "");
                List.add(map21);
                //社会效益评价材料
                Map<String, Object> map22 = new HashMap<String, Object>();
                map22.put("orderNumber", "23");
                map22.put("formalModuleName", "社会效益评价材料");
                map22.put("autidResult", "通过");
                map22.put("type", "societyTable");
                map22.put("flowName", processName);
                map22.put("processId", processId);
                map22.put("id", "");
                List.add(map22);
                //专利发明人名单
                Map<String, Object> map23 = new HashMap<String, Object>();
                map23.put("orderNumber", "24");
                map23.put("formalModuleName", "专利发明人名单");
                map23.put("autidResult", "通过");
                map23.put("type", "patentInventorTable");
                map23.put("flowName", processName);
                map23.put("processId", processId);
                List.add(map23);
                //附件信息
                Map<String, Object> map24 = new HashMap<String, Object>();
                map24.put("orderNumber", "25");
                map24.put("formalModuleName", "附件信息");
                map24.put("autidResult", "通过");
                map24.put("type", "fileMessageTable");
                map24.put("flowName", processName);
                map24.put("processId", processId);
                map24.put("id", "");
                List.add(map24);

                Map<String, Object> map25 = new HashMap<String, Object>();
                map25.put("orderNumber", "26");
                map25.put("formalModuleName", "申报单位审核记录表");
                map25.put("autidResult", "通过");
                map25.put("type", "auditFormalTable");
                map25.put("flowName", processName);
                map25.put("processId", processId);
                map25.put("id", "");
                List.add(map25);
                result.put("values", List);
            }
            if ("科学技术进步奖形式审查流程".equals(processName)) {
                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("orderNumber", "1");
                map1.put("formalModuleName", "资格审查情况");
                map1.put("autidResult", "通过");
                map1.put("type", "titleExamination");
                map1.put("flowName", processName);
                map1.put("processId", processId);
                map1.put("id", "");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("orderNumber", "2");
                map2.put("formalModuleName", "科学技术进步奖申报项目基本信息");
                map2.put("autidResult", "通过");
                map2.put("type", "baseMessageTable");
                map2.put("flowName", processName);
                map2.put("processId", processId);
                map2.put("id", "");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("orderNumber", "3");
                map3.put("formalModuleName", "项目完成人");
                map3.put("autidResult", "通过");
                map3.put("type", "projectFinishPeopleTable");
                map3.put("flowName", processName);
                map3.put("processId", processId);
                map3.put("id", "");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("orderNumber", "4");
                map4.put("formalModuleName", "技术价值评价材料-技术创新度");
                map4.put("autidResult", "通过");
                map4.put("type", "techInnovateTable");
                map4.put("flowName", processName);
                map4.put("processId", processId);
                map4.put("id", "");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("orderNumber", "5");
                map5.put("formalModuleName", "技术价值评价材料-技术先进度");
                map5.put("autidResult", "通过");
                map5.put("type", "techAdvancedTable");
                map5.put("flowName", processName);
                map5.put("processId", processId);
                map5.put("id", "");
                List.add(map5);

                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("orderNumber", "6");
                map6.put("formalModuleName", "技术价值评价材料-实用性");
                map6.put("autidResult", "通过");
                map6.put("type", "usabilityTable");
                map6.put("flowName", processName);
                map6.put("id", "");
                map6.put("processId", processId);
                List.add(map6);

                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("orderNumber", "7");
                map7.put("formalModuleName", "技术价值评价材料-自主性");
                map7.put("autidResult", "通过");
                map7.put("type", "autonomyTable");
                map7.put("flowName", processName);
                map7.put("id", "");
                map7.put("processId", processId);
                List.add(map7);

                Map<String, Object> map8 = new HashMap<String, Object>();
                map8.put("orderNumber", "8");
                map8.put("formalModuleName", "技术价值评价材料-成果产出");
                map8.put("autidResult", "通过");
                map8.put("type", "OutcomeOutputTable");
                map8.put("flowName", processName);
                map8.put("id", "");
                map8.put("processId", processId);
                List.add(map8);

                Map<String, Object> map9 = new HashMap<String, Object>();
                map9.put("orderNumber", "9");
                map9.put("formalModuleName", "技术价值评价材料-技术成熟度");
                map9.put("autidResult", "通过");
                map9.put("type", "techMaturityTable");
                map9.put("flowName", processName);
                map9.put("id", "");
                map9.put("processId", processId);
                List.add(map9);

                Map<String, Object> map10 = new HashMap<String, Object>();
                map10.put("orderNumber", "10");
                map10.put("formalModuleName", "技术价值评价材料-科技奖项");
                map10.put("autidResult", "通过");
                map10.put("type", "scienceAwardTable");
                map10.put("flowName", processName);
                map10.put("id", "");
                map10.put("processId", processId);
                List.add(map10);

                Map<String, Object> map11 = new HashMap<String, Object>();
                map11.put("orderNumber", "11");
                map11.put("formalModuleName", "经济价值评价材料-成果推广率");
                map11.put("autidResult", "通过");
                map11.put("type", "achievementPromotionTable");
                map11.put("flowName", processName);
                map11.put("id", "");
                map11.put("processId", processId);
                List.add(map11);

                Map<String, Object> map12 = new HashMap<String, Object>();
                map12.put("orderNumber", "12");
                map12.put("formalModuleName", "经济价值评价材料-应用范围");
                map12.put("autidResult", "通过");
                map12.put("type", "appliedRangeTable");
                map12.put("flowName", processName);
                map12.put("id", "");
                map12.put("processId", processId);
                List.add(map12);

                Map<String, Object> map13 = new HashMap<String, Object>();
                map13.put("orderNumber", "13");
                map13.put("formalModuleName", "经济价值评价材料-收益投入比率");
                map13.put("autidResult", "通过");
                map13.put("type", "IncomeInputRateTable");
                map13.put("flowName", processName);
                map13.put("id", "");
                map13.put("processId", processId);
                List.add(map13);

                Map<String, Object> map14 = new HashMap<String, Object>();
                map14.put("orderNumber", "14");
                map14.put("formalModuleName", "经济价值评价材料-成果转化取得的经济收益");
                map14.put("autidResult", "通过");
                map14.put("type", "achieveTurnCostTable");
                map14.put("flowName", processName);
                map14.put("id", "");
                map14.put("processId", processId);
                List.add(map14);

                Map<String, Object> map15 = new HashMap<String, Object>();
                map15.put("orderNumber", "15");
                map15.put("formalModuleName", "经济价值评价材料-市场前景");
                map15.put("autidResult", "通过");
                map15.put("type", "marketProspectTable");
                map15.put("flowName", processName);
                map15.put("id", "");
                map15.put("processId", processId);
                List.add(map15);

                Map<String, Object> map16 = new HashMap<String, Object>();
                map16.put("orderNumber", "16");
                map16.put("formalModuleName", "社会价值评价材料");
                map16.put("autidResult", "通过");
                map16.put("type", "societyValueTable");
                map16.put("flowName", processName);
                map16.put("id", "");
                map16.put("processId", processId);
                List.add(map16);

                Map<String, Object> map17 = new HashMap<String, Object>();
                map17.put("orderNumber", "17");
                map17.put("formalModuleName", "战略价值评价材料");
                map17.put("autidResult", "通过");
                map17.put("type", "priseStrategyTable");
                map17.put("flowName", processName);
                map17.put("id", "");
                map17.put("processId", processId);
                List.add(map17);

                Map<String, Object> map18 = new HashMap<String, Object>();
                map18.put("orderNumber", "18");
                map18.put("formalModuleName", "附件信息");
                map18.put("autidResult", "通过");
                map18.put("type", "fileMessageSTable");
                map18.put("flowName", processName);
                map18.put("id", "");
                map18.put("processId", processId);
                List.add(map18);

                Map<String, Object> map19 = new HashMap<String, Object>();
                map19.put("orderNumber", "19");
                map19.put("formalModuleName", "申报单位审核记录表");
                map19.put("autidResult", "通过");
                map19.put("type", "unitFormalTable");
                map19.put("flowName", processName);
                map19.put("id", "");
                map19.put("processId", processId);
                List.add(map19);


                result.put("values", List);
            }
            if ("创新组织奖形式审查流程".equals(processName)) {
                Map<String, Object> map1 = new HashMap<String, Object>();
                map1.put("orderNumber", "1");
                map1.put("formalModuleName", "资格审查情况");
                map1.put("autidResult", "通过");
                map1.put("type", "titleExamination");
                map1.put("flowName", processName);
                map1.put("processId", processId);
                map1.put("id", "");
                List.add(map1);
                Map<String, Object> map2 = new HashMap<String, Object>();
                map2.put("orderNumber", "2");
                map2.put("formalModuleName", "创新组织奖申报项目基本信息");
                map2.put("autidResult", "通过");
                map2.put("type", "innovateBaseMessageTable");
                map2.put("flowName", processName);
                map2.put("processId", processId);
                map2.put("id", "");
                List.add(map2);
                Map<String, Object> map3 = new HashMap<String, Object>();
                map3.put("orderNumber", "3");
                map3.put("formalModuleName", "科技投入情况-科技创新专人专岗设置情况");
                map3.put("autidResult", "通过");
                map3.put("type", "techInnovateSetTable");
                map3.put("flowName", processName);
                map3.put("processId", processId);
                map3.put("id", "");
                List.add(map3);
                Map<String, Object> map4 = new HashMap<String, Object>();
                map4.put("orderNumber", "4");
                map4.put("formalModuleName", "科技投入情况-省级分公司科技创新奖励激励政策出台情况");
                map4.put("autidResult", "通过");
                map4.put("type", "sfScienceInnSiTable");
                map4.put("flowName", processName);
                map4.put("processId", processId);
                map4.put("id", "");
                List.add(map4);
                Map<String, Object> map5 = new HashMap<String, Object>();
                map5.put("orderNumber", "5");
                map5.put("formalModuleName", "科技投入情况-研发投入情况");
                map5.put("autidResult", "通过");
                map5.put("type", "resInputSituTable");
                map5.put("flowName", processName);
                map5.put("processId", processId);
                map5.put("id", "");
                List.add(map5);

                Map<String, Object> map6 = new HashMap<String, Object>();
                map6.put("orderNumber", "6");
                map6.put("formalModuleName", "组织管理情况-年度研发项目信息");
                map6.put("autidResult", "通过");
                map6.put("type", "yearReProMessTable");
                map6.put("flowName", processName);
                map6.put("id", "");
                map6.put("processId", processId);
                List.add(map6);

                Map<String, Object> map7 = new HashMap<String, Object>();
                map7.put("orderNumber", "7");
                map7.put("formalModuleName", "组织管理情况-承担国家和省部级课题情况");
                map7.put("autidResult", "通过");
                map7.put("type", "unTaskSituationTable");
                map7.put("flowName", processName);
                map7.put("id", "");
                map7.put("processId", processId);
                List.add(map7);

                Map<String, Object> map8 = new HashMap<String, Object>();
                map8.put("orderNumber", "8");
                map8.put("formalModuleName", "组织管理情况-技术开发（委托）合同备案完成率");
                map8.put("autidResult", "通过");
                map8.put("type", "techContractFinshRateTable");
                map8.put("flowName", processName);
                map8.put("id", "");
                map8.put("processId", processId);
                List.add(map8);

                Map<String, Object> map9 = new HashMap<String, Object>();
                map9.put("orderNumber", "9");
                map9.put("formalModuleName", "组织管理情况-专利占比情况");
                map9.put("autidResult", "通过");
                map9.put("type", "patentShareTable");
                map9.put("flowName", processName);
                map9.put("id", "");
                map9.put("processId", processId);
                List.add(map9);

                Map<String, Object> map10 = new HashMap<String, Object>();
                map10.put("orderNumber", "10");
                map10.put("formalModuleName", "组织管理情况-国家及省部级奖项");
                map10.put("autidResult", "通过");
                map10.put("type", "countryAndProAwardTable");
                map10.put("flowName", processName);
                map10.put("id", "");
                map10.put("processId", processId);
                List.add(map10);

                Map<String, Object> map11 = new HashMap<String, Object>();
                map11.put("orderNumber", "11");
                map11.put("formalModuleName", "组织管理情况-公司奖项");
                map11.put("autidResult", "通过");
                map11.put("type", "companyAwardTable");
                map11.put("flowName", processName);
                map11.put("id", "");
                map11.put("processId", processId);
                List.add(map11);

                Map<String, Object> map12 = new HashMap<String, Object>();
                map12.put("orderNumber", "12");
                map12.put("formalModuleName", "组织管理情况-科技管理体系建设情况");
                map12.put("autidResult", "通过");
                map12.put("type", "techManagerCreateTable");
                map12.put("flowName", processName);
                map12.put("id", "");
                map12.put("processId", processId);
                List.add(map12);

                Map<String, Object> map13 = new HashMap<String, Object>();
                map13.put("orderNumber", "13");
                map13.put("formalModuleName", "组织管理情况-科技创新工作亮点");
                map13.put("autidResult", "通过");
                map13.put("type", "techWorkHighlightTable");
                map13.put("flowName", processName);
                map13.put("id", "");
                map13.put("processId", processId);
                List.add(map13);

                Map<String, Object> map14 = new HashMap<String, Object>();
                map14.put("orderNumber", "14");
                map14.put("formalModuleName", "组织管理情况-产学研合作情况");
                map14.put("autidResult", "通过");
                map14.put("type", "studyResearchSituationTable");
                map14.put("flowName", processName);
                map14.put("id", "");
                map14.put("processId", processId);
                List.add(map14);

                Map<String, Object> map15 = new HashMap<String, Object>();
                map15.put("orderNumber", "15");
                map15.put("formalModuleName", "组织管理情况-科技创新文化建设情况");
                map15.put("autidResult", "通过");
                map15.put("type", "techInnovateCultureTable");
                map15.put("flowName", processName);
                map15.put("id", "");
                map15.put("processId", processId);
                List.add(map15);

                Map<String, Object> map16 = new HashMap<String, Object>();
                map16.put("orderNumber", "16");
                map16.put("formalModuleName", "组织管理情况-科普培训情况");
                map16.put("autidResult", "通过");
                map16.put("type", "scienceTrainTable");
                map16.put("flowName", processName);
                map16.put("id", "");
                map16.put("processId", processId);
                List.add(map16);

                Map<String, Object> map17 = new HashMap<String, Object>();
                map17.put("orderNumber", "17");
                map17.put("formalModuleName", "组织管理情况-科技成果产出");
                map17.put("autidResult", "通过");
                map17.put("type", "techAchieveTable");
                map17.put("flowName", processName);
                map17.put("id", "");
                map17.put("processId", processId);
                List.add(map17);

                Map<String, Object> map18 = new HashMap<String, Object>();
                map18.put("orderNumber", "18");
                map18.put("formalModuleName", "成果推广情况-研发成果推广情况");
                map18.put("autidResult", "通过");
                map18.put("type", "reserchAchiPushTable");
                map18.put("flowName", processName);
                map18.put("id", "");
                map18.put("processId", processId);
                List.add(map18);

                Map<String, Object> map19 = new HashMap<String, Object>();
                map19.put("orderNumber", "19");
                map19.put("formalModuleName", "成果推广情况-科技成果转化区域覆盖率");
                map19.put("autidResult", "通过");
                map19.put("type", "techAchCoverRateTable");
                map19.put("flowName", processName);
                map19.put("id", "");
                map19.put("processId", processId);
                List.add(map19);


                Map<String, Object> map20 = new HashMap<String, Object>();
                map20.put("orderNumber", "20");
                map20.put("formalModuleName", "成果推广情况-成果转化取得的经济收益");
                map20.put("autidResult", "通过");
                map20.put("type", "achieveTurnCostTable");
                map20.put("flowName", processName);
                map20.put("id", "");
                map20.put("processId", processId);
                List.add(map20);

                Map<String, Object> map21 = new HashMap<String, Object>();
                map21.put("orderNumber", "21");
                map21.put("formalModuleName", "人才培养情况");
                map21.put("autidResult", "通过");
                map21.put("type", "reserManRateTable");
                map21.put("flowName", processName);
                map21.put("id", "");
                map21.put("processId", processId);
                List.add(map21);

                Map<String, Object> map22 = new HashMap<String, Object>();
                map22.put("orderNumber", "22");
                map22.put("formalModuleName", "附件信息");
                map22.put("autidResult", "通过");
                map22.put("type", "fileMessageTable");
                map22.put("flowName", processName);
                map22.put("id", "");
                map22.put("processId", processId);
                List.add(map22);

                Map<String, Object> map23 = new HashMap<String, Object>();
                map23.put("orderNumber", "23");
                map23.put("formalModuleName", "申报单位审核记录表");
                map23.put("autidResult", "通过");
                map23.put("type", "auditFormalTable");
                map23.put("flowName", processName);
                map23.put("id", "");
                map23.put("processId", processId);
                List.add(map23);


                result.put("values", List);
            }
        } else {
            ArrayList<Map<String, Object>> ViewList = new ArrayList<Map<String, Object>>();
            for (FormalReviewSituation formalReviewSituation : list) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("type", formalReviewSituation.getType());
                map.put("id", formalReviewSituation.getId());
                map.put("processId", formalReviewSituation.getProcessId());
                map.put("flowName", formalReviewSituation.getFlowName());
                map.put("orderNumber", formalReviewSituation.getOrderNumber());
                map.put("autidResult", StringUtils.isNotEmpty(formalReviewSituation.getAutidResult()) ? formalReviewSituation.getAutidResult() : "");
                map.put("formalModuleName", StringUtils.isNotEmpty(formalReviewSituation.getFormalModuleName()) ? formalReviewSituation.getFormalModuleName() : "");
                ViewList.add(map);
            }
            result.put("values", ViewList);
        }
        return result;
    }

    @Override
    public Object saveValue(ProcessInfo processInfo, String fieldName, Object value) {
        String taskName = processInfo.getTaskName();
        if (value == null) {
            return "value is null";
        }

        JSONObject json = JSONObject.fromObject(value);
        JSONArray array = json.getJSONArray("values");
        formalCollectService.saveFormalReviewSituation(processInfo, array);
        return "1";

    }
}
