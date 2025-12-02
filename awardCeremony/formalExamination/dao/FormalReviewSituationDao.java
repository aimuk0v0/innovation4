/**
 * 
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:形式审查流程
 * </p>
 *
 * @author lsl
 */
@Repository
public class FormalReviewSituationDao extends HibernateBaseDao<FormalReviewSituation> {
    public List<FormalReviewSituation> getDataFormalReviewSituation(Long processId) {
        Query query = this.getSession().createQuery("from FormalReviewSituation t where t.processId=?   order by orderNumber ").
                setParameter(0, processId);
        List<FormalReviewSituation> list = query.list();
        return list;
    }

    public List<FormalReviewSituation> getDataFormalReviewSituationIsPass(Long processId) {
        Query query = this.getSession().createQuery("from FormalReviewSituation t where t.processId=?   and  t.autidResult='不通过' ").
                setParameter(0, processId);
        List<FormalReviewSituation> list = query.list();
        return list;
    }

}
