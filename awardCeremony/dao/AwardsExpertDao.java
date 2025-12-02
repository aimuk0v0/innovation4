package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.jbpm.util.StringUtil;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardsExpertDao extends HibernateBaseDao<AwardsExpert> {

    public Page queryExpert(int pageNo, int pageSize, Map<String, String> params) {
        String year = params.get("year");
        String type = params.get("type");
        String domain = params.get("domain");
        String role = params.get("role");
        StringBuilder sql = new StringBuilder("select  t.ID_,\n" +
                "t.EXPERT_ACCOUNT,\n" +
                "t.EXPERT_NAME,\n" +
                "t.YEAR_,\n" +
                "t.PHONE_,\n" +
                "t.EMAIL_,\n" +
                "t.DEPT_NAME,\n" +
                "t.REMARK_,\n" +
                "t.UPDATE_TIME,\n" +
                "t.IS_AVAIL,\n" +
                "t.AWARDS_TYPE,\n" +
                "t.BUSINESS_DOMAIN,\n" +
                "t.EXPERT_ROLE from  AWARDS_EXPERT t  where t.is_avail=1 ");
        if (StringUtils.isNotBlank(year)) {
            sql.append(" and t.YEAR_= '" + year + "'\n");
        }
        if (StringUtils.isNotBlank(type)) {
            sql.append(" and t.AWARDS_TYPE= '" + type + "'\n");
        }
        if (StringUtils.isNotBlank(domain)) {
            sql.append(" and t.BUSINESS_DOMAIN= '" + domain + "'\n");
        }
        if (StringUtils.isNotBlank(role)) {
            sql.append(" and t.EXPERT_ROLE= '" + role + "'\n");
        }
        sql.append(" order by t.update_time desc");
        logger.info("评奖专家组综合查询sql:" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    /**
     * 查询专家详情信息
     * @param expertName
     * @param role
     * @param year
     * @param type
     * @param domain
     * @return
     */
    public List<AwardsExpert> getAwardsExpert(String expertName,String role,String  year,String type,String domain,String id){
        if (StringUtils.isNotEmpty(expertName)){
            Query query = this.getSession().createQuery("" +
                    "from AwardsExpert t where t.expertAccount=? " +
                    "and t.year_=? " +
                    "and t.awardsType=? " +
                    " and t.businessDomain =? " +
                    " and t.expertRole =? " +
                    " and t.isAvail =1 " +
                    " and t.id_!=?");
            query.setParameter(0, expertName);
            query.setParameter(1, year);
            query.setParameter(2, type);
            query.setParameter(3, domain);
            query.setParameter(4, role);
            query.setParameter(5, Long.valueOf(id));
            List<AwardsExpert> list = query.list();
            return list;
        }else {
            Query query = this.getSession().createQuery("" +
                    "from AwardsExpert t where " +
                    " t.year_=? " +
                    "and t.awardsType=? " +
                    " and t.businessDomain =? " +
                    " and t.expertRole =? " +
                    " and t.isAvail =1 " +
                    " and t.id_!=?");
            query.setParameter(0, year);
            query.setParameter(1, type);
            query.setParameter(2 ,domain);
            query.setParameter(3, role);
            query.setParameter(4, Long.valueOf(id));
            List<AwardsExpert> list = query.list();
            return list;
        }
    }

    /**
     * 查询到最新的Id
     * @return
     */
    public long getNewId() {
        String sql = "select  * from (select  t.id_ from AWARDS_EXPERT t order by t.id_ desc) where rownum=1";
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list().isEmpty() ? 1L :  Long.valueOf(query.list().get(0).toString());
    }


    public Map<String, Object> getExpertInfo(Long id) {
        StringBuilder sql = new StringBuilder("select  t.ID_,\n" +
                "t.EXPERT_ACCOUNT,\n" +
                "t.EXPERT_NAME,\n" +
                "t.YEAR_,\n" +
                "t.PHONE_,\n" +
                "t.EMAIL_,\n" +
                "t.DEPT_NAME,\n" +
                "t.REMARK_,\n" +
                "t.UPDATE_TIME,\n" +
                "t.IS_AVAIL,\n" +
                "t.AWARDS_TYPE,\n" +
                "t.BUSINESS_DOMAIN,\n" +
                "t.EXPERT_ROLE from  AWARDS_EXPERT t  where t.is_avail=1 and t.id_=? ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public AwardsExpert getExpertListById(String id) {
        Query query = this.getSession().createQuery("from AwardsExpert t where t.isAvail=1 and t.id_=?").setParameter(0,Long.valueOf(id));
        List<AwardsExpert> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
