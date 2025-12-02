package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.TechnologyExpert;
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
 * @author lsl
 */
@Repository
public class TechnologyExpertConfigDao extends HibernateBaseDao<TechnologyExpert> {


    public List<Map<String, Object>> getTechnologyExpertData(String state,String major) {
        StringBuilder sql = new StringBuilder(" SELECT t.ID_ AS ID,\n" +
                "       CASE \n" +
                "         WHEN t.type_ = '外部' THEN CONCAT(EXPERT_NAME, '(外部)')\n" +
                "         ELSE EXPERT_NAME \n" +
                "       END AS EXPERT_NAME,\n" +
                "       STATES,\n" +
                "       SORT_ORDER,\n" +
                "       CREATE_TIME,\n" +
                "       MAJOR_,\n" +
                "       UNIT_NAME,\n" +
                "       UNIT_ID,\n" +
                "       EXPERT_CODE,\n" +
                "       t.type_\n" +
                "FROM TECHNOLOGY_EXPERT t\n" +
                "WHERE 1 = 1\n");
        if (StringUtils.isNotEmpty(state)){
            sql.append(" and t.states='"+state+"'");
        }
        if (StringUtils.isNotEmpty(major)){
            sql.append(" and t.major_='"+major+"'");
        }
        sql.append(" order by t.SORT_ORDER ");
        logger.info("sql:++++++++++++++++++++++"+sql);
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getByUnitName(String expertName,String major,String unitName) {
        StringBuilder sql = new StringBuilder("select t.ID_ ID, EXPERT_NAME, STATES, SORT_ORDER, CREATE_TIME, MAJOR_, UNIT_NAME from TECHNOLOGY_EXPERT t \n");
        sql.append(" where " );
        sql.append("  t.EXPERT_CODE='"+expertName+"'");
        sql.append(" and t.MAJOR_='"+major+"'");
        sql.append(" and t.UNIT_NAME='"+unitName+"'");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getByUnitNameNew(String expertName,String major,String unitName) {
        StringBuilder sql = new StringBuilder("select t.ID_ ID, EXPERT_NAME, STATES, SORT_ORDER, CREATE_TIME, MAJOR_, UNIT_NAME from TECHNOLOGY_EXPERT t \n");
        sql.append(" where " );
        sql.append("  t.EXPERT_NAME='"+expertName+"'");
        sql.append(" and t.MAJOR_='"+major+"'");
        sql.append(" and t.UNIT_NAME='"+unitName+"'");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public int maxSortOrder() {
        SQLQuery sqlQuery = getSession().createSQLQuery("select max(t.sort_order) from TECHNOLOGY_EXPERT t");
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }


    public List<TechnologyExpert> getExpertBYMajor(String major) {
        String sql = "select t from TechnologyExpert t where  t.states = '生效'  and t.major_= ? order by sortOrder  ";
        List<TechnologyExpert> list = this.getHibernateTemplate().find(sql,major);
        return list;
    }


    public TechnologyExpert getExpertByMajorAndCode(String expertCode,String major) {
        String sql = "select t from TechnologyExpert t where  t.states = '生效'  and t.expertCode=? and t.major_= ? order by sortOrder  ";
        List<TechnologyExpert> list = this.getHibernateTemplate().find(sql,expertCode,major);
        return list.size()>0? list.get(0):null;
    }

    public TechnologyExpert getExpertByMajorAndName(String expertCode,String major) {
        String sql = "select t from TechnologyExpert t where  t.states = '生效'  and t.expertName=? and t.major_= ? order by sortOrder  ";
        List<TechnologyExpert> list = this.getHibernateTemplate().find(sql,expertCode,major);
        return list.size()>0? list.get(0):null;
    }
}
