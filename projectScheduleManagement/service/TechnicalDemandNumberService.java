package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.TechnicalDemandNumberDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.TechnicalDemandNumber;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class TechnicalDemandNumberService extends BaseService<TechnicalDemandNumber> {

    @Autowired
    private TechnicalDemandNumberDao technicalDemandNumberDao;

    @Override
    protected BaseDao<TechnicalDemandNumber> getDao() {
        return technicalDemandNumberDao;
    }

    public void deleteTechnicalDemand(Long processId) {
        technicalDemandNumberDao.deleteTechnicalDemand(processId);
    }

    public List<TechnicalDemandNumber> findTechnicalDemandByProcess(Long processId) {
        List<TechnicalDemandNumber> list = technicalDemandNumberDao.findTechnicalDemandByProcess(processId);
        return list;
    }

    public void deleteTechnicalDemandNumber(Long processId) {
        technicalDemandNumberDao.deleteTechnicalDemand(processId);
    }
}
