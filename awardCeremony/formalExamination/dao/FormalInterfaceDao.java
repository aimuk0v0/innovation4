package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalInterfaceTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AchieveApplyListFontTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:审核汇总表-形式审查流程
 * </p>
 *
 * @author lsl
 */
@Repository
public class FormalInterfaceDao extends HibernateBaseDao<FormalInterfaceTable> {
    /**
     * 通过评奖子流程查询数据
     * @param processId
     * @return
     */
    public FormalInterfaceTable findMainInfoByProcessId(Long processId) {
        String hql = "from FormalInterfaceTable s where s.awardProcessIdSon=?  order by s.processId desc ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<FormalInterfaceTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<FormalInterfaceTable> findMainInfoByPProcessId(Long processId) {
        String hql = "from FormalInterfaceTable s where s.awardProcessId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<FormalInterfaceTable> list = query.list();
        return list;
    }

    public List<AuditSummary> getMaterialByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from AUDIT_SUMMARY_TABLE t where t.p_process_id=(select p_process_id from AUDIT_SUMMARY_TABLE t where t.process_id=?) ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(AuditSummary.class);
        sqlQuery.setParameter(0,processId);
        List<AuditSummary> list = sqlQuery.list();
        return list;
    }

    public FormalInterfaceTable findMainInfoByAddProcessId(Long processId) {
        String hql = "from FormalInterfaceTable s where s.interfaceNewId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<FormalInterfaceTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<FormalInterfaceTable> findFormalByProcessId(Long processId) {
        String hql = "from FormalInterfaceTable s where s.processId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<FormalInterfaceTable> list = query.list();
        return list;
    }

}
