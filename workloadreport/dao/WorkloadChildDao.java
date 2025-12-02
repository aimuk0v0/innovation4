package com.ultra.uflow.extend.innovatev4.workloadreport.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;

import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class WorkloadChildDao extends HibernateBaseDao<WorkloadChildInfo> {



    /**
     * 根据工单id，查询工作量数据
     *
     * @param processId
     * @return
     */
    @SuppressWarnings("unchecked")
    public WorkloadChildInfo findInnovateInfoByProcessId(Long processId) {
        String hql = " from WorkloadChildInfo t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<WorkloadChildInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 通过流程ID查询主要成员记录
     * @param primaryProcessId
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<WorkloadChildInfo> findMemebersByProcess(Long primaryProcessId) {
        String hql = " from WorkloadChildInfo t where t.primaryProcessId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, primaryProcessId);
        List<WorkloadChildInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 通过当前流程查找出改项目的数据
     * @param processId
     * @return
     */
    public List<InnovateWorkloadReport> getLastMessage(Long processId) {
        String sql = "select * from  INNOVATE_WORKLOAD_REPORT t where t.REPORT_MONTH=(select * from (select  t.REPORT_MONTH from INNOVATE_WORKLOAD_REPORT t where  t.PROJECT_PROCSS_=(select  t.PROJECTPROCSSID from workload_report_form t where t.item_=?) order by t.REPORT_MONTH desc nulls last) where rownum<2) and t.PROJECT_PROCSS_=(select  t.PROJECTPROCSSID from workload_report_form t where t.item_=?)";
        logger.info("查询最新该项目团队的成员：" + sql);
        SQLQuery query = getSession().createSQLQuery(sql).addEntity(InnovateWorkloadReport.class);
        query.setParameter(0,processId);
        query.setParameter(1,processId);
        return query.list();
    }

    /**
     * 通过当前流程查找出改项目的数据
     * @param processId
     * @return
     */
    public List<InnovateWorkloadReport> getLastMessageTwo(Long processId) {
        String sql = "select * from  INNOVATE_WORKLOAD_REPORT t where t.REPORT_MONTH=(select * from (select  t.REPORT_MONTH from INNOVATE_WORKLOAD_REPORT t where  t.PROJECT_PROCSS_=(select  t.PROJECTPROCSSID from workload_report_child t where t.item_=?) order by t.REPORT_MONTH desc nulls last) where rownum<2) and t.PROJECT_PROCSS_=(select  t.PROJECTPROCSSID from workload_report_child t where t.item_=?)";
        logger.info("查询最新该项目团队的成员：" + sql);
        SQLQuery query = getSession().createSQLQuery(sql).addEntity(InnovateWorkloadReport.class);
        query.setParameter(0,processId);
        query.setParameter(1,processId);
        return query.list();
    }
    public List<InnovateWorkloadReport> getMajor(String account) {
        String sql = "SELECT\n" +
                "\t* \n" +
                "FROM\n" +
                "\tINNOVATE_WORKLOAD_REPORT \n" +
                "WHERE\n" +
                "\tSTAFF_ACCOUNT = ? \n" +
                "\tAND REPORT_MONTH IS NOT NULL \n" +
                "\tAND major_ IS NOT NULL \n" +
                "ORDER BY\n" +
                "\tREPORT_MONTH DESC";
        logger.info("查询当前账号人最新填写的从事专业：" +account+":"+ sql);
        SQLQuery query = getSession().createSQLQuery(sql).addEntity(InnovateWorkloadReport.class);
        query.setParameter(0,account);
        return query.list();
    }
}
