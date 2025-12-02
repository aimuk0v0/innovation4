package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDeclarePersonDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.AwardFormalDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.PerliJudgingScoreDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.PerliJudgingScore;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:初评发起
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional(propagation = Propagation.REQUIRED,rollbackFor = Exception.class)
public class PerliJudgingScoreService extends BaseService<PerliJudgingScore> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");


    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormalCollectDao formalCollectDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private EligibilityReviewSituationDao eligibilityReviewSituationDao;
    @Autowired
    private PerliJudgingScoreDao perliJudgingScoreDao;
    @Autowired
    private AwardFormalDao awardFormalDao;
    @Autowired
    private AwardDeclarePersonDao awardDeclarePersonDao;
    @Autowired
    private ExpertReviewCollectService expertReviewCollectService;
    @Autowired
    private ExpertGroupAssignService expertGroupAssignService;
    @Override
    protected BaseDao<PerliJudgingScore> getDao() {
        return perliJudgingScoreDao;
    }


    public List<PerliJudgingScore> getData(Long processId, String fieldName) {
        return perliJudgingScoreDao.getData(processId,fieldName);
    }


    public void saveMaterial(ProcessInfo processInfo, JSONArray list) {
        for (int i = 0; i < list.size(); i++) {
            JSONObject map = list.getJSONObject(i);
            String type = (String) map.get("type");
            String title = (String) map.get("title");
            Object id = map.get("id");

            String evalDimension = (String) map.get("evalDimension");
            String evalIndex = (String) map.get("evalIndex");
            String evalWeight = (String) map.get("evalWeight");
            String evalExplain = (String) map.get("evalExplain");
            Object expertAffirmList = map.get("expertAffirmList");
            String expertAffirmType = (String) map.get("expertAffirmType");
            Object expertAffirm = map.get("expertAffirm");
            Object score = map.get("score");
            //第一次保存数据
            if (id == null || "".equals(id)) {
                String orderNumber = (String) map.get("orderNumber");
                PerliJudgingScore perliJudgingScore = new PerliJudgingScore();
                perliJudgingScore.setCreateTime(new Date());
                perliJudgingScore.setType(type);
                perliJudgingScore.setTitle(title);
                perliJudgingScore.setOrderNumber(Long.valueOf(orderNumber.toString()));
                perliJudgingScore.setEvalDimension(evalDimension);
                perliJudgingScore.setEvalIndex(evalIndex);
                perliJudgingScore.setEvalWeight(evalWeight);
                perliJudgingScore.setEvalExplain(evalExplain);
                perliJudgingScore.setExpertAffirmType(expertAffirmType);
                perliJudgingScore.setProcessId(processInfo.getId());
                if (!"".equals(expertAffirmList)){
                    perliJudgingScore.setExpertAffirmList(expertAffirmList.toString());
                }
                if (!"".equals(expertAffirm)){
                    perliJudgingScore.setExpertAffirm(expertAffirm.toString());
                }
                if (!"".equals(score)){
                    perliJudgingScore.setScore(score.toString());
                }
                perliJudgingScoreDao.save(perliJudgingScore);
                //计算总分
                String totalScore = this.getTotalScore(processInfo.getId());
                //专家评审汇总表中评审状态修改为处理中
                ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processInfo.getId());
                if (reviewCollect!=null){
                    reviewCollect.setReviewStatus("处理中");

                    if (StringUtils.isNotBlank(totalScore)){
                        reviewCollect.setReviewTotalSocre(totalScore);
                    }
                    expertReviewCollectService.update(reviewCollect);

                    //专家组长数据计算平均分
                    String avgScore = this.getAvgScore(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
                    List<ExpertGroupAssign> assignList = expertGroupAssignService.getDataByAwardProcessIdSon(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
                    if (assignList.size()>0){
                        for (ExpertGroupAssign expertGroupAssign : assignList) {
                            if (StringUtils.isNotBlank(avgScore)){
                                expertGroupAssign.setAvgScore(avgScore);
                            }
                        }
                    }
                    expertGroupAssignService.batchUpdate(assignList);
                }
            }else {

                PerliJudgingScore perliJudgingScore = perliJudgingScoreDao.get(Long.valueOf(id.toString()));
                if (perliJudgingScore!=null){
                    if (!"".equals(expertAffirmList)){
                        perliJudgingScore.setExpertAffirmList(expertAffirmList.toString());
                    }
                    if (!"".equals(expertAffirm)){
                        perliJudgingScore.setExpertAffirm(expertAffirm.toString());
                    }
                    if (!"".equals(score)){
                        perliJudgingScore.setScore(score.toString());
                    }
                    perliJudgingScoreDao.update(perliJudgingScore);
                    //专家评审汇总表中评审状态修改为处理中

                    List<PerliJudgingScore> data = perliJudgingScoreDao.getData(processInfo.getId(),null);
                    //计算总分
                    String totalScore = this.getTotalScore(processInfo.getId());
                    //查询对应数据
                    ExpertReviewCollect reviewCollect = expertReviewCollectService.getReviewDataByProcessId(processInfo.getId());
                    if (reviewCollect!=null){
                        reviewCollect.setReviewStatus("处理中");

                        if (StringUtils.isNotBlank(totalScore)){
                            reviewCollect.setReviewTotalSocre(totalScore);
                        }
                        expertReviewCollectService.update(reviewCollect);

                        //专家组长数据计算平均分
                        String avgScore = this.getAvgScore(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
                        List<ExpertGroupAssign> assignList = expertGroupAssignService.getDataByAwardProcessIdSon(Long.valueOf(reviewCollect.getAwardProcessIdSon()));
                        if (assignList.size()>0){
                            for (ExpertGroupAssign expertGroupAssign : assignList) {
                                if (StringUtils.isNotBlank(avgScore)){
                                    expertGroupAssign.setAvgScore(avgScore);
                                }
                            }
                        }
                        expertGroupAssignService.batchUpdate(assignList);
                    }
                }
            }


        }
    }



    /**
     * 计算总分
     * @param processId
     * @return
     */

    public String getTotalScore(Long processId) {
        return perliJudgingScoreDao.getTotalScore(processId);
    }

    public String getAvgScore(Long processId) {
        return perliJudgingScoreDao.getAvgScore(processId);
    }
}
