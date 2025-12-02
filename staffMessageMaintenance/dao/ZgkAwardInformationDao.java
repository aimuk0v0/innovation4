package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkAwardInformation;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class ZgkAwardInformationDao extends HibernateBaseDao<ZgkAwardInformation> {

    public List<ZgkAwardInformation> findZgkAwardInformationByProcess(Long processId) {
        String hql = " from ZgkAwardInformation t where t.processId = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ZgkAwardInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ZgkAwardInformation t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<ZgkAwardInformation> findByProcessProjectAwardName(Long processId,String projectName,String awardName) {
        String hql = " from ZgkAwardInformation t where t.processId = ? and t.projectName = ? and t.awardName = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, projectName);
        query.setParameter(2, awardName);
        List<ZgkAwardInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
