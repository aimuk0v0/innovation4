package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterial;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialSF;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lizhancheng
 * @date 2024 11 04 上午 10:37
 */
@Repository
public class PatentApplicationMaterialSFDao extends HibernateBaseDao<PatentApplicationMaterialSF> {
    public List<PatentApplicationMaterialSF> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from PATENT_APPLICATION_MATERIAL_SF t where t.PROCESS_ID=? ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(PatentApplicationMaterialSF.class);
        sqlQuery.setParameter(0,processId);
        List<PatentApplicationMaterialSF> list = sqlQuery.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from PatentApplicationMaterialSF t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
