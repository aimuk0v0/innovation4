package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;


import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodFileDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodLogDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriod;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodFile;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新项目申报业务日志
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2025年 10 月 17日   22:17         liuSL        1.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ReportingPeriodLogService extends BaseService<ReportingPeriodLog> {
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private ReportingPeriodLogDao reportingPeriodLogDao;


    @Override
    protected BaseDao<ReportingPeriodLog> getDao() {
        return reportingPeriodLogDao;
    }


    public void saveOrUpdate(ReportingPeriodLog entity) {
        reportingPeriodLogDao.saveOrUpdate(entity);
    }


    public List<ReportingPeriodLog> findProcessesLogs(Long processId) {
        return reportingPeriodLogDao.findProcessesLogs(processId);
    }


    }
