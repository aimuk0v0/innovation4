package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.AwardScoringExperts;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:专家
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardScoringExpertsDao extends HibernateBaseDao<AwardScoringExperts> {

    public AwardScoringExperts getApproveData(Long processId) {
        Query query = this.getSession().createQuery("" +
                "from AwardScoringExperts t where  t.expertId=?");
        query.setParameter(0, processId);
        List<AwardScoringExperts> list = query.list();
        return list.size()>0? list.get(0):null;
    }

}
