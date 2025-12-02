package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardsExpertExtCertDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardsExpertExtCertService extends BaseService<AwardsExpertExtCert> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardsExpertExtCertDao awardsExpertExtCertDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<AwardsExpertExtCert> getDao() {
        return awardsExpertExtCertDao;
    }

    public void updateAwardsExpertExtCert(AwardsExpertExtCert expert) {
        awardsExpertExtCertDao.saveOrUpdate(expert);
    }

    public void deleteAwardsExpertExtCert(String  expertId) {
        awardsExpertExtCertDao.deleteAwardsExpertExtCert(expertId);
    }

    public List<AwardsExpertExtCert> getExpertExtCertListById( String id) {
        return awardsExpertExtCertDao.getExpertExtCertListById(id);
    }

}
