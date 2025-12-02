package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertApproveTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.PerliJudgingScore;
import com.ultra.uflow.pushmessage.model.CommonSenderRetry;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.transform.Transformers;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

/**
 * <p>
 * Description:初评发起
 * </p>
 *
 * @author lsl
 */
@Repository
public class PerliJudgingScoreDao extends HibernateBaseDao<PerliJudgingScore> {

    public List<PerliJudgingScore> getData(Long processId, String fieldName) {
        if (StringUtils.isNotEmpty(fieldName)){
            Query query = this.getSession().createQuery("from PerliJudgingScore t where t.processId=? and t.type=?  order by orderNumber ").
                    setParameter(0, processId).setParameter(1,fieldName);
            List<PerliJudgingScore> list = query.list();
            return list;
        }else {
            Query query = this.getSession().createQuery("from PerliJudgingScore t where t.processId=?   order by orderNumber ").
                    setParameter(0, processId);
            List<PerliJudgingScore> list = query.list();
            return list;
        }



    }


    public String getTotalScore(Long processId) {
        String sql = "select to_char(SUM(TO_NUMBER(t.score_))) total_score from PERLI_JUDGING_SCORE t where t.process_id=? ";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        return (String) query.uniqueResult();
    }

    public String getAvgScore(Long processId) {
        String sql = "SELECT \n" +
                "    TO_CHAR(\n" +
                "        ROUND(\n" +
                "            AVG(\n" +
                "                COALESCE(TO_NUMBER(review_total_socre), 0)\n" +
                "            ),\n" +
                "            2\n" +
                "        ),\n" +
                "        'FM99999990.00'\n" +
                "    ) AS avg_score\n" +
                "FROM \n" +
                "    EXPERT_REVIEW_COLLECT t\n" +
                "WHERE \n" +
                "    t.award_process_id_son = ? ";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, String.valueOf(processId));
        return (String) query.uniqueResult();
    }

}
