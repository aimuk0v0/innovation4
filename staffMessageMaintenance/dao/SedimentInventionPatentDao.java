package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentInventionPatent;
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
public class SedimentInventionPatentDao extends HibernateBaseDao<SedimentInventionPatent> {

    public List<SedimentInventionPatent> getSedimentInventionPatentList(String staffCode) {
        String hql = " from SedimentInventionPatent t where t.staffCode = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        List<SedimentInventionPatent> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteSedimentInventionPatent(String staffAccount) {
        String hql = " delete from SedimentInventionPatent t where t.staffCode = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffAccount);
        query.executeUpdate();
    }

    public List<SedimentInventionPatent> getByStaffCodeTitle(String staffCode,String projectTitle) {
        String hql = " from SedimentInventionPatent t where t.staffCode = ? and t.projectTitle = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        query.setParameter(1, projectTitle);
        List<SedimentInventionPatent> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
