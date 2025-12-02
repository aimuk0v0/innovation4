/**
 * 
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.flow.model.SubFlowRuleAction;
import com.ultra.uflow.core.flow.model.SubFlowRuleDef;
import com.ultra.uflow.core.form.service.FormTemplateService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.transform.Transformers;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.Date;

/**
 * <p>
 * Description:形式审查流程
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardFormalDao extends HibernateBaseDao<Serializable> {
    public List<Map<String, Object>> queryAwardFormal(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("   select t.awardtaskyear,\n" +
                "       t.awardtaskname,\n" +
                "       p.key_              award_key,\n" +
                "       to_char(t.taskEndTimeActual, 'yyyy-MM-dd') taskEndTimeActual,\n" +
                "       p.id_                processId,\n" +
                "        to_char(p.end_ , 'yyyy-MM-dd') endTime,\n" +
                "       (case when  p.end_ is null  then '评奖任务申报中'\n" +
                "         else '完成评奖任务申报' end ) nowStatus\n" +
                "  from awardTaskDeclare t, process_info p\n" +
                " where p.id_ = t.item_ ");
        sql.append(" and p.id_=?");
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        sqlQuery.setParameter(0, processId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }


    /**
     * 科学技术进步奖申报明细表
     *
     * @return
     */
    public List<HashMap<String, Object>> queryScienceCollectTable(String processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select tt.award_type,\n" +
                "       tt.process_id,\n" +
                "       tt.process_key,\n" +
                "       sd.interfaceName INTERFACE_APPLICANT_PERSON,\n" +
                "       sd.declareProjectName,\n" +
                "       sd.dominicalDirection\n" +
                "  from AUDIT_SUMMARY_TABLE tt, scienceAwardDeclare sd where tt.p_process_id in\n" +
                " (select  t.process_id from AUDIT_SUMMARY_TABLE t where t.p_process_id=");
        sql.append("'" + processId + "'");
        sql.append(" )  and tt.award_type='科学技术进步奖' and sd.item_=tt.process_id and tt.STATUS!='撤销' order by  tt.create_time");
        logger.info("科学技术进步奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 优秀专利奖申报明细表
     *
     * @return
     */
    public List<HashMap<String, Object>> queryPatentCollectTable(String processId) {
        StringBuilder sql = new StringBuilder();
        sql.append(" select tt.award_type,\n" +
                "        tt.process_id,\n" +
                "        tt.process_key,\n" +
                "        sd.interfaceName INTERFACE_APPLICANT_PERSON,\n" +
                "        sd.patentNumber,\n" +
                "        sd.patentName,\n" +
                "        sd.patentApplyYear\n" +
                "   from AUDIT_SUMMARY_TABLE tt, fineAwardDeclare sd  where tt.p_process_id in\n" +
                " (select  t.process_id from AUDIT_SUMMARY_TABLE t where t.p_process_id=");
        sql.append("'" + processId + "'");
        sql.append(" ) and tt.award_type='优秀专利奖' and sd.item_=tt.process_id and tt.STATUS!='撤销' order by  tt.create_time\n");
        logger.info("优秀专利奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 创新组织奖申报明细表
     *
     * @return
     */
    public List<HashMap<String, Object>> queryInnovateCollectTable(String processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select tt.award_type,\n" +
                "        tt.process_id,\n" +
                "        tt.process_key,\n" +
                "        sd.interfaceName INTERFACE_APPLICANT_PERSON\n" +
                "   from AUDIT_SUMMARY_TABLE tt ,innovateAwardDeclareApply sd\n" +
                "  where tt.p_process_id in\n" +
                "        (select t.process_id\n" +
                "           from AUDIT_SUMMARY_TABLE t\n" +
                "          where t.p_process_id =");
        sql.append("'" + processId + "'");
        sql.append(")\n" +
                "    and tt.award_type = '创新组织奖'\n" +
                "     and sd.item_ = tt.process_id and tt.STATUS!='撤销'\n" +
                "  order by tt.create_time");
        logger.info("创新组织奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public  ProcessInfo findNewProcessInfo(String processKey,String name) {
        String hql = "from ProcessInfo t where t.pdName in ('"+ name+"') and t.key!=? order by t.create desc";
        Query query = getSession().createQuery(hql);

        query.setParameter(0, processKey);
        List<ProcessInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public  ProcessInfo findProcessInfo(String name,String processKey) {
        String hql = "from ProcessInfo t where t.key like '"+ processKey+"-%' and  t.pdName in ('"+name+"' )order by t.create desc";
        Query query = getSession().createQuery(hql);
        List<ProcessInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public  ProcessInfo findProcessInfoin(String name,String processKey) {
        String hql = "from ProcessInfo t where t.key like '"+ processKey+"-%' and  t.pdName in('"+name+"')order by t.create desc";
        Query query = getSession().createQuery(hql);
        List<ProcessInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }


    /**
     * 汇总表数据查询
     * @param pProcessId
     * @param awardProcessId
     * @param awardProcessSon
     * @return
     */
    public List<HashMap<String, Object>> expertCollectTableQuery(String processId,String pProcessId,String awardProcessId,String awardProcessSon,String flowNames,String expert) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from  FORMAL_COLLECT_TABLE t");
        sql.append(" where 1=1 ");

        if (StringUtils.isNotEmpty(processId)){
            sql.append(" and process_id = ");
            sql.append("'" + processId + "'");
        }
        if (StringUtils.isNotEmpty(pProcessId)){
            sql.append(" and p_process_id = ");
            sql.append("'" + pProcessId + "'");
        }
        if (StringUtils.isNotEmpty(awardProcessId)){
            sql.append(" and award_process_id = ");
            sql.append("'" + awardProcessId + "'");
        }
        if (StringUtils.isNotEmpty(awardProcessSon)){
            sql.append(" and award_process_id_son = ");
            sql.append("'" + awardProcessSon + "'");
        }
        if (StringUtils.isNotEmpty(expert)){
            sql.append(" and expert_code = ");
            sql.append("'" + expert + "'");
        }
        if (StringUtils.isNotEmpty(flowNames)){
            sql.append(" and flow_name in( ");
            sql.append(flowNames);
            sql.append(" )");
        }
        logger.info("汇总表数据查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }



    public List<HashMap<String, Object>> interfaceTableQuery(String processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select t.*, ast.interface_applicant_person, ast.interface_applicant_name\n" +
                "  from FORMAL_INTERFACE_TABLE t, AUDIT_SUMMARY_TABLE ast\n" +
                " where t.process_id = ") ;
        sql.append("'" + processId + "'");
        sql.append("   and t.award_process_id_son = ast.process_id");
        logger.info("接口人处理汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }
    public List<HashMap<String, Object>> expertOpinion(String processId,String awardProcessId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select d.ID_,\n" +
                "d.PROCESS_ID,\n" +
                "d.P_PROCESS_ID,\n" +
                "d.EXPERT_CODE,\n" +
                "d.AWARD_TYPE,\n" +
                "d.PROCESS_KEY,\n" +
                "d.EXPERT_AUDIT_STATUS,\n" +
                "d.AWARD_AUDIT_STATUS,\n" +
                "d.EXPERT_AUDIT_RESULT,\n" +
                "d.EXPERT_NAME,\n" +
                "to_char(d.CREATE_TIME,'yyyy-mm-dd HH24:mi')   CREATE_TIME,\n" +
                "d.EXPERT_AUDIT_EXPLAIN,\n" +
                "d.AWARD_PROCESS_ID,\n" +
                "d.FLOW_NAME,\n" +
                "d.AWARD_PROCESS_ID_SON\n" +
                "    from FORMAL_COLLECT_TABLE d,\n" +
                "         (select t.*\n" +
                "            from FORMAL_COLLECT_TABLE t\n" +
                "           where t.award_process_id = ") ;
        sql.append("'" + awardProcessId + "'");
        sql.append(" and t.process_id = ");
        sql.append("'" + processId + "'");
        sql.append("   ) a\n" +
                "   where a.award_process_id_son = d.award_process_id_son\n" +
                "     and d.flow_name != '专家形式审查流程'\n" +
                "     and d.flow_name != '专家再次形式审查流程'");
        logger.info("接口人处理汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<HashMap<String, Object>> addFlowExpertFormal(String processId) {
        StringBuilder sql = new StringBuilder();
        sql.append("select *\n" +
                "  from FORMAL_COLLECT_TABLE t\n" +
                " where t.award_process_id_son in\n" +
                "       (select t.award_process_id_son\n" +
                "          from FORMAL_INTERFACE_TABLE t\n" +
                "         where t.interface_new_id = ?)\n" +
                "    and t.flow_name != '专家再次形式审查流程' and t.flow_name != '专家形式审查流程' ") ;
        logger.info("申报人补充奖项信息流程专家形式审查查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,Long.valueOf(processId));
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }


    public List<HashMap<String, Object>> expertResultOpinion(String processId,String type,String contentType) {
        StringBuilder sql = new StringBuilder();
        sql.append("select *\n" +
                "       from ELIGIBILITY_REVIEW_SITUATION t\n" +
                "      where t.process_id in\n" +
                "            (select t.process_id\n" +
                "               from FORMAL_COLLECT_TABLE t\n" +
                "              where t.award_process_id_son = (select award_process_id_son\n" +
                "                                  from FORMAL_INTERFACE_TABLE t\n" +
                "                                 where t.interface_new_id = ?)\n" +
                "                and t.flow_name != '专家再次形式审查流程')  and t.type_=?  \n" +
                "                and t.content_type=? order  by t.ORDER_NUMBER  ") ;
        logger.info("专家形式审查结果查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,Long.valueOf(processId));
        sqlQuery.setParameter(1,type);
        sqlQuery.setParameter(2,contentType);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<ProcessLog> findProcessesLogs(ProcessInfo processInfo) {
        String hql = "from ProcessLog t where t.processInfo.id =?";
        return this.getHibernateTemplate().find(hql, processInfo.getId());
    }

    public List<FormalCollectTable> getData(Long awardProcessId, String expert) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from  FORMAL_COLLECT_TABLE t  where t.AWARD_PROCESS_ID= ? and  t.EXPERT_CODE=? AND t.flow_name in (\n" +
                "'科学技术进步奖形式审查流程','优秀专利奖形式审查流程','创新组织奖形式审查流程' )") ;
        logger.info("接口人处理汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0,awardProcessId);
        sqlQuery.setParameter(1,expert);
        List<FormalCollectTable> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public FormalCollectTable getDataBy(Long awardProcessIdSon) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from FORMAL_COLLECT_TABLE t where t.AWARD_PROCESS_ID_SON=? and t.FLOW_NAME='专家再次形式审查流程'\n") ;
        logger.info("接口人处理汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(FormalCollectTable.class);
        sqlQuery.setParameter(0,awardProcessIdSon);
        List<FormalCollectTable> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
