package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:初评发起
 * </p>
 *
 * @author lsl
 */
@Repository
public class ExpertApproveTableDao extends HibernateBaseDao<ExpertApproveTable> {

    public ExpertApproveTable getApproveData(Long processId) {
        Query query = this.getSession().createQuery("" +
                "from ExpertApproveTable t where  t.processId=?");
        query.setParameter(0, processId);
        List<ExpertApproveTable> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    public ExpertApproveTable getApproveDataByP(Long PProcessId) {
        Query query = this.getSession().createQuery("" +
                "from ExpertApproveTable t where  t.PProcessId=?");
        query.setParameter(0, PProcessId);
        List<ExpertApproveTable> list = query.list();
        return list.size()>0? list.get(0):null;
    }
}
