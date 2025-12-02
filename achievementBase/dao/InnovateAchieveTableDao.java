package com.ultra.uflow.extend.innovatev4.achievementBase.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchievementStatistics;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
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
public class InnovateAchieveTableDao extends HibernateBaseDao<InnovateAchieveTable> {
    public InnovateAchieveTable findMainInfoByProcessId(Long processId) {
        String hql = "from InnovateAchieveTable s where s.id_=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovateAchieveTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public InnovateAchieveTable getDataOneOrder(String key) {
        Query query = this.getSession().createQuery("from InnovateAchieveTable t   where t.key_ like  ? and t.comeIn='新增' order by t.id_ desc");
        query.setParameter(0, "%" + key + "%");  // 去掉单引号
        List<InnovateAchieveTable> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    public InnovateAchieveTable findMainInfoByCxProcessID(Long processId) {
        String  hql = "from InnovateAchieveTable s where s.cxProcessId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovateAchieveTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Map<String,Object>> queryOrgZbById(String id) {
        String sql = "select id_,org_name ,SUPER_ID,ORG_DNNAME from  s_organization where SUPER_ID is  not null and SUPER_ID = ? order by SUPER_ID";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String,Object>> list = query.list();
        return list;
    }

    public InnovateAchieveTable findInfoByKey(String key) {
        String hql = " from  InnovateAchieveTable where key_= ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, key);
        List<InnovateAchieveTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public  List<AchievementStatistics> getNewestThresholdValueFile(String key){
        String sql = "select t.* from ACHIEVEMENT_STATISTICS    t  ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(AchievementStatistics.class);
        //sqlQuery.setParameter(0,key);
        List<AchievementStatistics> list = sqlQuery.list();
        return list;
    }
    /**
     * 研发单位下拉框
     *
     * @return
     */
    public List<Map<String, String>> researchCompanyVale() {
        String sql = "select sv.domain_value, sv.value_meaning\n" +
                "  from s_domain sd, s_domain_value sv\n" +
                " where sv.domain_id = sd.domain_id\n" +
                "   and sd.domain_code = 'AchieveUnit'\n" +
                " order by sv.value_order ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list;
    }

}
