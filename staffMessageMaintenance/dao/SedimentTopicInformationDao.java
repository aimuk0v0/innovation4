package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.SedimentSubtopicInformation;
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
public class SedimentTopicInformationDao extends HibernateBaseDao<SedimentSubtopicInformation> {

    public List<SedimentSubtopicInformation> getByProjectInformationId(Long projectInformationId) {
        String hql = " from SedimentSubtopicInformation t where t.projectInformationId = ? order by t.number";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectInformationId);
        List<SedimentSubtopicInformation> list = query.list();
        return list.isEmpty() ? null : list;
    }
}
