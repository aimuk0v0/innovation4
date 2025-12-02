package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.componet;




import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.UserDefinedFieldAction;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.PerliJudgingScore;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertReviewCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.PerliJudgingScoreService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.AuditSummaryService;
import net.sf.json.JSONObject;
import net.sf.json.JSONArray;
import org.apache.commons.lang.StringUtils;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 初评   打分组件
 * EligibilityReviewSituationComponent
 *
 * @author lsl
 */
public class JudgingScoringTableComponent implements UserDefinedFieldAction {

    private final PerliJudgingScoreService perliJudgingScoreService = Constants.WEB_APPLICATION_CONTEXT.getBean(PerliJudgingScoreService.class);
    private final AuditSummaryService auditSummaryService = Constants.WEB_APPLICATION_CONTEXT.getBean(AuditSummaryService.class);
    private final FormDataService formDataService = Constants.WEB_APPLICATION_CONTEXT.getBean(FormDataService.class);

    @Override
    public Object getValue(ProcessInfo processInfo, String fieldName) {
        Long processId = processInfo.getId();

        JSONObject result = new JSONObject();
        String processName = processInfo.getPdName();
        List<PerliJudgingScore> list = perliJudgingScoreService.getData(processId, fieldName);
        ArrayList<Map<String, Object>> List = new ArrayList<Map<String, Object>>();
        String titleName = "";
        if (list == null || list.size() == 0) {
            if ("创新组织奖专家评审流程".equals(processName)) {
                if ("techInnovateSetPoint".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("type", fieldName);
                    map1.put("title", "科技创新专人专岗设置情况评分");
                    map1.put("id", "");
                    map1.put("orderNumber", "1");
                    map1.put("evalDimension", "科技投入\n" +
                            "（15分）");
                    map1.put("evalIndex", "科技创新专人专岗设置情况");
                    map1.put("evalWeight", "2");
                    map1.put("evalExplain", "评审省级分公司科技创新管理专职岗位及人员配置情况（截止到上年底），本项最高得2分。\n" +
                            "1、设置了科技创新管理专职岗位且有专人负责的，得2分；未设置科技创新管理专职岗位，但有专人负责的，得1分，未设置科技创新管理专职岗位且无专人负责的，不得分。\n" +
                            "注：①填写本单位截止到上年底科技创新专人专岗设置情况类型；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data = new HashMap<String, Object>();
                    HashMap<String, Object> data2 = new HashMap<String, Object>();
                    HashMap<String, Object> data3 = new HashMap<String, Object>();
                    data.put("id", "设置了科技创新管理专职岗位且有专人负责的");
                    data.put("name", "设置了科技创新管理专职岗位且有专人负责的");
                    data2.put("id", "没设置科技创新管理专职岗位，但有专人负责的");
                    data2.put("name", "没设置科技创新管理专职岗位，但有专人负责的");
                    data3.put("id", "没设置科技创新管理专职岗位且无专人负责的");
                    data3.put("name", "没设置科技创新管理专职岗位且无专人负责的");
                    list1.add(data);
                    list1.add(data2);
                    list1.add(data3);
                    map1.put("expertAffirmList", list1);
                    map1.put("expertAffirm", "");
                    map1.put("score", "");
                    map1.put("expertAffirmType", "1");
                    List.add(map1);
                    result.put("values", List);
                }

                if ("sfScienceInnSiPoint".equals(fieldName)) {
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("type", "sfScienceInnSiPoint");
                    map2.put("title", "省级分公司科技创新奖励激励政策出台情况评分");
                    map2.put("id", "");
                    map2.put("orderNumber", "2");
                    map2.put("evalDimension", "科技投入\n" +
                            "（15分）");
                    map2.put("evalIndex", "省级分公司科技创新奖励激励政策出台情况");
                    map2.put("evalWeight", "2");
                    map2.put("evalExplain", "评审省级分公司科技创新奖励激励政策出台情况（截止到上年底），本项最高得2分。\n" +
                            "1、已出台科技创新奖励激励政策的得2分；尚未出台科技创新奖励激励政策的得0分\n" +
                            "注：①填写本单位截止上年底省公司科技创新奖励激励政策出台类型；\n" +
                            "②提供相关证明材料，并加盖单位公章；\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    ArrayList<HashMap<String, Object>> list2 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data21 = new HashMap<String, Object>();
                    HashMap<String, Object> data22 = new HashMap<String, Object>();
                    data21.put("id", "已出台科技创新奖励激励政策的");
                    data21.put("name", "已出台科技创新奖励激励政策的");
                    data22.put("id", "尚未出台科技创新奖励激励政策");
                    data22.put("name", "尚未出台科技创新奖励激励政策");
                    list2.add(data21);
                    list2.add(data22);
                    map2.put("expertAffirmList", list2);
                    map2.put("expertAffirm", "");
                    map2.put("score", "");
                    map2.put("expertAffirmType", "1");
                    List.add(map2);
                    result.put("values", List);
                }


                if ("resInputSituPoint".equals(fieldName)) {
                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("type", "resInputSituPoint");
                    map3.put("title", "研发投入情况评分");
                    map3.put("id", "");
                    map3.put("orderNumber", "3");
                    map3.put("evalDimension", "科技投入\n" +
                            "（15分）");
                    map3.put("evalIndex", "年度研发投入");
                    map3.put("evalWeight", "3");
                    map3.put("evalExplain", "评审省级分公司上年实际研发投入，本项最高得3分。年度实际研发投入指人工费用、研发项目直接投入费用、合作研发费用、其他费用中真实支出的相关费用。\n" +
                            "1、上年实际研发投入15万得1分，每增加10万得0.2分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发投入，单位：万元，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map3.put("expertAffirmList", null);
                    map3.put("expertAffirm", "");
                    map3.put("score", "");
                    map3.put("expertAffirmType", "2");
                    List.add(map3);

                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("type", "resInputSituPoint");
                    map4.put("title", "研发投入情况评分");
                    map4.put("id", "");
                    map4.put("orderNumber", "4");
                    map4.put("evalDimension", "科技投入\n" +
                            "（15分）");
                    map4.put("evalIndex", "每百人研发投入");
                    map4.put("evalWeight", "3");
                    map4.put("evalExplain", "评审省级分公司上年每百人研发投入情况，本项最高得3分。\n" +
                            "1、每百人研发投入=（上年年度研发投入/在职员工数量）*100。\n" +
                            "2、10万元得1分，每增加10万元得1分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年每百人研发投入，单位：万元，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map4.put("expertAffirmList", null);
                    map4.put("expertAffirm", "");
                    map4.put("score", "");
                    map4.put("expertAffirmType", "2");
                    List.add(map4);

                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("type", "resInputSituPoint");
                    map5.put("title", "研发投入情况评分");
                    map5.put("id", "");
                    map5.put("orderNumber", "5");
                    map5.put("evalDimension", "科技投入\n" +
                            "（15分）");
                    map5.put("evalIndex", "研发投入强度");
                    map5.put("evalWeight", "5");
                    map5.put("evalExplain", "评审省级分公司上年研发经费投入强度，本项最高得5分。\n" +
                            "1、研发投入强度= (上年实际研发投入/ 上年营业收入)* 100%。\n" +
                            "2、0.01%得2分，每增加0.01%得1分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发投入强度，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map5.put("expertAffirmList", null);
                    map5.put("expertAffirm", "");
                    map5.put("score", "");
                    map5.put("expertAffirmType", "2");
                    List.add(map5);
                    result.put("values", List);
                }

                if ("yearReProMessPoint".equals(fieldName)) {
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("type", "yearReProMessPoint");
                    map6.put("title", "年度研发项目信息评分");
                    map6.put("id", "");
                    map6.put("orderNumber", "6");
                    map6.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map6.put("evalIndex", "年度研发项目申报数量");
                    map6.put("evalWeight", "2");
                    map6.put("evalExplain", "评审省级分公司上年申报的研发项目数量，研发项目不包括揭榜挂帅与赛马项目。本项最高得2分。\n" +
                            "1、上年研发项目申报数量，0.4分/个。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发项目申报数量，单位：个；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map6.put("expertAffirmList", null);
                    map6.put("expertAffirm", "");
                    map6.put("score", "");
                    map6.put("expertAffirmType", "2");
                    List.add(map6);
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("type", "yearReProMessPoint");
                    map7.put("title", "年度研发项目信息评分");
                    map7.put("id", "");
                    map7.put("orderNumber", "7");
                    map7.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map7.put("evalIndex", "年度研发项目评审通过率");
                    map7.put("evalWeight", "3");
                    map7.put("evalExplain", "评审省级分公司上年研发项目评审通过率，研发项目不包括揭榜挂帅与赛马项目。本项最高得3分。\n" +
                            "1、研发项目评审通过率=上年通过总部评审立项的研发项目数量/上年申报的研发项目数量。\n" +
                            "2、研发项目评审通过率80%及以上得3分，低于80%的按公式y=3.75x计算，x代表通过率，y代表得分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发项目评审通过率；单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map7.put("expertAffirmList", null);
                    map7.put("expertAffirm", "");
                    map7.put("score", "");
                    map7.put("expertAffirmType", "2");
                    List.add(map7);

                    Map<String, Object> map8 = new HashMap<String, Object>();
                    map8.put("type", "yearReProMessPoint");
                    map8.put("title", "年度研发项目信息评分");
                    map8.put("id", "");
                    map8.put("orderNumber", "8");
                    map8.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map8.put("evalIndex", "研发项目结项率");
                    map8.put("evalWeight", "4");
                    map8.put("evalExplain", "评审省级分公司上年审核通过的研发项目结项率，研发项目不包括揭榜挂帅与赛马项目。本项最高得4分。\n" +
                            "1、研发项目结项率=上年结项验收通过的研发项目数量/上年通过总部评审立项的研发项目数量。\n" +
                            "2、研发项目结项率100%得4分，[90%-100%)得3分，[80%-90%）得2分，低于80%不得分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发项目结项率，单位：%，保留两位小数；\n" +
                            "②若研发项目为跨年项目，则当年视为已结项。\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map8.put("expertAffirmList", null);
                    map8.put("expertAffirm", "");
                    map8.put("score", "");
                    map8.put("expertAffirmType", "2");
                    List.add(map8);

                    Map<String, Object> map9 = new HashMap<String, Object>();
                    map9.put("type", "yearReProMessPoint");
                    map9.put("title", "年度研发项目信息评分");
                    map9.put("id", "");
                    map9.put("orderNumber", "9");
                    map9.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map9.put("evalIndex", "揭榜挂帅及赛马项目申报数量");
                    map9.put("evalWeight", "2");
                    map9.put("evalExplain", "评审省级分公司上年申报的揭榜挂帅与赛马项目数量。本项最高得2分。\n" +
                            "1、上年揭榜挂帅及赛马项目申报数量，0.2分/个。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年揭榜挂帅及赛马项目申报数量，单位：个；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map9.put("expertAffirmList", null);
                    map9.put("expertAffirm", "");
                    map9.put("score", "");
                    map9.put("expertAffirmType", "2");
                    List.add(map9);

                    Map<String, Object> map10 = new HashMap<String, Object>();
                    map10.put("type", "yearReProMessPoint");
                    map10.put("title", "年度研发项目信息评分");
                    map10.put("id", "");
                    map10.put("orderNumber", "10");
                    map10.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map10.put("evalIndex", "揭榜挂帅及赛马项目中选数量");
                    map10.put("evalWeight", "2");
                    map10.put("evalExplain", "评审省级分公司上年中选的揭榜挂帅与赛马项目数量。本项最高得2分。\n" +
                            "1、上年揭榜挂帅及赛马项目中选数量，1分/个。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年揭榜挂帅及赛马项目中选数量，单位：个；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map10.put("expertAffirmList", null);
                    map10.put("expertAffirm", "");
                    map10.put("score", "");
                    map10.put("expertAffirmType", "2");
                    List.add(map10);
                    result.put("values", List);
                }
                if ("unTaskSituationPoint".equals(fieldName)) {
                    Map<String, Object> map11 = new HashMap<String, Object>();
                    map11.put("type", "unTaskSituationPoint");
                    map11.put("title", "承担国家和省部级课题情况评分");
                    map11.put("id", "");
                    map11.put("orderNumber", "11");
                    map11.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map11.put("evalIndex", "承担国家和省部级课题情况");
                    map11.put("evalWeight", "5");
                    map11.put("evalExplain", "评审省级分公司上年承担国家和省部级课题情况。本项最高5分。\n" +
                            "1、上年新增的国家和省部级课题数量，2分/个。\n" +
                            "注：①根据提交的《 附件13：XXX省科技创新指标清单》填写本单位上年新增的国家和省部级课题的数量，单位：个；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map11.put("expertAffirmList", null);
                    map11.put("expertAffirm", "");
                    map11.put("score", "");
                    map11.put("expertAffirmType", "2");
                    List.add(map11);
                    result.put("values", List);
                }

                if ("techContractFinshPoint".equals(fieldName)) {
                    Map<String, Object> map12 = new HashMap<String, Object>();
                    map12.put("type", "techContractFinshPoint");
                    map12.put("title", "技术开发（委托）合同备案完成率评分");
                    map12.put("id", "");
                    map12.put("orderNumber", "12");
                    map12.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map12.put("evalIndex", "技术开发（委托）合同备案完成率");
                    map12.put("evalWeight", "3");
                    map12.put("evalExplain", "评审省级分公司上年技术开发（委托）合同备案完成率，本项最高得3分。\n" +
                            "1、技术开发（委托）合同备案完成率=技术开发（委托）合同备案数量/技术开发（委托）合同总数量。\n" +
                            "2、技术开发（委托）合同备案完成率[50%-100%]，按公式y=6x-3计算得分，x代表技术开发（委托）合同备案完成率，y代表得分；完成率小于50%不得分。\n" +
                            "3、技术开发（委托）合同备案数量指本单位上年在所属地方政府备案的技术开发（委托）合同数量。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写技术开发（委托）合同备案完成率，单位%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map12.put("expertAffirmList", null);
                    map12.put("expertAffirm", "");
                    map12.put("score", "");
                    map12.put("expertAffirmType", "2");
                    List.add(map12);
                    result.put("values", List);
                }

                if ("patentSharePoint".equals(fieldName)) {
                    Map<String, Object> map13 = new HashMap<String, Object>();
                    map13.put("type", "patentSharePoint");
                    map13.put("title", "专利占比情况评分");
                    map13.put("id", "");
                    map13.put("orderNumber", "13");
                    map13.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map13.put("evalIndex", "总部申报专利占比");
                    map13.put("evalWeight", "2");
                    map13.put("evalExplain", "评审省级分公司上年（上年1月1日-上年12月31日）通过总部申请的发明专利在本单位申请的专利总量中所占的比例，本项最高得2分。\n" +
                            "1、总部申报专利占比=上年本单位通过总部申请的发明专利数量/上年本单位全部专利申请数量*100%。\n" +
                            "2、通过总部申请的发明专利占比30%及以上得2分，[10%-30%）得1.5分，(0%10%)得0.5分，0%不得分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位通过总部申请的发明专利占比，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map13.put("expertAffirmList", null);
                    map13.put("expertAffirm", "");
                    map13.put("score", "");
                    map13.put("expertAffirmType", "2");
                    List.add(map13);

                    Map<String, Object> map14 = new HashMap<String, Object>();
                    map14.put("type", "patentSharePoint");
                    map14.put("title", "专利占比情况评分");
                    map14.put("id", "");
                    map14.put("orderNumber", "14");
                    map14.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map14.put("evalIndex", "申请发明专利占比");
                    map14.put("evalWeight", "2");
                    map14.put("evalExplain", "评审省级分公司上年（上年1月1日-上年12月31日）申请的发明专利在本单位申请的专利总量中所占的比例，本项最高得2分。\n" +
                            "1、申请发明专利占比=上年本单位发明专利申请总量/上年本单位全部申请专利数量*100%。\n" +
                            "2、申请发明专利占比50%及以上得2分，[20%-50%)得1分，20%以下不得分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年申请的发明专利占比，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map14.put("expertAffirmList", null);
                    map14.put("expertAffirm", "");
                    map14.put("score", "");
                    map14.put("expertAffirmType", "2");
                    List.add(map14);

                    Map<String, Object> map15 = new HashMap<String, Object>();
                    map15.put("type", "patentSharePoint");
                    map15.put("title", "专利占比情况评分");
                    map15.put("id", "");
                    map15.put("orderNumber", "15");
                    map15.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map15.put("evalIndex", "有效发明专利占比");
                    map15.put("evalWeight", "5");
                    map15.put("evalExplain", "评审省级分公司截至上年底有效发明专利占比，本项最高得5分。\n" +
                            "1、有效发明专利占比=截至上年底已授权有效发明专利数量/截至上年底已授权全部专利数量*100%。\n" +
                            "2、有效发明专利占比50%及以上得5分，[20%-50%）得3分，（10-20%）得1分，0不得分。\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位有效发明专利占比，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map15.put("expertAffirmList", null);
                    map15.put("expertAffirm", "");
                    map15.put("score", "");
                    map15.put("expertAffirmType", "2");
                    List.add(map15);
                    result.put("values", List);
                }

                if ("countryAndProPoint".equals(fieldName)) {
                    Map<String, Object> map16 = new HashMap<String, Object>();
                    map16.put("type", "countryAndProPoint");
                    map16.put("title", "国家及省部级奖项评分");
                    map16.put("id", "");
                    map16.put("orderNumber", "16");
                    map16.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map16.put("evalIndex", "国家及省部级奖项");
                    map16.put("evalWeight", "3");
                    map16.put("evalExplain", "评审省级分公司上年获得国家及省部级科技奖项情况，以本年度获得证书为准。本项最高得3分。\n" +
                            "1、以第一单位获得国家科技进步奖：一等奖3分/项，二等奖2分/项，三等奖1分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "2、以第一单位获得中国专利奖：金奖3分/项，银奖2分/项，优秀奖1分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "3、以第一单位获得省、自治区、直辖市人民政府设立的省级科学技术奖：一等奖3分/项，二等奖2分/项，三等奖1分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "4、以第一单位获得中国通信学会等社会性质的科学技术奖（见社会科技奖励目录https://www.nosta.gov.cn/pc/zh/shkjjl/jlmu/page_1.shtml）：一等奖3分/项，二等奖2分/项，三等奖1分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "5、计算公式为y=∑获奖数量*计分标准，y代表得分\n" +
                            "注：①填写本单位上年获得国家及省部级科技奖项情况；\n" +
                            "②提供获奖证书扫描件，获奖证书应有奖励授予单位（部门）公章；\n" +
                            "③同一项目在一个年度内获多个奖项，按最高得分奖项计分，不累计。\n" +
                            "④专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map16.put("expertAffirmList", null);
                    map16.put("expertAffirm", "");
                    map16.put("score", "");
                    map16.put("expertAffirmType", "2");
                    List.add(map16);
                    result.put("values", List);
                }

                if ("companyAwardPoint".equals(fieldName)) {
                    Map<String, Object> map17 = new HashMap<String, Object>();
                    map17.put("type", "companyAwardPoint");
                    map17.put("title", "公司奖项评分");
                    map17.put("id", "");
                    map17.put("orderNumber", "17");
                    map17.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map17.put("evalIndex", "公司奖项");
                    map17.put("evalWeight", "2");
                    map17.put("evalExplain", "评审省级分公司上年获得公司科技创新奖项情况，以上年获得证书为准。本项最高得2分。\n" +
                            "1、作为第一获奖单位获得公司级科学技术奖（包括技术进步奖、优秀专利奖）：一等奖2分/项，二等奖1.5分/项，三等奖1分/项；其余情况不得分。\n" +
                            "2、计算公式为y=∑获奖数量*计分标准，y代表得分。\n" +
                            "注：①填写本单位上年作为第一获奖单位获得公司级科学技术奖（包括技术进步奖、优秀专利奖）情况；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map17.put("expertAffirmList", null);
                    map17.put("expertAffirm", "");
                    map17.put("score", "");
                    map17.put("expertAffirmType", "2");
                    List.add(map17);
                    result.put("values", List);
                }

                if ("techManagerPoint".equals(fieldName)) {
                    Map<String, Object> map18 = new HashMap<String, Object>();
                    map18.put("type", "techManagerPoint");
                    map18.put("title", "科技管理体系建设情况评分");
                    map18.put("id", "");
                    map18.put("orderNumber", "18");
                    map18.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map18.put("evalIndex", "科技管理体系建设情况");
                    map18.put("evalWeight", "5");
                    map18.put("evalExplain", "评审省级分公司上年科技管理体系建设情况，本项最高得5分。\n" +
                            "1、请阐述本单位上年科技管理体系建设和运行机制完善的情况；\n" +
                            "2、按照建设情况分为优秀、良好、合格三个等级。优秀5分、良好3分、合格1分。\n" +
                            "注：①专家依据论述情况评定等级。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data181 = new HashMap<String, Object>();
                    HashMap<String, Object> data182 = new HashMap<String, Object>();
                    HashMap<String, Object> data183 = new HashMap<String, Object>();
                    data181.put("id", "优秀");
                    data181.put("name", "优秀");
                    data182.put("id", "良好");
                    data182.put("name", "良好");
                    data183.put("id", "合格");
                    data183.put("name", "合格");
                    list1.add(data181);
                    list1.add(data182);
                    list1.add(data183);
                    map18.put("expertAffirmList", list1);
                    map18.put("expertAffirm", "");
                    map18.put("score", "");
                    map18.put("expertAffirmType", "1");
                    List.add(map18);
                    result.put("values", List);
                }


                if ("techWorkHighlightPoint".equals(fieldName)) {
                    Map<String, Object> map19 = new HashMap<String, Object>();
                    map19.put("type", "techWorkHighlightPoint");
                    map19.put("title", "科技创新工作亮点评分");
                    map19.put("id", "");
                    map19.put("orderNumber", "19");
                    map19.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map19.put("evalIndex", "科技创新工作亮点");
                    map19.put("evalWeight", "5");
                    map19.put("evalExplain", "评审省级分公司上年科技创新工作亮点，本项最高得5分。\n" +
                            "1、请阐述本单位上年科技创新工作亮点；\n" +
                            "2、按照创新工作亮点分为优秀、良好、合格三个等级。优秀5分、良好3分、合格1分。\n" +
                            "注：①专家依据论述情况评定等级。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data191 = new HashMap<String, Object>();
                    HashMap<String, Object> data192 = new HashMap<String, Object>();
                    HashMap<String, Object> data193 = new HashMap<String, Object>();
                    data191.put("id", "优秀");
                    data191.put("name", "优秀");
                    data192.put("id", "良好");
                    data192.put("name", "良好");
                    data193.put("id", "合格");
                    data193.put("name", "合格");
                    list1.add(data191);
                    list1.add(data192);
                    list1.add(data193);
                    map19.put("expertAffirmList", list1);
                    map19.put("expertAffirm", "");
                    map19.put("score", "");
                    map19.put("expertAffirmType", "1");
                    List.add(map19);
                    result.put("values", List);
                }

                if ("studyResearchPoint".equals(fieldName)) {
                    Map<String, Object> map20 = new HashMap<String, Object>();
                    map20.put("type", "studyResearchPoint");
                    map20.put("title", "产学研合作情况评分");
                    map20.put("id", "");
                    map20.put("orderNumber", "20");
                    map20.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map20.put("evalIndex", "产学研合作情况");
                    map20.put("evalWeight", "5");
                    map20.put("evalExplain", "评审省级分公司上年科技创新方面的产学研合作情况，本项最高得5分。\n" +
                            "1、请阐述本单位上年科技创新方面的产学研合作情况；\n" +
                            "2、按照开展情况分为优秀、良好、合格三个等级。优秀5分、良好3分、合格1分。\n" +
                            "注：①专家依据论述情况评定等级。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data201 = new HashMap<String, Object>();
                    HashMap<String, Object> data202 = new HashMap<String, Object>();
                    HashMap<String, Object> data203 = new HashMap<String, Object>();
                    data201.put("id", "优秀");
                    data201.put("name", "优秀");
                    data202.put("id", "良好");
                    data202.put("name", "良好");
                    data203.put("id", "合格");
                    data203.put("name", "合格");
                    list1.add(data201);
                    list1.add(data202);
                    list1.add(data203);
                    map20.put("expertAffirmList", list1);
                    map20.put("expertAffirm", "");
                    map20.put("score", "");
                    map20.put("expertAffirmType", "1");
                    List.add(map20);
                    result.put("values", List);
                }

                if ("techInnovatePoint".equals(fieldName)) {
                    Map<String, Object> map21 = new HashMap<String, Object>();
                    map21.put("type", "techInnovatePoint");
                    map21.put("title", "科技创新文化建设情况评分");
                    map21.put("id", "");
                    map21.put("orderNumber", "21");
                    map21.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map21.put("evalIndex", "科技创新文化建设情况");
                    map21.put("evalWeight", "5");
                    map21.put("evalExplain", "评审省级分公司上年科技创新文化建设情况，本项最高得5分。\n" +
                            "1、请阐述本单位上年科技创新文化建设情况；\n" +
                            "2、按照文化建设情况分为优秀、良好、合格三个等级。优秀5分、良好3分、合格1分。\n" +
                            "注：①专家依据论述情况评定等级。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data211 = new HashMap<String, Object>();
                    HashMap<String, Object> data212 = new HashMap<String, Object>();
                    HashMap<String, Object> data213 = new HashMap<String, Object>();
                    data211.put("id", "优秀");
                    data211.put("name", "优秀");
                    data212.put("id", "良好");
                    data212.put("name", "良好");
                    data213.put("id", "合格");
                    data213.put("name", "合格");
                    list1.add(data211);
                    list1.add(data212);
                    list1.add(data213);
                    map21.put("expertAffirmList", list1);
                    map21.put("expertAffirm", "");
                    map21.put("score", "");
                    map21.put("expertAffirmType", "1");
                    List.add(map21);
                    result.put("values", List);
                }


                if ("scienceTrainPoint".equals(fieldName)) {
                    Map<String, Object> map22 = new HashMap<String, Object>();
                    map22.put("type", "scienceTrainPoint");
                    map22.put("title", "科普培训情况评分");
                    map22.put("id", "");
                    map22.put("orderNumber", "22");
                    map22.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map22.put("evalIndex", "科普培训情况");
                    map22.put("evalWeight", "5");
                    map22.put("evalExplain", "评审省级分公司上年科普培训工作开展情况，本项最高得5分。\n" +
                            "1、请阐述本单位上年科普培训工作开展情况；\n" +
                            "2、按照开展情况分为优秀、良好、合格。三个等级。优秀5分、良好3分、合格1分。\n" +
                            "注：①专家依据论述情况评定等级。");
                    ArrayList<HashMap<String, Object>> list1 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data221 = new HashMap<String, Object>();
                    HashMap<String, Object> data222 = new HashMap<String, Object>();
                    HashMap<String, Object> data223 = new HashMap<String, Object>();
                    data221.put("id", "优秀");
                    data221.put("name", "优秀");
                    data222.put("id", "良好");
                    data222.put("name", "良好");
                    data223.put("id", "合格");
                    data223.put("name", "合格");
                    list1.add(data221);
                    list1.add(data222);
                    list1.add(data223);
                    map22.put("expertAffirmList", list1);
                    map22.put("expertAffirm", "");
                    map22.put("score", "");
                    map22.put("expertAffirmType", "1");
                    List.add(map22);
                    result.put("values", List);
                }

                if ("techAchievePoint".equals(fieldName)) {
                    Map<String, Object> map23 = new HashMap<String, Object>();
                    map23.put("type", "techAchievePoint");
                    map23.put("title", "科技成果产出评分");
                    map23.put("id", "");
                    map23.put("orderNumber", "23");
                    map23.put("evalDimension", "组织管理\n" +
                            "（70分）");
                    map23.put("evalIndex", "科技成果产出");
                    map23.put("evalWeight", "10");
                    map23.put("evalExplain", "评审省级分公司上年科技成果产出数量，包括硬件产品、软件及算法、标准、知识产权、技术报告等五大类，计分标准分别为：①硬件产品：定型产品 2分/类，产品样机1分/类；②软件2分/个，算法1分/个（软件与算法不得重复计算）；③标准：国际标准或国家标准2分/个，行业标准1.5分/个，地方标准或企业标准1分/个；④知识产权：发明专利，获得授权2分/个、申请0.1分/个 ；⑤技术报告：指导意见、技术方案0.5分/个；⑥其他成果不计分。本项最高得10分。\n" +
                            "1、计算公式为y=∑成果产出数量*计分标准，y代表上年科技成果产出成果得分。\n" +
                            "注：①填写本单位上年科技成果产出成果得分；\n" +
                            "②科技成果产出得分根据《附件12：科技成果推广状态清单》计算;\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map23.put("expertAffirmList", null);
                    map23.put("expertAffirm", "");
                    map23.put("score", "");
                    map23.put("expertAffirmType", "2");
                    List.add(map23);
                    result.put("values", List);
                }

                if ("reserchAchiPushPoint".equals(fieldName)) {
                    Map<String, Object> map24 = new HashMap<String, Object>();
                    map24.put("type", "reserchAchiPushPoint");
                    map24.put("title", "研发成果推广情况评分");
                    map24.put("id", "");
                    map24.put("orderNumber", "24");
                    map24.put("evalDimension", "成果推广\n" +
                            "（30分）");
                    map24.put("evalIndex", "研发成果推广数量");
                    map24.put("evalWeight", "3");
                    map24.put("evalExplain", "评审省级分公司最近两年推广的研发成果数量，本项最高得3分。\n" +
                            "1、研发成果推广数量5（不含）个以上得3分，（3-5]得2分，[1-3]得1分，0不得分。\n" +
                            "注：①根据《附件12：科技成果推广状态清单》填写本单位研发成果推广数量，单位：个；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map24.put("expertAffirmList", null);
                    map24.put("expertAffirm", "");
                    map24.put("score", "");
                    map24.put("expertAffirmType", "2");
                    List.add(map24);

                    Map<String, Object> map25 = new HashMap<String, Object>();
                    map25.put("type", "reserchAchiPushPoint");
                    map25.put("title", "研发成果推广情况评分");
                    map25.put("id", "");
                    map25.put("orderNumber", "25");
                    map25.put("evalDimension", "成果推广\n" +
                            "（30分）");
                    map25.put("evalIndex", "研发成果推广率");
                    map25.put("evalWeight", "3");
                    map25.put("evalExplain", "评审省级分公司最近两年研发成果的推广比率，本项最高得3分。\n" +
                            "1、研发成果推广率=本单位2022-上年的全部研发成果推广数量/2022-上年全部研发项目产出成果数量*100%。\n" +
                            "2、按公式y=3x计算得分，x代表推广率，y代表得分。\n" +
                            "注：①根据《附件12：科技成果推广状态清单》填写本单位研发成果推广率，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map25.put("expertAffirmList", null);
                    map25.put("expertAffirm", "");
                    map25.put("score", "");
                    map25.put("expertAffirmType", "2");
                    List.add(map25);
                    result.put("values", List);
                }


                if ("techAchCoverPoint".equals(fieldName)) {
                    Map<String, Object> map27 = new HashMap<String, Object>();
                    map27.put("type", "techAchCoverPoint");
                    map27.put("title", "科技成果转化区域覆盖率评分");
                    map27.put("id", "");
                    map27.put("orderNumber", "27");
                    map27.put("evalDimension", "成果推广\n" +
                            "（30分）");
                    map27.put("evalIndex", "科技成果转化区域覆盖率");
                    map27.put("evalWeight", "4");
                    map27.put("evalExplain", "评审省级分公司上年科技成果在本省地市推广应用的覆盖比例。本项最高得4分。\n" +
                            "1、科技成果转化区域覆盖率=上年科技成果推广应用的本省地市公司数量/本省全部地市分公司数量*100%。\n" +
                            "2、科技成果转化区域覆盖率100%得4分，[80%-100%)得3分，[60%-80%)得2分，[40%-60%)得1分，40%以下不得分\n" +
                            "注：①根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年科技成果转化区域覆盖率，单位：%，保留两位小数；\n" +
                            "②专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map27.put("expertAffirmList", null);
                    map27.put("expertAffirm", "");
                    map27.put("score", "");
                    map27.put("expertAffirmType", "2");
                    List.add(map27);
                    result.put("values", List);
                }

                if ("achieveTurnCostPoint".equals(fieldName)) {
                    Map<String, Object> map28 = new HashMap<String, Object>();
                    map28.put("type", "achieveTurnCostPoint");
                    map28.put("title", "成果转化取得的经济收益评分");
                    map28.put("id", "");
                    map28.put("orderNumber", "28");
                    map28.put("evalDimension", "成果推广\n" +
                            "（30分）");
                    map28.put("evalIndex", "成果转化取得的经济收益");
                    map28.put("evalWeight", "20");
                    map28.put("evalExplain", "评审省级分公司上年成果转化取得的经济收益，包括已经取得的合同/订单收入和节约的成本之和。\n" +
                            "1、按公式y=2*lg（x*10000）/（1+1/e^lgx）计算，x代表成果转化取得的经济收益（万元），y代表得分，本项最高20分。\n" +
                            "注：①填写上年本单位成果转化已经取得的经济收益，单位：万元，保留两位小数。\n" +
                            "②提供支持数据成立的客观佐证材料。\n" +
                            "③专家根据论证材料评判认定成果转化取得的经济收益值，最终结果以专家评定为准。");
                    map28.put("expertAffirmList", null);
                    map28.put("expertAffirm", "");
                    map28.put("score", "");
                    map28.put("expertAffirmType", "2");
                    List.add(map28);
                    result.put("values", List);
                }

                if ("reserManRatePoint".equals(fieldName)) {
                    Map<String, Object> map29 = new HashMap<String, Object>();
                    map29.put("type", "reserManRatePoint");
                    map29.put("title", "研发人员占比评分");
                    map29.put("id", "");
                    map29.put("orderNumber", "29");
                    map29.put("evalDimension", "人才培养\n" +
                            "（10分）");
                    map29.put("evalIndex", "研发人员占比");
                    map29.put("evalWeight", "4");
                    map29.put("evalExplain", "评审省级分公司上年研发人员占在职员工数量的比例，本项最高得4分。\n" +
                            "1、研发人员占比=研发项目参与人员数量/在职员工数量 * 100%。\n" +
                            "2、1%得1分，每增加0.2%得0.5分。\n" +
                            "注：①研发项目参与人员来自研发项目计划书中列出的研发项目的参与人员；\n" +
                            "②根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发人员占比，单位：%，保留两位小数；\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map29.put("expertAffirmList", null);
                    map29.put("expertAffirm", "");
                    map29.put("score", "");
                    map29.put("expertAffirmType", "2");
                    List.add(map29);

                    Map<String, Object> map30 = new HashMap<String, Object>();
                    map30.put("type", "reserManRatePoint");
                    map30.put("title", "研发人员占比评分");
                    map30.put("id", "");
                    map30.put("orderNumber", "30");
                    map30.put("evalDimension", "人才培养\n" +
                            "（10分）");
                    map30.put("evalIndex", "青年人才培养");
                    map30.put("evalWeight", "3");
                    map30.put("evalExplain", "评审省级分公司上年研发人员中40岁及以下（1983年12月31日之后出生）青年人才所占的比例，本项最高得3分。\n" +
                            "1、40岁及以下青年人才占比=上年研发人员中40岁及以下青年人才数量/上年研发项目参与人员数量 *100%。\n" +
                            "2、20%得1分，每增加5%得0.3分。\n" +
                            "注：①青年人才来自研发项目计划书中列出的研发项目的参与人员；\n" +
                            "②根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发人员中40岁及以下青年人才占比，单位：%，保留两位小数；\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map30.put("expertAffirmList", null);
                    map30.put("expertAffirm", "");
                    map30.put("score", "");
                    map30.put("expertAffirmType", "2");
                    List.add(map30);

                    Map<String, Object> map31 = new HashMap<String, Object>();
                    map31.put("type", "reserManRatePoint");
                    map31.put("title", "研发人员占比评分");
                    map31.put("id", "");
                    map31.put("orderNumber", "31");
                    map31.put("evalDimension", "人才培养\n" +
                            "（10分）");
                    map31.put("evalIndex", "女性研发人才培养");
                    map31.put("evalWeight", "3");
                    map31.put("evalExplain", "评审省级分公司上年研发人员中女性研发人才占比，本项最高得3分。\n" +
                            "1、女性研发人员占比=上年研发人员中女性研发人才数量/上年研发项目参与人员数量 * 100%。\n" +
                            "2、5%得1分，每增加1%得0.1分。\n" +
                            "注：①女性研发人才来自研发项目计划书中列出的研发项目的参与人员；\n" +
                            "②根据提交的《 附件13：XX省科技创新指标清单》填写本单位上年研发人员中女性研发人才占比，单位：%，保留两位小数；\n" +
                            "③专家根据论证材料评判认定指标值，最终结果以专家判定为主。");
                    map31.put("expertAffirmList", null);
                    map31.put("expertAffirm", "");
                    map31.put("score", "");
                    map31.put("expertAffirmType", "2");
                    List.add(map31);
                    result.put("values", List);
                }

            }
            if ("优秀专利奖专家评审流程".equals(processName)) {
                if ("powerDemandPoint".equals(fieldName)) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("type", "powerDemandPoint");
                    map1.put("title", "权利要求数量评分");
                    map1.put("id", "");
                    map1.put("orderNumber", "1");
                    map1.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map1.put("evalIndex", "权利要求数量");
                    map1.put("evalWeight", "10");
                    map1.put("evalExplain", "评审专利所包含权利要求的数量情况，本项最高得10分。\n" +
                            "1、专利权利要求数量：1分/条。\n" +
                            "注：①填写该专利的权利要求数量，单位：条；\n" +
                            "②如与《附件11：授权发明专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    map1.put("expertAffirmList", null);
                    map1.put("expertAffirm", "");
                    map1.put("score", "");
                    map1.put("expertAffirmType", "2");
                    List.add(map1);

                    result.put("values", List);
                }

                if ("judicialJudgmentPoint".equals(fieldName)) {
                    Map<String, Object> map2 = new HashMap<String, Object>();
                    map2.put("type", "judicialJudgmentPoint");
                    map2.put("title", "专利稳定性评分");
                    map2.put("id", "");
                    map2.put("orderNumber", "2");
                    map2.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map2.put("evalIndex", "专利稳定性");
                    map2.put("evalWeight", "5");
                    map2.put("evalExplain", "评审专利复审及涉诉情况，本项最高得5分。\n" +
                            "1、专利未经过复审获得授权得2分，专利经过复审获得授权得1分。\n" +
                            "2、专利被无效请求人提起无效，公司向司法部门提出诉讼请求或向行政部门提出维权请求，并获得胜诉得3分；未被提出诉讼或维权请求的专利得2分。\n" +
                            "注：①填写该专利是否经过复审，通过总部申请并经复审获得授权的发明专利，详见《附件11：授权发明专利清单》。\n" +
                            "②填写该专利的涉诉情况，已胜诉的专利，须提供已生效的司法判决书或行政裁定书。正在诉讼期的专利，不得申报专利奖。\n" +
                            "③如与《附件11：授权发明专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "④评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list21 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data21 = new HashMap<String, Object>();
                    HashMap<String, Object> data22 = new HashMap<String, Object>();
                    data21.put("id", "是");
                    data21.put("name", "是");
                    data22.put("id", "否");
                    data22.put("name", "否");
                    list21.add(data21);
                    list21.add(data22);
                    map2.put("expertAffirmList", list21);
                    map2.put("expertAffirm", "");
                    map2.put("score", "");
                    map2.put("expertAffirmType", "1");
                    List.add(map2);

                    Map<String, Object> map3 = new HashMap<String, Object>();
                    map3.put("type", "judicialJudgmentPoint");
                    map3.put("title", "专利稳定性评分");
                    map3.put("id", "");
                    map3.put("orderNumber", "3");
                    map3.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map3.put("evalIndex", "专利稳定性");
                    map3.put("evalWeight", "5");
                    map3.put("evalExplain", "评审专利复审及涉诉情况，本项最高得5分。\n" +
                            "1、专利未经过复审获得授权得2分，专利经过复审获得授权得1分。\n" +
                            "2、专利被无效请求人提起无效，公司向司法部门提出诉讼请求或向行政部门提出维权请求，并获得胜诉得3分；未被提出诉讼或维权请求的专利得2分。\n" +
                            "注：①填写该专利是否经过复审，通过总部申请并经复审获得授权的发明专利，详见《附件11：授权发明专利清单》。\n" +
                            "②填写该专利的涉诉情况，已胜诉的专利，须提供已生效的司法判决书或行政裁定书。正在诉讼期的专利，不得申报专利奖。\n" +
                            "③如与《附件11：授权发明专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "④评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list31 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data31 = new HashMap<String, Object>();
                    HashMap<String, Object> data32 = new HashMap<String, Object>();
                    data31.put("id", "已胜诉");
                    data31.put("name", "已胜诉");
                    data32.put("id", "不涉诉");
                    data32.put("name", "不涉诉");
                    list31.add(data31);
                    list31.add(data32);
                    map3.put("expertAffirmList", list31);
                    map3.put("expertAffirm", "");
                    map3.put("score", "");
                    map3.put("expertAffirmType", "1");
                    List.add(map3);


                    result.put("values", List);
                }

                if ("patentMaintenPeriodPoint".equals(fieldName)) {
                    Map<String, Object> map4 = new HashMap<String, Object>();
                    map4.put("type", "patentMaintenPeriodPoint");
                    map4.put("title", "专利维持年限评分");
                    map4.put("id", "");
                    map4.put("orderNumber", "4");
                    map4.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map4.put("evalIndex", "专利维持年限");
                    map4.put("evalWeight", "10");
                    map4.put("evalExplain", "评审专利自申请日起有效维持年限，本项最高得10分。专利有效维持年限=（2024/7/31-申请日）/365（向上取整）\n" +
                            "1、专利维持年限：1分/年。\n" +
                            "注：①根据公式填写该专利自申请日起有效维持年限；\n" +
                            "②如与《附件11：授权发明专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    map4.put("expertAffirmList", null);
                    map4.put("expertAffirm", "");
                    map4.put("score", "");
                    map4.put("expertAffirmType", "2");
                    List.add(map4);

                    result.put("values", List);
                }

                if ("similarPatentsPoint".equals(fieldName)) {
                    Map<String, Object> map5 = new HashMap<String, Object>();
                    map5.put("type", "similarPatentsPoint");
                    map5.put("title", "相似专利数量评分");
                    map5.put("id", "");
                    map5.put("orderNumber", "5");
                    map5.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map5.put("evalIndex", "相似专利数量");
                    map5.put("evalWeight", "6");
                    map5.put("evalExplain", "评审专利存在相似专利的情况，本项最高得6分。\n" +
                            "1、本项采用扣分制，每存在1个相似专利扣0.05分，扣完为止。\n" +
                            "注：①填写该专利的相似专利数量，单位：个；\n" +
                            "②如与《附件11：授权发明专利清单》数据不一致，须提供（企知道https://patents.qizhidao.com/）数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    map5.put("expertAffirmList", null);
                    map5.put("expertAffirm", "");
                    map5.put("score", "");
                    map5.put("expertAffirmType", "2");
                    List.add(map5);

                    result.put("values", List);
                }

                if ("patentAttributePoint".equals(fieldName)) {
                    Map<String, Object> map6 = new HashMap<String, Object>();
                    map6.put("type", "patentAttributePoint");
                    map6.put("title", "专利所有权属评分");
                    map6.put("id", "");
                    map6.put("orderNumber", "6");
                    map6.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map6.put("evalIndex", "专利所有权属性");
                    map6.put("evalWeight", "4");
                    map6.put("evalExplain", "评审专利所有权属性情况，本项最高得4分。\n" +
                            "1、当前专利人为中国铁塔股份有限公司或分子公司（含铁塔智联技术有限公司、铁塔能源有限公司）的一个或多个，专利所有权属性为“独有”，4分；但凡存在其他外部单位的，专利所有权属性均为“共有”，0分。\n" +
                            "注：①填写该专利所有权属性情况；\n" +
                            "②”当前专利人“如与《附件11：授权发明专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list61 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data61 = new HashMap<String, Object>();
                    HashMap<String, Object> data66 = new HashMap<String, Object>();
                    data61.put("id", "独有");
                    data61.put("name", "独有");
                    data66.put("id", "共有");
                    data66.put("name", "共有");
                    list61.add(data61);
                    list61.add(data66);
                    map6.put("expertAffirmList", list61);
                    map6.put("expertAffirm", "");
                    map6.put("score", "");
                    map6.put("expertAffirmType", "1");
                    List.add(map6);

                    result.put("values", List);
                }


                if ("patentAwardSituationPoint".equals(fieldName)) {
                    Map<String, Object> map7 = new HashMap<String, Object>();
                    map7.put("type", "patentAwardSituationPoint");
                    map7.put("title", "专利奖项评分");
                    map7.put("id", "");
                    map7.put("orderNumber", "7");
                    map7.put("evalDimension", "专利质量\n" +
                            "（45分）");
                    map7.put("evalIndex", "专利奖项");
                    map7.put("evalWeight", "10");
                    map7.put("evalExplain", "评审专利获得国家及省部级专利奖项情况，以本年度获得证书为准。本项最高得10分。\n" +
                            "1、以第一完成单位获得中国专利奖：金奖10分/项，银奖8分/项，优秀奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "2、以第一完成单位获得省、自治区、直辖市人民政府设立的省级专利奖：一等奖10分/项，二等奖8分/项，三等奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                            "3、计算公式为y=∑获奖数量*计分标准，y代表得分\n" +
                            "注：①填写该专利获得国家及省部级专利奖情况，包括奖项名称、等级、授予单位、授予时间等；\n" +
                            "②提供获奖证书扫描件，获奖证书应有奖励授予单位（部门）公章；\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    map7.put("expertAffirmList", null);
                    map7.put("expertAffirm", "");
                    map7.put("score", "");
                    map7.put("expertAffirmType", "2");
                    List.add(map7);

                    result.put("values", List);
                }

                if ("autonomyPoint".equals(fieldName)) {
                    Map<String, Object> map8 = new HashMap<String, Object>();
                    map8.put("type", "autonomyPoint");
                    map8.put("title", "自主性评分");
                    map8.put("id", "");
                    map8.put("orderNumber", "8");
                    map8.put("evalDimension", "技术价值\n" +
                            "（45分）");
                    map8.put("evalIndex", "自主性");
                    map8.put("evalWeight", "5");
                    map8.put("evalExplain", "评审研发项目成果自主掌控的程度，本项最高得5分。\n" +
                            "1、完全独立自主研发，委托研发费用占比20%及以下的5分；合作研发，委托研发费用占比（20%-50%】的3分；委外研发，委托研发费用占比（50%-80%】的1分；委托研发费用占比80%以上不得分\n" +
                            "注：①填写该项目委托研发费用占比，单位：%。\n" +
                            "②提供该项目委托研发费用、实际研发投入总金额。实际研发投入总金额数据，2022年的研发项目请与总部科创部联系；2022年以前的研发项目，以研发项目立项签报或总经理办公会审批文件为准。\n" +
                            "③专家依据论证资料判断项目的委托研发费用占比水平，最终结果以专家评定为准。");
                    map8.put("expertAffirmList", null);
                    map8.put("expertAffirm", "");
                    map8.put("score", "");
                    map8.put("expertAffirmType", "2");
                    List.add(map8);

                    result.put("values", List);
                }

                if ("fightPatentPoint".equals(fieldName)) {
                    Map<String, Object> map9 = new HashMap<String, Object>();
                    map9.put("type", "fightPatentPoint");
                    map9.put("title", "战新专利评分");
                    map9.put("id", "");
                    map9.put("orderNumber", "9");
                    map9.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map9.put("evalIndex", "战新专利");
                    map9.put("evalWeight", "3");
                    map9.put("evalExplain", "评审专利是否属于战略性新兴产业的发明专利，本项最高得3分。\n" +
                            "1、属于战略性新兴产业的发明专利得3分，其他0分\n" +
                            "注：①填写是否属于战略性新兴产业的发明专利；\n" +
                            "②如与《附件11：授权发明专利清单》数据不一致，须提供（企知道https://patents.qizhidao.com/）数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list91 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data91 = new HashMap<String, Object>();
                    HashMap<String, Object> data99 = new HashMap<String, Object>();
                    data91.put("id", "是");
                    data91.put("name", "是");
                    data99.put("id", "否");
                    data99.put("name", "否");
                    list91.add(data91);
                    list91.add(data99);
                    map9.put("expertAffirmList", list91);
                    map9.put("expertAffirm", "");
                    map9.put("score", "");
                    map9.put("expertAffirmType", "1");
                    List.add(map9);

                    result.put("values", List);
                }

                if ("referenceSituationPoint".equals(fieldName)) {
                    Map<String, Object> map10 = new HashMap<String, Object>();
                    map10.put("type", "referenceSituationPoint");
                    map10.put("title", "被引用情况评分");
                    map10.put("id", "");
                    map10.put("orderNumber", "10");
                    map10.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map10.put("evalIndex", "被引用情况");
                    map10.put("evalWeight", "3");
                    map10.put("evalExplain", "评审专利被引用的次数情况，本项最高3分。\n" +
                            "1、专利被引用次数：1分/次。\n" +
                            "注：①填写该专利被引用的次数；\n" +
                            "②如与《附件A：总部已获授权专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "③评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                    map10.put("expertAffirmList", null);
                    map10.put("expertAffirm", "");
                    map10.put("score", "");
                    map10.put("expertAffirmType", "2");
                    List.add(map10);

                    result.put("values", List);
                }

                if ("patentWidthPoint".equals(fieldName)) {
                    Map<String, Object> map11 = new HashMap<String, Object>();
                    map11.put("type", "patentWidthPoint");
                    map11.put("title", "专利宽度评分");
                    map11.put("id", "");
                    map11.put("orderNumber", "11");
                    map11.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map11.put("evalIndex", "专利宽度");
                    map11.put("evalWeight", "2");
                    map11.put("evalExplain", "评审专利覆盖范围大小，按IPC小类号数量进行评定。本项最高2分。\n" +
                            "1、专利IPC小类号数量，0.5分/个。\n" +
                            "注：①填写该专利IPC小类号数量，根据IPC分类号前4位是否一致判断（不一致则单独计数）；\n" +
                            "②如与《附件A：总部已获授权专利清单》数据不一致，须提供国家知识产权局数据库链接及截图证明。\n" +
                            "③示例1，如某件专利IPC分类号为：H01R13/633，H01R24/28，H01R24/76，三个分类号前4位一致，同属于小类H01R，则此件专利IPC小类号数量为1；\n" +
                            "④示例2，如某件专利IPC分类号为：A01R13/633，H01R24/28，H01R24/76，则此件专利IPC小类号数量为2，分别为A01R和H01R；\n" +
                            "⑤示例3，如某件专利IPC分类号为：H01R13/633，H01R24/28，H02R24/76，则此件专利IPC小类号数量为2，分别为H01R和H02R；\n" +
                            "⑥示例4，如某件专利IPC分类号为：H01R13/633，H01R24/28，H01B24/76，则此件专利IPC小类号数量为2，分别为H01R和H01B。\n" +
                            "⑦评审专家对填报数据进行审核并认定，最终结果以专家评定为准。。");
                    map11.put("expertAffirmList", null);
                    map11.put("expertAffirm", "");
                    map11.put("score", "");
                    map11.put("expertAffirmType", "2");
                    List.add(map11);

                    result.put("values", List);
                }


                if ("standardPatentPoint".equals(fieldName)) {
                    Map<String, Object> map12 = new HashMap<String, Object>();
                    map12.put("type", "standardPatentPoint");
                    map12.put("title", "标准必要专利评分");
                    map12.put("id", "");
                    map12.put("orderNumber", "12");
                    map12.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map12.put("evalIndex", "标准必要专利");
                    map12.put("evalWeight", "5");
                    map12.put("evalExplain", "评审专利是否为标准必要专利，本项最高得5分。标准必要专利分为四个等级。\n" +
                            "1、国际标准必要专利5分，国家标准必要专利3分，行业标准必要专利1分，其他不得分。\n" +
                            "注：①填写该专利的标准必要专利等级；\n" +
                            "②提供国际标准组织(ISO、ITU、IEC、CEN、ETSI、IEEE等）、SAC全国标准信息公共服务平台（https://std.samr.gov.cn/）、CCSA中国通信标准化协会（https://www.ccsa.org.cn/）等网站链接及截图证明，包括标准号、专利号、专利权利人等信息。\n" +
                            "③如果上述网站无法查询相关证明信息，也可提供该标准的全文电子文档，注明该专利为标准必要专利说明所在页，并将该页截图。");
                    ArrayList<HashMap<String, Object>> list121 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data121 = new HashMap<String, Object>();
                    HashMap<String, Object> data1212 = new HashMap<String, Object>();
                    HashMap<String, Object> data1213 = new HashMap<String, Object>();
                    HashMap<String, Object> data1214 = new HashMap<String, Object>();
                    data121.put("id", "国际标准必要专利");
                    data121.put("name", "国际标准必要专利");
                    data1212.put("id", "国家标准必要专利");
                    data1212.put("name", "国家标准必要专利");
                    data1213.put("id", "行业标准必要专利");
                    data1213.put("name", "行业标准必要专利");
                    data1214.put("id", "其他");
                    data1214.put("name", "其他");
                    list121.add(data121);
                    list121.add(data1212);
                    list121.add(data1213);
                    list121.add(data1214);
                    map12.put("expertAffirmList", list121);
                    map12.put("expertAffirm", "");
                    map12.put("score", "");
                    map12.put("expertAffirmType", "1");
                    List.add(map12);

                    result.put("values", List);
                }

                if ("patentLevelPoint".equals(fieldName)) {
                    Map<String, Object> map13 = new HashMap<String, Object>();
                    map13.put("type", "patentLevelPoint");
                    map13.put("title", "专利技术水平评分");
                    map13.put("id", "");
                    map13.put("orderNumber", "13");
                    map13.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map13.put("evalIndex", "技术水平");
                    map13.put("evalWeight", "4");
                    map13.put("evalExplain", "评审专利技术水平情况，本项最高得4分。分为四个等级。\n" +
                            "1、国际领先4分，国际先进3分，国内领先2分，国内先进1分，其他不得分（专家根据论证资料无法判断的不得分）。\n" +
                            "注：①国际领先指在世界范围内，该专利技术的核心指标领先于该领域其他先进技术的相应指标。国际先进指在世界范围内，该专利技术的核心指标达到该领域其他先进技术的相应指标。国内领先指在全国范围内，该专利技术的核心指标领先于该领域其他先进技术的相应指标。国内先进指在全国范围内，该专利技术的核心指标达到该领域其他先进技术的相应指标。\n" +
                            "②若为国际领先、国际先进等级，分析该专利在国际范围内的技术地位，与国际同类技术进行比较，分析是否达到国际领先水平（国际领先要求有PCT专利）；若为国内领先、国内先进等级，分析该专利在国内的先进程度，与国内现有相似专利的技术进行比较。\n" +
                            "③专家根据论证材料判断专利所处技术等级，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list131 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data131 = new HashMap<String, Object>();
                    HashMap<String, Object> data1312 = new HashMap<String, Object>();
                    HashMap<String, Object> data1313 = new HashMap<String, Object>();
                    HashMap<String, Object> data1314 = new HashMap<String, Object>();
                    HashMap<String, Object> data1315 = new HashMap<String, Object>();
                    data131.put("id", "国际领先");
                    data131.put("name", "国际领先");
                    data1312.put("id", "国际先进");
                    data1312.put("name", "国际先进");
                    data1313.put("id", "国内领先");
                    data1313.put("name", "国内领先");
                    data1314.put("id", "国内先进");
                    data1314.put("name", "国内先进");
                    data1315.put("id", "其他");
                    data1315.put("name", "其他");
                    list131.add(data131);
                    list131.add(data1312);
                    list131.add(data1313);
                    list131.add(data1314);
                    list131.add(data1315);
                    map13.put("expertAffirmList", list131);
                    map13.put("expertAffirm", "");
                    map13.put("score", "");
                    map13.put("expertAffirmType", "1");
                    List.add(map13);

                    result.put("values", List);
                }


                if ("patentPracticalitPoint".equals(fieldName)) {
                    Map<String, Object> map14 = new HashMap<String, Object>();
                    map14.put("type", "patentPracticalitPoint");
                    map14.put("title", "专利实用性评分");
                    map14.put("id", "");
                    map14.put("orderNumber", "14");
                    map14.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map14.put("evalIndex", "实用性");
                    map14.put("evalWeight", "5");
                    map14.put("evalExplain", "评审专利技术的实用性，本项最高得5分。专利技术的实用性是指专利技术解决公司生产运营过程中实际问题的能力或提升公司产品竞争力的能力，分为三个等级。\n" +
                            "1、实用性强5分，适中3分，一般1分，其他不得分（专家根据论证资料无法判断的不得分）。\n" +
                            "注：①若是解决公司生产运营过程中的实际问题，请阐述解决的具体问题和成效。\n" +
                            "②若对公司产品竞争力提升有贡献的，请说明提升市场竞争力的具体产品和市场竞争力的变化情况。\n" +
                            "③专家依据论证资料判断专利的实用性等级。");
                    ArrayList<HashMap<String, Object>> list141 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data141 = new HashMap<String, Object>();
                    HashMap<String, Object> data1412 = new HashMap<String, Object>();
                    HashMap<String, Object> data1413 = new HashMap<String, Object>();
                    HashMap<String, Object> data1414 = new HashMap<String, Object>();
                    HashMap<String, Object> data1415 = new HashMap<String, Object>();
                    data141.put("id", "实用性强");
                    data141.put("name", "实用性强");
                    data1412.put("id", "适中");
                    data1412.put("name", "适中");
                    data1413.put("id", "一般");
                    data1413.put("name", "一般");
                    data1415.put("id", "其他");
                    data1415.put("name", "其他");
                    list141.add(data141);
                    list141.add(data1412);
                    list141.add(data1413);
                    list141.add(data1415);
                    map14.put("expertAffirmList", list141);
                    map14.put("expertAffirm", "");
                    map14.put("score", "");
                    map14.put("expertAffirmType", "1");
                    List.add(map14);

                    result.put("values", List);
                }

                if ("patentOriginalityPoint".equals(fieldName)) {
                    Map<String, Object> map15 = new HashMap<String, Object>();
                    map15.put("type", "patentOriginalityPoint");
                    map15.put("title", "专利原创性评分");
                    map15.put("id", "");
                    map15.put("orderNumber", "15");
                    map15.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map15.put("evalIndex", "原创性");
                    map15.put("evalWeight", "3");
                    map15.put("evalExplain", "评审专利技术的原创性，本项最高得3分。专利技术的原创性是指专利技术所具有的创造性和新颖程度，分为三个等级。\n" +
                            "1、原创型专利3分，改进型专利2分，集成型专利1分，其他不得分（专家根据论证资料无法判断的不得分）。\n" +
                            "注：①原创型专利指完全由发明人自主创造的全新技术方案，与已有技术有明显区别，对相关领域可能产生重大影响，具有高度的创造性和新颖性。改进型专利，指在已有技术的基础上进行改进和优化的专利，可能提高了性能、降低了成本等。集成型专利，指将多个已有技术集成在一起形成的新的技术方案，产生了协同效应或新的功能，可能涉及多个领域的技术。\n" +
                            "②请根据填写的专利原创性等级进行论证，主要与现有技术进行比较，尤其要与引用专利（详见国家知识产权局）进行比较。\n" +
                            "③专家依据论证资料判断专利的原创性等级。");
                    ArrayList<HashMap<String, Object>> list151 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data151 = new HashMap<String, Object>();
                    HashMap<String, Object> data1512 = new HashMap<String, Object>();
                    HashMap<String, Object> data1513 = new HashMap<String, Object>();
                    HashMap<String, Object> data1514 = new HashMap<String, Object>();
                    HashMap<String, Object> data1515 = new HashMap<String, Object>();
                    data151.put("id", "原创型专利");
                    data151.put("name", "原创型专利");
                    data1512.put("id", "改进型专利");
                    data1512.put("name", "改进型专利");
                    data1513.put("id", "集成型专利");
                    data1513.put("name", "集成型专利");
                    data1515.put("id", "其他");
                    data1515.put("name", "其他");
                    list151.add(data151);
                    list151.add(data1512);
                    list151.add(data1513);
                    list151.add(data1515);
                    map15.put("expertAffirmList", list151);
                    map15.put("expertAffirm", "");
                    map15.put("score", "");
                    map15.put("expertAffirmType", "1");
                    List.add(map15);

                    result.put("values", List);
                }


                if ("patentMaturityPoint".equals(fieldName)) {
                    Map<String, Object> map16 = new HashMap<String, Object>();
                    map16.put("type", "patentMaturityPoint");
                    map16.put("title", "专利成熟度评分");
                    map16.put("id", "");
                    map16.put("orderNumber", "16");
                    map16.put("evalDimension", "技术先进性\n" +
                            "（30分)");
                    map16.put("evalIndex", "成熟度");
                    map16.put("evalWeight", "5");
                    map16.put("evalExplain", "评审专利技术的成熟度，本项最高得5分。专利技术的成熟度是指专利技术目前所处的发展阶段，分为三个等级。\n" +
                            "1、初期阶段得1分，中期阶段得3分，成熟应用阶段得5分，其他不得分（专家根据论证资料无法判断的不得分）。\n" +
                            "注：①初期阶段指专利技术尚处于实验室、小试等初期阶段。中期阶段指专利技术直接用于生产前，为从技术上进一步改进产品、工艺或生产过程而进行的中间试验（中试）；为进行产品定型设计，获取生产所需技术参数而制备的样机、试样；为广泛推广而作的示范。成熟应用阶段：指专利技术已转化为成熟产品或服务，能够工业化生产、并正式投入商业应用。\n" +
                            "②若为《附件12：科技成果推广状态清单》内的专利，以2024年7月实际项目的拍照数据为准，其中“成果推广状态”为“A:规模推广中”可视为“成熟应用”，“B:试点示范中”可视为“中期阶段”，其它推广状态视为“初期阶段”。\n" +
                            "③若为《附件12：科技成果推广状态清单》外的专利，须提供成果对应产品实物及实际应用场景证明材料，初级阶段提供实验室或小试数据，中期阶段提供中试或样机或试点数据，成熟应用阶段提供工业化生产或商业应用证明。\n" +
                            "④专家依据论证资料判断专利的成熟度等级。");
                    ArrayList<HashMap<String, Object>> list161 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data161 = new HashMap<String, Object>();
                    HashMap<String, Object> data1612 = new HashMap<String, Object>();
                    HashMap<String, Object> data1613 = new HashMap<String, Object>();
                    HashMap<String, Object> data1614 = new HashMap<String, Object>();
                    HashMap<String, Object> data1615 = new HashMap<String, Object>();
                    data161.put("id", "初期阶段");
                    data161.put("name", "初期阶段");
                    data1612.put("id", "中期阶段");
                    data1612.put("name", "中期阶段");
                    data1613.put("id", "成熟应用阶段");
                    data1613.put("name", "成熟应用阶段");
                    data1615.put("id", "其他");
                    data1615.put("name", "其他");
                    list161.add(data161);
                    list161.add(data1612);
                    list161.add(data1613);
                    list161.add(data1615);
                    map16.put("expertAffirmList", list161);
                    map16.put("expertAffirm", "");
                    map16.put("score", "");
                    map16.put("expertAffirmType", "1");
                    List.add(map16);

                    result.put("values", List);
                }

                if ("applyRangePoint".equals(fieldName)) {
                    boolean flag = true;
                    String user = (String) formDataService.getProcessFieldValue(processId, "declareName");
                    if (StringUtils.isNotBlank(user)) {
                        Map<String, String> map = auditSummaryService.selectUserCity(user);
                        if (map.size() > 0) {
                            String data = map.get("data");
                            if ("总部".equals(data)) {
                                flag = false;
                            }
                        }
                    }


                    if ("applyRangePoint".equals(fieldName)) {
                        Map<String, Object> map17 = new HashMap<String, Object>();
                        map17.put("type", "applyRangePoint");
                        map17.put("title", "应用范围评分");
                        map17.put("id", "");
                        map17.put("orderNumber", "17");
                        map17.put("evalDimension", "专利运用情况\n" +
                                "（35分）");
                        map17.put("evalIndex", "应用范围(总部)");
                        map17.put("evalWeight", "7");
                        map17.put("evalExplain", "评审专利的应用范围，本项最高得7分。\n" +
                                "1、总部部门、直属单位申报的专利，根据该专利在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=7*省级分公司渗透率，其中省级分公司渗透率=（全国推广的省级分公司数量/31）* 100%，y代表得分。\n" +
                                "2、省级分公司申报的专利，根据该专利在本省应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=6*省内地市级分公司渗透率，其中省内地市级分公司渗透率=（本省推广的地市级分公司数量/本省地市级分公司总数）* 100%，y代表得分。\n" +
                                "3、省级分公司专利跨省应用推广的，0.5分/省，累计不超过1分。\n" +
                                "注：①填写推广范围数据。总部部门、直属单位申报的专利填写省级分公司渗透率（%），省级分公司专利填写省内地市级分公司渗透率和全国范围内应用推广的省级分公司数量；渗透率保留两位小数。\n" +
                                "②评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                        map17.put("expertAffirmList", null);
                        map17.put("expertAffirm", "");
                        map17.put("score", "");
                        map17.put("expertAffirmType", "2");

                        Map<String, Object> map18 = new HashMap<String, Object>();
                        map18.put("type", "applyRangePoint");
                        map18.put("title", "应用范围评分");
                        map18.put("id", "");
                        map18.put("orderNumber", "18");
                        map18.put("evalDimension", "专利运用情况\n" +
                                "（35分）");
                        map18.put("evalIndex", "应用范围(地市)");
                        map18.put("evalWeight", "7");
                        map18.put("evalExplain", "评审专利的应用范围，本项最高得7分。\n" +
                                "1、总部部门、直属单位申报的专利，根据该专利在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=7*省级分公司渗透率，其中省级分公司渗透率=（全国推广的省级分公司数量/31）* 100%，y代表得分。\n" +
                                "2、省级分公司申报的专利，根据该专利在本省应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=6*省内地市级分公司渗透率，其中省内地市级分公司渗透率=（本省推广的地市级分公司数量/本省地市级分公司总数）* 100%，y代表得分。\n" +
                                "3、省级分公司专利跨省应用推广的，0.5分/省，累计不超过1分。\n" +
                                "注：①填写推广范围数据。总部部门、直属单位申报的专利填写省级分公司渗透率（%），省级分公司专利填写省内地市级分公司渗透率和全国范围内应用推广的省级分公司数量；渗透率保留两位小数。\n" +
                                "②评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                        map18.put("expertAffirmList", null);
                        map18.put("expertAffirm", "");
                        map18.put("score", "");
                        map18.put("expertAffirmType", "2");


                        Map<String, Object> map19 = new HashMap<String, Object>();
                        map19.put("type", "applyRangePoint");
                        map19.put("title", "应用范围评分");
                        map19.put("id", "");
                        map19.put("orderNumber", "19");
                        map19.put("evalDimension", "专利运用情况\n" +
                                "（35分）");
                        map19.put("evalIndex", "应用范围(省分数量)");
                        map19.put("evalWeight", "7");
                        map19.put("evalExplain", "评审专利的应用范围，本项最高得7分。\n" +
                                "1、总部部门、直属单位申报的专利，根据该专利在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=7*省级分公司渗透率，其中省级分公司渗透率=（全国推广的省级分公司数量/31）* 100%，y代表得分。\n" +
                                "2、省级分公司申报的专利，根据该专利在本省应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=6*省内地市级分公司渗透率，其中省内地市级分公司渗透率=（本省推广的地市级分公司数量/本省地市级分公司总数）* 100%，y代表得分。\n" +
                                "3、省级分公司专利跨省应用推广的，0.5分/省，累计不超过1分。\n" +
                                "注：①填写推广范围数据。总部部门、直属单位申报的专利填写省级分公司渗透率（%），省级分公司专利填写省内地市级分公司渗透率和全国范围内应用推广的省级分公司数量；渗透率保留两位小数。\n" +
                                "②评审专家对填报数据进行审核并认定，最终结果以专家评定为准。");
                        map19.put("expertAffirmList", null);
                        map19.put("expertAffirm", "");
                        map19.put("score", "");
                        map19.put("expertAffirmType", "2");


                        if (!flag) {
                            List.add(map17);
                        } else {
                            List.add(map18);
                            List.add(map19);
                        }

                        result.put("values", List);
                    }
                }
                if ("economicBenefitsPoint".equals(fieldName)) {
                    Map<String, Object> map20 = new HashMap<String, Object>();
                    map20.put("type", "economicBenefitsPoint");
                    map20.put("title", "对内应用取得的经济收益评分");
                    map20.put("id", "");
                    map20.put("orderNumber", "20");
                    map20.put("evalDimension", "专利运用情况\n" +
                            "（35分））");
                    map20.put("evalIndex", "对内应用取得的经济收益");
                    map20.put("evalWeight", "15");
                    map20.put("evalExplain", "评审专利对内应用取得的经济收益，指通过自行实施，已经取得的合同/订单收入和节约的成本之和。\n" +
                            "1、按公式y=2*lg（x*10000）/（1+1/e^lgx）计算，x代表对内应用取得的经济收益（万元），y代表得分，本项最高15分。\n" +
                            "注：①填写该专利技术对内推广应用已取得的经济收益，单位：万元，保留两位小数。\n" +
                            "②请提供支持数据成立的客观佐证材料，并加盖申报单位公章。\n" +
                            "③专家对测算过程、测算依据及合理性进行评审，并按专家认定的结果计算得分。");
                    map20.put("expertAffirmList", null);
                    map20.put("expertAffirm", "");
                    map20.put("score", "");
                    map20.put("expertAffirmType", "2");
                    List.add(map20);
                    result.put("values", List);
                }

                if ("externalConversionPoint".equals(fieldName)) {
                    Map<String, Object> map21 = new HashMap<String, Object>();
                    map21.put("type", "externalConversionPoint");
                    map21.put("title", "对外转化取得的经济收益评分");
                    map21.put("id", "");
                    map21.put("orderNumber", "21");
                    map21.put("evalDimension", "专利运用情况\n" +
                            "（35分）");
                    map21.put("evalIndex", "对外转化取得的经济收益");
                    map21.put("evalWeight", "10");
                    map21.put("evalExplain", "评审专利对外转化累计已经取得的经济收益，指通过专利许可、专利转让、合作实施、作价入股等方式向公司外部转化取得的合同收入。\n" +
                            "1、按公式y=lg（x*10000）/（1+1/e^lgx）计算，x代表对外转化已经取得的经济收益（万元），y代表得分，本项最高10分。\n" +
                            "注：①填写该专利对外转化方式及已取得的经济收益，单位：万元，保留两位小数。\n" +
                            "②请提供经济收益证明材料，并加盖申报单位公章。须提供与该专利强相关的对外转化合同关键页作为经济收益证明材料。\n" +
                            "③专家对测算过程、测算依据及合理性进行评审，并按专家认定的结果计算得分。");
                    map21.put("expertAffirmList", null);
                    map21.put("expertAffirm", "");
                    map21.put("score", "");
                    map21.put("expertAffirmType", "2");
                    List.add(map21);
                    result.put("values", List);
                }

                if ("marketProspectPoint".equals(fieldName)) {
                    Map<String, Object> map22 = new HashMap<String, Object>();
                    map22.put("type", "marketProspectPoint");
                    map22.put("title", "市场前景评分");
                    map22.put("id", "");
                    map22.put("orderNumber", "22");
                    map22.put("evalDimension", "专利运用情况\n" +
                            "（35分）");
                    map22.put("evalIndex", "市场前景");
                    map22.put("evalWeight", "3");
                    map22.put("evalExplain", "评审专利的市场前景，指该专利未来三年预期能够取得的经济收益。本项最高得3分。\n" +
                            "1、预期收益5000万元及以上得3分；【1000，5000）万元，得2分；【100，1000）万元，得1分；100万元以下不得分。\n" +
                            "注：①填写该专利未来三年预期经济收益，单位：万元，保留两位小数。\n" +
                            "②应写明预期收益计算过程，并说明计算依据。\n" +
                            "③专家对测算过程、测算依据及合理性进行评审，并按专家评定的结果计算得分。");
                    map22.put("expertAffirmList", null);
                    map22.put("expertAffirm", "");
                    map22.put("score", "");
                    map22.put("expertAffirmType", "2");
                    List.add(map22);
                    result.put("values", List);
                }

                if ("policyAdaptabilPoint".equals(fieldName)) {
                    Map<String, Object> map23 = new HashMap<String, Object>();
                    map23.put("type", "policyAdaptabilPoint");
                    map23.put("title", "社会效益评分");
                    map23.put("id", "");
                    map23.put("orderNumber", "23");
                    map23.put("evalDimension", "社会效益\n" +
                            "（10分）");
                    map23.put("evalIndex", "政策适应性");
                    map23.put("evalWeight", "4");
                    map23.put("evalExplain", "评审专利技术在服务支撑国家重大战略、保护自然资源和生态环境、保护人民生命健康与福祉等方面所起到的作用，本项最高得4分。按照贡献程度分为三个等级。\n" +
                            "1、贡献显著4分，贡献较大3分，贡献一般1分\n" +
                            "注：①阐述该专利技术在服务支撑国家重大战略、保护自然资源和生态环境等方面所起到的作用。\n" +
                            "②专家依据论证资料判断该专利政策适应性等级水平，最终结果以专家评定为准。");
                    ArrayList<HashMap<String, Object>> list231 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data231 = new HashMap<String, Object>();
                    HashMap<String, Object> data2312 = new HashMap<String, Object>();
                    HashMap<String, Object> data2313 = new HashMap<String, Object>();
                    HashMap<String, Object> data2314 = new HashMap<String, Object>();
                    HashMap<String, Object> data2315 = new HashMap<String, Object>();
                    data231.put("id", "贡献显著");
                    data231.put("name", "贡献显著");
                    data2312.put("id", "贡献较大");
                    data2312.put("name", "贡献较大");
                    data2313.put("id", "贡献一般");
                    data2313.put("name", "贡献一般");
                    data2315.put("id", "其他");
                    data2315.put("name", "其他");
                    list231.add(data231);
                    list231.add(data2312);
                    list231.add(data2313);
                    list231.add(data2315);
                    map23.put("expertAffirmList", list231);
                    map23.put("expertAffirm", "");
                    map23.put("score", "");
                    map23.put("expertAffirmType", "1");
                    List.add(map23);

                    Map<String, Object> map24 = new HashMap<String, Object>();
                    map24.put("type", "policyAdaptabilPoint");
                    map24.put("title", "社会效益评分");
                    map24.put("id", "");
                    map24.put("orderNumber", "24");
                    map24.put("evalDimension", "社会效益\n" +
                            "（10分）");
                    map24.put("evalIndex", "产业促进");
                    map24.put("evalWeight", "3");
                    map24.put("evalExplain", "评审专利技术在推动行业技术进步，促进产业升级，提升社会数智化水平，提升公司行业影响力等方面所起到的作用，本项最高得3分。按照贡献程度分为三个等级。\n" +
                            "1、贡献显著3分，贡献较大2分，贡献一般1分\n" +
                            "注：①请阐述该专利技术在推动行业科技进步，促进产业升级、社会数智化转型等方面所起到的作用。\n" +
                            "②专家依据论证资料判断该专利对产业促进的贡献程度。");
                    ArrayList<HashMap<String, Object>> list241 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data241 = new HashMap<String, Object>();
                    HashMap<String, Object> data2412 = new HashMap<String, Object>();
                    HashMap<String, Object> data2413 = new HashMap<String, Object>();
                    HashMap<String, Object> data2414 = new HashMap<String, Object>();
                    HashMap<String, Object> data2415 = new HashMap<String, Object>();
                    data241.put("id", "贡献显著");
                    data241.put("name", "贡献显著");
                    data2412.put("id", "贡献较大");
                    data2412.put("name", "贡献较大");
                    data2413.put("id", "贡献一般");
                    data2413.put("name", "贡献一般");
                    data2415.put("id", "其他");
                    data2415.put("name", "其他");
                    list241.add(data241);
                    list241.add(data2412);
                    list241.add(data2413);
                    list241.add(data2415);
                    map24.put("expertAffirmList", list241);
                    map24.put("expertAffirm", "");
                    map24.put("score", "");
                    map24.put("expertAffirmType", "1");
                    List.add(map24);

                    Map<String, Object> map25 = new HashMap<String, Object>();
                    map25.put("type", "policyAdaptabilPoint");
                    map25.put("title", "社会效益评分");
                    map25.put("id", "");
                    map25.put("orderNumber", "25");
                    map25.put("evalDimension", "社会效益\n" +
                            "（10分）");
                    map25.put("evalIndex", "安全支撑");
                    map25.put("evalWeight", "3");
                    map25.put("evalExplain", "评审专利技术在保障国家、行业、公司安全等方面所起到的作用，本项最高得3分。按照贡献程度分为三个等级。\n" +
                            "1、贡献显著3分，贡献较大2分，贡献一般1分。\n" +
                            "注：①请阐述该专利技术在助力国家、行业、公司安全等方面所起到的作用。\n" +
                            "②专家依据论证资料判断该专利对安全方面的贡献程度。");
                    ArrayList<HashMap<String, Object>> list251 = new ArrayList<HashMap<String, Object>>();
                    HashMap<String, Object> data251 = new HashMap<String, Object>();
                    HashMap<String, Object> data2512 = new HashMap<String, Object>();
                    HashMap<String, Object> data2513 = new HashMap<String, Object>();
                    HashMap<String, Object> data2514 = new HashMap<String, Object>();
                    HashMap<String, Object> data2515 = new HashMap<String, Object>();
                    data251.put("id", "贡献显著");
                    data251.put("name", "贡献显著");
                    data2512.put("id", "贡献较大");
                    data2512.put("name", "贡献较大");
                    data2513.put("id", "贡献一般");
                    data2513.put("name", "贡献一般");
                    data2515.put("id", "其他");
                    data2515.put("name", "其他");
                    list251.add(data251);
                    list251.add(data2512);
                    list251.add(data2513);
                    list251.add(data2515);
                    map25.put("expertAffirmList", list251);
                    map25.put("expertAffirm", "");
                    map25.put("score", "");
                    map25.put("expertAffirmType", "1");
                    List.add(map25);

                    result.put("values", List);
                }
            }
            if ("科学技术进步奖专家评审流程".equals(processName)) {
                    if ("techInnovatePoint".equals(fieldName)) {
                        Map<String, Object> map1 = new HashMap<String, Object>();
                        map1.put("type", "techInnovatePoint");
                        map1.put("title", "技术创新度评分");
                        map1.put("id", "");
                        map1.put("orderNumber", "1");
                        map1.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map1.put("evalIndex", "技术创新度");
                        map1.put("evalWeight", "5");
                        map1.put("evalExplain", "评审项目成果的创新程度，本项最高得5分。分为三个等级。\n" +
                                "1、原始创新5分，改进创新3分，集成创新1分。\n" +
                                "2、原始创新指前所未有的重大科学发现、技术发明、原理性主导技术等创新成果，完全由申报人自主创造的全新技术方案，与已有技术有明显区别，对相关领域可能产生重大影响，具有高度的创造性和新颖性；改进创新指在完全掌握、消化吸收一门技术的基础上，对其进行创造性的发展，在已有技术的基础上进行改进和优化，可能提高了性能、降低了成本等；集成创新指将多个已有技术集成在一起形成的新的技术方案，产生了协同效应或新的功能，可能涉及多个领域的技术。\n" +
                                "注：①填写项目成果的创新程度最高等级。\n" +
                                "②请根据填写的等级进行论证。\n" +
                                "③专家根据论证材料判断项目成果创新度所属等级，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list11 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data11 = new HashMap<String, Object>();
                        HashMap<String, Object> data12 = new HashMap<String, Object>();
                        HashMap<String, Object> data13 = new HashMap<String, Object>();
                        HashMap<String, Object> data14 = new HashMap<String, Object>();
                        data11.put("id", "原始创新");
                        data11.put("name", "原始创新");
                        data12.put("id", "改进创新");
                        data12.put("name", "改进创新");
                        data13.put("id", "集成创新");
                        data13.put("name", "集成创新");
                        data14.put("id", "其他");
                        data14.put("name", "其他");
                        list11.add(data11);
                        list11.add(data12);
                        list11.add(data13);
                        list11.add(data14);
                        map1.put("expertAffirmList", list11);

                        map1.put("expertAffirm", "");
                        map1.put("score", "");
                        map1.put("expertAffirmType", "1");
                        List.add(map1);

                        result.put("values", List);
                    }

                    if ("techAdvancedPoint".equals(fieldName)) {
                        Map<String, Object> map2 = new HashMap<String, Object>();
                        map2.put("type", "techAdvancedPoint");
                        map2.put("title", "技术先进度评分");
                        map2.put("id", "");
                        map2.put("orderNumber", "2");
                        map2.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map2.put("evalIndex", "技术先进度");
                        map2.put("evalWeight", "5");
                        map2.put("evalExplain", "评审项目的技术先进度，本项最高得5分。分为四个等级。\n" +
                                "1、国际领先5分，国际先进4分，国内领先3分，国内先进2分，其他不得分（论证资料不清晰，专家无法判断的也不得分）。\n" +
                                "2、国际领先指在世界范围内，该项目的核心指标领先于该领域其他先进技术的相应指标；国际先进指在世界范围内，该项目的核心指标达到该领域其他先进技术的相应指标；国内领先指在全国范围内，该项目的核心指标领先于该领域其他先进技术的相应指标；国内先进指在全国范围内，该项目的核心指标达到该领域其他先进技术的相应指标。\n" +
                                "注：①填写项目核心技术先进度最高等级。\n" +
                                "②提供项目成果技术先进度的论证资料，主要围绕项目的核心技术指标，与国际和国内相似技术进行比较。\n" +
                                "③专家根据论证资料判断项目成果先进度等级，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list21 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data21 = new HashMap<String, Object>();
                        HashMap<String, Object> data22 = new HashMap<String, Object>();
                        HashMap<String, Object> data23 = new HashMap<String, Object>();
                        HashMap<String, Object> data24 = new HashMap<String, Object>();
                        HashMap<String, Object> data25 = new HashMap<String, Object>();
                        data21.put("id", "国际领先");
                        data21.put("name", "国际领先");
                        data22.put("id", "国际先进");
                        data22.put("name", "国际先进");
                        data23.put("id", "国内领先");
                        data23.put("name", "国内领先");
                        data25.put("id", "国内先进");
                        data25.put("name", "国内先进");
                        data24.put("id", "其他");
                        data24.put("name", "其他");
                        list21.add(data21);
                        list21.add(data22);
                        list21.add(data23);
                        list21.add(data25);
                        list21.add(data24);
                        map2.put("expertAffirmList", list21);

                        map2.put("expertAffirm", "");
                        map2.put("score", "");
                        map2.put("expertAffirmType", "1");
                        List.add(map2);

                        result.put("values", List);
                    }
                    if ("usabilityPoint".equals(fieldName)) {
                        Map<String, Object> map3 = new HashMap<String, Object>();
                        map3.put("type", "usabilityPoint");
                        map3.put("title", "实用性评分");
                        map3.put("id", "");
                        map3.put("orderNumber", "3");
                        map3.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map3.put("evalIndex", "实用性");
                        map3.put("evalWeight", "5");
                        map3.put("evalExplain", "评审项目成果的实用性，本项最高得5分。分为三个等级。\n" +
                                "1、实用性强5分，适中3分，一般1分。\n" +
                                "2、项目成果的实用性是指项目成果解决公司生产与运营过程中实际问题，或提升公司产品竞争力的能力。\n" +
                                "注：①填写项目成果的实用性最高等级。\n" +
                                "②如果该项目成果致力于解决公司实际问题，请阐述解决的具体问题和成效；如果项目成果对公司产品竞争力提升有贡献的，请说明提升市场竞争力的具体产品和市场竞争力的变化情况。\n" +
                                "③专家依据论证资料判断项目的实用性等级，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list31 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data21 = new HashMap<String, Object>();
                        HashMap<String, Object> data22 = new HashMap<String, Object>();
                        HashMap<String, Object> data23 = new HashMap<String, Object>();
                        HashMap<String, Object> data25 = new HashMap<String, Object>();
                        data21.put("id", "强");
                        data21.put("name", "强");
                        data22.put("id", "适中");
                        data22.put("name", "适中");
                        data23.put("id", "一般");
                        data23.put("name", "一般");
                        data25.put("id", "其他");
                        data25.put("name", "其他");
                        list31.add(data21);
                        list31.add(data22);
                        list31.add(data23);
                        list31.add(data25);
                        map3.put("expertAffirmList", list31);
                        map3.put("expertAffirm", "");
                        map3.put("score", "");
                        map3.put("expertAffirmType", "1");
                        List.add(map3);

                        result.put("values", List);
                    }
                    if ("autonomyPoint".equals(fieldName)) {
                        Map<String, Object> map4 = new HashMap<String, Object>();
                        map4.put("type", "autonomyPoint");
                        map4.put("title", "自主性评分");
                        map4.put("id", "");
                        map4.put("orderNumber", "4");
                        map4.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map4.put("evalIndex", "自主性");
                        map4.put("evalWeight", "5");
                        map4.put("evalExplain", "评审研发项目成果自主掌控的程度，本项最高得5分。\n" +
                                "1、完全独立自主研发，委托研发费用占比20%及以下的5分；合作研发，委托研发费用占比（20%-50%】的3分；委外研发，委托研发费用占比（50%-80%】的1分；委托研发费用占比80%以上不得分\n" +
                                "注：①填写该项目委托研发费用占比，单位：%。\n" +
                                "②提供该项目委托研发费用、实际研发投入总金额。实际研发投入总金额数据，2022年的研发项目请与总部科创部联系；2022年以前的研发项目，以研发项目立项签报或总经理办公会审批文件为准。\n" +
                                "③专家依据论证资料判断项目的委托研发费用占比水平，最终结果以专家评定为准。");
                        map4.put("expertAffirmList", null);
                        map4.put("expertAffirm", "");
                        map4.put("score", "");
                        map4.put("expertAffirmType", "2");
                        List.add(map4);

                        result.put("values", List);
                    }
                    if ("OutcomeOutputPoint".equals(fieldName)) {
                        Map<String, Object> map5 = new HashMap<String, Object>();
                        map5.put("type", "OutcomeOutputPoint");
                        map5.put("title", "成果产出评分");
                        map5.put("id", "");
                        map5.put("orderNumber", "5");
                        map5.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map5.put("evalIndex", "成果产出");
                        map5.put("evalWeight", "10");
                        map5.put("evalExplain", "评审项目的成果产出数量。包含五大类成果，计分标准分别为：①硬件产品：定型产品 2分/类，产品样机1分/类；②软件2分/个，算法1分/个（软件与算法不得重复计算）；③标准：国际标准或国家标准2分/个，行业标准1.5分/个，地方标准或企业标准1分/个；④知识产权：发明专利，获得授权2分/个、申请1分/个 ；⑤技术报告：指导意见、技术方案0.5分/个；⑥其他成果不计分。本项最高得10分。\n" +
                                "1、计算公式为y=∑成果产出数量*计分标准，y代表得分\n" +
                                "注：①填写该项目的成果产出得分，并提供各类成果产出情况，包括成果名称、类型（硬件产品、软件及算法、标准、知识产权、技术报告等五大类20小类）、对应的研发项目名称（详见《附件12：科技成果推广状态清单》）。\n" +
                                "②如与《附件12：科技成果推广状态清单》数据不一致，请提交本单位上年成果输出情况。\n" +
                                "③未纳入《附件12：科技成果推广状态清单》的项目，须按照清单样式提供项目可计分成果证明。\n" +
                                "④专家根据论证材料评判认定指标值，最终结果以专家评定为准。");
                        map5.put("expertAffirmList", null);
                        map5.put("expertAffirm", "");
                        map5.put("score", "");
                        map5.put("expertAffirmType", "2");
                        List.add(map5);

                        result.put("values", List);
                    }
                    if ("techMaturityPoint".equals(fieldName)) {
                        Map<String, Object> map6 = new HashMap<String, Object>();
                        map6.put("type", "techMaturityPoint");
                        map6.put("title", "技术成熟度评分");
                        map6.put("id", "");
                        map6.put("orderNumber", "6");
                        map6.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map6.put("evalIndex", "技术成熟度");
                        map6.put("evalWeight", "5");
                        map6.put("evalExplain", "评审项目成果的成熟度，本项最高得5分。分为三个等级。\n" +
                                "1、初期阶段得1分，中期阶段得3分，成熟应用阶段得5分。\n" +
                                "2、初期阶段指项目成果尚处于实验室、小试等初期阶段。中期阶段指项目成果直接用于生产前，为从技术上进一步改进产品、工艺或生产过程而进行的中间试验（中试）；为进行产品定型设计，获取生产所需技术参数而制备的样机、试样；为广泛推广而作的示范。成熟应用阶段指项目成果已转化为成熟产品或服务，能够工业化生产、并正式投入商业应用。\n" +
                                "注：①填写项目成果技术成熟度最高等级。\n" +
                                "②请提供关于成果成熟度所处发展阶段的证明材料，《附件12：科技成果推广状态清单》清单内的项目，按实际项目的数据提供，其中“成果推广状态”为“A:规模推广中”可视为“成熟应用”，“B:试点示范中”可视为“中期阶段”，其它推广状态视为初期阶段；《附件12：科技成果推广状态清单》清单外的项目，以支撑材料形式提供证明材料。\n" +
                                "③专家依据论证资料判断项目成果的成熟度等级，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list33 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data21 = new HashMap<String, Object>();
                        HashMap<String, Object> data22 = new HashMap<String, Object>();
                        HashMap<String, Object> data23 = new HashMap<String, Object>();
                        HashMap<String, Object> data25 = new HashMap<String, Object>();
                        data21.put("id", "初期阶段");
                        data21.put("name", "初期阶段");
                        data22.put("id", "中期阶段");
                        data22.put("name", "中期阶段");
                        data23.put("id", "成熟应用阶段");
                        data23.put("name", "成熟应用阶段");
                        data25.put("id", "其他");
                        data25.put("name", "其他");
                        list33.add(data21);
                        list33.add(data22);
                        list33.add(data23);
                        list33.add(data25);
                        map6.put("expertAffirmList", list33);
                        map6.put("expertAffirm", "");
                        map6.put("score", "");
                        map6.put("expertAffirmType", "1");
                        List.add(map6);

                        result.put("values", List);
                    }
                    if ("scienceAwardPoint".equals(fieldName)) {
                        Map<String, Object> map7 = new HashMap<String, Object>();
                        map7.put("type", "scienceAwardPoint");
                        map7.put("title", "科技奖项评分");
                        map7.put("id", "");
                        map7.put("orderNumber", "7");
                        map7.put("evalDimension", "技术价值\n" +
                                "（45分）");
                        map7.put("evalIndex", "科技奖项");
                        map7.put("evalWeight", "10");
                        map7.put("evalExplain", "评审项目成果获得国家及省部级科技奖项情况，以本年度获得证书为准。本项最高得10分。\n" +
                                "1、以第一完成单位获得国家科技进步奖：一等奖10分/项，二等奖8分/项，三等奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                                "2、以第一完成单位获得中国专利奖：金奖10分/项，银奖8分/项，优秀奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                                "3、以第一完成单位获得省、自治区、直辖市人民政府设立的省级科学技术奖：一等奖10分/项，二等奖8分/项，三等奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                                "4、以第一单位获得中国通信学会等社会性质的科学技术奖（见社会科技奖励目录https://www.nosta.gov.cn/pc/zh/shkjjl/jlmu/page_1.shtml）：一等奖10分/项，二等奖8分/项，三等奖6分/项；以非第一完成单位获得前述奖项的，相应分数按50%计。\n" +
                                "5、计算公式为y=∑获奖数量*计分标准，y代表得分。\n" +
                                "注：①填写该项目科技奖项指标得分，并提供项目成果获得国家及省部级科技奖项情况，包括奖项名称、等级、授予单位、授予时间等。\n" +
                                "②提供获奖证书扫描件，获奖证书应有奖励授予单位（部门）公章。\n" +
                                "③同一项目在一个年度内获多个奖项，按最高得分奖项计分，不累计。\n" +
                                "④专家根据论证材料评判认定科技奖项指标得分，最终结果以专家评定为准。");
                        map7.put("expertAffirmList", null);
                        map7.put("expertAffirm", "");
                        map7.put("score", "");
                        map7.put("expertAffirmType", "2");
                        List.add(map7);

                        result.put("values", List);
                    }
                    if ("achievementPromotionPoint".equals(fieldName)) {
                        Map<String, Object> map8 = new HashMap<String, Object>();
                        map8.put("type", "achievementPromotionPoint");
                        map8.put("title", "成果推广率评分");
                        map8.put("id", "");
                        map8.put("orderNumber", "8");
                        map8.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map8.put("evalIndex", "成果推广率");
                        map8.put("evalWeight", "7");
                        map8.put("evalExplain", "评审项目产出的成果推广比率，本项最高得7分。\n" +
                                "1、成果推广率=本项目产出的成果推广数量/本项目产出的成果数量。\n" +
                                "2、按公式y=7x计算得分，x代表推广率，y代表得分。\n" +
                                "注：①填写该项目的成果推广率，单位：%。\n" +
                                "②成果推广数量、成果产出数量以《附件12：科技成果推广状态清单》为准，成果推广数量指清单中推广状态为“规模推广中”及“试点示范中”成果的数量。\n" +
                                "③专家根据论证材料评判认定成果推广率，最终结果以专家评定为准。");
                        map8.put("expertAffirmList", null);
                        map8.put("expertAffirm", "");
                        map8.put("score", "");
                        map8.put("expertAffirmType", "2");
                        List.add(map8);
                        result.put("values", List);
                    }
                    if ("appliedRangePoint".equals(fieldName)) {
                        boolean flag = true;
                        String user = (String) formDataService.getProcessFieldValue(processId, "declareName");
                        if (StringUtils.isNotBlank(user)) {
                            Map<String, String> map = auditSummaryService.selectUserCity(user);
                            if (map.size() > 0) {
                                String data = map.get("data");
                                if ("总部".equals(data)) {
                                    flag = false;
                                }
                            }
                        }
                        Map<String, Object> map9 = new HashMap<String, Object>();
                        map9.put("type", "appliedRangePoint");
                        map9.put("title", "应用范围评分");
                        map9.put("id", "");
                        map9.put("orderNumber", "9");
                        map9.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map9.put("evalIndex", "应用范围(总部)");
                        map9.put("evalWeight", "10");
                        map9.put("evalExplain", "评审项目产出成果的应用范围，本项最高得10分。\n" +
                                "1、总部部门、直属单位申报的项目，根据该项目成果在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=10*省级分公司渗透率，其中省级分公司渗透率=应用推广的省级分公司数量（去重，取最大值）/31)*100%，y代表得分。\n" +
                                "2、省级分公司申报项目，基本得分根据该项目成果应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=9*省内地市级分公司渗透率，其中省内地市级分公司渗透率=应用推广的省内地市分公司数量（去重，取最大值）/本省地市总数)*100%，y代表得分。\n" +
                                "3、省级分公司申报项目，对成果跨省应用推广情况予以计分，计分标准为0.5分/省、累计不超过1分的标准。\n" +
                                "注：①填写应用范围数据。总部部门、直属单位项目填写该项目成果在全国应用推广的省级分公司渗透率（保留两位小数），省级分公司项目填写该项目成果在本省推广应用的省内地市级分公司渗透率（保留两位小数）、跨省应用推广的省级分公司数量。\n" +
                                "②专家根据论证材料评判认定应用范围数据，最终结果以专家评定为准。");
                        map9.put("expertAffirmList", null);
                        map9.put("expertAffirm", "");
                        map9.put("score", "");
                        map9.put("expertAffirmType", "2");

                        Map<String, Object> map10 = new HashMap<String, Object>();
                        map10.put("type", "appliedRangePoint");
                        map10.put("title", "应用范围评分");
                        map10.put("id", "");
                        map10.put("orderNumber", "10");
                        map10.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map10.put("evalIndex", "应用范围(地市)");
                        map10.put("evalWeight", "10");
                        map10.put("evalExplain", "评审项目产出成果的应用范围，本项最高得10分。\n" +
                                "1、总部部门、直属单位申报的项目，根据该项目成果在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=10*省级分公司渗透率，其中省级分公司渗透率=应用推广的省级分公司数量（去重，取最大值）/31)*100%，y代表得分。\n" +
                                "2、省级分公司申报项目，基本得分根据该项目成果应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=9*省内地市级分公司渗透率，其中省内地市级分公司渗透率=应用推广的省内地市分公司数量（去重，取最大值）/本省地市总数)*100%，y代表得分。\n" +
                                "3、省级分公司申报项目，对成果跨省应用推广情况予以计分，计分标准为0.5分/省、累计不超过1分的标准。\n" +
                                "注：①填写应用范围数据。总部部门、直属单位项目填写该项目成果在全国应用推广的省级分公司渗透率（保留两位小数），省级分公司项目填写该项目成果在本省推广应用的省内地市级分公司渗透率（保留两位小数）、跨省应用推广的省级分公司数量。\n" +
                                "②专家根据论证材料评判认定应用范围数据，最终结果以专家评定为准。");
                        map10.put("expertAffirmList", null);
                        map10.put("expertAffirm", "");
                        map10.put("score", "");
                        map10.put("expertAffirmType", "2");

                        Map<String, Object> map11 = new HashMap<String, Object>();
                        map11.put("type", "appliedRangePoint");
                        map11.put("title", "应用范围评分");
                        map11.put("id", "");
                        map11.put("orderNumber", "11");
                        map11.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map11.put("evalIndex", "应用范围(省分数量)");
                        map11.put("evalWeight", "10");
                        map11.put("evalExplain", "评审项目产出成果的应用范围，本项最高得10分。\n" +
                                "1、总部部门、直属单位申报的项目，根据该项目成果在全国应用推广的省级分公司渗透率线性计分，计算公式为：y=10*省级分公司渗透率，其中省级分公司渗透率=应用推广的省级分公司数量（去重，取最大值）/31)*100%，y代表得分。\n" +
                                "2、省级分公司申报项目，基本得分根据该项目成果应用推广的省内地市级分公司渗透率线性计分，计算公式为：y=9*省内地市级分公司渗透率，其中省内地市级分公司渗透率=应用推广的省内地市分公司数量（去重，取最大值）/本省地市总数)*100%，y代表得分。\n" +
                                "3、省级分公司申报项目，对成果跨省应用推广情况予以计分，计分标准为0.5分/省、累计不超过1分的标准。\n" +
                                "注：①填写应用范围数据。总部部门、直属单位项目填写该项目成果在全国应用推广的省级分公司渗透率（保留两位小数），省级分公司项目填写该项目成果在本省推广应用的省内地市级分公司渗透率（保留两位小数）、跨省应用推广的省级分公司数量。\n" +
                                "②专家根据论证材料评判认定应用范围数据，最终结果以专家评定为准。");
                        map11.put("expertAffirmList", null);
                        map11.put("expertAffirm", "");
                        map11.put("score", "");
                        map11.put("expertAffirmType", "2");

                        if (!flag) {
                            List.add(map9);
                        } else {
                            List.add(map10);
                            List.add(map11);
                        }
                        result.put("values", List);

                    }
                    if ("IncomeInputRatePoint".equals(fieldName)) {
                        Map<String, Object> map12 = new HashMap<String, Object>();
                        map12.put("type", "IncomeInputRatePoint");
                        map12.put("title", "收益投入比率评分");
                        map12.put("id", "");
                        map12.put("orderNumber", "12");
                        map12.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map12.put("evalIndex", "收益投入比率");
                        map12.put("evalWeight", "8");
                        map12.put("evalExplain", "评审项目的收益投入比率水平，本项最高得8分。\n" +
                                "1、收益投入比率指项目成果实现的总收益与项目研发投入的比率。收益投入比率=（成果转化取得的经济收益/实际研发投入总金额）* 100%。\n" +
                                "2、收益投入比率300%及以上得8分，【200%-300%）得5分，【100%-200%）得3分，【50%-100%）得1分，50%以下不得分。\n" +
                                "注：①填写该项目收益投入比率，单位：%。\n" +
                                "②专家根据论证材料评判认定收益投入比率，最终结果以专家评定为准。");
                        map12.put("expertAffirmList", null);
                        map12.put("expertAffirm", "");
                        map12.put("score", "");
                        map12.put("expertAffirmType", "2");
                        List.add(map12);
                        result.put("values", List);
                    }
                    if ("achieveTurnCostPoint".equals(fieldName)) {
                        Map<String, Object> map13 = new HashMap<String, Object>();
                        map13.put("type", "achieveTurnCostPoint");
                        map13.put("title", "成果转化取得的经济收益评分");
                        map13.put("id", "");
                        map13.put("orderNumber", "13");
                        map13.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map13.put("evalIndex", "成果转化取得的经济收益");
                        map13.put("evalWeight", "20");
                        map13.put("evalExplain", "评审项目成果在应用时间内取得的经济收益，包括已经取得的合同/订单收入和节约的成本之和。\n" +
                                "1、按公式y=2*lg（x*10000）/（1+1/e^lgx）计算得分，x代表成果转化取得的经济收益（万元），y代表得分，本项最高20分。\n" +
                                "注：①填写该项目成果转化已经取得的经济收益，单位：万元，保留两位小数。\n" +
                                "②提供支持数据成立的客观佐证材料，并加盖申报单位公章。\n" +
                                "③专家根据论证材料评判认定成果转化取得的经济收益值，最终结果以专家评定为准。");
                        map13.put("expertAffirmList", null);
                        map13.put("expertAffirm", "");
                        map13.put("score", "");
                        map13.put("expertAffirmType", "2");
                        List.add(map13);
                        result.put("values", List);
                    }
                    if ("marketProspectPoint".equals(fieldName)) {
                        Map<String, Object> map14 = new HashMap<String, Object>();
                        map14.put("type", "marketProspectPoint");
                        map14.put("title", "市场前景评分");
                        map14.put("id", "");
                        map14.put("orderNumber", "14");
                        map14.put("evalDimension", "经济价值\n" +
                                "（50分）");
                        map14.put("evalIndex", "市场前景");
                        map14.put("evalWeight", "5");
                        map14.put("evalExplain", "评审项目成果未来三年预期能够取得的经济收益。本项最高得5分。\n" +
                                "1、预期收益5000万元及以上得5分；【1000，5000）万元线性计分；【100，1000）万元，得1分；100万元以下不得分。\n" +
                                "注：①填写该项目成果未来三年预期经济收益，单位：万元，保留两位小数。\n" +
                                "②应写明预期收益计算过程，并说明计算依据。\n" +
                                "③专家根据论证材料评判认定市场前景，最终结果以专家评定为准。");
                        map14.put("expertAffirmList", null);
                        map14.put("expertAffirm", "");
                        map14.put("score", "");
                        map14.put("expertAffirmType", "2");
                        List.add(map14);
                        result.put("values", List);
                    }
                    if ("safeGuaranteePoint".equals(fieldName)) {
                        Map<String, Object> map15 = new HashMap<String, Object>();
                        map15.put("type", "safeGuaranteePoint");
                        map15.put("title", "社会价值评分");
                        map15.put("id", "");
                        map15.put("orderNumber", "15");
                        map15.put("evalDimension", "社会价值\n" +
                                "（10分）");
                        map15.put("evalIndex", "产业促进");
                        map15.put("evalWeight", "4");
                        map15.put("evalExplain", "评审项目成果在推动行业技术进步，促进产业升级，提升社会数智化水平，提升公司行业影响力等方面所起到的作用，本项最高得4分。按照贡献程度分为三个等级。\n" +
                                "1、贡献显著4分，贡献较大3分，贡献一般1分。\n" +
                                "注：①阐述该项目成果在产业促进方面所起到的作用。\n" +
                                "②专家依据论证资料评判认定该项目对产业促进的贡献程度，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list40 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data21 = new HashMap<String, Object>();
                        HashMap<String, Object> data22 = new HashMap<String, Object>();
                        HashMap<String, Object> data23 = new HashMap<String, Object>();
                        HashMap<String, Object> data25 = new HashMap<String, Object>();
                        data21.put("id", "贡献显著");
                        data21.put("name", "贡献显著");
                        data22.put("id", "贡献较大");
                        data22.put("name", "贡献较大");
                        data23.put("id", "贡献一般");
                        data23.put("name", "贡献一般");
                        data25.put("id", "其他");
                        data25.put("name", "其他");
                        list40.add(data21);
                        list40.add(data22);
                        list40.add(data23);
                        list40.add(data25);
                        map15.put("expertAffirmList", list40);
                        map15.put("expertAffirm", "");
                        map15.put("score", "");
                        map15.put("expertAffirmType", "1");
                        List.add(map15);

                        Map<String, Object> map16 = new HashMap<String, Object>();
                        map16.put("type", "safeGuaranteePoint");
                        map16.put("title", "社会价值评分");
                        map16.put("id", "");
                        map16.put("orderNumber", "16");
                        map16.put("evalDimension", "社会价值\n" +
                                "（10分）");
                        map16.put("evalIndex", "绿色发展");
                        map16.put("evalWeight", "3");
                        map16.put("evalExplain", "评审项目成果在节约资源、保护环境、促进生态文明建设、推进绿色低碳发展等方面所起到的作用，本项最高得3分。按照贡献程度分为三个等级。\n" +
                                "1、贡献显著3分，贡献较大2分，贡献一般1分。\n" +
                                "注：①阐述该项目成果在节约资源、保护环境、促进生态文明建设、推进绿色低碳发展等方面所起到的作用。\n" +
                                "②专家依据论证资料评判认定该项目对节约资源、保护环境、促进生态文明建设、推进绿色低碳发展等方面的贡献程度，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list401 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data211 = new HashMap<String, Object>();
                        HashMap<String, Object> data221 = new HashMap<String, Object>();
                        HashMap<String, Object> data231 = new HashMap<String, Object>();
                        HashMap<String, Object> data251 = new HashMap<String, Object>();
                        data211.put("id", "贡献显著");
                        data211.put("name", "贡献显著");
                        data221.put("id", "贡献较大");
                        data221.put("name", "贡献较大");
                        data231.put("id", "贡献一般");
                        data231.put("name", "贡献一般");
                        data251.put("id", "其他");
                        data251.put("name", "其他");
                        list401.add(data211);
                        list401.add(data221);
                        list401.add(data231);
                        list401.add(data251);
                        map16.put("expertAffirmList", list401);
                        map16.put("expertAffirm", "");
                        map16.put("score", "");
                        map16.put("expertAffirmType", "1");

                        List.add(map16);


                        Map<String, Object> map17 = new HashMap<String, Object>();
                        map17.put("type", "safeGuaranteePoint");
                        map17.put("title", "社会价值评分");
                        map17.put("id", "");
                        map17.put("orderNumber", "17");
                        map17.put("evalDimension", "社会价值\n" +
                                "（10分）");
                        map17.put("evalIndex", "安全支撑");
                        map17.put("evalWeight", "3");
                        map17.put("evalExplain", "评审项目成果在保障国家、行业、公司安全等方面所起到的作用，本项最高得3分。按照贡献程度分为三个等级。\n" +
                                "1、贡献显著3分，贡献较大2分，贡献一般1分。\n" +
                                "注：①阐述该项目成果在保证国家、行业、公司安全等方面所起到的作用。\n" +
                                "②专家依据论证资料评判认定该项目对安全方面的贡献程度，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list5 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data31 = new HashMap<String, Object>();
                        HashMap<String, Object> data32 = new HashMap<String, Object>();
                        HashMap<String, Object> data33 = new HashMap<String, Object>();
                        HashMap<String, Object> data35 = new HashMap<String, Object>();
                        data31.put("id", "贡献显著");
                        data31.put("name", "贡献显著");
                        data32.put("id", "贡献较大");
                        data32.put("name", "贡献较大");
                        data33.put("id", "贡献一般");
                        data33.put("name", "贡献一般");
                        data35.put("id", "其他");
                        data35.put("name", "其他");
                        list5.add(data31);
                        list5.add(data32);
                        list5.add(data33);
                        list5.add(data35);
                        map17.put("expertAffirmList", list5);
                        map17.put("expertAffirm", "");
                        map17.put("score", "");
                        map17.put("expertAffirmType", "1");
                        List.add(map17);


                        result.put("values", List);
                    }
                    if ("countryStrategyPoint".equals(fieldName)) {
                        Map<String, Object> map18 = new HashMap<String, Object>();
                        map18.put("type", "countryStrategyPoint");
                        map18.put("title", "战略价值评分");
                        map18.put("id", "");
                        map18.put("orderNumber", "18");
                        map18.put("evalDimension", "战略价值\n" +
                                "（15分）");
                        map18.put("evalIndex", "企业战略支撑");
                        map18.put("evalWeight", "8");
                        map18.put("evalExplain", "评审项目成果在支撑公司“一体两翼”发展战略，助力公司业务发展、服务质量改善、核心竞争力提升等方面所起到的作用，本项最高得8分。按照贡献程度分为四个等级。\n" +
                                "1、贡献非常显著8分，贡献显著5分，贡献较大3分，贡献一般1分。\n" +
                                "注：①阐述该项目成果服务支撑公司发展战略情况。\n" +
                                "②专家依据论证资料评判认定该项目对企业发展战略的支撑程度，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list43 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data41 = new HashMap<String, Object>();
                        HashMap<String, Object> data42 = new HashMap<String, Object>();
                        HashMap<String, Object> data43 = new HashMap<String, Object>();
                        HashMap<String, Object> data45 = new HashMap<String, Object>();
                        HashMap<String, Object> data26 = new HashMap<String, Object>();
                        data41.put("id", "贡献非常显著");
                        data41.put("name", "贡献非常显著");
                        data42.put("id", "贡献显著");
                        data42.put("name", "贡献显著");
                        data43.put("id", "贡献较大");
                        data43.put("name", "贡献较大");
                        data45.put("id", "其他");
                        data45.put("name", "其他");
                        data26.put("id", "贡献一般");
                        data26.put("name", "贡献一般");
                        list43.add(data41);
                        list43.add(data42);
                        list43.add(data43);
                        list43.add(data26);
                        list43.add(data45);
                        map18.put("expertAffirmList", list43);
                        map18.put("expertAffirm", "");
                        map18.put("score", "");
                        map18.put("expertAffirmType", "1");
                        List.add(map18);

                        Map<String, Object> map19 = new HashMap<String, Object>();
                        map19.put("type", "countryStrategyPoint");
                        map19.put("title", "战略价值评分");
                        map19.put("id", "");
                        map19.put("orderNumber", "19");
                        map19.put("evalDimension", "战略价值\n" +
                                "（15分）");
                        map19.put("evalIndex", "国家战略支撑");
                        map19.put("evalWeight", "7");
                        map19.put("evalExplain", "评审项目成果在服务支撑国家重大战略、保护人民生命健康与福祉方面所起到的作用，本项最高得7分。按照贡献程度分为四个等级。\n" +
                                "1、贡献非常显著7分，贡献显著5分，贡献较大3分，贡献一般1分。\n" +
                                "注：①阐述该项目成果服务支撑国家重大战略情况。\n" +
                                "②专家依据论证资料评判认定该项目对国家重大战略的服务支撑程度，最终结果以专家评定为准。");
                        ArrayList<HashMap<String, Object>> list53 = new ArrayList<HashMap<String, Object>>();
                        HashMap<String, Object> data51 = new HashMap<String, Object>();
                        HashMap<String, Object> data52 = new HashMap<String, Object>();
                        HashMap<String, Object> data53 = new HashMap<String, Object>();
                        HashMap<String, Object> data55 = new HashMap<String, Object>();
                        HashMap<String, Object> data56 = new HashMap<String, Object>();
                        data51.put("id", "贡献非常显著");
                        data51.put("name", "贡献非常显著");
                        data52.put("id", "贡献显著");
                        data52.put("name", "贡献显著");
                        data53.put("id", "贡献较大");
                        data53.put("name", "贡献较大");
                        data55.put("id", "其他");
                        data55.put("name", "其他");
                        data56.put("id", "贡献一般");
                        data56.put("name", "贡献一般");
                        list53.add(data51);
                        list53.add(data52);
                        list53.add(data53);
                        list53.add(data56);
                        list53.add(data55);
                        map19.put("expertAffirmList", list53);
                        map19.put("expertAffirm", "");
                        map19.put("score", "");
                        map19.put("expertAffirmType", "1");
                        List.add(map19);


                        result.put("values", List);
                    }
            }
        } else {
                ArrayList<Map<String, Object>> ViewList = new ArrayList<Map<String, Object>>();
                for (PerliJudgingScore perliJudgingScore : list) {
                    Map<String, Object> map = new HashMap<String, Object>();
                    map.put("type", perliJudgingScore.getType());
                    map.put("title", perliJudgingScore.getTitle());
                    map.put("id", perliJudgingScore.getId_());
                    map.put("orderNumber", perliJudgingScore.getOrderNumber());
                    map.put("evalDimension", perliJudgingScore.getEvalDimension());
                    map.put("evalIndex", perliJudgingScore.getEvalIndex());
                    map.put("evalWeight", perliJudgingScore.getEvalWeight());
                    map.put("evalExplain", perliJudgingScore.getEvalExplain());
                    map.put("expertAffirm", perliJudgingScore.getExpertAffirm());
                    if (perliJudgingScore.getExpertAffirmList() != null) {
                        Gson gson = new Gson();
                        List<Map<String, String>> data = gson.fromJson(perliJudgingScore.getExpertAffirmList(), new TypeToken<List<Map<String, String>>>() {
                        }.getType());
                        map.put("expertAffirmList", data);
                    }

                    map.put("expertAffirmType", perliJudgingScore.getExpertAffirmType());
                    map.put("score", perliJudgingScore.getScore());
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
        perliJudgingScoreService.saveMaterial(processInfo, array);
        return "1";
    }
}
