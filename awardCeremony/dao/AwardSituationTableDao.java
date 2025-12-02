package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDataCompareTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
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
public class AwardSituationTableDao extends HibernateBaseDao<AwardSituationTable> {

    public List<AwardSituationTable> getDataByProcessId(Long processId,String type) {
        Query query = this.getSession().createQuery("from AwardSituationTable t where t.processId=?   and t.type=? order by t.id_")
                .setParameter(0, processId).setParameter(1,type);
        List<AwardSituationTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId,String type) {
        String hql = " delete from AwardSituationTable t where t.processId = ? and t.type=? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, type);
        query.executeUpdate();
    }
}
