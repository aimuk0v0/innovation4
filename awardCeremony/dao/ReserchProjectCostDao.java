package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectCost;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceAwardSituationTable;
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
public class ReserchProjectCostDao extends HibernateBaseDao<ReserchProjectCost> {

    public List<ReserchProjectCost> getDataByProcessId(Long processId,String  type) {
        Query query = this.getSession().createQuery("from ReserchProjectCost t where t.processId=?  and t.type_=?  order by t.id_")
                .setParameter(0, processId)
                .setParameter(1, type);
        List<ReserchProjectCost> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ReserchProjectCost t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
