package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:审核汇总表
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class TaskCheckTableDao extends HibernateBaseDao<TaskCheckTable> {


    public List<TaskCheckTable> getTaskCheckTable(Long processId,String type) {
        Query query = this.getSession().createQuery("from TaskCheckTable t where t.processId=? and t.type=?  order by orderNumber ").setParameter(0, processId).setParameter(1,type);
        List<TaskCheckTable> list = query.list();
        return list;
    }


    public List<TaskCheckTable> getTaskCheckTable(Long processId) {
        Query query = this.getSession().createQuery("from TaskCheckTable t where t.processId=?  order by orderNumber ").setParameter(0, processId);
        List<TaskCheckTable> list = query.list();
        return list;
    }


    public List<TaskCheckTable> getTaskCheckTableByResult(Long processId,String result) {
        Query query = this.getSession().createQuery("from TaskCheckTable t where t.processId=?  and t.autidResult=?").setParameter(0, processId).setParameter(1,result);
        List<TaskCheckTable> list = query.list();
        return list;
    }







}
