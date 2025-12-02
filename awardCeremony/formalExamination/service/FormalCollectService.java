package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskActionDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.EligibilityReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalCollectDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao.FormalReviewSituationDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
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
public class FormalCollectService extends BaseService<FormalCollectTable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final Pattern pattern = Pattern.compile("-?[0-9]+(\\\\/[0-9]+)?");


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
    private FormalReviewSituationDao formalReviewSituationDao;
    @Override
    protected BaseDao<FormalCollectTable> getDao() {
        return formalCollectDao;
    }

    public List<EligibilityReviewSituation> getDataEligibilityReviewSituation(Long processId, String fieldName ) {
        return eligibilityReviewSituationDao.getDataEligibilityReviewSituation(processId, fieldName);
    }

    public List<FormalReviewSituation> getDataFormalReviewSituation(Long processId ) {
        return formalReviewSituationDao.getDataFormalReviewSituation(processId);
    }
    public List<FormalReviewSituation> getDataFormalReviewSituationIsPass(Long processId ) {
        return formalReviewSituationDao.getDataFormalReviewSituationIsPass(processId);
    }


    public void saveEligibilityReviewSituation(ProcessInfo processInfo, JSONArray list) {
        for (int i = 0; i < list.size(); i++) {
            JSONObject map = list.getJSONObject(i);
            Object type = map.get("type");
            Object contentType = map.get("contentType");
            Object title = map.get("title");
            Object id = map.get("id");
            Object orderNumber = map.get("orderNumber");
            Object autidExplain = map.get("autidExplain");
            Object autidResult = map.get("autidResult");
            //新的数据
            if ("".equals(id) || id==null){
                EligibilityReviewSituation eligibilityReviewSituation = new EligibilityReviewSituation();
                eligibilityReviewSituation.setProcessId(processInfo.getId());
                eligibilityReviewSituation.setFlowName(processInfo.getPdName());
                eligibilityReviewSituation.setOrderNumber(Long.valueOf(orderNumber.toString()));
                eligibilityReviewSituation.setType(type.toString());
                eligibilityReviewSituation.setTitle(title.toString());
                eligibilityReviewSituation.setContentType(contentType.toString());
                if (!"".equals(autidResult)){
                    eligibilityReviewSituation.setAutidResult(autidResult.toString());
                }
                if (!"".equals(autidExplain)){
                    eligibilityReviewSituation.setAutidExplain(autidExplain.toString());
                }
                eligibilityReviewSituationDao.save(eligibilityReviewSituation);
            }else {
                EligibilityReviewSituation eligibilityReviewSituation = eligibilityReviewSituationDao.get(Long.valueOf(id.toString()));
                if (!"".equals(autidResult)){
                    eligibilityReviewSituation.setAutidResult(autidResult.toString());
                }
                if (!"".equals(autidExplain)){
                    eligibilityReviewSituation.setAutidExplain(autidExplain.toString());
                }
                eligibilityReviewSituationDao.update(eligibilityReviewSituation);
            }
        }
    }

    public void saveFormalReviewSituation(ProcessInfo processInfo, JSONArray list) {
        for (int i = 0; i < list.size(); i++) {
            JSONObject map = list.getJSONObject(i);
            Object type = map.get("type");
            Object formalModuleName = map.get("formalModuleName");
            Object id = map.get("id");
            Object orderNumber = map.get("orderNumber");
            Object autidResult = map.get("autidResult");
            //新的数据
            if (id==null || "".equals(id)){
                FormalReviewSituation formalReviewSituation = new FormalReviewSituation();
                formalReviewSituation.setProcessId(processInfo.getId());
                formalReviewSituation.setFlowName(processInfo.getPdName());
                formalReviewSituation.setOrderNumber(Long.valueOf(orderNumber.toString()));
                formalReviewSituation.setType(type.toString());
                formalReviewSituation.setFormalModuleName(formalModuleName.toString());
                if (!"".equals(autidResult)){
                    formalReviewSituation.setAutidResult(autidResult.toString());
                }
                formalReviewSituationDao.save(formalReviewSituation);
            }else {
                FormalReviewSituation formalReviewSituation = formalReviewSituationDao.get(Long.valueOf(id.toString()));
                if (!"".equals(autidResult)){
                    formalReviewSituation.setAutidResult(autidResult.toString());
                }
                formalReviewSituationDao.update(formalReviewSituation);
            }
        }
    }

    public FormalCollectTable findMainInfoByProcessId(Long processId) {
        return formalCollectDao.findMainInfoByProcessId(processId);
    }

    public List<EligibilityReviewSituation> getDataEligibilityReviewSituationSon(Long processId, String fieldName ) {
        return eligibilityReviewSituationDao.getDataEligibilityReviewSituationSon(processId, fieldName);
    }

    public List<FormalCollectTable> findMainInfoByAwardSonProcessId(Long AwardSonProcessId) {
        return formalCollectDao.findMainInfoByAwardSonProcessId(AwardSonProcessId);
    }

    /**
     * 通过评奖主流程查询当前不同的专家审查流程
     * @param awardProcessId
     * @return
     */
    public List<FormalCollectTable> getMaterialByAwardProcessId(Long awardProcessId) {
        return formalCollectDao.getMaterialByAwardProcessId(awardProcessId);
    }

    /**
     * 通过评奖注流程id查询所有专家形式流程
     * @param awardProcessId
     * @return
     */
    public List<FormalCollectTable> getTableByAwardProcessId(Long awardProcessId) {
        return formalCollectDao.getTableByAwardProcessId(awardProcessId);
    }

    public List<FormalCollectTable> getTableHave(Long awardProcessId,String type) {
        return formalCollectDao.getTableHave(awardProcessId, type);
    }

    public List<FormalCollectTable> getTableBySon(Long awardSonProcessId) {
        return formalCollectDao.getTableBySon(awardSonProcessId);
    }

    public FormalCollectTable findMainInfoByAwardProcessId(Long processId,String expert) {
        return formalCollectDao.findMainInfoByAwardProcessId(processId,expert);
    }
}
