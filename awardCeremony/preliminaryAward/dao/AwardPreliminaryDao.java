/**
 * 
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:初评
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardPreliminaryDao extends HibernateBaseDao<Serializable> {

    public List<Map<String, Object>> queryAwardPreliminary(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("   select a.awardtaskyear,\n" +
                "a.awardtaskname,\n" +
                "a.award_key,\n" +
                "a.taskEndTimeActual,\n" +
                "a.processId,\n" +
                "a.endTime,\n" +
                "(case when a.nowStatus='完成评奖任务申报' then (case\n" +
                "                 when b.end_ is null then\n" +
                "                  '形式审查中'\n" +
                "                 else\n" +
                "                  '完成形式审查'\n" +
                "               end)\n" +
                "               else a.nowStatus end ) nowStatus\n" +
                "\n" +
                "  from (select t.awardtaskyear,\n" +
                "               t.awardtaskname,\n" +
                "               p.key_ award_key,\n" +
                "               to_char(t.taskEndTimeActual, 'yyyy-MM-dd') taskEndTimeActual,\n" +
                "               p.id_ processId,\n" +
                "               to_char(p.end_, 'yyyy-MM-dd') endTime,\n" +
                "               (case\n" +
                "                 when p.end_ is null then\n" +
                "                  '评奖任务申报中'\n" +
                "                 else\n" +
                "                  '完成评奖任务申报'\n" +
                "               end) nowStatus\n" +
                "          from awardTaskDeclare t, process_info p\n" +
                "        \n" +
                "         where p.id_ = t.item_\n" +
                "           and p.id_ = ?) a left join\n" +
                "       (SELECT *\n" +
                "          FROM (SELECT p1.*, f.award_process_id\n" +
                "                  FROM FORMAL_COLLECT_TABLE f, process_info p1\n" +
                "                 where f.award_process_id = ?\n" +
                "                   and f.flow_name = '专家形式审查流程'\n" +
                "                   and f.p_process_id = p1.id_\n" +
                "                 ORDER BY f.award_process_id -- 可以根据需要调整排序字段\n" +
                "                )\n" +
                "         WHERE ROWNUM = 1) b\n" +
                " on a.processId = b.award_process_id");

        logger.info("评奖初评查询SQL"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        sqlQuery.setParameter(0, processId);
        sqlQuery.setParameter(1, processId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<Map<String, Object>> queryAwardPreliminaryAssign(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select  t.award_process_id_son ,t.award_type from  FORMAL_COLLECT_TABLE t \n" +
                "where t.award_process_id=?\n" +
                "and t.flow_name in('优秀专利奖形式审查流程','科学技术进步奖形式审查流程','创新组织奖形式审查流程')\n" +
                " group by t.award_process_id_son ,t.award_type order by CASE award_type\n" +
                "        WHEN '科学技术进步奖' THEN 0  -- 第一优先级\n" +
                "        WHEN '优秀专利奖' THEN 1      -- 第二优先级\n" +
                "        WHEN '创新组织奖' THEN 2      -- 第三优先级\n" +
                "        ELSE 3                      -- 其他情况\n" +
                "    END");

        logger.info("评奖初评分配查询SQL"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        sqlQuery.setParameter(0, processId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }


    public HashMap<String, Object> queryAwardDataDetail(String tableName,Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select dominicalDirection,subalternDirection , t.awardtaskyeartext year_ ,item_ process_id from "+tableName+" t where t.item_=?");
        logger.info("评奖初评分配查询SQL"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        sqlQuery.setParameter(0, processId);
        @SuppressWarnings("unchecked")
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     *
     * @param role 角色
     * @param awardType 奖项类别
     * @param businessDomain 业务领域
     * @param year 年份
     * @return
     */
    public AwardsExpert getExpertByCondition(String role,String awardType,String businessDomain,String year) {
        if (StringUtils.isEmpty(businessDomain)){
            Query query = this.getSession().createQuery("from AwardsExpert t where t.isAvail=1 " +
                    "and t.expertRole=? and t.awardsType=?   and t.year_=?    ")
                    .setParameter(0,Long.valueOf(role))
                    .setParameter(1,Long.valueOf(awardType))
                    .setParameter(2,Long.valueOf(year));
            List<AwardsExpert> list = query.list();
            return list.isEmpty() ? null : list.get(0);
        }else {
            Query query = this.getSession().createQuery("from AwardsExpert t where t.isAvail=1 " +
                    "and t.expertRole=? and t.awardsType=?   and t.year_=?  and t.businessDomain=?  ")
                    .setParameter(0,role)
                    .setParameter(1,awardType)
                    .setParameter(2,year)
                    .setParameter(3,businessDomain)
                    ;
            List<AwardsExpert> list = query.list();
            return list.isEmpty() ? null : list.get(0);
        }

    }
}
