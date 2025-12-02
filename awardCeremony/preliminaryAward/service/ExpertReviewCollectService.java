package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDeclarePersonDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.AwardFormalDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao.ExpertReviewCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
public class ExpertReviewCollectService extends BaseService<ExpertReviewCollect> {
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
    private ExpertReviewCollectDao expertReviewCollectDao;
    @Autowired
    private AwardFormalDao awardFormalDao;
    @Autowired
    private AwardDeclarePersonDao awardDeclarePersonDao;
    @Override
    protected BaseDao<ExpertReviewCollect> getDao() {
        return expertReviewCollectDao;
    }

    public List<ExpertReviewCollect> getReviewData(Long pProcessId) {
        return expertReviewCollectDao.getReviewData(pProcessId);
    }

    public Object getJsonData(Long processId) {
        List<HashMap<String, Object>> jsonData = expertReviewCollectDao.getJsonData(processId);
        if (jsonData!=null){
           return JSON.toJSONString(jsonData);
        }else {
            return null;
        }

    }

    public ExpertReviewCollect getReviewDataByProcessId(Long processId) {
        return expertReviewCollectDao.getReviewDataByProcessId(processId);
    }

    public List<HashMap<String, Object>> getPointData(Long processId) {
        return expertReviewCollectDao.getPointData(processId);
    }



}
