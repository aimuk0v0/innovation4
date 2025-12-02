package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodFile;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description: 申报周期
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
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class ReportingPeriodLogDao extends HibernateBaseDao<ReportingPeriodLog> {

    public List<ReportingPeriodLog> findProcessesLogs(Long processId) {
        String sql = "select t from ReportingPeriodLog t where t.processId=? order  by  t.id_ asc "; //update  add  17(追回)
        Query query = getSession().createQuery(sql);
        query.setParameter(0, processId);
        return query.list();
    }

}
