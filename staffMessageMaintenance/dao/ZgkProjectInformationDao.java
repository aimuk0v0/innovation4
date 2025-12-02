package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ZgkProjectInformation;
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
public class ZgkProjectInformationDao extends HibernateBaseDao<ZgkProjectInformation> {

    public List<ZgkProjectInformation> findZgkProjectInformationByProcess(Long processId) {
        String hql = " from ZgkProjectInformation t where t.processId = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ZgkProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ZgkProjectInformation t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<ZgkProjectInformation> findZgkProjectInformationByTitle(String projectName) {
        String hql = " from ZgkProjectInformation t where t.projectName = ? and t.companyProject ='是' order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectName);
        List<ZgkProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public List<ZgkProjectInformation> findByTitleProcessId(String projectName,Long processId) {
        String hql = " from ZgkProjectInformation t where t.projectName = ? and t.processId = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectName);
        query.setParameter(1, processId);
        List<ZgkProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
