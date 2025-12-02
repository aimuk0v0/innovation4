package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertReviewCollect;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description:初评发起
 * </p>
 *
 * @author lsl
 */
@Repository
public class ExpertReviewCollectDao extends HibernateBaseDao<ExpertReviewCollect> {

    public List<ExpertReviewCollect> getReviewData(Long pProcessId) {
        Query query = this.getSession().createQuery("" +
                "from ExpertReviewCollect t where  t.PProcessId=?");
        query.setParameter(0, pProcessId);
        List<ExpertReviewCollect> list = query.list();
        return list;
    }

    public List<HashMap<String, Object>> getJsonData(Long processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select t.id_, tt.key_, t.process_id, t.review_status, " +
                "t.review_total_socre, tt.task_id_ taskID\n" +
                "  from EXPERT_REVIEW_COLLECT t, process_info tt\n" +
                " where t.p_process_id = ?\n" +
                "   and t.process_id = tt.id_ ") ;
        logger.info("专家评审汇总表：========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public ExpertReviewCollect getReviewDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("" +
                "from ExpertReviewCollect t where  t.processId=?");
        query.setParameter(0, processId);
        List<ExpertReviewCollect> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    /**
     * 评审得分
     * @param processId
     * @return
     */
    public List<HashMap<String, Object>> getPointData(Long processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select t.process_id,\n" +
                "(select s.staff_name from s_staff s  where s.staff_code=t.expert_code) expert,\n" +
                "p.key_ ,\n" +
                "t.p_process_id,\n" +
                "t.id_, \n" +
                "t.award_type,\n" +
                "t.review_status, \n" +
                "t.review_status, \n" +
                "t.review_total_socre,\n" +
                "t.annotation,\n" +
                "t.COUNTERSIGN_PROCESS_ID,\n" +
                "t.COUNTERSIGN_RESULT,\n" +
                "t.COUNTERSIGN_STATUS,\n" +
                "t.COUNTERSIGN_EXPLAIN\n" +
                "  from EXPERT_REVIEW_COLLECT t,process_info p\n" +
                " where  p.id_=t.process_id\n" +
                " and t.award_process_id_son =? ") ;
        logger.info("专家评分表：========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }


}
