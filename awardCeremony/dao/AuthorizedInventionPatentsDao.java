package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuthorizedInventionPatentsTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:57
 */
@Repository
public class AuthorizedInventionPatentsDao extends HibernateBaseDao<AuthorizedInventionPatentsTable> {

    public int queryData(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT count(*) FROM AUTHORIZED_INVENTION_PATENTS where PROCESS_INFO_ = ?");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        Number num = (Number)sqlQuery.uniqueResult();
        return num.intValue();
    }

    public void deleteOldData(String processId) {
        String hql = " delete from AuthorizedInventionPatentsTable t where t.processInfo_ = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, Long.valueOf(processId));
        query.executeUpdate();
    }
}
