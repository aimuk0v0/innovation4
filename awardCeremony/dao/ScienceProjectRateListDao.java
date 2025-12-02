package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:06
 */
@Repository
public class ScienceProjectRateListDao extends HibernateBaseDao<ScienceProjectRateListTable> {
    public List<ScienceProjectRateListTable> getMaterialByProcessId(Long processId, String type) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from SCIENCE_PROJECT_RATE t where t.PROCESS_ID=? and t.TYPE_ = ? ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ScienceProjectRateListTable.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,type);
        List<ScienceProjectRateListTable> list = sqlQuery.list();
        return list;
    }

    public List<ScienceProjectRateListTable> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from SCIENCE_PROJECT_RATE t where t.PROCESS_ID=? ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ScienceProjectRateListTable.class);
        sqlQuery.setParameter(0,processId);
        List<ScienceProjectRateListTable> list = sqlQuery.list();
        return list;
    }

    public void deleteOldData(Long processId,String type) {
        String hql = " delete from ScienceProjectRateListTable t where t.processId = ? and t.type = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, type);
        query.executeUpdate();
    }
}
