package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 类名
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
 * 2022年 05 月 20日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class Innovatev4Projectdao extends HibernateBaseDao<Innovatev4Project> {
    public List<Map<String, Object>> getData(Long processId) {
        StringBuffer hql = new StringBuffer();
        hql.append("SELECT ");
        hql.append(" tt.REQUEST_ID,");
        hql.append("tt.INSERTRESERVE,");
        hql.append("tt.BUDGETCODING,");
        hql.append("tt.PROJECTNAME,");
        hql.append("TO_CHAR(tt.CREATE_DATE,'YYYY') CREATE_DATE,");
        hql.append("tt.PROFESSIONALLINE,");
        hql.append("tt.EXPENDTYPE,");
        hql.append("tt.RESEARCHANDDEUNIT,");
        hql.append("tt.key_,");
        hql.append("tt.TOTAL_INVEST,");
        hql.append("t.FIELDSUMBUDGET,");
        hql.append("tt.LABOR_COST,");
        hql.append("tt.DIRECT_INPUT_COST,");
        hql.append(" tt.DEVELOPMENT_COST,");
        hql.append("tt.OTHER_COST,");
        hql.append("tt.USED_INVEST,");
        hql.append("tt.REMAININVEST,");
        hql.append("tt.REMARK ");
        hql.append(" FROM ");
        hql.append(" INNOVATIVBUDGET_INFO tt ");
        hql.append(" WHERE tt.PROCESS_ID=?");
        SQLQuery sqlQuery = getSession().createSQLQuery(hql.toString());
        sqlQuery.setParameter(0, processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 查询预算数据
     *
     * @param processId 流程ID
     * @return
     */
    public Innovatev4Project getDataBudget(Long processId) {
        String hql = "from Innovatev4Project t where t.processId=? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<Innovatev4Project> list = query.list();
        return (!list.isEmpty() || list != null) ? list.get(0) : null;
    }

    public Innovatev4Project getDataBudgetById(String Id) {
        String hql = "from Innovatev4Project t where t.budgetCoding=? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, Id);
        List<Innovatev4Project> list = query.list();
        return list.size()>0 ? list.get(0) : null;
    }

    /**
     * 添加创新预算数据
     *
     * @param info
     */
    public void addBudget(Innovatev4Project info) {
        getSession().save(info);
    }

    /**
     * 更改创新预算数据
     *
     * @param info
     */
    public void updateBudget(Innovatev4Project info) {
        getSession().update(info);
    }

    /**
     * 获取所有的项目名称
     *
     * @param
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listProjectName() {
        StringBuffer sql = new StringBuffer();
        sql.append("select t.project_name from INNOVATEV4_PROJECT t");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    //查询项目名称列表
    public List<Innovatev4Project> getProjectNameSelect() {
        StringBuffer sql = new StringBuffer();
        sql.append( " select t.ID_,\n" +
                "       t.PROCESS_ID,\n" +
                "       t.SELFIF,\n" +
                "       t.CXPROJECT_MANAGER,\n" +
                "       t.INIT_DEPT,\n" +
                "       t.FILTER_TEL,\n" +
                "       t.FILTER_EMAIL,\n" +
                "       t.TITLE,\n" +
                "       t.PROJECT_NAME,\n" +
                "       t.BUDGET_CODING,\n" +
                "       t.IF_COME_FINACE,\n" +
                "       t.RESEARCH_UNIT,\n" +
                "       t.INSERT_RESERVE,\n" +
                "       t.PEOJECT_CODITION,\n" +
                "       t.TEC_INNOVATION,\n" +
                "       t.EXPECTE_RESULTS,\n" +
                "       t.PROFESSIONAL_LINE,\n" +
                "       t.PROFESSION,\n" +
                "       t.ACTIVITY_TYPE,\n" +
                "       t.PROJECT_FORM,\n" +
                "       t.PLAN_START_TIME,\n" +
                "       t.PLAN_END_TIME,\n" +
                "       t.FIELD_SUM_BUDGET,\n" +
                "       t.PROJECT_MANAGER,\n" +
                "       t.REMARS,\n" +
                "       t.RESEARCH_BUDGET,\n" +
                "       t.EXPEND_TYPE,\n" +
                "       t.TOTALINVEST,\n" +
                "       t.LABOR_COST,\n" +
                "       t.DIRECTINPUT_COST,\n" +
                "       t.DEVELOPMENT_COST,\n" +
                "       t.OTHER_COST,\n" +
                "       t.USED_INVEST,\n" +
                "       t.REMAIN_INVEST,\n" +
                "       t.BUDGET_YEAR,\n" +
                "       t.SUBJECT_NUMBER,\n" +
                "       t.PROCESS_KEY\n" +
                ",t.DIRECT_INPUT_COST_CAPITAL_ALL\n" +
                ",t.DIRECT_INPUT_COST_ALL\n" +
                ",t.DEVELOPMENT_COST_ALL\n" +
                ",t.DEVELOPMENT_COST_CAPITAL_ALL\n" +
                ",t.LABOR_COST_YEAR\n" +
                ",t.DIRECT_INPUT_COST_CAPITAL_YEAR\n" +
                ",t.DIRECT_INPUT_COST_YEAR\n" +
                ",t.DIRECT_INPUT_COST_SUB_YEAR\n" +
                ",t.DEVELOPMENT_COST_CAPITAL_YEAR\n" +
                ",t.DEVELOPMENT_COST_YEAR\n" +
                ",t.DEVELOPMENT_COST_SUB_YEAR\n" +
                ",t.OTHER_COST_YEAR\n" +
                
                ",t.TYPE_,t.VESTING_BUSINESS"+
                "  from INNOVATEV4_PROJECT t\n" +
                " where t.budget_coding not in\n" +
                "       (select f.BUDGETCODING from INNOVATIVBUDGET_INFO f ,process_info p where  f.process_id=p.id_ )");

        System.out.println("sql结果:"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(Innovatev4Project.class);
        List<Innovatev4Project> list = sqlQuery.list();
        return list;
    }

    /**
     * 查询发起环节的预算编码数据
     * @param budgetCode
     * @return
     */
    public List<Innovatev4Project> getProjectNameSelectNew(String budgetCode) {
        StringBuffer sql = new StringBuffer();
        sql.append(" select t.ID_,\n" +
                "       t.PROCESS_ID,\n" +
                "       t.SELFIF,\n" +
                "       t.CXPROJECT_MANAGER,\n" +
                "       t.INIT_DEPT,\n" +
                "       t.FILTER_TEL,\n" +
                "       t.FILTER_EMAIL,\n" +
                "       t.TITLE,\n" +
                "       t.PROJECT_NAME,\n" +
                "       t.BUDGET_CODING,\n" +
                "       t.IF_COME_FINACE,\n" +
                "       t.RESEARCH_UNIT,\n" +
                "       t.INSERT_RESERVE,\n" +
                "       t.PEOJECT_CODITION,\n" +
                "       t.TEC_INNOVATION,\n" +
                "       t.EXPECTE_RESULTS,\n" +
                "       t.PROFESSIONAL_LINE,\n" +
                "       t.PROFESSION,\n" +
                "       t.ACTIVITY_TYPE,\n" +
                "       t.PROJECT_FORM,\n" +
                "       t.PLAN_START_TIME,\n" +
                "       t.PLAN_END_TIME,\n" +
                "       t.FIELD_SUM_BUDGET,\n" +
                "       t.PROJECT_MANAGER,\n" +
                "       t.REMARS,\n" +
                "       t.RESEARCH_BUDGET,\n" +
                "       t.EXPEND_TYPE,\n" +
                "       t.TOTALINVEST,\n" +
                "       t.LABOR_COST,\n" +
                "       t.DIRECTINPUT_COST,\n" +
                "       t.DEVELOPMENT_COST,\n" +
                "       t.OTHER_COST,\n" +
                "       t.USED_INVEST,\n" +
                "       t.REMAIN_INVEST,\n" +
                "       t.BUDGET_YEAR,\n" +
                "       t.SUBJECT_NUMBER,\n" +
                "       t.PROCESS_KEY\n" +
                ",t.DIRECT_INPUT_COST_CAPITAL_ALL\n" +
                ",t.DIRECT_INPUT_COST_ALL\n" +
                ",t.DEVELOPMENT_COST_ALL\n" +
                ",t.DEVELOPMENT_COST_CAPITAL_ALL\n" +
                ",t.LABOR_COST_YEAR\n" +
                ",t.DIRECT_INPUT_COST_CAPITAL_YEAR\n" +
                ",t.DIRECT_INPUT_COST_YEAR\n" +
                ",t.DIRECT_INPUT_COST_SUB_YEAR\n" +
                ",t.DEVELOPMENT_COST_CAPITAL_YEAR\n" +
                ",t.DEVELOPMENT_COST_YEAR\n" +
                ",t.DEVELOPMENT_COST_SUB_YEAR\n" +
                ",t.OTHER_COST_YEAR\n" +
                
                ",t.TYPE_,t.VESTING_BUSINESS" +
                "  from INNOVATEV4_PROJECT t\n" +
                " where t.budget_coding  in\n" +
                "       (select f.BUDGETCODING from INNOVATIVBUDGET_INFO f ,process_info p where  f.process_id=p.id_ and p.task_name_ ='重新发起')");
        if (StringUtils.isNotEmpty(budgetCode)) {
            sql.append(" and  t.budget_coding not in ('");
            sql.append(budgetCode);
            sql.append("')");
        }
        System.out.println(sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(Innovatev4Project.class);
        List<Innovatev4Project> list = sqlQuery.list();
        return list.size() > 0 ? list : null;
    }

    //查询项目名称列表

    public List<Innovatev4Project> getProjectNameByName(String searchName) {
        StringBuffer sql = new StringBuffer();
         sql .append( " select t.ID_,\n" +
                "       t.PROCESS_ID,\n" +
                "       t.SELFIF,\n" +
                "       t.CXPROJECT_MANAGER,\n" +
                "       t.INIT_DEPT,\n" +
                "       t.FILTER_TEL,\n" +
                "       t.FILTER_EMAIL,\n" +
                "       t.TITLE,\n" +
                "       t.PROJECT_NAME,\n" +
                "       t.BUDGET_CODING,\n" +
                "       t.IF_COME_FINACE,\n" +
                "       t.RESEARCH_UNIT,\n" +
                "       t.INSERT_RESERVE,\n" +
                "       t.PEOJECT_CODITION,\n" +
                "       t.TEC_INNOVATION,\n" +
                "       t.EXPECTE_RESULTS,\n" +
                "       t.PROFESSIONAL_LINE,\n" +
                "       t.PROFESSION,\n" +
                "       t.ACTIVITY_TYPE,\n" +
                "       t.PROJECT_FORM,\n" +
                "       t.PLAN_START_TIME,\n" +
                "       t.PLAN_END_TIME,\n" +
                "       t.FIELD_SUM_BUDGET,\n" +
                "       t.PROJECT_MANAGER,\n" +
                "       t.REMARS,\n" +
                "       t.RESEARCH_BUDGET,\n" +
                "       t.EXPEND_TYPE,\n" +
                "       t.TOTALINVEST,\n" +
                "       t.LABOR_COST,\n" +
                "       t.DIRECTINPUT_COST,\n" +
                "       t.DEVELOPMENT_COST,\n" +
                "       t.OTHER_COST,\n" +
                "       t.USED_INVEST,\n" +
                "       t.REMAIN_INVEST,\n" +
                "       t.BUDGET_YEAR,\n" +
                "       t.SUBJECT_NUMBER,\n" +
                "       t.PROCESS_KEY\n" +
                 ",t.DIRECT_INPUT_COST_CAPITAL_ALL\n" +
                         ",t.DIRECT_INPUT_COST_ALL\n" +
                         ",t.DEVELOPMENT_COST_ALL\n" +
                         ",t.DEVELOPMENT_COST_CAPITAL_ALL\n" +
                         ",t.LABOR_COST_YEAR\n" +
                         ",t.DIRECT_INPUT_COST_CAPITAL_YEAR\n" +
                         ",t.DIRECT_INPUT_COST_YEAR\n" +
                         ",t.DIRECT_INPUT_COST_SUB_YEAR\n" +
                         ",t.DEVELOPMENT_COST_CAPITAL_YEAR\n" +
                         ",t.DEVELOPMENT_COST_YEAR\n" +
                         ",t.DEVELOPMENT_COST_SUB_YEAR\n" +
                         ",t.OTHER_COST_YEAR\n" +
                         
                         ",t.TYPE_,t.VESTING_BUSINESS"+
                "  from INNOVATEV4_PROJECT t\n" +
                " where t.budget_coding not in\n" +
                "       (select f.BUDGETCODING from INNOVATIVBUDGET_INFO f ,process_info p where  f.process_id=p.id_ )");
         if (StringUtils.isNotEmpty(searchName)){
             sql.append("and t.PROJECT_NAME like '%");
             sql.append(searchName+"%'");
         }
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(Innovatev4Project.class);
        List<Innovatev4Project> list = sqlQuery.list();
        return list;
    }

    //根据项目名称获取项目信息
    public Innovatev4Project getProjectByName(String projectName) {
        String hql = "from Innovatev4Project t where t.projectName = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, projectName);
        return query.list().isEmpty() ? null : (Innovatev4Project) query.list().get(0);
    }

    public String queryDomainLabel(String domainCode, String domainValue) {
        String sql = "select v.value_meaning from s_domain d, s_domain_value v where v.domain_id = d.domain_id and d.domain_code = ? and v.domain_value = ?";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, domainCode);
        query.setParameter(1, domainValue);
        List list = query.list();
        return list.isEmpty() ? null : (String) list.get(0);
    }

    /**
     * 获取创新项目专业字典
     *
     * @param
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<String> listDomainValues() {
        String sql = "select sv.domain_value from   s_Domain  sd  right join S_DOMAIN_VALUE sv  on sv.DOMAIN_ID=sd.DOMAIN_ID where sd.DOMAIN_NAME='创新项目专业'";
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list();
    }

    /**
     * 查询专业字典中对应的key
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> domainValue(String domainValue, String value) {
        String sql = "select sv.domain_value, sv.VALUE_MEANING  from   s_Domain  sd  right join S_DOMAIN_VALUE sv  on sv.DOMAIN_ID=sd.DOMAIN_ID \n" +
                "where sd.DOMAIN_NAME=? and sv.VALUE_MEANING=? ";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, domainValue);
        query.setParameter(1, value);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    /**
     * 查询预算编码
     * @return
     */
    public List<Innovatev4Project> getBudCoding(String budCode) {
        String hql = "SELECT t FROM Innovatev4Project t where t.budgetCoding=?";
        System.out.println(hql);
        Query query = getSession().createQuery(hql);
        query.setParameter(0, budCode);
        System.out.println(query.list());
        return query.list();
    }

    /**
     * 通过预算编码,修改推送状态
     * @return
     */
    public void updateInfo(String budCode) {
        String hql = " update Innovatev4Project t set t.initDept = '0' where t.budgetCoding = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, budCode);
        query.executeUpdate();

    }
    public List<ProcessAttach> getFileTaskName(Long processId) {
        String hql = "SELECT t FROM ProcessAttach t where t.processInfo=? and states='1'";
        System.out.println(hql);
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        System.out.println(query.list());
        return query.list();
    }
}
