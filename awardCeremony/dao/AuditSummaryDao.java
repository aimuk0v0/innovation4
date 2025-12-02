package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.model.FormFlowPermission;
import com.ultra.uflow.extend.innovate.achievementexhibition.model.InnovateAchiveInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.extend.standard.model.Standard;
import com.ultra.uflow.module.file.model.Attach;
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
 * Description:审核汇总表
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class AuditSummaryDao extends HibernateBaseDao<AuditSummary> {

    /**
     * 申报汇总表查询
     * 当前流程id为父id，查询所有属于它的子流程信息
     *
     * @param processId
     * @param flowName
     * @return
     */
    public List<AuditSummary> getAuditSummaryByProcessId(Long processId, String flowName) {
        Query query = this.getSession().createQuery("from AuditSummary t where t.pProcessId=? and t.sonFlowType=? order by t.num").setParameter(0, processId).setParameter(1, flowName);
        List<AuditSummary> list = query.list();
        return list;
    }

    public AuditSummary getSingleAuditSummary(String accounts, Long processId, String flowName) {
        Query query = this.getSession().createQuery("from AuditSummary t where t.pProcessId=? and t.interfaceApplicantPerson=? and t.sonFlowType=? order by t.num").setParameter(0, processId).setParameter(1, accounts).setParameter(2, flowName);
        List<AuditSummary> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public List<AuditSummary> getAuditSummaryBypProcessId(Long processId) {
        Query query = this.getSession().createQuery("from AuditSummary t where t.pProcessId=?order by t.num").setParameter(0, processId);
        List<AuditSummary> list = query.list();
        return list;
    }

    /**
     * 通过流程id查询
     *
     * @param processId
     * @return
     */
    public List<AuditSummary> getAuditSummaryByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from AuditSummary t where t.processId=? order by t.num").setParameter(0, processId);
        List<AuditSummary> list = query.list();
        return list;
    }

    public List<AuditSummary> getAuditSummaryByProcessIdNUM(Long processId, String flowName) {
        Query query = this.getSession().createQuery("from AuditSummary t where t.pProcessId=? and t.sonFlowType=? and t.status!='撤销' order by t.num").setParameter(0, processId).setParameter(1, flowName);
        List<AuditSummary> list = query.list();
        return list;
    }


    public List<AuditSummary> getData(Long processId) {
        StringBuilder sb = new StringBuilder();
        sb.append("  select * from  AUDIT_SUMMARY_TABLE tt where tt.p_process_id= ");
        sb.append("'").append(processId).append("'");
        logger.info("热门标准：" + sb.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sb.toString()).addEntity(AuditSummary.class);
        return sqlQuery.list();

    }

    public Page<HashMap<String, Object>> query(Map<String, String> params, int pageNo, int pageSize) {
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号

        StringBuilder sql = new StringBuilder();
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE, \n" +
                "       info.PROJECT_TYPE, \n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n");


        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'\n");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%' ");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%' ");
        }

        sql.append(" order by t.create_ desc");
        logger.info("查询sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 奖项申报汇总表查询
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> queryAwardDeclareCollectTable(Map<String, String> params, int pageNo, int pageSize) {
        String processId = params.get("processId");
        StringBuilder sql = new StringBuilder();
        sql.append("select \n" +
                "ttt.INTERFACE_APPLICANT_PERSON,\n" +
                "ttt.PERSON,\n" +
                "ttt.DEPT,\n" +
                "to_char(sum(ttt.KXJSJBJ)) kxjsjbj,\n" +
                "to_char(sum(ttt.YXZLJ))  yxzlj,\n" +
                "to_char(sum(ttt.CXZZJ)) cxzzj " +
                "from (select  interface_applicant_person,\n" +
                "(select s.staff_name from s_staff s where s.staff_code=t.interface_applicant_person) person,\n" +
                "(select s.org_dnname from s_staff s where s.staff_code=t.interface_applicant_person) dept,\n" +
                "to_char((select count(*) from  AUDIT_SUMMARY_TABLE tt where t.process_id=tt.p_process_id and tt.award_type='科学技术进步奖' )) kxjsjbj,\n" +
                "to_char((select count(*) from  AUDIT_SUMMARY_TABLE tt where t.process_id=tt.p_process_id and tt.award_type='优秀专利奖')) yxzlj,\n" +
                "to_char((select count(*) from  AUDIT_SUMMARY_TABLE tt where t.process_id=tt.p_process_id and tt.award_type='创新组织奖' )) cxzzj\n" +
                " from AUDIT_SUMMARY_TABLE t where t.P_process_id= ");
        sql.append("'" + processId + "'");
        sql.append(") ttt group by ttt.INTERFACE_APPLICANT_PERSON,\n" +
                "ttt.PERSON,\n" +
                "ttt.DEPT");

        logger.info("奖项申报汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 科学技术进步奖申报明细表
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> queryScienceCollectTable(Map<String, String> params, int pageNo, int pageSize) {
        String processId = params.get("processId");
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
        sql.append(" )  and tt.award_type='科学技术进步奖' and sd.item_=tt.process_id order by  tt.create_time");
        logger.info("科学技术进步奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 优秀专利奖申报明细表
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> queryPatentCollectTable(Map<String, String> params, int pageNo, int pageSize) {
        String processId = params.get("processId");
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
        sql.append(" ) and tt.award_type='优秀专利奖' and sd.item_=tt.process_id order by  tt.create_time\n");
        logger.info("优秀专利奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 创新组织奖申报明细表
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> queryInnovateCollectTable(Map<String, String> params, int pageNo, int pageSize) {
        String processId = params.get("processId");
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
                "     and sd.item_ = tt.process_id\n" +
                "  order by tt.create_time");
        logger.info("创新组织奖申报明细表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    public List<Map<String, Object>> getFileSelect() {
        String sql = "select t.ACCOUNT_NAME from innovate_config_role t where t.role_name='评奖任务申报附件类型' and  t.flow_name='评奖任务申报流程'";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public ProjectScheduleManage getProjectData(Long cx_processId){
        String sql = "select *\n" +
                "  from PROJECT_SCHEDULE_MANAGE t\n" +
                " where t.flow_type = '项目结项进度填报任务流程'\n" +
                "   and (t.forced_shutdown is null or (t.forced_shutdown = '0')) and t.cx_process_id=? order by t.id_ desc ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(ProjectScheduleManage.class);
        sqlQuery.setParameter(0,cx_processId);
        List<ProjectScheduleManage> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
