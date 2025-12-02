package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalInterfaceDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.regex.Pattern;

/**
 * <p>
 * Description:审核汇总表-形式审查
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FormalInterfaceService extends BaseService<FormalInterfaceTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");


    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormalInterfaceDao formalCollectDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private EligibilityReviewSituationDao eligibilityReviewSituationDao;
    @Autowired
    private FormalReviewSituationDao formalReviewSituationDao;
    @Override
    protected BaseDao<FormalInterfaceTable> getDao() {
        return formalCollectDao;
    }
    public FormalInterfaceTable findMainInfoByProcessId(Long processId) {
        return formalCollectDao.findMainInfoByProcessId(processId);
    }

    public List<FormalInterfaceTable> findMainInfoByPProcessId(Long processId) {
        return formalCollectDao.findMainInfoByPProcessId(processId);
    }

    public List<AuditSummary> getMaterialByProcessId(Long processId) {
        return formalCollectDao.getMaterialByProcessId(processId);
    }

    public FormalInterfaceTable findMainInfoByAddProcessId(Long processId) {
        return formalCollectDao.findMainInfoByAddProcessId(processId);
    }

    public List<FormalInterfaceTable> findFormalByProcessId(Long processId) {
        return formalCollectDao.findFormalByProcessId(processId);
    }
}
