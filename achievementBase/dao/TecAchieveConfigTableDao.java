package com.ultra.uflow.extend.innovatev4.achievementBase.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.TecAchieveConfigTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.module.processConfig.model.ProcessConfig;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:配置
 * </p>
 *
 * @author lsl
 */
@Repository
public class TecAchieveConfigTableDao extends HibernateBaseDao<TecAchieveConfigTable> {




    public List<String> listDomainValues() {
        String sql = "select sv.VALUE_MEANING from   s_Domain  sd  right join S_DOMAIN_VALUE sv  on sv.DOMAIN_ID=sd.DOMAIN_ID where sd.DOMAIN_CODE='achieveBaseMessage' order by sv.VALUE_ORDER";
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list();
    }

    public TecAchieveConfigTable queryConfigPerson(String unitId) {
        String hql = "from TecAchieveConfigTable s where s.deptId=? and states='0' and type_='科技创新接口人'";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, unitId);
        List<TecAchieveConfigTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }


    public Page<HashMap<String, Object>>  listtecAchieveConfigTable(String deptId, String expertCode, int pageNo, int pageSize,String type) {
        StringBuilder sql = new StringBuilder();
        sql.append("select tac.*, s.USERNAME,s.email ,s.MOBILE_PHONE from TEC_ACHIEVE_CONFIG_TABLE tac  LEFT JOIN  S_STAFF s on tac.EXPERT_CODE = s.STAFF_CODE where 1=1  and tac.STATES='0' ");
        if (StringUtils.isNotBlank(deptId)) {
            sql.append("and tac.DEPT_ID = '" + deptId + "' ");
        }
        if (StringUtils.isNotBlank(expertCode)) {
            sql.append("and tac.EXPERT_CODE = '" + expertCode + "' ");
        }  if (StringUtils.isNotBlank(type)) {
            sql.append("and tac.TYPE_ = '" + type + "' ");
        }
        logger.info(" 科技創新: " + sql);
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
     * @Title: deleteExpertById
     * @Description: 通过id删除
     * @param id void
     * @author SunXuZhao
     * @date 2018-4-25下午08:05:30
     */
    public void deleteConfigById(Long id) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("update TecAchieveConfigTable  c set c.states = 1 where c.id = ?");
        this.getHibernateTemplate().bulkUpdate(stringBuffer.toString(), id);
    }


    public TecAchieveConfigTable findByDeptId(String deptId, String type) {
        String hql = "from TecAchieveConfigTable t where t.deptId=? and states='0' and t.type_=?";
        List<TecAchieveConfigTable> list = this.getHibernateTemplate().find(hql, new Object[] { deptId, type });
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }
    public TecAchieveConfigTable findById(String deptId, String type,Long id) {
        String hql = "from TecAchieveConfigTable t where t.deptId=? and states='0'and t.type_=? and t.id_=?";
        List<TecAchieveConfigTable> list = this.getHibernateTemplate().find(hql, new Object[] { deptId, type ,id});
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    public String findOrgName(String deptId) {
        StringBuilder sql = new StringBuilder("select o.ORG_NAME from  S_ORGANIZATION o \n" +
                "\n" +
                "where 1=1 ");
        if (StringUtils.isNotEmpty(deptId)){
            sql.append(" and o.ID_ ='"+deptId+"'");
        }
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        return (String) query.uniqueResult();
    }


    public TecAchieveConfigTable queryConfigPersonByType(String type) {
        String hql = "from TecAchieveConfigTable s where  states='0' and type_=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, type);
        List<TecAchieveConfigTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }
}

