package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.LastYearScienceSituation;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:专利获奖情况
 * </p>
 *
 * @author lsl
 */
@Repository
public class LastYearScienceSituationDao extends HibernateBaseDao<LastYearScienceSituation> {

    public List<LastYearScienceSituation> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from LastYearScienceSituation t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<LastYearScienceSituation> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from LastYearScienceSituation t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
