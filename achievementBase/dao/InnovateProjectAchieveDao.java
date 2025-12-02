package com.ultra.uflow.extend.innovatev4.achievementBase.dao;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 */
@Repository
public class InnovateProjectAchieveDao extends HibernateBaseDao<InnovateProjectAchieve> {


    public List<PatentInventorTable> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from PatentInventorTable t where t.processId=? order by t.id_").setParameter(0, processId);
        List<PatentInventorTable> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from PatentInventorTable t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<Map<String, String>> getProjectName() {
        StringBuffer sb = new StringBuffer();

        sb.append(" select  a.* from (select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1' or\n" +
                "       t.task_name_ = '立项确认' or info.current_link = '承接')\n" +
                "   and t.create_ < TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "\n" +
                "union all\n" +
                "\n" +
                "select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.create_ >= TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "      \n" +
                "   and (SELECT CX_PROCESS_ID\n" +
                "          FROM PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         WHERE psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "           AND (psmt.forced_shutdown IS NULL OR psmt.forced_shutdown = '0')\n" +
                "           AND psmt.is_it_completed = '是'\n" +
                "           and psmt.cx_process_id = t.id_) is not null) a\n" +
                "           where \n" +
                "      \n" +
                "    (select iat.id_\n" +
                "          from INNOVATE_ACHIEVE_TABLE iat\n" +
                "         where a.process_id = iat.cx_process_id\n" +
                "           and status_ = '登记中') is null order by a.create_ desc  \n");
        logger.info("查询sql==========="+sb.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sb.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<Map<String, String>> getProjectNameByName(String id) {
        StringBuffer sb = new StringBuffer();

        sb.append("select  a.* from (select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1' or\n" +
                "       t.task_name_ = '立项确认' or info.current_link = '承接')\n" +
                "   and t.create_ < TO_DATE('2025-01-01', 'YYYY-MM-DD')\n");
        if (StringUtils.isNotBlank(id)){
            sb.append("   and t.title_ like '%"+id+"%'" );
        }
        sb.append(" union all ");
        sb.append("select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.create_ >= TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "      \n" +
                "   and (SELECT CX_PROCESS_ID\n" +
                "          FROM PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         WHERE psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "           AND (psmt.forced_shutdown IS NULL OR psmt.forced_shutdown = '0')\n" +
                "           AND psmt.is_it_completed = '是'\n" +
                "           and psmt.cx_process_id = t.id_) is not null ");
        if (StringUtils.isNotBlank(id)){
            sb.append("   and t.title_ like '%"+id+"%'" );
        }
        sb.append(" ) a\n" +
                "           where \n" +
                "    (select iat.id_\n" +
                "          from INNOVATE_ACHIEVE_TABLE iat\n" +
                "         where a.process_id = iat.cx_process_id\n" +
                "           and status_ = '登记中') is null");



        sb.append("  order by a.create_ desc  \n");
        logger.info("查询sql==========="+sb.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sb.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<Map<String, String>> getNameTreeAchieveByName(String id) {
        StringBuffer sb = new StringBuffer();
        sb.append(" select to_char(t.id_) process_id ,t.PROJECTNAME PROJECTNAME from INNOVATE_ACHIEVE_TABLE t where 1=1 and ( status_!='登记中' or status_ is null) and cx_Process_Id is null \n");
        if (StringUtils.isNotBlank(id)){
            sb.append("and t.PROJECTNAME like '%");
            sb.append(id+"'%");
        }
        logger.info("查询sql==========="+sb.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sb.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, String>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }




    public Page<HashMap<String, Object>> query(Map<String, String> params, int pageNo, int pageSize) {
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号
        String province = params.get("province");//预算项目编号

        StringBuilder sql = new StringBuilder();
        sql.append("select  a.* from (select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1' or\n" +
                "       t.task_name_ = '立项确认' or info.current_link = '承接')\n" +
                "   and t.create_ < TO_DATE('2025-01-01', 'YYYY-MM-DD')\n");


        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'\n");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%' ");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%' ");
        }

        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }

        sql.append(" union all ");
        sql.append("select to_char(info.process_id) process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE,\n" +
                "       info.PROJECT_TYPE,\n" +
                "       info.COOPERATION_NUMBER\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info\n" +
                " where t.id_ = info.process_id\n" +
                "   and t.create_ >= TO_DATE('2025-01-01', 'YYYY-MM-DD')\n" +
                "      \n" +
                "   and (SELECT CX_PROCESS_ID\n" +
                "          FROM PROJECT_SCHEDULE_MANAGE psmt\n" +
                "         WHERE psmt.flow_type = '项目结项进度填报任务流程'\n" +
                "           AND (psmt.forced_shutdown IS NULL OR psmt.forced_shutdown = '0')\n" +
                "           AND psmt.is_it_completed = '是'\n" +
                "           and psmt.cx_process_id = t.id_) is not null ");

        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and info.projectname like '%" + projectName + "%'\n");
        }
        if (StringUtils.isNotBlank(projectKey)) {
            sql.append("and info.key_ like '%" + projectKey + "%' ");
        }
        if (StringUtils.isNotBlank(budgetCoding)) {
            sql.append("and info.budgetCoding like '%" + budgetCoding + "%' ");
        }

        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        sql.append(" ) a\n" +
                "           where \n" +
                "    (select iat.id_\n" +
                "          from INNOVATE_ACHIEVE_TABLE iat\n" +
                "         where a.process_id = iat.cx_process_id\n" +
                "           and status_ = '登记中') is null");
        sql.append(" order by a.create_ desc");
        logger.info("查询sql:" + sql);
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

    public InnovateProjectAchieve getDataOneOrder(String key) {
        Query query = this.getSession().createQuery("from InnovateProjectAchieve t   where t.processKey like  ? order by t.processKey desc");
        query.setParameter(0, "%" + key + "%");  // 去掉单引号
        List<InnovateProjectAchieve> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    public List<InnovateProjectAchieve> getInnovate(Long processId) {
        Query query = this.getSession().createQuery("from InnovateProjectAchieve t where t.processId=? order by t.isProject").setParameter(0, processId);
        List<InnovateProjectAchieve> list = query.list();
        return list;
    }


    /**
     * 查询创新项目负责人
     * @param processId
     * @return
     */
    public List<Map<String, Object>> getBudgetLeader(String processId) {
        String sql = "select a.*,s.staff_name from (select case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManager\n" +
                "  from process_info t, INNOVATIVBUDGET_INFO info, innovativeProjectNew inno\n" +
                " where t.id_ = info.process_id\n" +
                "   and info.process_id = inno.item_\n" +
                "   and t.id_=? ) a,s_staff s where a.projectManager=s.staff_code\n ";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

}
