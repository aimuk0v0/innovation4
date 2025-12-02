package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ProjectFinishTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectList;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:项目完成人
 * </p>
 *
 * @author lsl
 */
@Repository
public class ProjectFinishTableDao extends HibernateBaseDao<ProjectFinishTable> {

    public List<ProjectFinishTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from ProjectFinishTable t where t.processId=?")
                .setParameter(0, processId);
        List<ProjectFinishTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ProjectFinishTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
