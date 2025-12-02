package com.ultra.uflow.extend.innovatev4.workloadReport2.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.dao.WorkloadReportCreateLogDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportCreateLog;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author lsl
 */
@Service
@Transactional
public class WorkloadReportCreateLogService extends BaseService<WorkloadReportCreateLog> {

    @Autowired
    private WorkloadReportCreateLogDao workloadReportCreateLogDao;

    private final Logger logger = Logger.getLogger(WorkloadReportCreateLogService.class);

    @Override
    protected BaseDao<WorkloadReportCreateLog> getDao() {
        return workloadReportCreateLogDao;
    }

}
