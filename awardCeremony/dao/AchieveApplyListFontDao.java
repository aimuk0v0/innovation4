package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveApplyListFontTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 19 下午 04:06
 */
@Repository
public class AchieveApplyListFontDao extends HibernateBaseDao<AchieveApplyListFontTable> {
    public List<AchieveApplyListFontTable> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from ACHIEVE_APPLY_LIST t where t.PROCESS_ID=? ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(AchieveApplyListFontTable.class);
        sqlQuery.setParameter(0,processId);
        List<AchieveApplyListFontTable> list = sqlQuery.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from AchieveApplyListFontTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
