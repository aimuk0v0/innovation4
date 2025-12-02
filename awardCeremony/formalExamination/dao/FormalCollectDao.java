package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:审核汇总表-形式审查流程
 * </p>
 *
 * @author lsl
 */
@Repository
public class FormalCollectDao extends HibernateBaseDao<FormalCollectTable> {
    public FormalCollectTable findMainInfoByProcessId(Long processId) {
        String hql = "from FormalCollectTable s where s.processId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<FormalCollectTable> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<FormalCollectTable> findMainInfoByAwardSonProcessId(Long AwardSonProcessId) {
        String hql = "from FormalCollectTable s where s.awardProcessIdSon=? and s.flowName!='专家再次形式审查流程' and s.flowName!='专家形式审查流程'";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, AwardSonProcessId);
        List<FormalCollectTable> list = query.list();
        return list;
    }

    /**
     * 通过评奖主流程查询当前不同的专家审查流程
     * @param awardProcessId
     * @return
     */
    public List<FormalCollectTable> getMaterialByAwardProcessId(Long awardProcessId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select *\n" +
                "  from FORMAL_COLLECT_TABLE t,\n" +
                "       (select *\n" +
                "          from FORMAL_COLLECT_TABLE tt\n" +
                "         where tt.award_process_id_son in\n" +
                "               (select t.award_process_id_son\n" +
                "                  from FORMAL_INTERFACE_TABLE t\n" +
                "                 where t.award_process_id = ?)\n" +
                "           and tt.FLOW_NAME != '专家再次形式审查流程'\n" +
                "           and tt.FLOW_NAME != '专家形式审查流程') a\n" +
                " where t.award_process_id = a.award_process_id\n" +
                "   and t.expert_code = a.expert_code\n" +
                "   and t.flow_name = '专家形式审查流程' ");
        logger.info("通过评奖主流程查询当前不同的专家审查流程"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0,awardProcessId);
        List<FormalCollectTable> list = sqlQuery.list();
        return list;
    }

    /**
     * 通过评奖注流程id查询所有专家形式流程
     * @param awardProcessId
     * @return
     */
    public List<FormalCollectTable> getTableByAwardProcessId(Long awardProcessId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select * from FORMAL_COLLECT_TABLE t  where t.flow_name = '专家形式审查流程' and t.award_process_id=? ");
        logger.info("通过评奖注流程id查询所有专家形式流程"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0,awardProcessId);
        List<FormalCollectTable> list = sqlQuery.list();
        return list;
    }

    public List<FormalCollectTable> getTableHave(Long awardProcessId, String type) {
        StringBuffer sql = new StringBuffer();
        sql.append(" \n" +
                "select t.*\n" +
                "  from FORMAL_COLLECT_TABLE t\n" +
                " where t.award_process_id_son ");
        if (StringUtils.isNotEmpty(type)){
            sql.append(type);
        }

        sql.append("     in  (select t.award_process_id_son\n" +
                "          from FORMAL_INTERFACE_TABLE t\n" +
                "         where t.award_process_id = ?)\n" +
                "   and t.FLOW_NAME != '专家再次形式审查流程'\n" +
                "   and t.FLOW_NAME != '专家形式审查流程' ");
        logger.info("查询详情子流程sql" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0, awardProcessId);
        List<FormalCollectTable> list = sqlQuery.list();
        return list;
    }
    public List<FormalCollectTable> getTableBySon(Long awardSonProcessId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select *\n" +
                "                  from FORMAL_COLLECT_TABLE t,\n" +
                "                       (select *\n" +
                "                          from FORMAL_COLLECT_TABLE tt\n" +
                "                         where tt.award_process_id_son =?\n" +
                "                           and tt.FLOW_NAME != '专家再次形式审查流程'\n" +
                "                           and tt.FLOW_NAME != '专家形式审查流程') a\n" +
                "                 where t.award_process_id = a.award_process_id\n" +
                "                   and t.expert_code = a.expert_code\n" +
                "                   and t.flow_name = '专家形式审查流程' ");
        logger.info("查询详情子流程sql" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0, awardSonProcessId);
        List<FormalCollectTable> list = sqlQuery.list();
        return list;
    }

    public FormalCollectTable findMainInfoByAwardProcessId(Long AwardProcessId,String expert) {
        String sql = "select * from FORMAL_COLLECT_TABLE t where t.award_process_id=? and t.expert_code =? and t.flow_name = '专家形式审查流程'";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0, AwardProcessId);
        sqlQuery.setParameter(1, expert);
        List<FormalCollectTable> list = sqlQuery.list();
        return list.size()>0?list.get(0):null;
    }
}
