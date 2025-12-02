package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeptSelect;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.ReserchProjectList;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:研发单位
 * </p>
 *
 * @author lsl
 */
@Repository
public class ReserchProjectListDao extends HibernateBaseDao<ReserchProjectList> {

    public List<ReserchProjectList> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from ReserchProjectList t where t.processId=?")
                .setParameter(0, processId);
        List<ReserchProjectList> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from ReserchProjectList t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<String> queryWorkLoadData(Long processID) {
        String sql = "select  project_name from Reserch_Project_List t where t.process_id=? and t.project_name is not null group by t.project_name";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processID);
        return query.list();
    }
}
