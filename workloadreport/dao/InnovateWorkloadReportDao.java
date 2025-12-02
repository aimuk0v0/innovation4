package com.ultra.uflow.extend.innovatev4.workloadreport.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class InnovateWorkloadReportDao extends HibernateBaseDao<InnovateWorkloadReport> {

    /**
     * 根据工单id，删除工作量数据
     */
    public void deleteOldWorkloads(Long processId) {
        String hql = " delete from InnovateWorkloadReport t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    /**
     * 根据工单id，查询工作量数据
     *
     * @param processId
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<InnovateWorkloadReport> findWorkloadByProcess(Long processId) {
        String hql = " from InnovateWorkloadReport t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovateWorkloadReport> list = query.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 根据主流程查询上报人员信息
     *
     * @param processId
     * @return
     */
    public List<InnovateWorkloadReport> findWorkloadByProjectProcess(Long processId) {
        String sql = "select  * from INNOVATE_WORKLOAD_REPORT t where t.report_month is not null and t.project_procss_= " + processId;
        SQLQuery query = this.getSession().createSQLQuery(sql).addEntity(InnovateWorkloadReport.class);
        List<InnovateWorkloadReport> list = query.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 根据工单projectCode,reportMonth查询工作量数据
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<InnovateWorkloadReport> findWorkloadByCodeAndMonth(String projectCode, String reportMonth) {
        String hql = " from InnovateWorkloadReport t where t.projectCode = ? and reportMonth='" + reportMonth + "'";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectCode);
        List<InnovateWorkloadReport> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public Page getTodoList(String staffCode, int pageNo, int pageSize) {
        String sql = "select p.id_,\n" +
                "       p.task_id_,\n" +
                "       p.pd_name_,\n" +
                "       p.title_,\n" +
                "       p.key_,\n" +
                "       p.creator_,\n" +
                "       (select staff_name from s_staff where staff_code = p.creator_) creator_name,\n" +
                "       to_char(p.create_, 'yyyy-MM-dd hh24:mi') create_,\n" +
                "       p.task_name_,\n" +
                "       f.major,\n" +
                "       p.task_actor_,\n" +
                "       (select staff_name from s_staff where staff_code = p.task_actor_) task_actor_name\n" +
                "  from process_info p, workload_report_form f\n" +
                " where f.item_ = p.id_\n" +
                "   and p.pd_name_ = '工作量上报流程'\n" +
                "   and p.task_actor_ = '" + staffCode + "'\n" +
                " order by p.create_ desc";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql);
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public Page<HashMap<String, Object>> getWorkloadReport(int pageNo, int pageSize, Map<String, String> params) {
        String title = params.get("title");
        String key = params.get("key");
        String date = params.get("date");
        String dept = params.get("dept");
        String task = params.get("task");
        String sendDate = params.get("sendDate");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人
        StringBuilder sql = new StringBuilder();
        sql.append("select * from (select aa.* ,bb.project_code key from ( ");
        sql.append("select p.id_,\n" +
                "       f.projectcode,\n" +
                "       f.projectname,\n" +
                "       f.reqdept,\n" +
                "       CASE  \n" +
                " WHEN  f.deptLeader IS NULL and  f.technician IS  NULL  \n" +
                "  THEN \n" +
                " \t' ' \n" +
                " \t ELSE f.reportmonth  \n" +
                " \tEND reportmonth,\n" +
                "       p.creator_,\n" +
                "       s.staff_name creator_name,\n" +
                "       to_char(p.create_, 'yyyy-MM-dd hh24:mi') create_,\n" +
                "       p.task_name_,\n" +
                "       p.task_actor_,\n" +
                "       (select staff_name from s_staff where staff_code = p.task_actor_) task_actor_name\n" +
                "  from process_info p, workload_report_form f,S_STAFF s\n" +
                " where f.item_ = p.id_\n" +
                "   and p.creator_ = s.staff_code(+)\n" +
                "   and p.pd_name_ = '工作量上报流程' ");
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and p.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(title)) {
            sql.append(" and f.projectname like '%" + title + "%'\n");
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and f.projectcode like '%" + key + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(dept)) {
            String[] deptArray = dept.split(",");
            sql.append(" and (");
            for (int i = 0; i < deptArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(deptArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(task) && !"人力未返回".equals(task) && !"人力已返回".equals(task)) {
            if ("研发单位接口人审批".equals(task)){
                //科技创新管理员审批
                task="'科技创新管理员审批','研发单位接口人审批'";
                sql.append(" and p.task_name_ in ("+task+")");
            }else {
                sql.append(" and p.task_name_ like '%" + task + "%'\n");
            }

        }
        if (StringUtils.isNotBlank(sendDate)) {
            String[] sendDates = sendDate.split("至");
            sql.append("  and p.end_ >= to_date('").append(sendDates[0]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append("  and p.end_ <= to_date('").append(sendDates[1]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append(" and p.status_ !='8'");
        }
        sql.append(" order by p.create_ desc");
        sql.append(" )aa\n" +
                "   left join (select distinct hr.project_code,hr.report_date from innovate_workload_report_hr hr) bb on  aa.projectcode=bb.project_code \n" +
                "       and replace(replace(aa.reportmonth, '年', '-'), '月', '') =bb.report_date");
        if (StringUtils.isNotBlank(task)) {
            if ("人力未返回".equals(task)) {
                sql.append(" where  bb.project_code is null ");
            } else if ("人力已返回".equals(task)) {
                sql.append(" where bb.project_code is  not  null ");
            }

        }
        sql.append("\nunion \nselect aa.* ,bb.project_code key from ( ");
        sql.append("select p.id_,\n" +
                "       f.projectcode,\n" +
                "       f.projectname,\n" +
                "       f.reqdept,\n" +
                "       CASE  \n" +
                " WHEN  f.deptLeader IS NULL and  f.technician IS  NULL  \n" +
                "  THEN \n" +
                " \t' ' \n" +
                " \t ELSE f.reportmonth  \n" +
                " \tEND reportmonth,\n" +
                "       p.creator_,\n" +
                "       s.staff_name creator_name,\n" +
                "       to_char(p.create_, 'yyyy-MM-dd hh24:mi') create_,\n" +
                "       p.task_name_,\n" +
                "       p.task_actor_,\n" +
                "       (select staff_name from s_staff where staff_code = p.task_actor_) task_actor_name\n" +
                "  from process_info p, workload_report_form f,INNOVATE_STUDY_PERSON isp,S_STAFF s\n" +
                " where f.item_ = p.id_\n" +
                "   and p.id_ = isp.process_id and isp.staff_account = '"+currentAccount+"' \n" +
                "   and p.creator_ = s.staff_code(+)\n" +
                "   and p.pd_name_ = '工作量上报流程' ");
        if (StringUtils.isNotBlank(title)) {
            sql.append(" and f.projectname like '%" + title + "%'\n");
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and f.projectcode like '%" + key + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(dept)) {
            String[] deptArray = dept.split(",");
            sql.append(" and (");
            for (int i = 0; i < deptArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(deptArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(task) && !"人力未返回".equals(task) && !"人力已返回".equals(task)) {
            if ("研发单位接口人审批".equals(task)){
                //科技创新管理员审批
                task="'科技创新管理员审批','研发单位接口人审批'";
                sql.append(" and p.task_name_ in ("+task+")");
            }else {
                sql.append(" and p.task_name_ like '%" + task + "%'\n");
            }

        }
        if (StringUtils.isNotBlank(sendDate)) {
            String[] sendDates = sendDate.split("至");
            sql.append("  and p.end_ >= to_date('").append(sendDates[0]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append("  and p.end_ <= to_date('").append(sendDates[1]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append(" and p.status_ !='8'");
        }
        sql.append(" order by p.create_ desc");
        sql.append(" )aa\n" +
                "   left join (select distinct hr.project_code,hr.report_date from innovate_workload_report_hr hr) bb on  aa.projectcode=bb.project_code \n" +
                "       and replace(replace(aa.reportmonth, '年', '-'), '月', '') =bb.report_date");
        if (StringUtils.isNotBlank(task)) {
            if ("人力未返回".equals(task)) {
                sql.append(" where  bb.project_code is null ");
            } else if ("人力已返回".equals(task)) {
                sql.append(" where bb.project_code is  not  null ");
            }

        }
        sql.append(") order by create_ desc");
        logger.info("工作量上报查询的sql:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public List<Map<Object, Object>> getWorkloadFile(int pageNo, int pageSize, Map<String, String> params) {
        String title = params.get("title");
        String key = params.get("key");
        String date = params.get("date");
        String dept = params.get("dept");
        String task = params.get("task");
        String sendDate = params.get("sendDate");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人
        StringBuilder sql = new StringBuilder();
        sql.append("select aa.* ,bb.project_code key from ( ");
        sql.append("select p.id_,\n" +
                "       f.projectcode,\n" +
                "       f.projectname,\n" +
                "       f.reqdept,\n" +
                "       CASE \n" +
                "  WHEN  f.deptLeader IS NULL and  f.technician IS  NULL \n" +
                "     THEN \n" +
                "\t  ' ' \n " +
                "\t  ELSE f.reportmonth  END reportmonth, \n" +
                "       p.creator_,\n" +
                "       s.staff_name creator_name,\n" +
                "       to_char(p.create_, 'yyyy-MM-dd hh24:mi') create_,\n" +
                "       p.task_name_,\n" +
                "       p.task_actor_,\n" +
                "       (select staff_name from s_staff where staff_code = p.task_actor_) task_actor_name\n" +
                "  from process_info p, workload_report_form f,S_STAFF s\n" +
                " where f.item_ = p.id_\n" +
                "   and p.creator_ = s.staff_code(+)\n" +
                "   and p.pd_name_ = '工作量上报流程'\n");
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and p.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(title)) {
            sql.append(" and f.projectname like '%" + title + "%'\n");
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and f.projectcode like '%" + key + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(dept)) {
            String[] deptArray = dept.split(",");
            sql.append(" and (");
            for (int i = 0; i < deptArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(deptArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(task) && !"人力未返回".equals(task) && !"人力已返回".equals(task)) {
            if ("研发单位接口人审批".equals(task)){
                //科技创新管理员审批
                task="'科技创新管理员审批','研发单位接口人审批'";
                sql.append(" and p.task_name_ in ("+task+")");
            }else {
                sql.append(" and p.task_name_ like '%" + task + "%'\n");
            }
        }
        if (StringUtils.isNotBlank(sendDate)) {
            String[] sendDates = sendDate.split("至");
            sql.append("  and p.end_ >= to_date('").append(sendDates[0]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append("  and p.end_ <= to_date('").append(sendDates[1]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append(" and p.status_ !='8'");
        }
        sql.append(" order by p.create_ desc");
        sql.append(" )aa\n" +
                "   left join (select distinct hr.project_code,hr.report_date from innovate_workload_report_hr hr) bb on  aa.projectcode=bb.project_code \n" +
                "       and replace(replace(aa.reportmonth, '年', '-'), '月', '') =bb.report_date");
        if (StringUtils.isNotBlank(task)) {
            if ("人力未返回".equals(task)) {
                sql.append(" where  bb.project_code is  null ");
            } else if ("人力已返回".equals(task)) {
                sql.append(" where bb.project_code is not null ");
            }

        }
        sql.append("\nunion \nselect aa.* ,bb.project_code key from ( ");
        sql.append("select p.id_,\n" +
                "       f.projectcode,\n" +
                "       f.projectname,\n" +
                "       f.reqdept,\n" +
                "       CASE \n" +
                "  WHEN  f.deptLeader IS NULL and  f.technician IS  NULL \n" +
                "     THEN \n" +
                "\t  ' ' \n " +
                "\t  ELSE f.reportmonth  END reportmonth, \n" +
                "       p.creator_,\n" +
                "       s.staff_name creator_name,\n" +
                "       to_char(p.create_, 'yyyy-MM-dd hh24:mi') create_,\n" +
                "       p.task_name_,\n" +
                "       p.task_actor_,\n" +
                "       (select staff_name from s_staff where staff_code = p.task_actor_) task_actor_name\n" +
                "  from process_info p, workload_report_form f,INNOVATE_STUDY_PERSON isp,S_STAFF s\n" +
                " where f.item_ = p.id_\n" +
                "   and p.id_ = isp.process_id and isp.staff_account = '"+currentAccount+"' \n" +
                "   and p.creator_ = s.staff_code(+)\n" +
                "   and p.pd_name_ = '工作量上报流程'\n");
        if (StringUtils.isNotBlank(title)) {
            sql.append(" and f.projectname like '%" + title + "%'\n");
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and f.projectcode like '%" + key + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(dept)) {
            String[] deptArray = dept.split(",");
            sql.append(" and (");
            for (int i = 0; i < deptArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(deptArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(task) && !"人力未返回".equals(task) && !"人力已返回".equals(task)) {
            if ("研发单位接口人审批".equals(task)){
                //科技创新管理员审批
                task="'科技创新管理员审批','研发单位接口人审批'";
                sql.append(" and p.task_name_ in ("+task+")");
            }else {
                sql.append(" and p.task_name_ like '%" + task + "%'\n");
            }
        }
        if (StringUtils.isNotBlank(sendDate)) {
            String[] sendDates = sendDate.split("至");
            sql.append("  and p.end_ >= to_date('").append(sendDates[0]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append("  and p.end_ <= to_date('").append(sendDates[1]).append("', 'YYYY-MM-DD HH24:MI:SS') ");
            sql.append(" and p.status_ !='8'");
        }
        sql.append(" order by p.create_ desc");
        sql.append(" )aa\n" +
                "   left join (select distinct hr.project_code,hr.report_date from innovate_workload_report_hr hr) bb on  aa.projectcode=bb.project_code \n" +
                "       and replace(replace(aa.reportmonth, '年', '-'), '月', '') =bb.report_date");
        if (StringUtils.isNotBlank(task)) {
            if ("人力未返回".equals(task)) {
                sql.append(" where  bb.project_code is  null ");
            } else if ("人力已返回".equals(task)) {
                sql.append(" where bb.project_code is not null ");
            }

        }
        logger.info("工作量导出" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }

    public Page getWorkloadReportDetail(int pageNo, int pageSize, Map<String, String> params) {
        String staffName = params.get("staffName");
        String staffAccount = params.get("staffAccount");
        String name = params.get("name");
        String code = params.get("code");
        String date = params.get("date");
        String province = params.get("province");
        String businessline = params.get("businessline");
        String expendType = params.get("expendType");
        String major = params.get("major");
        //String staff = params.get("staff");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人

        StringBuilder sql = new StringBuilder("select * from (select t.creator_,\n" +
                "       p.id_,\n" +
                "       f.reqdept,\n" +
                "       f.businessline,\n" +
                "       f.expendtype,\n" +
                "       f.major,\n" +
                "       r.project_name,\n" +
                "       r.project_code,\n" +
                "       r.project_level,\n" +
                "       r.staff_name_,\n" +
                "       r.staff_account,\n" +
                "       r.report_month,\n" +
                "       r.workload,\n" +
                "       r.project_content,\n" +
                "       r.remarks,\n" +
                "       p.create_\n" +
                "  from process_info             p,\n" +
                "       workload_report_form     f,\n" +
                "       innovate_workload_report r,\n" +
                "       process_info             t,\n" +
                "       s_staff s                  \n" +
                " where f.item_ = p.id_\n" +
                "   and r.procss_ = p.id_\n" +
                "   and p.pd_name_ = '工作量上报流程'\n" +
                "   and r.report_month is not null\n" +
                "   and f.projectprocssid = t.id_(+)\n" +
                "   and t.creator_ = s.staff_code (+)\n");
        /*if (StringUtils.isNotBlank(staff)) {
            sql.append(" and t.creator_= '" + staff + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and t.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and r.staff_name_ like '%" + staffName + "%'\n");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and r.staff_account like '%" + staffAccount + "%'\n");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and r.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and r.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.businessline = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        sql.append("\nunion \nselect t.creator_,\n" +
                "       p.id_,\n" +
                "       f.reqdept,\n" +
                "       f.businessline,\n" +
                "       f.expendtype,\n" +
                "       f.major,\n" +
                "       r.project_name,\n" +
                "       r.project_code,\n" +
                "       r.project_level,\n" +
                "       r.staff_name_,\n" +
                "       r.staff_account,\n" +
                "       r.report_month,\n" +
                "       r.workload,\n" +
                "       r.project_content,\n" +
                "       r.remarks,\n" +
                "       p.create_\n" +
                "  from process_info             p,\n" +
                "       workload_report_form     f,\n" +
                "       innovate_workload_report r,\n" +
                "       process_info             t,\n" +
                "       INNOVATE_STUDY_PERSON isp  \n" +
                " where f.item_ = p.id_\n" +
                "   and r.procss_ = p.id_\n" +
                "   and p.pd_name_ = '工作量上报流程'\n" +
                "   and r.report_month is not null\n" +
                "   and f.projectprocssid = t.id_(+)\n" +
                "   and r.project_procss_ = isp.process_id\n" +
                "   and isp.staff_account = '"+currentAccount+"' \n");
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and r.staff_name_ like '%" + staffName + "%'\n");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and r.staff_account like '%" + staffAccount + "%'\n");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and r.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and r.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.businessline = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        sql.append(") order by create_ desc, staff_account");
        logger.info("工作量明细查询sql:" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public List<Map<String, String>> getWorkloadReportDetailExcelExportData(int pageNo, int pageSize, Map<String, String> params) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;

        String staffName = params.get("staffName");
        String staffAccount = params.get("staffAccount");
        String name = params.get("name");
        String code = params.get("code");
        String date = params.get("date");
        String province = params.get("province");
        String businessline = params.get("businessline");
        String expendType = params.get("expendType");
        String major = params.get("major");
        //String staff = params.get("staff");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人

        StringBuilder sql = new StringBuilder("select * from (select p.id_,\n" +
                "       f.reqdept,\n" +
                "       (select sv.value_meaning from s_domain sd, s_domain_value sv where sv.domain_id = sd.domain_id and sd.domain_code = 'professionLine' and sv.domain_value = f.businessline) businessline,\n" +
                "       (select sv.value_meaning from s_domain sd, s_domain_value sv where sv.domain_id = sd.domain_id and sd.domain_code = 'primaryType' and sv.domain_value = f.expendtype) expendtype,\n" +
                "       f.major,\n" +
                "       r.project_name,\n" +
                "       r.project_code,\n" +
                "       r.project_level,\n" +
                "       r.staff_name_,\n" +
                "       r.staff_account,\n" +
                "       r.report_month,\n" +
                "       r.workload,\n" +
                "       r.project_content,\n" +
                "       r.remarks,\n" +
                "       p.create_\n" +
                "  from process_info p, workload_report_form f, innovate_workload_report r,\n" +
                "       process_info             t, \n" +
                "       s_staff s                  \n" +
                " where f.item_ = p.id_\n" +
                "   and r.procss_ = p.id_\n" +
                "   and f.projectprocssid = t.id_(+)\n" +
                "   and t.creator_ = s.staff_code (+)\n" +
                "   and p.pd_name_ = '工作量上报流程' and r.report_month is not null \n");
        /*if (StringUtils.isNotBlank(staff)) {
            sql.append(" and t.creator_= '" + staff + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and t.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and r.staff_name_ like '%" + staffName + "%'\n");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and r.staff_account like '%" + staffAccount + "%'\n");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and r.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and r.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.businessline = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        sql.append("\nunion \nselect p.id_,\n" +
                "       f.reqdept,\n" +
                "       (select sv.value_meaning from s_domain sd, s_domain_value sv where sv.domain_id = sd.domain_id and sd.domain_code = 'professionLine' and sv.domain_value = f.businessline) businessline,\n" +
                "       (select sv.value_meaning from s_domain sd, s_domain_value sv where sv.domain_id = sd.domain_id and sd.domain_code = 'primaryType' and sv.domain_value = f.expendtype) expendtype,\n" +
                "       f.major,\n" +
                "       r.project_name,\n" +
                "       r.project_code,\n" +
                "       r.project_level,\n" +
                "       r.staff_name_,\n" +
                "       r.staff_account,\n" +
                "       r.report_month,\n" +
                "       r.workload,\n" +
                "       r.project_content,\n" +
                "       r.remarks,\n" +
                "       p.create_\n" +
                "  from process_info p, workload_report_form f, innovate_workload_report r,\n" +
                "       process_info             t, \n" +
                "       INNOVATE_STUDY_PERSON isp  \n" +
                " where f.item_ = p.id_\n" +
                "   and r.procss_ = p.id_\n" +
                "   and f.projectprocssid = t.id_(+)\n" +
                "   and r.project_procss_ = isp.process_id\n" +
                "   and isp.staff_account = '"+currentAccount+"' \n" +
                "   and p.pd_name_ = '工作量上报流程' and r.report_month is not null \n");
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and r.staff_name_ like '%" + staffName + "%'\n");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and r.staff_account like '%" + staffAccount + "%'\n");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and r.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and r.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(r.report_month, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.businessline = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        sql.append(") order by create_ desc, staff_account");
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }

    public Page getManCost(int pageNo, int pageSize, Map<String, String> params) {
        String staffName = params.get("staffName");
        String staffAccount = params.get("staffAccount");
        String name = params.get("name");
        String code = params.get("code");
        String province = params.get("province");
        String businessline = params.get("businessline");
        String expendType = params.get("expendType");
        String major = params.get("major");
        //String staff = params.get("staff");
        String date = params.get("date");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人

        StringBuilder sql = new StringBuilder("select * from (SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  workload_report_form f,\n" +
                "  innovate_workload_report_hr h ,process_info p ,s_staff s   \n" +
                "  WHERE 1=1   \n" +
                "  and p.pd_name_='创新项目'\n" +
                "  and p.key_=h.project_code\n" +
                "  and p.creator_  = s.staff_code(+) \n" +
                " and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))    \n");
        /*if (StringUtils.isNotBlank(staff)) {
            sql.append(" and p.creator_= '" + staff + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and p.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_name_ like '%" + staffName + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_account like '%" + staffAccount + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and h.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and h.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and h.speciality_line = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and h.speciality = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("  and h.project_code = f.projectcode\n" +
                " AND h.report_date = REPLACE (\n" +
                "  REPLACE ( f.reportmonth, '年', '-' ),\n" +
                " '月',\n" +
                " '')GROUP BY\n" +
                "h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date");
        sql.append("\nunion \nSELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  workload_report_form f,\n" +
                "  innovate_workload_report_hr h ,process_info p ,INNOVATE_STUDY_PERSON isp  \n" +
                "  WHERE 1=1   \n" +
                "  and p.pd_name_='创新项目'\n" +
                "  and p.key_=h.project_code\n" +
                "  and p.id_  = isp.process_id \n" +
                "  and isp.staff_account = '"+currentAccount+"' \n" +
                " and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))    \n");
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_name_ like '%" + staffName + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_account like '%" + staffAccount + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and h.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and h.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and h.speciality_line = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and h.speciality = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("  and h.project_code = f.projectcode\n" +
                " AND h.report_date = REPLACE (\n" +
                "  REPLACE ( f.reportmonth, '年', '-' ),\n" +
                " '月',\n" +
                " '')GROUP BY\n" +
                "h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date");

        sql.append(") order by project_code desc, region, report_date desc");
        logger.info("发的说法" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public List<Map<String, String>> getManCostExcelExportData(int pageNo, int pageSize, Map<String, String> params) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;

        String staffName = params.get("staffName");
        String staffAccount = params.get("staffAccount");
        String name = params.get("name");
        String code = params.get("code");
        String province = params.get("province");
        String businessline = params.get("businessline");
        String expendType = params.get("expendType");
        String major = params.get("major");
        //String staff = params.get("staff");
        String date = params.get("date");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人
        StringBuilder sql = new StringBuilder("select h.id_,\n" +
                "       h.key,\n" +
                "       h.title,\n" +
                "       h.project_name,\n" +
                "       h.project_code,\n" +
                "       h.report_date,\n" +
                "       h.speciality,\n" +
                "       h.speciality_line,\n" +
                "       h.region,\n" +
                "       h.pay,\n" +
                "       h.endowment,\n" +
                "       h.medical,\n" +
                "       h.unemployment,\n" +
                "       h.employment_injury,\n" +
                "       h.birth_insurance,\n" +
                "       h.accumulation_fund,\n" +
                "       h.annuity,\n" +
                " h.project_cost\n" +
                "  from workload_report_form f, innovate_workload_report_hr h  ,process_info p ,s_staff s  \n" +
                " where h.project_code = f.projectcode  and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n" +
                "   and h.report_date = replace(replace(f.reportmonth, '年', '-'), '月', '')  and p.pd_name_='创新项目'\n" +
                "   and p.key_=h.project_code \n" +
                "   and p.creator_  = s.staff_code(+) \n");
        /*if (StringUtils.isNotBlank(staff)) {
            sql.append(" and p.creator_= '" + staff + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and p.creator_ = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_name_ like '%" + staffName + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_account like '%" + staffAccount + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and h.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and h.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and h.speciality_line = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and h.speciality = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("GROUP BY h.id_,\n" +
                "       h.key,\n" +
                "       h.title,\n" +
                "       h.project_name,\n" +
                "       h.project_code,\n" +
                "       h.report_date,\n" +
                "       h.speciality,\n" +
                "       h.speciality_line,\n" +
                "       h.region,\n" +
                "       h.pay,\n" +
                "       h.endowment,\n" +
                "       h.medical,\n" +
                "       h.unemployment,\n" +
                "       h.employment_injury,\n" +
                "       h.birth_insurance,\n" +
                "       h.accumulation_fund,\n" +
                "       h.annuity,\n" +
                " h.project_cost");
        sql.append("\nunion \nselect h.id_,\n" +
                "       h.key,\n" +
                "       h.title,\n" +
                "       h.project_name,\n" +
                "       h.project_code,\n" +
                "       h.report_date,\n" +
                "       h.speciality,\n" +
                "       h.speciality_line,\n" +
                "       h.region,\n" +
                "       h.pay,\n" +
                "       h.endowment,\n" +
                "       h.medical,\n" +
                "       h.unemployment,\n" +
                "       h.employment_injury,\n" +
                "       h.birth_insurance,\n" +
                "       h.accumulation_fund,\n" +
                "       h.annuity,\n" +
                " h.project_cost\n" +
                "  from workload_report_form f, innovate_workload_report_hr h  ,process_info p ,INNOVATE_STUDY_PERSON isp  \n" +
                " where h.project_code = f.projectcode  and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n" +
                "   and h.report_date = replace(replace(f.reportmonth, '年', '-'), '月', '')  and p.pd_name_='创新项目'\n" +
                "   and p.key_=h.project_code \n" +
                "   and f.projectprocssid = isp.process_id \n" +
                "   and isp.staff_account = '"+currentAccount+"' \n");
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_name_ like '%" + staffName + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and (select r.ID_ from innovate_workload_report r   where f.projectcode = r.project_code and r.staff_account like '%" + staffAccount + "%'and ROWNUM =1) is not null  ");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append(" and h.project_name like '%" + name + "%'\n");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append(" and h.project_code like '%" + code + "%'\n");
        }
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and h.speciality_line = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.expendtype = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and h.speciality = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("GROUP BY h.id_,\n" +
                "       h.key,\n" +
                "       h.title,\n" +
                "       h.project_name,\n" +
                "       h.project_code,\n" +
                "       h.report_date,\n" +
                "       h.speciality,\n" +
                "       h.speciality_line,\n" +
                "       h.region,\n" +
                "       h.pay,\n" +
                "       h.endowment,\n" +
                "       h.medical,\n" +
                "       h.unemployment,\n" +
                "       h.employment_injury,\n" +
                "       h.birth_insurance,\n" +
                "       h.accumulation_fund,\n" +
                "       h.annuity,\n" +
                " h.project_cost");
        sql.append(" order by project_code desc, region, report_date desc");
        logger.info("sql:++++++++++++" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }

    public List<Map<String, String>> getManCostExcelExportDataByMonth(int pageNo, int pageSize, Map<String, String> params) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;

        String staffName = params.get("staffName");
        String staffAccount = params.get("staffAccount");
        String name = params.get("name");
        String code = params.get("code");
        String province = params.get("province");
        String businessline = params.get("businessline");
        String expendType = params.get("expendType");
        String major = params.get("major");
        //String creater = params.get("staff");
        String date = params.get("date");
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人

        StringBuilder sql = new StringBuilder("select a.*\n" +
                "  from (select r.project_code,\n" +
                "               r.project_name,\n" +
                "              r.major_ major1,\n" +
                "               r.report_month,\n" +
                "               (select sv.value_meaning\n" +
                "                  from s_domain sd, s_domain_value sv\n" +
                "                 where sv.domain_id = sd.domain_id\n" +
                "                   and sd.domain_code = 'professionLine'\n" +
                "                   and sv.domain_value = f.businessline) businessline,\n" +
                "               f.major,\n" +
                "               r.staff_name_,\n" +
                "               r.staff_account,\n" +
                "               r.project_level,\n" +
                "               to_char(r.workload) workload,\n" +
                "               r.project_content,\n" +
                "               r.remarks,\n" +
                "\t\t\t\t\t\t\t  case when nvl((select st.dep_name from s_staff st  where r.staff_account=st.STAFF_CODE) ,'无')='null' then  '无' \n" +
                "                 else nvl((select st.dep_name from s_staff st  where r.staff_account=st.STAFF_CODE) ,'无') end depment,\n" +
                "               '' pay,\n" +
                "               '' endowment,\n" +
                "               '' medical,\n" +
                "               '' unemployment,\n" +
                "               '' employment_injury,\n" +
                "               '' birth_insurance,\n" +
                "               '' accumulation_fund,\n" +
                "               '' annuity,\n" +
                "               '' project_cost,\n" +
                "               '' region_cost,\n" +
                "               '' project_cost_sum\n" +
                "         from (select ff.* from workload_report_form ff \n" +
                "          inner join innovate_workload_report_hr hr on ff.PROJECTCODE=hr.PROJECT_CODE\n" +
                "          and replace(replace(ff.reportmonth, '年', '-'), '月', '') =hr.report_date  ) f\n" +
                "          , innovate_workload_report r\n" +
                "          , s_staff s\n" +
                "WHERE\n" +
                "  f.PROJECTCODE = r.PROJECT_CODE \n" +
                "   AND f.PROJECTCODE IN ( SELECT project_code FROM innovate_workload_report_hr )\n" +
                "   AND  r.REPORT_MONTH = f.reportmonth AND f.REQUSER  = s.staff_code(+) and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n");
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        /*if (StringUtils.isNotBlank(creater)) {
            sql.append(" and f.reqUser = '" + creater + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and f.reqUser = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("        union all\n" +
                "        select h.project_code,\n" +
                "               h.project_name,\n" +
                "               '' major1,\n" +
                "               replace(h.report_date, '-', '年') || '月' report_date,\n" +
                "               (select sv.value_meaning\n" +
                "                  from s_domain sd, s_domain_value sv\n" +
                "                 where sv.domain_id = sd.domain_id\n" +
                "                   and sd.domain_code = 'professionLine'\n" +
                "                   and sv.domain_value = h.speciality_line) speciality_line,\n" +
                "               h.speciality,\n" +
                "               '' staff_name_,\n" +
                "               '' staff_account,\n" +
                "               h.region,\n" +
                "               '' workload,\n" +
                "               '' project_content,\n" +
                "               '' remarks,\n" +
                "\t\t\t\t\t\t\t ''depment,\n" +
                "               h.pay,\n" +
                "               h.endowment,\n" +
                "               h.medical,\n" +
                "               h.unemployment,\n" +
                "               h.employment_injury,\n" +
                "               h.birth_insurance,\n" +
                "               h.accumulation_fund,\n" +
                "               h.annuity,\n" +
                "to_char(\n" +
                "cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost,\n" +
                "h.region_cost,\n" +
                "               '' project_cost_sum\n" +
                "          from workload_report_form f, innovate_workload_report_hr h, s_staff s\n" +
                "         where h.project_code = f.projectcode\n" +
                "           and f.REQUSER  = s.staff_code(+)\n" +
                "           and replace(h.report_date, '-', '年') || '月' = f.reportmonth   and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n");
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        /*if (StringUtils.isNotBlank(creater)) {
            sql.append(" and f.reqUser = '" + creater + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and f.reqUser = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
                sql.append("        union all\n" +
                "        select h.project_code,\n" +
                "               h.project_name,\n" +
                "               '' major1,\n" +
                "               replace(h.report_date, '-', '年') || '月' report_date,\n" +
                "     '' speciality_line,\n" +
                "               '' speciality,\n" +
                "               '' staff_name_,\n" +
                "               '' staff_account,\n" +
                "               '' project_level,\n" +
                "               '' workload,\n" +
                "               '' project_content,\n" +
                "               '' remarks,\n" +
                "\t\t\t\t\t\t\t '' depment,\n" +
                "               '' pay,\n" +
                "               '' endowment,\n" +
                "               '' medical,\n" +
                "               '' unemployment,\n" +
                "               '' employment_injury,\n" +
                "               '' birth_insurance,\n" +
                "               '' accumulation_fund,\n" +
                "               '' annuity,\n" +
                "               '' project_cost,\n" +
                "               '' region_cost,\n" +
                "to_char(\n" +
                " sum(\n" +
                "cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER ))) project_cost_sum\n" +
                "          from workload_report_form f, innovate_workload_report_hr h, s_staff s\n" +
                "         where h.project_code = f.projectcode\n" +
                "           and f.REQUSER  = s.staff_code(+)\n" +
                "           and replace(h.report_date, '-', '年') || '月' = f.reportmonth   and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n" );
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        /*if (StringUtils.isNotBlank(creater)) {
            sql.append(" and f.reqUser = '" + creater + "'\n");
        }*/
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and f.reqUser = '"+loginAccount+"'\n");
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = '"+loginProvince+"'\n");
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = '"+loginDeptId+"'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("         group by h.project_code,\n" +
                "                  h.project_name,\n" +
                "                  h.report_date,\n" +
                "                  h.speciality_line,\n" +
                "                  h.speciality\n");
        sql.append("\nunion \nselect r.project_code,\n" +
                "               r.project_name,\n" +
                "              r.major_ major1,\n" +
                "               r.report_month,\n" +
                "               (select sv.value_meaning\n" +
                "                  from s_domain sd, s_domain_value sv\n" +
                "                 where sv.domain_id = sd.domain_id\n" +
                "                   and sd.domain_code = 'professionLine'\n" +
                "                   and sv.domain_value = f.businessline) businessline,\n" +
                "               f.major,\n" +
                "               r.staff_name_,\n" +
                "               r.staff_account,\n" +
                "               r.project_level,\n" +
                "               to_char(r.workload) workload,\n" +
                "               r.project_content,\n" +
                "               r.remarks,\n" +
                "\t\t\t\t\t\t\t  case when nvl((select st.dep_name from s_staff st  where r.staff_account=st.STAFF_CODE) ,'无')='null' then  '无' \n" +
                "                 else nvl((select st.dep_name from s_staff st  where r.staff_account=st.STAFF_CODE) ,'无') end depment,\n" +
                "               '' pay,\n" +
                "               '' endowment,\n" +
                "               '' medical,\n" +
                "               '' unemployment,\n" +
                "               '' employment_injury,\n" +
                "               '' birth_insurance,\n" +
                "               '' accumulation_fund,\n" +
                "               '' annuity,\n" +
                "               '' project_cost,\n" +
                "               '' region_cost,\n" +
                "               '' project_cost_sum\n" +
                "         from (select ff.* from workload_report_form ff \n" +
                "          inner join innovate_workload_report_hr hr on ff.PROJECTCODE=hr.PROJECT_CODE\n" +
                "          and replace(replace(ff.reportmonth, '年', '-'), '月', '') =hr.report_date  ) f\n" +
                "          , innovate_workload_report r\n" +
                "          , INNOVATE_STUDY_PERSON isp\n" +
                "WHERE\n" +
                "  f.PROJECTCODE = r.PROJECT_CODE \n" +
                "  and r.project_procss_ = isp.process_id \n" +
                "  and isp.staff_account = '"+currentAccount+"' \n" +
                "   AND f.PROJECTCODE IN ( SELECT project_code FROM innovate_workload_report_hr )\n" +
                "   AND  r.REPORT_MONTH = f.reportmonth and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n");
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("        union all\n" +
                "        select h.project_code,\n" +
                "               h.project_name,\n" +
                "               '' major1,\n" +
                "               replace(h.report_date, '-', '年') || '月' report_date,\n" +
                "               (select sv.value_meaning\n" +
                "                  from s_domain sd, s_domain_value sv\n" +
                "                 where sv.domain_id = sd.domain_id\n" +
                "                   and sd.domain_code = 'professionLine'\n" +
                "                   and sv.domain_value = h.speciality_line) speciality_line,\n" +
                "               h.speciality,\n" +
                "               '' staff_name_,\n" +
                "               '' staff_account,\n" +
                "               h.region,\n" +
                "               '' workload,\n" +
                "               '' project_content,\n" +
                "               '' remarks,\n" +
                "\t\t\t\t\t\t\t ''depment,\n" +
                "               h.pay,\n" +
                "               h.endowment,\n" +
                "               h.medical,\n" +
                "               h.unemployment,\n" +
                "               h.employment_injury,\n" +
                "               h.birth_insurance,\n" +
                "               h.accumulation_fund,\n" +
                "               h.annuity,\n" +
                "to_char(\n" +
                "cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost,\n" +
                "h.region_cost,\n" +
                "               '' project_cost_sum\n" +
                "          from workload_report_form f, innovate_workload_report_hr h, INNOVATE_STUDY_PERSON isp\n" +
                "         where h.project_code = f.projectcode\n" +
                "  and f.projectprocssid = isp.process_id \n" +
                "  and isp.staff_account = '"+currentAccount+"' \n" +
                "           and replace(h.report_date, '-', '年') || '月' = f.reportmonth   and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n");
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("        union all\n" +
                "        select h.project_code,\n" +
                "               h.project_name,\n" +
                "               '' major1,\n" +
                "               replace(h.report_date, '-', '年') || '月' report_date,\n" +
                "     '' speciality_line,\n" +
                "               '' speciality,\n" +
                "               '' staff_name_,\n" +
                "               '' staff_account,\n" +
                "               '' project_level,\n" +
                "               '' workload,\n" +
                "               '' project_content,\n" +
                "               '' remarks,\n" +
                "\t\t\t\t\t\t\t '' depment,\n" +
                "               '' pay,\n" +
                "               '' endowment,\n" +
                "               '' medical,\n" +
                "               '' unemployment,\n" +
                "               '' employment_injury,\n" +
                "               '' birth_insurance,\n" +
                "               '' accumulation_fund,\n" +
                "               '' annuity,\n" +
                "               '' project_cost,\n" +
                "               '' region_cost,\n" +
                "to_char(\n" +
                " sum(\n" +
                "cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER ))) project_cost_sum\n" +
                "          from workload_report_form f, innovate_workload_report_hr h, INNOVATE_STUDY_PERSON isp\n" +
                "         where h.project_code = f.projectcode\n" +
                "  and f.projectprocssid = isp.process_id \n" +
                "  and isp.staff_account = '"+currentAccount+"' \n" +
                "           and replace(h.report_date, '-', '年') || '月' = f.reportmonth   and ((f.deptLeader IS not null)  or  (f.technician IS  not NULL ))   \n" );
        if (StringUtils.isNotBlank(province)) {
            String[] provinceArray = province.split(",");
            sql.append(" and (");
            for (int i = 0; i < provinceArray.length; i++) {
                if (i > 0) {
                    sql.append(" or");
                }
                sql.append(" f.reqdept like '%").append(provinceArray[i]).append("%'");
            }
            sql.append(" )\n");
        }
        if (StringUtils.isNotBlank(businessline)) {
            sql.append(" and f.BUSINESSLINE = '" + businessline + "'\n");
        }
        if (StringUtils.isNotBlank(expendType)) {
            sql.append(" and f.EXPENDTYPE = '" + expendType + "'\n");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and f.major = '" + major + "'\n");
        }
        if (StringUtils.isNotBlank(date)) {
            String[] dates = date.split(" - ");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') >= to_date('" + dates[0].substring(0, 7) + "', 'yyyy-MM')\n");
            sql.append(" and to_date(replace(replace(f.reportmonth, '年', '-'), '月', ''), 'yyyy-MM') <= to_date('" + dates[1].substring(0, 7) + "', 'yyyy-MM')\n");
        }
        sql.append("         group by h.project_code,\n" +
                "                  h.project_name,\n" +
                "                  h.report_date,\n" +
                "                  h.speciality_line,\n" +
                "                  h.speciality\n");
        sql.append(" ) a\n" +
                " where 1 = 1 \n"  );
        if (StringUtils.isNotBlank(staffName)) {
            sql.append(" and a.staff_name_ like '%" + staffName + "%'\n");
        }
        if (StringUtils.isNotBlank(staffAccount)) {
            sql.append(" and a.staff_account like '%" + staffAccount + "%'\n");
        }
        if (StringUtils.isNotBlank(name)) {
            sql.append("and a.project_name like '%" + name + "%'");
        }
        if (StringUtils.isNotBlank(code)) {
            sql.append("and a.project_code like '%" + code + "%'");
        }
        sql.append(" order by a.report_month DESC,\n" +
                "a.project_code,\n" +
                "a.project_level nulls last,\n" +
                "a.staff_account nulls last,\n" +
                "a.remarks nulls last,\n" +
                "a.pay nulls first");

        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info("按照月份导出sql" + sqlQuery);
        return sqlQuery.list();
    }

    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    public List<Map<String, String>> getDomainValue(String domainCode) {
        String sql = "select sv.domain_value, sv.value_meaning from s_domain sd, s_domain_value sv where sv.domain_id = sd.domain_id and sd.domain_code = ? order by sv.value_order";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setParameter(0, domainCode);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list;
    }

    public List<BigDecimal> getBudgetProcessId(Long id) {
        String sql = "select PROJECT_PROCSS_ from INNOVATE_WORKLOAD_REPORT where PROCSS_=?";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, id);
        return query.list();
    }

    public String getNumberByPProcessId(Long PProocessId) {
        String sql = "select  count(distinct staff_account) numberPerson from INNOVATE_WORKLOAD_REPORT t where t.project_procss_=?  and t.report_month is not null\n";
        logger.info("查询参与人数sql+++++++++++++++++++++++++++++++++" + sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, PProocessId);
        return query.list().isEmpty() ? "0" : query.list().get(0) + "";
    }

    public void deleteByProcessId(Long processID) {
        String sql = "delete from workload_report_form t where t.item_ =?";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processID);
        query.executeUpdate();
    }

    /**
     * 研发单位下拉框
     *
     * @return
     */
    public List<Map<String, String>> researchCompanyVale() {
        String sql = "select sv.domain_value, sv.value_meaning\n" +
                "  from s_domain sd, s_domain_value sv\n" +
                " where sv.domain_id = sd.domain_id\n" +
                "   and sd.domain_code = 'researchCompanyValue'\n" +
                " order by sv.value_order ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list;
    }


    public List<Map<Object, Object>> getWorkloadDataByMonth(String reportMonth) {

        StringBuilder sql = new StringBuilder();
        sql.append("select a.* from (select t.report_month, t.project_code,t.procss_\n" +
                "  from INNOVATE_WORKLOAD_REPORT t\n" +
                " group by t.report_month, t.project_code,t.procss_\n" +
                "having t.report_month = ? ) a left join process_info p on a.procss_=p.id_\n" +
                "where p.task_id_='-1'");
        logger.info("工作量导出" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,reportMonth);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }
    public List<HashMap<String , Object>> getWorkloadDataByCodeAndMonth(String projectCode,String reportMonth) {
        StringBuilder sql = new StringBuilder();
        sql.append("select * from  workload_report_form t where t.projectCode=? and t.reportMonth=?  ");
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,projectCode);
        sqlQuery.setParameter(1,reportMonth);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<HashMap<String, Object>> list = sqlQuery.list();
        return list;
    }

    public List<Map<Object, Object>> queryWorkLoadManCostSumByKey(String key,String reportDate) {
        StringBuffer sql = new StringBuffer();
        sql.append("select sum (tt.project_cost) project_costSUM from (SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) " +
                "+ cast( h.endowment AS NUMBER ) " +
                "+ cast( h.medical AS NUMBER ) " +
                "+ cast( h.unemployment AS NUMBER ) " +
                "+ cast( h.employment_injury AS NUMBER ) " +
                "+ cast( h.birth_insurance AS NUMBER ) " +
                "+ cast( h.accumulation_fund AS NUMBER ) " +
                "+ cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  innovate_workload_report_hr h\n" +
                "  WHERE 1=1  and project_code=?\n" +
                "   and report_date=?\n" +
                " GROUP BY\n" +
                " h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.report_date order by h.project_code desc, h.region, h.report_date desc) tt\n");
        logger.info("通过创新编码查询所有的人工费用" + sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setParameter(1, reportDate);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
}
