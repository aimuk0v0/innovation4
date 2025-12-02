package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ProcessSelectedExpert;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkProjectInformation;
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
public class ProcessSelectedExpertDao extends HibernateBaseDao<ProcessSelectedExpert> {

    public List<Map<String, Object>> getExpertsByProcessId(Long processId) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select se.id_,se.expert_name\n" +
                "  from PROCESS_SELECTED_EXPERT pse, selected_expert se\n" +
                " where pse.selected_expert_id = se.id_ \n");
        sb.append("     and pse.process_id =  ?   \n");
        sb.append("     order by pse.num_order   \n");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        query.setParameter(0, processId);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<ProcessSelectedExpert> findProcessSelectedExpertByProcess(Long processId) {
        String hql = " from ProcessSelectedExpert t where t.processId = ? order by numOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ProcessSelectedExpert> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteExpertByProcessId(Long processId) {
        String hql = " delete from ProcessSelectedExpert t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
