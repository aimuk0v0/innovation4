package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SelectedExpert;
import org.apache.commons.lang.StringUtils;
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
public class SelectedExpertDao extends HibernateBaseDao<SelectedExpert> {

    public List<Map<String, Object>> getEffectiveExperts() {
        StringBuilder sb = new StringBuilder();
        sb.append(" select t.id_, t.expert_name NAME_\n" +
                "  from SELECTED_EXPERT t\n" +
                " where t.states = '生效'\n" +
                " order by t.id_,t.modification_time \n");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getSelectedExpertsConfig(String state) {
        StringBuilder sql = new StringBuilder("select t.id_ id,t.EXPERT_NAME,t.states from SELECTED_EXPERT t");
        if (StringUtils.isNotEmpty(state)){
            sql.append(" where t.states='"+state+"'");
        }
        sql.append(" order by t.SORT_ORDER ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getByExpertName(String expertName) {
        StringBuilder sql = new StringBuilder("select ID_,EXPERT_NAME \n" +
                " from SELECTED_EXPERT t ");
        sql.append(" where t.EXPERT_NAME='"+expertName+"'");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public int maxSortOrder() {
        SQLQuery sqlQuery = getSession().createSQLQuery("select max(t.sort_order) from SELECTED_EXPERT t");
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }
}
