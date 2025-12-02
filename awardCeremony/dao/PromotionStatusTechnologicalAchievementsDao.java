package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PromotionStatusTechnologicalAchievementsTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceProjectRateListTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 18 上午 10:56
 */
@Repository
public class PromotionStatusTechnologicalAchievementsDao  extends HibernateBaseDao<PromotionStatusTechnologicalAchievementsTable> {
    public int queryData(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT count(*) FROM PROMOTION_STATUS_ACHIEVEMENTS where PROCESS_INFO_ = ?");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        Number num = (Number)sqlQuery.uniqueResult();
        return num.intValue();
    }

    public void deleteOldData(String processId) {
        String hql = " delete from PromotionStatusTechnologicalAchievementsTable t where t.processInfo_ = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, Long.valueOf(processId));
        query.executeUpdate();
    }

    public List<ScienceProjectRateListTable> awardProjectName(Long processId, String name) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT * FROM PROMOTION_STATUS_ACHIEVEMENTS where PROCESS_INFO_ =(select a.p_process_id\n" +
                "  from (select *\n" +
                "          from AUDIT_SUMMARY_TABLE\n" +
                "         start with process_id = ?\n" +
                "        connect by prior p_process_id = process_id\n" +
                "         ORDER BY process_id) a\n" +
                " where a.son_flow_type is null) and RD_PROJECT_NAME = ? ");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(PromotionStatusTechnologicalAchievementsTable.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,name);
        List<ScienceProjectRateListTable> list = sqlQuery.list();
        return list;
    }

    public int queryDataByStatus(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT count(*) FROM PROMOTION_STATUS_ACHIEVEMENTS where PROCESS_INFO_ = ? and (PROMOTION_STATUS = 'A:规模推广中' or  PROMOTION_STATUS = 'B:试点示范中') ");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        Number num = (Number)sqlQuery.uniqueResult();
        return num.intValue();
    }

    public List<ScienceProjectRateListTable> awardProjectNameByAwardProcessId(Long awardProcessId, String name) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select *\n" +
                "  from PROMOTION_STATUS_ACHIEVEMENTS t\n" +
                " where t.process_info_ in\n" +
                "       (select s.award_process_id\n" +
                "          from FORMAL_INTERFACE_TABLE s\n" +
                "         where s.interface_new_id = ?)  and t.RD_PROJECT_NAME = ? ");
        logger.info("根据流程id查询sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(PromotionStatusTechnologicalAchievementsTable.class);
        sqlQuery.setParameter(0,awardProcessId);
        sqlQuery.setParameter(1,name);
        List<ScienceProjectRateListTable> list = sqlQuery.list();
        return list;
    }
}
