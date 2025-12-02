package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.OrganizationProjectMessage;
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
public class OrganizationProjectMessageDao extends HibernateBaseDao<OrganizationProjectMessage> {

    public List<OrganizationProjectMessage> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from OrganizationProjectMessage t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<OrganizationProjectMessage> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from OrganizationProjectMessage t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
