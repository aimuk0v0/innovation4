package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.TechnicalDemandNumber;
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
public class TechnicalDemandNumberDao extends HibernateBaseDao<TechnicalDemandNumber> {

    /**
     * 通过流程ID删除数据
     * @param processId
     */
    public void deleteTechnicalDemand(Long processId) {
        String hql = " delete from TechnicalDemandNumber t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    /**
     * 通过流程ID查询数据
     * @param processId
     * @return
     */
    public List<TechnicalDemandNumber> findTechnicalDemandByProcess(Long processId) {
        String hql = " from TechnicalDemandNumber t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<TechnicalDemandNumber> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteTechnicalDemandNumber(Long processId) {
        String hql = " delete from TechnicalDemandNumber t where t.processId =? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }
}
