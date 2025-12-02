package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDeclarePersonDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.AwardFormalDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.AwardScoringExpertsDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.ExpertApproveTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:初评发起
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class AwardScoringExpertsService extends BaseService<AwardScoringExperts> {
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
    private AwardScoringExpertsDao awardScoringExpertsDao;
    @Autowired
    private AwardFormalDao awardFormalDao;
    @Autowired
    private AwardDeclarePersonDao awardDeclarePersonDao;
    @Override
    protected BaseDao<AwardScoringExperts> getDao() {
        return awardScoringExpertsDao;
    }


    public AwardScoringExperts getApproveData(Long expertId) {
        return awardScoringExpertsDao.getApproveData(expertId);
    }



}
