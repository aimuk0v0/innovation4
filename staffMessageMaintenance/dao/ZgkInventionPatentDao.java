package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkInventionPatent;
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
public class ZgkInventionPatentDao extends HibernateBaseDao<ZgkInventionPatent> {

    public List<ZgkInventionPatent> findZgkInventionPatentByProcess(Long processId) {
        String hql = " from ZgkInventionPatent t where t.processId = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ZgkInventionPatent> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ZgkInventionPatent t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<ZgkInventionPatent> findByProcessIdTitle(Long processId,String projectTitle) {
        String hql = " from ZgkInventionPatent t where t.processId = ? and t.projectTitle = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, projectTitle);
        List<ZgkInventionPatent> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
