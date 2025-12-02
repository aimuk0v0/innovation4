package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ResearchDeUnit;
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
public class ResearchDeUnitDao extends HibernateBaseDao<ResearchDeUnit> {

    public List<ResearchDeUnit> getResearchDeUnitList() {

        String sql = "select t from ResearchDeUnit t where  t.states = '生效' order by sortOrder  ";
        List<ResearchDeUnit> list = this.getHibernateTemplate().find(sql);
        return list;
    }

    /**
     *获取生效的值
     * @return
     */
    public List<Map<String, String>> getSxResearchAndDeUnit() {
        StringBuffer sb = new StringBuffer();
        sb.append(" select to_char(t.id_) as unitId,t.unit_name from RESEARCH_DEUNIT t where  t.states = '生效' order by t.SORT_ORDER \n");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    /**
     *获取所有的值
     * @return
     */
    public List<Map<String, String>> getResearchAndDeUnit() {
        StringBuffer sb = new StringBuffer();
        sb.append(" select to_char(t.id_) as unitId,t.unit_name from RESEARCH_DEUNIT t order by t.SORT_ORDER \n");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    public List<Map<String, Object>> getZgkRdUnitConfig(String state) {
        StringBuilder sql = new StringBuilder("select t.id_ id,\n" +
                "       t.unit_name,\n" +
                "       t.states from RESEARCH_DEUNIT t");
        if (StringUtils.isNotEmpty(state)){
            sql.append(" where t.states='"+state+"'");
        }
        sql.append(" order by t.SORT_ORDER ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getByUnitName(String unitName) {
        StringBuilder sql = new StringBuilder("select ID_,UNIT_NAME \n" +
                " from RESEARCH_DEUNIT t ");
        sql.append(" where t.UNIT_NAME='"+unitName+"'");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public int maxSortOrder() {
        SQLQuery sqlQuery = getSession().createSQLQuery("select max(t.sort_order) from RESEARCH_DEUNIT t");
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    public ResearchDeUnit getResearchDeUnit(String id) {
        String sql = "select t from ResearchDeUnit t where  t.states = '生效'  and t.id=? order by sortOrder  ";
        List<ResearchDeUnit> list = this.getHibernateTemplate().find(sql,Long.valueOf(id));
        return list.size()>0?list.get(0):null;
    }
}
