package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ScienceContactTable;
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
public class ScienceContactTableDao extends HibernateBaseDao<ScienceContactTable> {

    public List<ScienceContactTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from ScienceContactTable t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<ScienceContactTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ScienceContactTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
