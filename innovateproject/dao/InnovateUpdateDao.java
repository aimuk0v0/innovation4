package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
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
 * Description: 创新项目变更
 * </p>
 *
 * @author LiuSL
 *
 *
 * <p>
 * History:
 * <p>
 * Date                         Author            Description
 * ---------------------------------------------------------------------------------
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateUpdateDao extends HibernateBaseDao<InnovateUpdate> {


    public List<InnovateUpdate> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from InnovateUpdate t where t.processId=?   order by t.id_")
                .setParameter(0, processId);
        List<InnovateUpdate> list = query.list();
        return list;
    }

    //发起的已经立项并且未结项项目
    public List<HashMap<String, Object>> getInnovateUpdate(String staffCode){
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT t.projectName, t.budgetcoding\n" +
                "FROM INNOVATIVBUDGET_INFO t\n" +
                "LEFT JOIN process_info info ON t.process_id = info.id_\n" +
                "left join (select tt.cx_process_id  from INNOVATE_UPDATE tt ,process_info info1 where tt.process_id=info1.id_\n" +
                "and info1.status_=2) aa \n" +
                "on info.id_=aa.cx_process_id\n" +
                "WHERE info.create_ < TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "  AND (info.task_name_ = '发起人结题')\n" +
                "  AND info.creator_ = ?\n" +
                "  and  aa.cx_process_id is null\n" +
                "GROUP BY t.projectname, t.budgetcoding\n" +
                "\n" +
                "UNION ALL\n" +
                "\n" +
                "-- 第二个查询（2025年之后的数据，且关联 PROJECT_SCHEDULE_MANAGE）\n" +
                "SELECT t.projectName, t.budgetcoding\n" +
                "  FROM INNOVATIVBUDGET_INFO t\n" +
                "  JOIN process_info info\n" +
                "    ON t.process_id = info.id_\n" +
                "  left JOIN (SELECT *\n" +
                "               FROM PROJECT_SCHEDULE_MANAGE psmt\n" +
                "              WHERE psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "                AND (psmt.forced_shutdown IS NULL OR\n" +
                "                    psmt.forced_shutdown = '0')\n" +
                "                AND psmt.is_it_completed = '是') psm\n" +
                "    ON psm.CX_PROCESS_ID = info.id_\n" +
                "  left join (select tt.cx_process_id\n" +
                "               from INNOVATE_UPDATE tt, process_info info1\n" +
                "              where tt.process_id = info1.id_\n" +
                "                and info1.status_ = 2) aa\n" +
                "    on info.id_ = aa.cx_process_id\n" +
                " WHERE info.create_ >= TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                " and info.task_id_='-1' --关单,已经立项\n" +
                " and psm.CX_PROCESS_ID is null\n" +
                "   and info.creator_ = ?\n" +
                "   and aa.cx_process_id is null\n" +
                " GROUP BY t.projectname, t.budgetcoding\n" +
                "-- 最终排序（对整个 UNION ALL 结果排序）\n" +
                " ORDER BY 1 DESC  ") ;
        logger.info("查询可变更创新项目sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,staffCode);
        sqlQuery.setParameter(1,staffCode);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<HashMap<String, Object>> getInnovateUpdate(String staffCode,String SearchName){
        StringBuilder sql = new StringBuilder();
        sql.append("select a.* from(SELECT t.projectName, t.budgetcoding\n" +
                "FROM INNOVATIVBUDGET_INFO t\n" +
                "LEFT JOIN process_info info ON t.process_id = info.id_\n" +
                "left join (select tt.cx_process_id  from INNOVATE_UPDATE tt ,process_info info1 where tt.process_id=info1.id_\n" +
                "and info1.status_=2) aa \n" +
                "on info.id_=aa.cx_process_id\n" +
                "WHERE info.create_ < TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "  AND (info.task_name_ = '发起人结题')\n" +
                "  AND info.creator_ = ?\n" +
                "  and  aa.cx_process_id is null\n" +
                "GROUP BY t.projectname, t.budgetcoding\n" +
                "\n" +
                "UNION ALL\n" +
                "\n" +
                "-- 第二个查询（2025年之后的数据，且关联 PROJECT_SCHEDULE_MANAGE）\n" +
                "SELECT t.projectName, t.budgetcoding\n" +
                "  FROM INNOVATIVBUDGET_INFO t\n" +
                "  JOIN process_info info\n" +
                "    ON t.process_id = info.id_\n" +
                "  left JOIN (SELECT *\n" +
                "               FROM PROJECT_SCHEDULE_MANAGE psmt\n" +
                "              WHERE psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "                AND (psmt.forced_shutdown IS NULL OR\n" +
                "                    psmt.forced_shutdown = '0')\n" +
                "                AND psmt.is_it_completed = '是') psm\n" +
                "    ON psm.CX_PROCESS_ID = info.id_\n" +
                "  left join (select tt.cx_process_id\n" +
                "               from INNOVATE_UPDATE tt, process_info info1\n" +
                "              where tt.process_id = info1.id_\n" +
                "                and info1.status_ = 2) aa\n" +
                "    on info.id_ = aa.cx_process_id\n" +
                " WHERE info.create_ >= TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                " and info.task_id_='-1' --关单,已经立项\n" +
                " and psm.CX_PROCESS_ID is null\n" +
                "   and info.creator_ = ?\n" +
                "   and aa.cx_process_id is null\n" +
                " GROUP BY t.projectname, t.budgetcoding\n" +
                "-- 最终排序（对整个 UNION ALL 结果排序）\n" +
                " ORDER BY 1 DESC) a");
        if (StringUtils.isNotBlank(SearchName)){
            SearchName=  "'%" + SearchName + "%'";
            sql.append(" where a.projectname like  ") ;
            sql.append(SearchName) ;
        }

        logger.info("查询可变更创新项目sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,staffCode);
        sqlQuery.setParameter(1,staffCode);

        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }
    public InnovativeInfo findInfoByProjectName(String ProjectName) {
        String hql = " from  InnovativeInfo where projectname= ? order by createDate desc";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, ProjectName);
        List<InnovativeInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<InnovateUpdate> getInnovateUpdate(Long cxProcessId) {
        Query query = this.getSession().createQuery("from InnovateUpdate t where t.cxProcessId=?   order by t.createTime desc")
                .setParameter(0, cxProcessId);
        List<InnovateUpdate> list = query.list();
        return list;
    }
    public List<ProjectScheduleManage> AllProjectScheduleManage( String processId) {
        String hql = "from ProjectScheduleManage t where  t.cxProcessId=? order by t.approvalKey desc";
        @SuppressWarnings("unchecked")
        List<ProjectScheduleManage> list = this.getHibernateTemplate().find(hql ,processId);
        return list.isEmpty() ? null : list;

    }

    public List<HashMap<String , Object>> getWorkloadDataByCodeAndMonth(String projectCode) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from  workload_report_form t where t.projectCode=?  ");
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,projectCode);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list;
    }

    public Page<HashMap<String, Object>> projectUpdateQuery(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String dept = params.get("dept");//研发单位
        String updateNumber = params.get("updateNumber");//变更编码
        String taskName = params.get("taskName");//当前任务

        StringBuilder sql = new StringBuilder();
        sql.append("select iu.process_id," +
                "info.process_id cxProcessId," +
                "       info.Budgetcoding,\n" +
                "       t.title_ title,\n" +
                "       info.Key_ cxKey,\n" +
                "       t.key_ UpdateKey,\n" +
                "       (select s.staff_name from s_staff s where s.staff_code = t.creator_) creator,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi') createTime,\n" +
                "       (select s.staff_name\n" +
                "          from s_staff s\n" +
                "         where s.staff_code = t.task_actor_) PROCESS_EXECUTOR,\n" +
                "       t.task_name_ taskName\n" +
                "  from INNOVATIVBUDGET_INFO info, INNOVATE_UPDATE iu, process_info t\n" +
                " where info.process_id = iu.cx_process_id\n" +
                "   and iu.process_id = t.id_");

        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and t.title_ like '%" + projectName + "%'");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append(" and info.key_ like '%" + projectKey + "%'");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append(" and info.budgetCoding like '%" + budgetCoding + "%'");
        }
        if (StringUtils.isNotBlank(dept)) {
            sql.append("  and ");
            sql.append(dept);
        }
        if (StringUtils.isNotBlank(updateNumber)) {
            sql.append(" and t.key_ like '%" + updateNumber + "%'");
        }
        if (StringUtils.isNotBlank(taskName)) {
            String[] strings = taskName.split(",");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < strings.length; i++) {
                if (i > 0) {
                    sb.append(",");
                }
                sb.append("'").append(strings[i]).append("'");
            }
            String result = sb.toString();

            if (taskName.contains("正常关闭")){
                sql.append(" and (t.status_='5' ");
                sql.append("  or t.task_name_  in ("+result+"))");
            }else {
                sql.append("  and t.task_name_  in ("+result+")");
            }

        }
        sql.append(" order by t.create_ desc ");

        logger.info("创新项目变更查询sql=====================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        List<HashMap<String, Object>> data = sqlQuery.list();
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }
    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }


    public Map<String, Object> getCreatUnit(String code) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from s_organization where Id_=? ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0,  code);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> result = query.list();
        return result.isEmpty() ? null : result.get(0);
    }


}
