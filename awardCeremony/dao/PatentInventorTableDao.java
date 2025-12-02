package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 */
@Repository
public class PatentInventorTableDao extends HibernateBaseDao<PatentInventorTable> {


    public List<PatentInventorTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from PatentInventorTable t where t.processId=? order by t.id_").setParameter(0, processId);
        List<PatentInventorTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from PatentInventorTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }



}
