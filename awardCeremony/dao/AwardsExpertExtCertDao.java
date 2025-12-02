package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardsExpertExtCertDao extends HibernateBaseDao<AwardsExpertExtCert> {


    public List<AwardsExpertExtCert> getExpertExtCertListById(String id) {
        Query query = this.getSession().createQuery("from AwardsExpertExtCert t where t.expertId=?").setParameter(0, Long.valueOf(id));
        List<AwardsExpertExtCert> list = query.list();
        return list;
    }
    public void deleteAwardsExpertExtCert(String id) {
        this.getSession().createSQLQuery("delete from AWARDS_EXPERT_EXT_CERT where EXPERT_ID='" + id + "'").executeUpdate();
    }
}
