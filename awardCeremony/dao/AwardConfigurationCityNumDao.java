package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardConfigurationCityNum;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖配置
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardConfigurationCityNumDao extends HibernateBaseDao<AwardConfigurationCityNum> {

    public List<Map<String, Object>> getAwardConfigurationCity(String province) {
        StringBuilder sql = new StringBuilder("select  * from  AWARD_CONFIGURATION_CITY_NUM t where 1=1 ");
        if (StringUtils.isNotEmpty(province)){
            sql.append(" and t.province='"+province+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getAwardConfigurationIncome(String province) {
        StringBuilder sql = new StringBuilder("select  * from  AWARD_CONFIGURATION_INCOME t where 1=1 ");
        if (StringUtils.isNotEmpty(province)){
            sql.append(" and t.province='"+province+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>>getAwardConfigurationPatent(String year) {
        StringBuilder sql = new StringBuilder("select ID_,\n" +
                "to_char(PATENT_DATE, 'yyyy-mm-dd') PATENT_DATE,\n" +
                "PATENT_YEAR\n" +
                " from  AWARD_CONFIGURATION_PATENT t where 1=1 ");
        if (StringUtils.isNotEmpty(year)){
            sql.append(" and t.patent_year='"+year+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public List<Map<String, Object>> getProvinces() {
        String sql = "select t.province_ from innovate_config_role t where t.role_name='评奖配置省分下拉框'";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<String> loadProvinces() {
        String sql = "select t.province_ from innovate_config_role t where t.role_name='评奖配置省分下拉框'";
        return this.getSession().createSQLQuery(sql).list();
    }

}
