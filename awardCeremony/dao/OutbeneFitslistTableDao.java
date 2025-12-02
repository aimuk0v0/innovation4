package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardSituationTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.OutbeneFitslistTable;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:对外转化取得的经济收益一览表
 * </p>
 *
 * @author lsl
 */
@Repository
public class OutbeneFitslistTableDao extends HibernateBaseDao<OutbeneFitslistTable> {

    public List<OutbeneFitslistTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from OutbeneFitslistTable t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<OutbeneFitslistTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from OutbeneFitslistTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
