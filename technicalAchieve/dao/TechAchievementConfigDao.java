package com.ultra.uflow.extend.innovatev4.technicalAchieve.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementConfig;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单主表配置数据查询
 */
@Repository
public class TechAchievementConfigDao extends HibernateBaseDao<TechAchievementConfig> {

    /**
     * 查询配置人
     * @param type
     * @return
     */
    public List<TechAchievementConfig> getConfigPerson(String type) {
        String hql = "select t from TechAchievementConfig t where  t.type=?";
        return getHibernateTemplate().find(hql, type);

    }
}
