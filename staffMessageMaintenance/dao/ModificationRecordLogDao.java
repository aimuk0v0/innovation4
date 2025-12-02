package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ModificationRecordLog;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class ModificationRecordLogDao extends HibernateBaseDao<ModificationRecordLog> {

    public List<ModificationRecordLog> findByChiefEngineerCode(String chiefEngineerCode, int pageNumber, int pageSize) {
        String hql = " from ModificationRecordLog t where t.chiefEngineerCode = ? and t.isDelete!=1 order by insertTime desc ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, chiefEngineerCode);
        // 设置分页参数
        query.setFirstResult((pageNumber - 1) * pageSize); // 计算起始位置
        query.setMaxResults(pageSize); // 设置每页记录数
        List<ModificationRecordLog> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public List<ModificationRecordLog> findByProcessId(Long processId) {
        String hql = " from ModificationRecordLog t where t.processId = ? and t.isDelete=0 ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ModificationRecordLog> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void updateInStock(Long processId) {
        String sql = "UPDATE MODIFICATION_RECORD_LOG MRL SET MRL.CURRENT_STATE = '已入库' WHERE MRL.PROCESS_ID = ? and MRL.IS_DELETE=0";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        query.executeUpdate();
        getSession().flush();
    }

    public List<Map<Object, Object>> brushCount(Long pageParam) {
        StringBuilder sql = new StringBuilder();
        sql.append(" SELECT to_char(info.process_id) piid,info.KEY_,to_char(t.id) sediId from ZGK_PROJECT_INFORMATION t,INNOVATIVBUDGET_INFO info \n" +
                "  where INFO.PROJECTNAME = t.PROJECT_NAME \n" +
                " and t.COMPANY_PROJECT='是' and t.PROJECT_KEY is null ");
        if (pageParam != null){
            sql.append(" and ROWNUM < '" + pageParam + "' ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    public List<Map<Object, Object>> brushSediCount(Long pageParam) {
        StringBuilder sql = new StringBuilder();
        sql.append(" SELECT to_char(info.process_id) piid,info.KEY_,to_char(t.id) sediId from SEDIMENT_PROJECT_INFORMATION t,INNOVATIVBUDGET_INFO info \n" +
                "  where INFO.PROJECTNAME = t.PROJECT_NAME \n" +
                " and t.COMPANY_PROJECT='是' and t.PROJECT_KEY is null ");
        if (pageParam != null){
            sql.append(" and ROWNUM < '" + pageParam + "' ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

}
