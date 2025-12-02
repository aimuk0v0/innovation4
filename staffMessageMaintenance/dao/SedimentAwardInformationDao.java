package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentAwardInformation;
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
public class SedimentAwardInformationDao extends HibernateBaseDao<SedimentAwardInformation> {

    public List<SedimentAwardInformation> getSedimentAwardInformationList(String staffCode) {
        String hql = " from SedimentAwardInformation t where t.staffCode = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        List<SedimentAwardInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteSedimentAwardInformation(String staffAccount) {
        String hql = " delete from SedimentAwardInformation t where t.staffCode = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffAccount);
        query.executeUpdate();
    }

    public List<SedimentAwardInformation> getByStaffCodeProjectAwardName(String staffCode,String projectName,String awardName) {
        String hql = " from SedimentAwardInformation t where t.staffCode = ? and t.projectName = ? and t.awardName = ? order by sortOrder ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, staffCode);
        query.setParameter(1, projectName);
        query.setParameter(2, awardName);
        List<SedimentAwardInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
