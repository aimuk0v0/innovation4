package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDataCompareTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:数据对比组件表
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardDataCompareTableDao extends HibernateBaseDao<AwardDataCompareTable> {

    public List<AwardDataCompareTable> getDataByProcessId(Long processId,Long type) {
        Query query = this.getSession().createQuery("from AwardDataCompareTable t where t.processId=?  and t.type_=? order by t.id_")
                .setParameter(0, processId)
                .setParameter(1,type);
        List<AwardDataCompareTable> list = query.list();
        return list;
    }

    public List<AwardDataCompareTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from AwardDataCompareTable t where t.processId=?  order by t.id_")
                .setParameter(0, processId);
        List<AwardDataCompareTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId,Long type) {
        String hql = " delete from AwardDataCompareTable t where t.processId = ? and t.type_=? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, type);
        query.executeUpdate();
    }
}
