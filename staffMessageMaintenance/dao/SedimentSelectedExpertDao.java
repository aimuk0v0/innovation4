package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentSelectedExpert;
import org.hibernate.Query;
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
public class SedimentSelectedExpertDao extends HibernateBaseDao<SedimentSelectedExpert> {

    public List<Map<String, Object>> getExpertsByStaffCode(String staffCode) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select se.id_,se.expert_name\n" +
                "from SEDIMENT_SELECTED_EXPERT sse, selected_expert se\n" +
                "where sse.selected_expert_id = se.id_ \n");
        sb.append("     and sse.STAFF_CODE = ?   \n");
        sb.append("     order by sse.num_order   \n");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        query.setParameter(0, staffCode);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public void deleteSedimentSelectedExpertByStaffCode(String staffCode) {
        String hql = " delete from SedimentSelectedExpert t where t.staffCode = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        query.executeUpdate();
    }

    public Map<String, Object> getByStaffCodeAndId(String staffCode,Long id) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select se.id_,se.expert_name\n" +
                "from SEDIMENT_SELECTED_EXPERT sse, selected_expert se\n" +
                "where sse.selected_expert_id = se.id_ \n");
        sb.append("     and sse.STAFF_CODE = ?   \n");
        sb.append("     and se.id_ =  ?   \n");
        sb.append("     order by sse.num_order   \n");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        query.setParameter(0, staffCode);
        query.setParameter(1, id);
        List<Map<String, Object>> list = query.list();
        if (!list.isEmpty()) {
            return list.get(0);
        } else {
            return null;
        }
    }
}
