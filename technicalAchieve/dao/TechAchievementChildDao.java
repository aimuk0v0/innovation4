package com.ultra.uflow.extend.innovatev4.technicalAchieve.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单子表业务数据查询
 */
@Repository
public class TechAchievementChildDao extends HibernateBaseDao<TechAchievementChild> {

    /**
     * 通过科技成果清单主表ID查询子业务数据
     * @param tecId
     * @return
     */
    public List<TechAchievementChild> findChild(Long tecId) {
        String hql = "from TechAchievementChild s where s.tecId=? and s.deleteStatus='1' order by s.createTime  desc";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, tecId);
        List<TechAchievementChild> list = query.list();
        return list;
    }

    /**
     * 通过条件查询子数据
     * @param tecId
     * @return
     */
    public List<TechAchievementChild> findChildByCondition(Long tecId,String email) {
        String hql = "from TechAchievementChild s where s.tecId=? and s.email=? and s.deleteStatus='1'";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, tecId);
        query.setParameter(1, email);
        List<TechAchievementChild> list = query.list();
        return list;
    }
}
