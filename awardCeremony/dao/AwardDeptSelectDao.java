package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeptSelect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:研发单位
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardDeptSelectDao extends HibernateBaseDao<AwardDeptSelect> {

    public List<AwardDeptSelect> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from AwardDeptSelect t where t.processId=?")
                .setParameter(0, processId);
        List<AwardDeptSelect> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from AwardDeptSelect t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
