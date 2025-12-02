package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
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
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class ProjectScheduleManagementDao extends HibernateBaseDao<ProjectScheduleManage> {

    /**
     * 实施方案进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> embodimentQuery(Map<String, String> params, int pageNo, int pageSize) {
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
        String queryData = params.get("queryData");//角色带的参数
        String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '实施方案进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");

        if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'\n");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%' ");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%' ");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "' ");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.IMPLEMENT_PLAN_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.IMPLEMENT_PLAN_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("实施方案进度管理查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 技术规范书进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> technicalSpecificationsQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String date = params.get("date");//计划完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
        String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
           //技术规范书进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '技术规范书进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");

         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.REVIEWED_APPROVED_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.REVIEWED_APPROVED_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }

        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("技术规范书进度管理查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 合同签订进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> contractSigningQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
        String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        //合同签订进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       psm.CONTRACT_NUMBER,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select psmt.process_id,\n" +
                "          psmt.cx_process_id,\n" +
                "          psmt.FLOW_TYPE,\n" +
                "       psmt.IS_IT_COMPLETED,\n" +
                "       psmt.APPROVAL_KEY,\n" +
                "       psmt.APPROVAL_SCHEDULE,\n" +
                "       psmt.PROCESSING_STEPS,\n" +
                "       psmt.PROCESSING_PERSONNEL,\n" +
                "       psmt.PROGRESS_SITUATION,\n" +
                "       psmt.PLAN_DATE,\n" +
                "       psmt.ANTUAL_END_DATE,\n" +
                "       psmt.REVIEWED_APPROVED_DATE,\n" +
                "       psmt.FORCED_SHUTDOWN,\n" +
                "       LISTAGG(cm.CONTRACT_NUMBER, ', ') WITHIN GROUP(ORDER BY cm.CONTRACT_NUMBER) AS CONTRACT_NUMBER\n" +
                "  from PROJECT_SCHEDULE_MANAGE psmt, CONTRACT_INFO ci, CONTRACT_MESSAGE cm\n" +
                " where psmt.PROCESS_ID = ci.PROCESS_ID(+)\n" +
                "   and ci.contract_id = cm.contract_id(+)\n" +
                "   and psmt.flow_type = '合同签订进度填报任务流程'\n" +
                "   and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))\n" +
                " group by psmt.process_id,\n" +
                "          psmt.cx_process_id,\n" +
                "          psmt.FLOW_TYPE,\n" +
                "       psmt.IS_IT_COMPLETED,\n" +
                "       psmt.APPROVAL_KEY,\n" +
                "       psmt.APPROVAL_SCHEDULE,\n" +
                "       psmt.PROCESSING_STEPS,\n" +
                "       psmt.PROCESSING_PERSONNEL,\n" +
                "       psmt.PROGRESS_SITUATION,\n" +
                "       psmt.PLAN_DATE,\n" +
                "       psmt.ANTUAL_END_DATE,\n" +
                "       psmt.REVIEWED_APPROVED_DATE,\n" +
                "       psmt.FORCED_SHUTDOWN) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null and info.COOPERATION_SIGN_DATE is not null\n");
         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.COOPERATION_SIGN_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.COOPERATION_SIGN_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("合同签订进度管理查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 方案设计进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> schemeDesignQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
         String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        //方案设计进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '方案设计进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");
         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PLAN_DESIGN_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PLAN_DESIGN_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("方案设计进度填报任务流程查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 研究开发进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> researchDevelopmentQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
        String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        //研究开发进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '研究开发进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");
         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.STUDY_DEVELOP_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.STUDY_DEVELOP_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("研究开发进度填报任务流程查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 验证测试进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> verificationTestingQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
        String isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        //验证测试进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '验证测试进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");
         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.VERIFICATION_TEST_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.VERIFICATION_TEST_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("验证测试进度管理查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    /**
     * 项目结项进度管理查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> projectCompletionQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String planSchedule = params.get("planSchedule");//实施方案进度
        String link = params.get("link");//实施方案填报审核环节
        String planFinishDate = params.get("planFinishDate");//计划完成日期
        String realFinishDate = params.get("realFinishDate");//实际完成日期
        String projectApprovalDate = params.get("projectApprovalDate");//立项批复日期
        String roleCode = params.get("roleCode");//角色编码
         String queryData = params.get("queryData");//角色带的参数
        String  isFinish = params.get("isFinish");//角色带的参数
        StringBuilder sql = new StringBuilder();
        //项目结项进度填报任务流程
        sql.append("select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd hh24:mi:ss') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager,\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManagerCode,\n" +
                "       psm.FLOW_TYPE,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       psm.APPROVAL_KEY,\n" +
                "       psm.APPROVAL_SCHEDULE,\n" +
                "       psm.PROCESSING_STEPS,\n" +
                "       psm.PROCESSING_PERSONNEL,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       psm.PROCESS_ID as CHILD_PROCESS_ID,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,\n" +
                "       psm.FORCED_SHUTDOWN," +
                "       case\n" +
                "         when psm.APPROVAL_SCHEDULE = '已完成' then\n" +
                "          '0'\n" +
                "         else\n" +
                "          '1'\n" +
                "       end status,\n" +
                "       tt.task_name_ task,\n" +
                "       (select s.STAFF_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = tt.task_actor_) link\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew    inno,\n" +
                "       (select *\n" +
                "          from PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         where psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psmt.forced_shutdown is null or (psmt.forced_shutdown ='0' ))) psm,\n" +
                "       process_info            tt\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = psm.CX_PROCESS_ID(+)\n" +
                "   and psm.process_id = tt.id_(+)  and info.PROJECT_APPROVAL_DATE is not null\n");
         if (StringUtils.isNotBlank(roleCode)) {
            if ("2".equals(roleCode)) {
                sql.append("and ");
                sql.append(queryData);
            }else if ("3".equals(roleCode)) {
                sql.append("and (select  id_ from  innovativeProjectNew  j where j.item_=t.id_ and j.budgetLeader='" + queryData + "' ) is not null ");
            }
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(planSchedule)) {
            if ("待发起".equals(planSchedule)){
                sql.append("and psm.APPROVAL_SCHEDULE is null ");
            }else {
                sql.append("and psm.APPROVAL_SCHEDULE = '" + planSchedule + "' ");
            }
        }
        if (StringUtils.isNotBlank(link)) {
            sql.append("and tt.task_name_='" + link + "'");
        }
        if (StringUtils.isNotBlank(planFinishDate)) {
            String[] dates = planFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(realFinishDate)) {
            String[] dates = realFinishDate.split("至");

            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND psm.ANTUAL_END_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND psm.ANTUAL_END_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(projectApprovalDate)) {
            String[] dates = projectApprovalDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.PROJECT_APPROVAL_DATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        if (StringUtils.isNotBlank(isFinish)) {
            sql.append("and psm.IS_IT_COMPLETED = '" + isFinish + "' ");
        }
        sql.append(" order by t.create_ desc");
        logger.info("项目结项进度管理查询的sql:" + sql);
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

    public ProjectScheduleManage maxProjectScheduleManage(String flowType,String processId) {
        String hql = "from ProjectScheduleManage t where t.flowType = ? and t.cxProcessId=? order by t.approvalKey desc";
        @SuppressWarnings("unchecked")
        List<ProjectScheduleManage> list = this.getHibernateTemplate().find(hql, flowType ,processId);
        return list.isEmpty() ? null : list.get(0);

    }

    public List<ProjectScheduleManage> AllProjectScheduleManage(String flowType,String processId) {
        String hql = "from ProjectScheduleManage t where t.flowType = ? and t.cxProcessId=? order by t.approvalKey desc";
        @SuppressWarnings("unchecked")
        List<ProjectScheduleManage> list = this.getHibernateTemplate().find(hql, flowType ,processId);
        return list.isEmpty() ? null : list;

    }

    public InnovateConfigRole getInnovateConfigRoleByFlow(String province, String city, String roleName,String flowName) {
        String hql;
        hql = " from InnovateConfigRole t where t.province = ? and t.city = ? and t.roleName = ? and t.flowName = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, province);
        query.setParameter(1, city);
        query.setParameter(2, roleName);
        query.setParameter(3, flowName);
        List<InnovateConfigRole> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public InnovateConfigRole getInnovateConfigRoleByFlow(String province, String city, String dept, String roleName,String flowName) {
        String hql;
        hql = " from InnovateConfigRole t where t.province = ? and t.city = ? and t.dept = ? and t.roleName = ? and t.flowName = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, province);
        query.setParameter(1, city);
        query.setParameter(2, dept);
        query.setParameter(3, roleName);
        query.setParameter(4, flowName);
        List<InnovateConfigRole> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public ProjectScheduleManage findByProcessId(Long processId) {
        String hql = "from ProjectScheduleManage t where t.processId = ?";
        @SuppressWarnings("unchecked")
        List<ProjectScheduleManage> list = this.getHibernateTemplate().find(hql,processId);
        return list.isEmpty() ? null : list.get(0);

    }

    /**
     * 通过创新项目流程ID和流程名称查询数据
     * @param cxProcessId
     * @param processName
     * @return
     */
    @SuppressWarnings("unchecked")
    public HashMap<String, Object> findByProcessIdAndProcess(Long cxProcessId,String processName) {
        StringBuilder sql = new StringBuilder();
        //验证测试进度填报任务流程
        sql.append("  select t.ID_，\n" +
                "t.PROCESS_ID，\n" +
                "t.FLOW_TYPE，\n" +
                "t.IS_IT_COMPLETED，\n" +
                "t.APPROVAL_KEY，\n" +
                "t.APPROVAL_SCHEDULE，\n" +
                "t.PROCESSING_STEPS，\n" +
                "t.PROCESSING_PERSONNEL，\n" +
                "t.PROGRESS_SITUATION，\n" +
                "to_char(t.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE ，\n" +
                "\n" +
                "to_char(t.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE ，\n" +
                "to_char(t.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE ，\n" +
                "\n" +
                "t.FORCED_SHUTDOWN，\n" +
                "t.CX_PROCESS_ID,to_char( p.create_, 'yyyy-mm-dd') create_  FROM PROJECT_SCHEDULE_MANAGE t ,process_info p" +
                " where t.process_id=p.id_ and ((t.forced_shutdown ='0') or t.forced_shutdown is null)");
        sql.append(" and  t.cx_process_id='"+cxProcessId+"'");
        sql.append(" and  t.flow_type='"+processName+"'");
        logger.info("查询sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return  list.size()>0 ? list.get(0) : null;

    }


    public HashMap<String, Object> query(Long processId) {
        StringBuilder sql = new StringBuilder();
        //验证测试进度填报任务流程
        sql.append("    select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       t.creator_,\n" +
                "       (select s.staff_name from s_staff s where s.staff_code=t.creator_) create_name, " +
                "       case when (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or info.current_link = '承接') then '已完成' " +
                "       else '审批' end APPROVAL_SCHEDULE," +
                "info.IMPLEMENT_PLAN_DATE,\n" +
                "info.COOPERATION_SIGN_DATE,\n" +
                "info.PLAN_DESIGN_DATE,\n" +
                "info.STUDY_DEVELOP_DATE,\n" +
                "info.VERIFICATION_TEST_DATE,\n" +
                "info.PROJECT_END_DATE\n \n" +
                "       from \n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       process_info t\n" +
                "       where t.id_=info.process_id");
        sql.append(" and  t.id_='"+processId+"'");
        logger.info("查询sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return  list.size()>0 ? list.get(0) : null;
    }

    /**
     * 项目进度综合查询
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> projectProgressControlQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String finishMilestone = params.get("finishMilestone");//实施方案进度
        String writeDate = params.get("writeDate");//时间
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人

        StringBuilder sql = new StringBuilder();
        sql.append("select info.* from (select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "        info.INSERTRESERVE,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.is_new,\n" +
                "       case\n" +
                "         when info.EXPENDTYPE = '01' then\n" +
                "          '资本性支出类'\n" +
                "         else\n" +
                "          '管理支出类'\n" +
                "       end EXPENDTYPE, --项目研发支出类型\n" +
                "       info.PROJECT_TYPE, --项目类型\n" +
                "       info.VESTING_BUSINESS, --项目归属业务\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager, --项目负责人姓名\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.province from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.province\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManagerProvince, --项目负责人姓名\n" +
                "       case\n" +
                "         when (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "              info.current_link = '承接') then\n" +
                "          '是'\n" +
                "         else\n" +
                "          '否'\n" +
                "       end finishResult, --项目立项是否完成\n" +
                "       to_char(info.PROJECT_SET_END_DATE, 'yyyy-mm-dd') PROJECT_SET_END_DATE, --项目立项计划完成日期\n" +
                "      to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE , --项目立项实际完成日期\n" +
                "       case\n" +
                "         when (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "              info.current_link = '承接') then\n" +
                "          '已完成'\n" +
                "         else\n" +
                "          ' 审批中'\n" +
                "       end situation, --立项进展情况\n" +
                "       case\n" +
                "         when ssfa.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          ssfa.is_it_completed\n" +
                "       end ssfa_is_it_completed， --实施方案是否完成\n" +
                "       ssfa.plan_date ssfa_plan_date, --实时方案计划完成时间\n" +
                "       ssfa.antual_end_date ssfa_antual_end_date, --实时方案实际完成时间\n" +
                "       ssfa.progress_situation ssfa_progress_situation, --实时方案进展情况\n" +
                "       ssfa.END_TIME ssfa_END_TIME, --实时方案填报完成日期\n" +
                "       case\n" +
                "         when jsgf.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          jsgf.is_it_completed\n" +
                "       end jsgf_is_it_completed, --技术规范书是否完成\n" +
                "       jsgf.reviewed_approved_date jsgf_reviewed_approved_date, --技术规范书评审通过日期\n" +
                "       jsgf.progress_situation jsgf_progress_situation, --技术规范书进展情况\n" +
                "       jsgf.END_TIME jsgf_END_TIME, --技术规范书填报完成日期\n" +
                "       case\n" +
                "         when htqd.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          htqd.is_it_completed\n" +
                "       end htqd_is_it_completed， --合同签订是否完成\n" +
                "       htqd.plan_date htqd_plan_date, --合同签订计划完成时间\n" +
                "       htqd.CONTRACT_NUMBER CONTRACT_NUMBER, --合同编号\n" +
                "       htqd.antual_end_date htqd_antual_end_date, --合同签订实际完成时间\n" +
                "       htqd.progress_situation htqd_progress_situation, --合同签订进展情况\n" +
                "       htqd.END_TIME htqd_END_TIME, --合同签订填报完成日期\n" +
                "       case\n" +
                "         when fasj.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          fasj.is_it_completed\n" +
                "       end fasj_is_it_completed， --方案设计是否完成\n" +
                "       fasj.plan_date fasj_plan_date, --方案设计计划完成时间\n" +
                "       fasj.antual_end_date fasj_antual_end_date, --方案设计实际完成时间\n" +
                "       fasj.progress_situation fasj_progress_situation, --方案设计进展情况\n" +
                "       fasj.END_TIME fasj_END_TIME, --方案设计填报完成日期\n" +
                "       case\n" +
                "         when yjkf.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          yjkf.is_it_completed\n" +
                "       end yjkf_is_it_completed， --研究开发是否完成\n" +
                "       yjkf.plan_date yjkf_plan_date, --研究开发计划完成时间\n" +
                "       yjkf.antual_end_date yjkf_antual_end_date, --研究开发实际完成时间\n" +
                "       yjkf.progress_situation yjkf_progress_situation, --研究开发进展情况\n" +
                "       yjkf.END_TIME yjkf_END_TIME, --研究开发填报完成日期\n" +
                "       case\n" +
                "         when yzcs.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          yzcs.is_it_completed\n" +
                "       end yzcs_is_it_completed， --验证测试是否完成\n" +
                "       yzcs.plan_date yzcs_plan_date, --验证测试计划完成时间\n" +
                "       yzcs.antual_end_date yzcs_antual_end_date, --验证测试实际完成时间\n" +
                "       yzcs.progress_situation yzcs_progress_situation, --验证测试进展情况\n" +
                "       yzcs.END_TIME yzcs_END_TIME, --验证测试填报完成日期\n" +
                "       case\n" +
                "         when xmjx.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          xmjx.is_it_completed\n" +
                "       end xmjx_is_it_completed， --項目立项是否完成\n" +
                "       xmjx.plan_date xmjx_plan_date, --項目立项计划完成时间\n" +
                "       xmjx.antual_end_date xmjx_antual_end_date, --項目立项实际完成时间\n" +
                "       xmjx.progress_situation xmjx_progress_situation, --項目立项进展情况\n" +
                "       xmjx.END_TIME xmjx_END_TIME, --項目立项填报完成日期\n" +
                "       tb.tb_create, --填报时间\n" +
                "       psmt.lcb, --里程碑\n" +
                "       t.creator_, --提出人账号\n" +
                "       s.province, -- 提出人省份\n" +
                "       s.dep_id --提出人部门id\n" +
                "\n" +
                "  from process_info t,\n" +
                "       INNOVATIVBUDGET_INFO info,\n" +
                "       innovativeProjectNew inno,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '实施方案进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) ssfa,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '技术规范书进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) jsgf,\n" +
                "       (select psm.cx_process_id,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       LISTAGG(cm.CONTRACT_NUMBER, ', ') WITHIN GROUP(ORDER BY cm.CONTRACT_NUMBER) AS CONTRACT_NUMBER\n" +
                "  from PROJECT_SCHEDULE_MANAGE psm, CONTRACT_INFO ci,CONTRACT_MESSAGE cm,process_info ttt\n" +
                " where psm.PROCESS_ID = ci.PROCESS_ID(+)\n" +
                " and ci.contract_id=cm.contract_id(+)\n" +
                " and psm.process_id(+)=ttt.id_\n" +
                " and psm.flow_type = '合同签订进度填报任务流程' and  (psm.forced_shutdown is null or (psm.forced_shutdown ='0' ))\n" +
                " group by psm.cx_process_id,\n" +
                "          psm.PLAN_DATE,\n" +
                "          psm.ANTUAL_END_DATE,\n" +
                "          psm.PROGRESS_SITUATION,\n" +
                "          psm.IS_IT_COMPLETED,\n" +
                "          psm.flow_type,\n" +
                "          psm.forced_shutdown,\n" +
                "          ttt.end_) htqd,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '方案设计进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) fasj,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '研究开发进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) yjkf,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '验证测试进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) yzcs,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) xmjx,\n" +
                "       (select psm.cx_process_id, max(pi.create_) tb_create\n" +
                "          from process_info pi, PROJECT_SCHEDULE_MANAGE psm\n" +
                "         where pi.id_ = psm.process_id\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' ))\n" +
                "         group by psm.cx_process_id) tb,\n" +
                "       (select psm.cx_process_id,\n" +
                "               LISTAGG(psm.flow_type, ',') WITHIN GROUP(ORDER BY psm.cx_process_id) lcb\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm\n" +
                "         where psm.approval_schedule = '已完成'\n" +
                "         group by psm.cx_process_id) psmt,\n" +
                "         s_staff s\n" +
                "\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.id_ = ssfa.cx_process_id(+)\n" +
                "   and t.id_ = jsgf.cx_process_id(+)\n" +
                "   and t.id_ = htqd.cx_process_id(+)\n" +
                "   and t.id_ = fasj.cx_process_id(+)\n" +
                "   and t.id_ = yjkf.cx_process_id(+)\n" +
                "   and t.id_ = yzcs.cx_process_id(+)\n" +
                "   and t.id_ = xmjx.cx_process_id(+)\n" +
                "   and t.id_ = tb.cx_process_id(+)\n" +
                "   and t.id_ = psmt.cx_process_id(+)\n" +
                "   and t.creator_ = s.staff_code(+) order by t.create_ desc ) info" +
                " where 1=1 ");

        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and info.creator_ = '"+loginAccount+"'");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and info.province = '"+loginProvince+"'");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and info.dep_id = '"+loginDeptId+"'");
        }
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(finishMilestone)) {
            if (!"项目立项".equals(finishMilestone)){
                sql.append("and info.LCB like '%" + finishMilestone + "%'");
            }

        }
        if (StringUtils.isNotBlank(writeDate)) {
            String[] dates = writeDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.TB_CREATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.TB_CREATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        sql.append("\nunion \nselect info.* from (select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "        info.INSERTRESERVE,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.is_new,\n" +
                "       case\n" +
                "         when info.EXPENDTYPE = '01' then\n" +
                "          '资本性支出类'\n" +
                "         else\n" +
                "          '管理支出类'\n" +
                "       end EXPENDTYPE, --项目研发支出类型\n" +
                "       info.PROJECT_TYPE, --项目类型\n" +
                "       info.VESTING_BUSINESS, --项目归属业务\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.STAFF_name from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.STAFF_name\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManager, --项目负责人姓名\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          (select s.province from s_staff s where s.staff_code = t.creator_)\n" +
                "         else\n" +
                "          (select s.province\n" +
                "             from s_staff s\n" +
                "            where s.staff_code = inno.budgetLeader)\n" +
                "       end projectManagerProvince, --项目负责人姓名\n" +
                "       case\n" +
                "         when (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "              info.current_link = '承接') then\n" +
                "          '是'\n" +
                "         else\n" +
                "          '否'\n" +
                "       end finishResult, --项目立项是否完成\n" +
                "       to_char(info.PROJECT_SET_END_DATE, 'yyyy-mm-dd') PROJECT_SET_END_DATE, --项目立项计划完成日期\n" +
                "      to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE , --项目立项实际完成日期\n" +
                "       case\n" +
                "         when (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "              info.current_link = '承接') then\n" +
                "          '已完成'\n" +
                "         else\n" +
                "          ' 审批中'\n" +
                "       end situation, --立项进展情况\n" +
                "       case\n" +
                "         when ssfa.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          ssfa.is_it_completed\n" +
                "       end ssfa_is_it_completed， --实施方案是否完成\n" +
                "       ssfa.plan_date ssfa_plan_date, --实时方案计划完成时间\n" +
                "       ssfa.antual_end_date ssfa_antual_end_date, --实时方案实际完成时间\n" +
                "       ssfa.progress_situation ssfa_progress_situation, --实时方案进展情况\n" +
                "       ssfa.END_TIME ssfa_END_TIME, --实时方案填报完成日期\n" +
                "       case\n" +
                "         when jsgf.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          jsgf.is_it_completed\n" +
                "       end jsgf_is_it_completed, --技术规范书是否完成\n" +
                "       jsgf.reviewed_approved_date jsgf_reviewed_approved_date, --技术规范书评审通过日期\n" +
                "       jsgf.progress_situation jsgf_progress_situation, --技术规范书进展情况\n" +
                "       jsgf.END_TIME jsgf_END_TIME, --技术规范书填报完成日期\n" +
                "       case\n" +
                "         when htqd.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          htqd.is_it_completed\n" +
                "       end htqd_is_it_completed， --合同签订是否完成\n" +
                "       htqd.plan_date htqd_plan_date, --合同签订计划完成时间\n" +
                "       htqd.CONTRACT_NUMBER CONTRACT_NUMBER, --合同编号\n" +
                "       htqd.antual_end_date htqd_antual_end_date, --合同签订实际完成时间\n" +
                "       htqd.progress_situation htqd_progress_situation, --合同签订进展情况\n" +
                "       htqd.END_TIME htqd_END_TIME, --合同签订填报完成日期\n" +
                "       case\n" +
                "         when fasj.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          fasj.is_it_completed\n" +
                "       end fasj_is_it_completed， --方案设计是否完成\n" +
                "       fasj.plan_date fasj_plan_date, --方案设计计划完成时间\n" +
                "       fasj.antual_end_date fasj_antual_end_date, --方案设计实际完成时间\n" +
                "       fasj.progress_situation fasj_progress_situation, --方案设计进展情况\n" +
                "       fasj.END_TIME fasj_END_TIME, --方案设计填报完成日期\n" +
                "       case\n" +
                "         when yjkf.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          yjkf.is_it_completed\n" +
                "       end yjkf_is_it_completed， --研究开发是否完成\n" +
                "       yjkf.plan_date yjkf_plan_date, --研究开发计划完成时间\n" +
                "       yjkf.antual_end_date yjkf_antual_end_date, --研究开发实际完成时间\n" +
                "       yjkf.progress_situation yjkf_progress_situation, --研究开发进展情况\n" +
                "       yjkf.END_TIME yjkf_END_TIME, --研究开发填报完成日期\n" +
                "       case\n" +
                "         when yzcs.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          yzcs.is_it_completed\n" +
                "       end yzcs_is_it_completed， --验证测试是否完成\n" +
                "       yzcs.plan_date yzcs_plan_date, --验证测试计划完成时间\n" +
                "       yzcs.antual_end_date yzcs_antual_end_date, --验证测试实际完成时间\n" +
                "       yzcs.progress_situation yzcs_progress_situation, --验证测试进展情况\n" +
                "       yzcs.END_TIME yzcs_END_TIME, --验证测试填报完成日期\n" +
                "       case\n" +
                "         when xmjx.is_it_completed is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          xmjx.is_it_completed\n" +
                "       end xmjx_is_it_completed， --項目立项是否完成\n" +
                "       xmjx.plan_date xmjx_plan_date, --項目立项计划完成时间\n" +
                "       xmjx.antual_end_date xmjx_antual_end_date, --項目立项实际完成时间\n" +
                "       xmjx.progress_situation xmjx_progress_situation, --項目立项进展情况\n" +
                "       xmjx.END_TIME xmjx_END_TIME, --項目立项填报完成日期\n" +
                "       tb.tb_create, --填报时间\n" +
                "       psmt.lcb, --里程碑\n" +
                "       t.creator_, --提出人账号\n" +
                "       s.province, -- 提出人省份\n" +
                "       s.dep_id --提出人部门id\n" +
                "\n" +
                "  from process_info t,\n" +
                "       INNOVATIVBUDGET_INFO info,\n" +
                "       innovativeProjectNew inno,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '实施方案进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) ssfa,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.REVIEWED_APPROVED_DATE, 'yyyy-mm-dd') REVIEWED_APPROVED_DATE,to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '技术规范书进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) jsgf,\n" +
                "       (select psm.cx_process_id,\n" +
                "       case\n" +
                "         when psm.IS_IT_COMPLETED is null then\n" +
                "          '否'\n" +
                "         else\n" +
                "          psm.IS_IT_COMPLETED\n" +
                "       end IS_IT_COMPLETED,\n" +
                "       to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "       to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE,\n" +
                "       to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "       psm.PROGRESS_SITUATION,\n" +
                "       LISTAGG(cm.CONTRACT_NUMBER, ', ') WITHIN GROUP(ORDER BY cm.CONTRACT_NUMBER) AS CONTRACT_NUMBER\n" +
                "  from PROJECT_SCHEDULE_MANAGE psm, CONTRACT_INFO ci,CONTRACT_MESSAGE cm,process_info ttt\n" +
                " where psm.PROCESS_ID = ci.PROCESS_ID(+)\n" +
                " and ci.contract_id=cm.contract_id(+)\n" +
                " and psm.process_id(+)=ttt.id_\n" +
                " and psm.flow_type = '合同签订进度填报任务流程' and  (psm.forced_shutdown is null or (psm.forced_shutdown ='0' ))\n" +
                " group by psm.cx_process_id,\n" +
                "          psm.PLAN_DATE,\n" +
                "          psm.ANTUAL_END_DATE,\n" +
                "          psm.PROGRESS_SITUATION,\n" +
                "          psm.IS_IT_COMPLETED,\n" +
                "          psm.flow_type,\n" +
                "          psm.forced_shutdown,\n" +
                "          ttt.end_) htqd,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '方案设计进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) fasj,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '研究开发进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) yjkf,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '验证测试进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) yzcs,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) xmjx,\n" +
                "       (select psm.cx_process_id, max(pi.create_) tb_create\n" +
                "          from process_info pi, PROJECT_SCHEDULE_MANAGE psm\n" +
                "         where pi.id_ = psm.process_id\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' ))\n" +
                "         group by psm.cx_process_id) tb,\n" +
                "       (select psm.cx_process_id,\n" +
                "               LISTAGG(psm.flow_type, ',') WITHIN GROUP(ORDER BY psm.cx_process_id) lcb\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm\n" +
                "         where psm.approval_schedule = '已完成'\n" +
                "         group by psm.cx_process_id) psmt,\n" +
                "         INNOVATE_STUDY_PERSON isp,\n" +
                "         s_staff s\n" +
                "\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.id_ = inno.item_(+)\n" +
                "   and t.id_ = ssfa.cx_process_id(+)\n" +
                "   and t.id_ = jsgf.cx_process_id(+)\n" +
                "   and t.id_ = htqd.cx_process_id(+)\n" +
                "   and t.id_ = fasj.cx_process_id(+)\n" +
                "   and t.id_ = yjkf.cx_process_id(+)\n" +
                "   and t.id_ = yzcs.cx_process_id(+)\n" +
                "   and t.id_ = xmjx.cx_process_id(+)\n" +
                "   and t.id_ = tb.cx_process_id(+)\n" +
                "   and t.id_ = psmt.cx_process_id(+)\n" +
                "   and info.PROCESS_ID = isp.process_id \n" +
                "   and isp.staff_account = '"+currentAccount+"' \n" +
                "   and t.creator_ = s.staff_code(+) order by t.create_ desc ) info" +
                " where 1=1 ");
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(finishMilestone)) {
            if (!"项目立项".equals(finishMilestone)){
                sql.append("and info.LCB like '%" + finishMilestone + "%'");
            }

        }
        if (StringUtils.isNotBlank(writeDate)) {
            String[] dates = writeDate.split("至");
            if (StringUtils.isNotBlank(dates[0])) {
                sql.append("AND info.TB_CREATE >= TO_DATE('"+dates[0]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
            if (StringUtils.isNotBlank(dates[1])) {
                sql.append("AND info.TB_CREATE <= TO_DATE('"+dates[1]+"', 'yyyy-mm-dd hh24:mi:ss') ");
            }
        }
        logger.info("进度管理综合查询:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        List<HashMap<String, Object>> data = sqlQuery.list();
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    //用来查询研发单位接口人
    public InnovateConfigRole getInnovateConfigRoleYfdw(String province,String city,String roleName,String company,String flowName) {
        String hql;
        hql = " from InnovateConfigRole t where t.province = ? and t.city = ? and t.roleName = ? and t.company = ? and t.flowName = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, province);
        query.setParameter(1, city);
        query.setParameter(2, roleName);
        query.setParameter(3, company);
        query.setParameter(4, flowName);
        List<InnovateConfigRole> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
