package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.actionHandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 形式审查表-组件表
 *
 * @author lsl
 */

public class EligibilityReviewSituationComponent implements UserDefinedFieldAction {

    private final FormalCollectService formalCollectService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormalCollectService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {

        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();
        String processName = processInfo.getPdName();
        List<EligibilityReviewSituation> list = formalCollectService.getDataEligibilityReviewSituation(processId,fieldName);
        ArrayList<Map<String, Object>> List = new ArrayList<Map<String, Object>>();
        String titleName = "";
        if (list == null || list.size() == 0) {
            if ("优秀专利奖形式审查流程".equals(processName)) {
                if ("titleExamination".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "未曾获得过公司优秀专利奖");
                    map1.put("autidResult", "是");
                    map1.put("type", "titleExamination");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "资格审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "其他条件(在申报截止日前不存在法律纠纷、处于无效宣告请求程序中、未缴年费或滞纳金等情况)");
                    map2.put("autidResult", "是");
                    map2.put("type", "titleExamination");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "资格审查表");
                    List.add(map2);
                    result.put("values", List);
                }
                if ("baseMessageTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报专利基本信息是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "baseMessageTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "基本信息形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报专利基本信息是否准确(专利基本信息与《附件11：总部已获授权专利清单》是否一致)");
                    map2.put("autidResult", "是");
                    map2.put("type", "baseMessageTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "基本信息形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("powerFormalTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "权利要求数量是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "powerFormalTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "权利要求形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("patentStabilityTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "专利稳定性相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentStabilityTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利稳定性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "已胜诉的专利（如有）是否提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentStabilityTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利稳定性形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentMaintenPeriodTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "专利维持年限是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentMaintenPeriodTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利维持年限形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("similarPatentsTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "相似专利数量是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "similarPatentsTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "相似专利形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("patentAttributeTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "专利所有权属性是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentAttributeTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利所有权属性形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }
                if ("dataComparisonTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "数据比对相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "dataComparisonTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "数据对比形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "与《附件11： 授权发明专利清单》数据不一致的指标是否提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", "dataComparisonTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "数据对比形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }
                if ("companyAwardTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "数据比对相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "companyAwardTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "数据对比形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "与《附件11： 授权发明专利清单》数据不一致的指标是否提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", "companyAwardTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "数据对比形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentAwardSituationTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "填报奖项是否属于专利奖（审查结果为为否时，请清除相关获奖情况信息）");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentAwardSituationTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利获奖情况形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "填报奖项是否已提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentAwardSituationTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利获奖情况形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("fightPatentTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "战新专利相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "fightPatentTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "战新专利形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }
                if ("referenceSituationTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "专利被引用次数是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "referenceSituationTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "被引用情况形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("patentWidthTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "IPC小类号数量是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentWidthTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利宽度形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("dataCompareTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "数据比对相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "dataCompareTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "数据比对形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "与《附件11： 授权发明专利清单》数据不一致的指标是否提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", "dataCompareTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "数据比对形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentProveTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "标准必要专利等级是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentProveTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "标准必要专利形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "是否按要求提供证明材料（如有）");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentProveTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "标准必要专利形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "标准必要专利证明（如有）是否提供标准的全文电子文档");
                    map3.put("autidResult", "是");
                    map3.put("type", "patentProveTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "标准必要专利形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("patentLevelTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "技术水平等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentLevelTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利技术水平形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "专利技术水平等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentLevelTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利技术水平形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentPracticalityTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "实用性等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentPracticalityTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利实用性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "专利技术实用性等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentPracticalityTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利实用性形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentOriginalityTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "原创性等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentOriginalityTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利原创性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "专利技术原创性等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentOriginalityTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利原创性形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("patentMaturityTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "成熟度阶段等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentMaturityTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利成熟度形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实专利与《附件12：科技成果推广状态清单的对应关系》，枚举值应为：清单内、清单外");
                    map2.put("autidResult", "是");
                    map2.put("type", "patentMaturityTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利成熟度形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "清单外专利（如有）是否提供证明材料");
                    map3.put("autidResult", "是");
                    map3.put("type", "patentMaturityTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "专利成熟度形式审查表");
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "清单外专利成熟度证明（如有）已提供专利成熟度证明是否符合支撑材料要求");
                    map4.put("autidResult", "是");
                    map4.put("type", "patentMaturityTable");
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", "专利成熟度形式审查表");
                    List.add(map4);
                    result.put("values", List);
                }

                if ("applyRangeTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "应用范围相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "applyRangeTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "应用范围形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实“应用单位”一栏是否按要求填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "applyRangeTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "应用范围形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "应用推广的省级/省内地市分公司数量与应用范围清单是否一致");
                    map3.put("autidResult", "是");
                    map3.put("type", "applyRangeTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "应用范围形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("economicBenefitsTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "对内应用的经济收益相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "economicBenefitsTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "对内应用取得的经济收益形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }


                if ("externalConversionTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "对外转化取得的经济收益相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "externalConversionTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "对外转化取得的经济收益形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "对外转化取得的经济收益证明（如有）是否提供与该专利强相关的对外转化合同关键页（包括合同内容、金额等）");
                    map2.put("autidResult", "是");
                    map2.put("type", "externalConversionTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "对外转化取得的经济收益形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("marketProspectTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "市场前景相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "marketProspectTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "市场前景形式审查表");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("societyTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "政策适应性相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "societyTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "社会效益形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "产业促进相关内容是否填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "societyTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "社会效益形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "安全支撑相关内容是否填写");
                    map3.put("autidResult", "是");
                    map3.put("type", "societyTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "社会效益形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("patentInventorTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "专利发明人员名单（专利发明人员名单是否全部在本专利授权证书所列明的发明人员范围内）");
                    map1.put("autidResult", "是");
                    map1.put("type", "patentInventorTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "专利发明人名单形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "专利发明人员名单（专利发明人员名单中是否有上年以来因承担安全事故责任被处罚通报的人员）");
                    map2.put("autidResult", "否");
                    map2.put("type", "patentInventorTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "专利发明人名单形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "专利发明人员名单（专利发明人员名单中是否有当年受组织处理的员工【《中国铁塔股份有限公司员工违纪违规处罚办法》（中国铁塔〔2019〕170号）】）");
                    map3.put("autidResult", "否");
                    map3.put("type", "patentInventorTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "专利发明人名单形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("fileMessageTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位声明形式审查申报单位主要负责人是否签字");
                    map1.put("autidResult", "是");
                    map1.put("type", "fileMessageTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "相关附件形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报单位声明形式审查申报单位是否加盖单位公章");
                    map2.put("autidResult", "是");
                    map2.put("type", "fileMessageTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "相关附件形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "申报单位签章申报单位负责人是否签字");
                    map3.put("autidResult", "是");
                    map3.put("type", "fileMessageTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "相关附件形式审查表");
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "申报单位签章申报单位是否加盖单位公章");
                    map4.put("autidResult", "是");
                    map4.put("type", "fileMessageTable");
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", "相关附件形式审查表");
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "完成人声明是否签字");
                    map5.put("autidResult", "是");
                    map5.put("type", "fileMessageTable");
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", "相关附件形式审查表");
                    List.add(map5);
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("orderNumber", "6");
                    map6.put("contentType", "申报单位声明是否填写");
                    map6.put("autidResult", "是");
                    map6.put("type", "fileMessageTable");
                    map6.put("autidExplain", "");
                    map6.put("flowName", processName);
                    map6.put("processId", processId);
                    map6.put("id", "");
                    map6.put("title", "相关附件形式审查表");
                    List.add(map6);
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("orderNumber", "7");
                    map7.put("contentType", "第一完成人声明是否填写");
                    map7.put("autidResult", "是");
                    map7.put("type", "fileMessageTable");
                    map7.put("autidExplain", "");
                    map7.put("flowName", processName);
                    map7.put("processId", processId);
                    map7.put("id", "");
                    map7.put("title", "相关附件形式审查表");
                    List.add(map7);
                    Map<String, Object> map8 = new HashMap<String, Object>();
                    map8.put("orderNumber", "8");
                    map8.put("contentType", "知情同意书" +
                            "(结项评审书或立项计划书中列明的研发人员，不作为本次报奖项目完成人的，是否全部签署知情同意书)");
                    map8.put("autidResult", "是");
                    map8.put("type", "fileMessageTable");
                    map8.put("autidExplain", "");
                    map8.put("flowName", processName);
                    map8.put("processId", processId);
                    map8.put("id", "");
                    map8.put("title", "相关附件形式审查表");
                    List.add(map8);
                    result.put("values", List);
                }

                if ("auditFormalTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位审核记录是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "auditFormalTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "申报单位审核记录形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报单位负责人是否签字");
                    map2.put("autidResult", "是");
                    map2.put("type", "auditFormalTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "申报单位审核记录形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "申报单位是否加盖单位公章");
                    map3.put("autidResult", "是");
                    map3.put("type", "auditFormalTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "申报单位审核记录形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }
                if ("autonomyTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "自主性相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "自主性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "研发项目立项签报或总经理办公会审批文件是否以支撑材料形式提供");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "自主性形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "表单数据与证明材料数据是否一致");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "自主性形式审查表");
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "是否提供自主性证明");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", "自主性形式审查表");
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "已提供自主性证明是否符合支撑材料要求");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", "自主性形式审查表");
                    List.add(map5);
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("orderNumber", "6");
                    map6.put("contentType", "立项材料：是否提供立项审批文件（签报或总经理办公会会议纪要）和研发项目计划书");
                    map6.put("autidResult", "是");
                    map6.put("type", fieldName);
                    map6.put("autidExplain", "");
                    map6.put("flowName", processName);
                    map6.put("processId", processId);
                    map6.put("id", "");
                    map6.put("title", "自主性形式审查表");
                    List.add(map6);
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("orderNumber", "7");
                    map7.put("contentType", "结项材料：是否提供结项评审书以及项目有关技术文件、资料");
                    map7.put("autidResult", "是");
                    map7.put("type", fieldName);
                    map7.put("autidExplain", "");
                    map7.put("flowName", processName);
                    map7.put("processId", processId);
                    map7.put("id", "");
                    map7.put("title", "自主性形式审查表");
                    List.add(map7);
                    result.put("values", List);
                }

            }

            if ("科学技术进步奖形式审查流程".equals(processName)) {
                if ("titleExamination".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "纳入公司年度研发计划且正式立项（申报项目对应的研发项目中至少有一个研发项目纳入公司年度研发计划且正式立项）");
                    map1.put("autidResult", "是");
                    map1.put("type", "titleExamination");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "资格审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "成果应用时间在一年以上（纳入公司年度研发计划且正式立项研发项目结项日期全部在评奖通知中确定的时间及以前）");
                    map2.put("autidResult", "是");
                    map2.put("type", "titleExamination");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "资格审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "未曾获得过公司科学技术进步奖（申报项目对应的研发项目全部未曾获得过公司科学技术进步奖）");
                    map3.put("autidResult", "是");
                    map3.put("type", "titleExamination");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "资格审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("baseMessageTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报项目基本信息是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "baseMessageTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "基本信息形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "项目申报方向是否准确");
                    map2.put("autidResult", "");
                    map2.put("type", "baseMessageTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "基本信息形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "申报项目对应的研发项目清单(与项目立项支撑材料中的项目数量及项目信息是否一致 )");
                    map3.put("autidResult", "");
                    map3.put("type", "baseMessageTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "基本信息形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("projectFinishPeopleTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "研发人员名单:研发项目完成人员名单是否全部为结项评审书或立项计划书中列明的研发人员");
                    map1.put("autidResult", "是");
                    map1.put("type", "projectFinishPeopleTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "项目完成人形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "研发人员名单:研发项目完成人员名单中是否有上年以来因承担安全事故责任被处罚通报的人员");
                    map2.put("autidResult", "否");
                    map2.put("type", "projectFinishPeopleTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "项目完成人形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "研发人员名单：研发项目完成人员名单中是否有当年受组织处理的员工【《中国铁塔股份有限公司员工违纪违规处罚办法》（中国铁塔〔2019〕170号）】");
                    map3.put("autidResult", "否");
                    map3.put("type", "projectFinishPeopleTable");
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "项目完成人形式审查表");
                    List.add(map3);
                    result.put("values", List);
                }

                if ("techInnovateTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "技术创新度等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", "techInnovateTable");
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "技术创新度形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "技术创新度等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", "techInnovateTable");
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "技术创新度形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("techAdvancedTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "技术先进度等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "技术先进度形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "技术先进度等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "技术先进度形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("usabilityTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "实用性等级是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "实用性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "实用性等级论证是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "实用性形式审查表");
                    List.add(map2);
                    result.put("values", List);
                }

                if ("autonomyTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "自主性相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "自主性形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "研发项目立项签报或总经理办公会审批文件是否以支撑材料形式提供");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "自主性形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "表单数据与证明材料数据是否一致");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "自主性形式审查表");
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "是否提供自主性证明");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", "自主性形式审查表");
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "已提供自主性证明是否符合支撑材料要求");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", "自主性形式审查表");
                    List.add(map5);
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("orderNumber", "6");
                    map6.put("contentType", "立项材料：是否提供立项审批文件（签报或总经理办公会会议纪要）和研发项目计划书");
                    map6.put("autidResult", "是");
                    map6.put("type", fieldName);
                    map6.put("autidExplain", "");
                    map6.put("flowName", processName);
                    map6.put("processId", processId);
                    map6.put("id", "");
                    map6.put("title", "自主性形式审查表");
                    List.add(map6);
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("orderNumber", "7");
                    map7.put("contentType", "结项材料：是否提供结项评审书以及项目有关技术文件、资料");
                    map7.put("autidResult", "是");
                    map7.put("type", fieldName);
                    map7.put("autidExplain", "");
                    map7.put("flowName", processName);
                    map7.put("processId", processId);
                    map7.put("id", "");
                    map7.put("title", "自主性形式审查表");
                    List.add(map7);
                    result.put("values", List);
                }

                if ("OutcomeOutputTable".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "成果产出表单是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", "成果产出形式审查表");
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实成果产出表中“清单内/外”一栏填写是否准确");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", "成果产出形式审查表");
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "清单外成果（如有）是否提供证明材料");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", "成果产出形式审查表");
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "清单外项目成果证明（如有）是否提供成果产出证明");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", "成果产出形式审查表");
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "清单外项目成果证明（如有）已提供成果产出证明是否符合支撑材料要求");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", "成果产出形式审查表");
                    List.add(map5);
                    result.put("values", List);
                }

                if ("techMaturityTable".equals(fieldName)) {
                    titleName = "技术成熟度形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "技术成熟度相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实成果与《附件12：科技成果推广状态清单的对应关系》，枚举值应为：清单内、 清单外");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "清单外成果（如有）是否提供证明材料");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "清单外项目成果证明是否提供技术成熟度证明");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", titleName);
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "清单外项目成果证明已提供技术成熟度证明是否符合支撑材料要求");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", titleName);
                    List.add(map5);
                    result.put("values", List);
                }

                if ("scienceAwardTable".equals(fieldName)) {
                    titleName = "科技奖项形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "填报奖项是否属于科学技术类奖项选择\"否\"，则请清除相关获奖情况信息");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "填报奖项是否已提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("achievementPromotionTable".equals(fieldName)) {
                    titleName = "成果推广形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "成果推广率相关数据是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实成果与《附件12：科技成果推广状态清单》的对应关系");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "清单外成果（如有）是否提供证明材料");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("appliedRangeTable".equals(fieldName)) {
                    titleName = "应用范围形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "应用范围相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实“应用单位”一栏是否按要求填写（否，应用的成果名称）");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "应用推广的省级/省内地市分公司数量与应用范围清单是否一致");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("IncomeInputRateTable".equals(fieldName)) {
                    titleName = "收益投入形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "收益投入比率相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "成果转化取得的经济收益数据与成果转化取得的经济收益评价指标是否一致");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "实际研发投入总金额与自主性评价指标数据是否一致");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("achieveTurnCostTable".equals(fieldName)) {
                    titleName = "成果转化形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "成果转化取得的经济收益相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("marketProspectTable".equals(fieldName)) {
                    titleName = "市场前景形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "市场前景相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("societyValueTable".equals(fieldName)) {
                    titleName = "社会价值形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "产业促进相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "绿色发展相关内容是否填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "安全保障相关内容是否填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("priseStrategyTable".equals(fieldName)) {
                    titleName = "战略价值形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "企业战略支撑相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "国家战略支撑相关内容是否填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("fileMessageSTable".equals(fieldName)) {
                    titleName = "相关附件形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位声明形式审查表申报单位主要负责人是否签字");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报单位声明形式审查表申报单位是否加盖单位公章");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "完成人声明是否签字");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "申报单位声明是否填写");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", titleName);
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "第一完成人声明是否填写");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", titleName);
                    List.add(map5);
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("orderNumber", "6");
                    map6.put("contentType", "知情同意书" +
                            "结项评审书或立项计划书中列明的研发人员，不作为本次报奖项目完成人的，是否全部签署知情同意书");
                    map6.put("autidResult", "是");
                    map6.put("type", fieldName);
                    map6.put("autidExplain", "");
                    map6.put("flowName", processName);
                    map6.put("processId", processId);
                    map6.put("id", "");
                    map6.put("title", titleName);
                    List.add(map6);
                    result.put("values", List);
                }

                if ("unitFormalTable".equals(fieldName)) {
                    titleName = "申报单位审核记录形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位审核记录是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }
            }

            if ("创新组织奖形式审查流程".equals(processName)) {
                if ("titleExamination".equals(fieldName)) {
                    titleName = "资格审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位是否为省级分公司");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "上年度是否承担过公司年度研发计划项目、揭榜挂帅项目、赛马项目、国家和省部级课题中的一种或多种");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("innovateBaseMessageTable".equals(fieldName)) {
                    titleName = "申报单位基本信息形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位基本信息是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("techInnovateSetTable".equals(fieldName)) {
                    titleName = "科技创新专人专岗设置情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技创新专人专岗设置情况相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("sfScienceInnSiTable".equals(fieldName)) {
                    titleName = "省级分公司科技创新奖励激励政策出台情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "省级分公司科技创新奖励激励政策出台情况是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "是否提供本单位科技创新激励政策文件");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "是否已提供科技创新奖励激励政策的政策原文");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("resInputSituTable".equals(fieldName)) {
                    titleName = "研发投入情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "年度研发投入相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实填报的所有研发项目的实际研发投入总和数据是否有新增");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "每百人研发投入相关内容是否全部填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "研发投入强度相关内容是否全部填写");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", titleName);
                    List.add(map4);
                    result.put("values", List);
                }

                if ("yearReProMessTable".equals(fieldName)) {
                    titleName = "年度研发项目信息形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "年度研发项目申报数量相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实项目类型为“年度研发项目”的数量是否有新增");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "年度研发项目评审通过率相关内容是否全部填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("orderNumber", "4");
                    map4.put("contentType", "上年审核通过的研发项目结项率相关内容是否全部填写");
                    map4.put("autidResult", "是");
                    map4.put("type", fieldName);
                    map4.put("autidExplain", "");
                    map4.put("flowName", processName);
                    map4.put("processId", processId);
                    map4.put("id", "");
                    map4.put("title", titleName);
                    List.add(map4);
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("orderNumber", "5");
                    map5.put("contentType", "揭榜挂帅及赛马项目申报数量相关内容是否全部填写");
                    map5.put("autidResult", "是");
                    map5.put("type", fieldName);
                    map5.put("autidExplain", "");
                    map5.put("flowName", processName);
                    map5.put("processId", processId);
                    map5.put("id", "");
                    map5.put("title", titleName);
                    List.add(map5);
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("orderNumber", "6");
                    map6.put("contentType", "核实与项目类型为“揭榜挂帅及赛马项目”的数量是否有新增");
                    map6.put("autidResult", "是");
                    map6.put("type", fieldName);
                    map6.put("autidExplain", "");
                    map6.put("flowName", processName);
                    map6.put("processId", processId);
                    map6.put("id", "");
                    map6.put("title", titleName);
                    List.add(map6);
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("orderNumber", "7");
                    map7.put("contentType", "是否已提供揭榜挂帅及赛马项目申报证明材料");
                    map7.put("autidResult", "是");
                    map7.put("type", fieldName);
                    map7.put("autidExplain", "");
                    map7.put("flowName", processName);
                    map7.put("processId", processId);
                    map7.put("id", "");
                    map7.put("title", titleName);
                    List.add(map7);
                    Map<String, Object> map8 = new HashMap<String, Object>();
                    map8.put("orderNumber", "8");
                    map8.put("contentType", "揭榜挂帅及赛马项目中选数量相关内容是否全部填写");
                    map8.put("autidResult", "是");
                    map8.put("type", fieldName);
                    map8.put("autidExplain", "");
                    map8.put("flowName", processName);
                    map8.put("processId", processId);
                    map8.put("id", "");
                    map8.put("title", titleName);
                    List.add(map8);
                    Map<String, Object> map9 = new HashMap<String, Object>();
                    map9.put("orderNumber", "9");
                    map9.put("contentType", "核实“中选揭榜挂帅及赛马项目”的数量是否有新增");
                    map9.put("autidResult", "是");
                    map9.put("type", fieldName);
                    map9.put("autidExplain", "");
                    map9.put("flowName", processName);
                    map9.put("processId", processId);
                    map9.put("id", "");
                    map9.put("title", titleName);
                    List.add(map9);
                    Map<String, Object> map10 = new HashMap<String, Object>();
                    map10.put("orderNumber", "10");
                    map10.put("contentType", "是否已提供年度研发项目申报书或研发计划预算明细表");
                    map10.put("autidResult", "是");
                    map10.put("type", fieldName);
                    map10.put("autidExplain", "");
                    map10.put("flowName", processName);
                    map10.put("processId", processId);
                    map10.put("id", "");
                    map10.put("title", titleName);
                    List.add(map10);
                    Map<String, Object> map11 = new HashMap<String, Object>();
                    map11.put("orderNumber", "11");
                    map11.put("contentType", "是否已提供上年度“揭榜挂帅”、“赛马”项目申报书");
                    map11.put("autidResult", "是");
                    map11.put("type", fieldName);
                    map11.put("autidExplain", "");
                    map11.put("flowName", processName);
                    map11.put("processId", processId);
                    map11.put("id", "");
                    map11.put("title", titleName);
                    List.add(map11);
                    result.put("values", List);
                }

                if ("unTaskSituationTable".equals(fieldName)) {
                    titleName = "承担国家和省部级课题情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "承担国家和省部级课题情况相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实与《附件13：XX省科技创新指标清单》中项目类型为“国家和省部级课题”的数量是否一致");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("techContractFinshRateTable".equals(fieldName)) {
                    titleName = "技术开发（委托）合同备案完成率情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "技术开发（委托）合同备案完成率相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "是否已提供技术开发（委托）合同备案证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "是否已提供委托开发合同，受托方在政府科技主管部门进行委托开发合同登记回执");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("patentShareTable".equals(fieldName)) {
                    titleName = "专利占比情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "总部申报专利占比相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申请发明专利占比相关内容是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "有效发明专利占比相关内容是否全部填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("countryAndProAwardTable".equals(fieldName)) {
                    titleName = "国家及省部级奖项情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "填报奖项是否属于国家及省部级科学技术类奖项（若专家审查结果为否时，请清除相关获奖情况信息）");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "填报奖项是否已提供证明材料");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("companyAwardTable".equals(fieldName)) {
                    titleName = "公司奖项形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "核实公司奖项填报情况是否准确（若专家审查结果为否时，请清除相关获奖情况信息）");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("techManagerCreateTable".equals(fieldName)) {
                    titleName = "科技管理体系建设情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技管理体系建设情况相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("techWorkHighlightTable".equals(fieldName)) {
                    titleName = "科技创新工作亮点形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技创新工作亮点相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("studyResearchSituationTable".equals(fieldName)) {
                    titleName = "产学研合作情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "产学研合作情况相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("techInnovateCultureTable".equals(fieldName)) {
                    titleName = "科技创新文化建设情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技创新文化建设情况相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("scienceTrainTable".equals(fieldName)) {
                    titleName = "科普培训情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科普培训情况相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("techAchieveTable".equals(fieldName)) {
                    titleName = " 科技成果产出情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技成果产出相关内容是否填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实上年各类成果产出数量与《附件12：科技成果推广状态清单》是否一致");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("reserchAchiPushTable".equals(fieldName)) {
                    titleName = "研发成果推广情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "研发成果推广数量相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实近两年的研发成果推广数量与《附件12：科技成果推广状态清单》是否一致");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "研发成果推广率相关内容是否全部填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("techAchCoverRateTable".equals(fieldName)) {
                    titleName = "科技成果转化区域覆盖率情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "科技成果转化区域覆盖率相关内容是否全部填写（若为否，形式审查说明中须填写应用的成果名称）");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "核实“应用单位”一栏是否按要求填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("achieveTurnCostTable".equals(fieldName)) {
                    titleName = "成果转化取得的经济收益情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "成果转化取得的经济收益相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    result.put("values", List);
                }

                if ("reserManRateTable".equals(fieldName)) {
                    titleName = "人才培养情况形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "研发人员占比相关内容是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "青年人才培养相关内容是否全部填写");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "女性研发人才培养相关内容是否全部填写");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }

                if ("fileMessageTable".equals(fieldName)) {
                    titleName = "相关附件形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位声明形式审查表申报单位主要负责人是否签字");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报单位声明形式审查表申报单位是否加盖单位公章");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    result.put("values", List);
                }

                if ("auditFormalTable".equals(fieldName)) {
                    titleName = "申报单位审核记录形式审查表";
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("orderNumber", "1");
                    map1.put("contentType", "申报单位审核记录是否全部填写");
                    map1.put("autidResult", "是");
                    map1.put("type", fieldName);
                    map1.put("autidExplain", "");
                    map1.put("flowName", processName);
                    map1.put("processId", processId);
                    map1.put("id", "");
                    map1.put("title", titleName);
                    List.add(map1);
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("orderNumber", "2");
                    map2.put("contentType", "申报单位负责人是否签字");
                    map2.put("autidResult", "是");
                    map2.put("type", fieldName);
                    map2.put("autidExplain", "");
                    map2.put("flowName", processName);
                    map2.put("processId", processId);
                    map2.put("id", "");
                    map2.put("title", titleName);
                    List.add(map2);
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("orderNumber", "3");
                    map3.put("contentType", "申报单位是否加盖单位公章");
                    map3.put("autidResult", "是");
                    map3.put("type", fieldName);
                    map3.put("autidExplain", "");
                    map3.put("flowName", processName);
                    map3.put("processId", processId);
                    map3.put("id", "");
                    map3.put("title", titleName);
                    List.add(map3);
                    result.put("values", List);
                }


            }
        } else {
            ArrayList<Map<String, Object>> ViewList = new ArrayList<Map<String, Object>>();
            for (EligibilityReviewSituation eligibilityReviewSituation : list) {
                Map<String, Object> map = new HashMap<String, Object>();
                map.put("type", eligibilityReviewSituation.getType());
                map.put("title", eligibilityReviewSituation.getTitle());
                map.put("id", eligibilityReviewSituation.getId());
                map.put("flowName", eligibilityReviewSituation.getFlowName());
                map.put("processId", eligibilityReviewSituation.getProcessId());
                map.put("orderNumber", eligibilityReviewSituation.getOrderNumber());
                map.put("autidExplain", StringUtils.isNotEmpty(eligibilityReviewSituation.getAutidExplain()) ? eligibilityReviewSituation.getAutidExplain() : "");
                map.put("autidResult", StringUtils.isNotEmpty(eligibilityReviewSituation.getAutidResult()) ? eligibilityReviewSituation.getAutidResult() : "");
                map.put("contentType", eligibilityReviewSituation.getContentType());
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
        formalCollectService.saveEligibilityReviewSituation(processInfo, array);
        return "1";
    }
}
