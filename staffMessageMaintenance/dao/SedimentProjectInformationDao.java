package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentProjectInformation;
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
public class SedimentProjectInformationDao extends HibernateBaseDao<SedimentProjectInformation> {

    public List<SedimentProjectInformation> getSedimentProjectInformationList(String staffCode) {
        String hql = " from SedimentProjectInformation t where t.staffCode = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        List<SedimentProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteSedimentProjectInformation(String staffAccount) {
        String hql = " delete from SedimentProjectInformation t where t.staffCode = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffAccount);
        query.executeUpdate();
    }

    public List<SedimentProjectInformation> findSedimentProjectInformationByTitle(String projectName) {
        String hql = " from SedimentProjectInformation t where t.projectName = ? and t.companyProject ='是' ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectName);
        List<SedimentProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public List<SedimentProjectInformation> findByTitleProcessId(String projectName,String staffCode) {
        String hql = " from SedimentProjectInformation t where t.projectName = ? and t.staffCode = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectName);
        query.setParameter(1, staffCode);
        List<SedimentProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public List<SedimentProjectInformation> findSubNotNull() {
        String hql = " from SedimentProjectInformation t where t.subProjectLeader is not null";
        Query query = getSession().createQuery(hql);
        List<SedimentProjectInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
