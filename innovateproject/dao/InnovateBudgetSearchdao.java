package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovate.orginnovate.model.WebServiceLog;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目dao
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
 * 2022年 05 月 30日   18:13         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateBudgetSearchdao extends HibernateBaseDao<Innovatev4Project> {
    /**
     * 预算创新查询
     *
     * @param params   查询参数
     * @param pageNo   当前页数
     * @param pageSize 每页大小
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<Object, Object>> InnovateBudgetRearch(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String researchName = params.get("ResearchName");//研发项目名称
        String researchNumber = params.get("ResearchNumber");//研发项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
        String major = params.get("major");//专业
        String activityType = params.get("activityType");//研发活动类型
        String activityCostType = params.get("activityCostType");//研发项目支出类型
        String projectStatus = params.get("projectStatus");//项目状态
        String taskName = params.get("taskName");//当前任务
        String createTime = params.get("createTime");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String projectForm = params.get("projectForm");//研发项目形式
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select * from INNOVATEV4_PROJECT ");
        sql.append("where 1=1");
        if (StringUtils.isNotBlank(researchName)){
            sql.append("and PROJECT_NAME like ? ");
            researchName="%"+researchName+"%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(researchNumber)){
            sql.append("and BUDGET_CODING like ? ");
            researchNumber="%"+researchNumber+"%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)){
            sql.append("and PROVINCE = ? ");
            paramList.add(province);
        }
        if (StringUtils.isNotBlank(city)){
            sql.append("and CITY = ? ");
            paramList.add(city);
        }
        if (StringUtils.isNotBlank(major)){
            sql.append("and PROFESSION in");
            sql.append("(");
            sql.append(major);
            sql.append(")");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)){
            sql.append("and PROFESSIONAL_LINE like ?");
            professionLine="%"+professionLine+"%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityCostType)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(projectStatus)){
            sql.append("and PROJECT_STATUS = ?");
            paramList.add(projectStatus);
        }
        if (StringUtils.isNotBlank(taskName)){
            sql.append("and TASK_NAME like ?");
            taskName="%"+taskName+"%";
            paramList.add(taskName);
        }
        if (StringUtils.isNotBlank(projectForm)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append("AND TO_DATE(T.CREATE_, 'YYYY-MM-DD HH24:MI:SS') >= TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append("AND TO_DATE(T.CREATE_, 'YYYY-MM-DD HH24:MI:SS') <= TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS') ");
            paramList.add(createEnd);
        }
        logger.info("创新项目"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(DaoUtil.getPagingSql(sql.toString(), pageNo, pageSize));
        DaoUtil.sqlParamIncoming(paramList,sqlQuery);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        System.out.println("one"+sqlQuery.list());
        return sqlQuery.list();
    }
    /**
     * * 预算创新查询总数
     *
     * @param params   查询参数
     * @return
             */
    @SuppressWarnings("unchecked")
    public int InnovateBudgetCount(Map<String, String> params) {
        String researchName = params.get("ResearchName");//研发项目名称
        String researchNumber = params.get("ResearchNumber");//研发项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
        String major = params.get("major");//专业
        String activityType = params.get("activityType");//研发活动类型
        String activityCostType = params.get("activityCostType");//研发项目支出类型
        String projectStatus = params.get("projectStatus");//项目状态
        String taskName = params.get("taskName");//当前任务
        String createTime = params.get("createTime");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String projectForm = params.get("projectForm");//研发项目形式
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select count(*) from (");
        sql.append("select * from  INNOVATEV4_PROJECT ");
        sql.append("where 1=1 ");
        if (StringUtils.isNotBlank(researchName)){
            sql.append("and PROJECT_NAME like ? ");
            researchName="%"+researchName+"%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(researchNumber)){
            sql.append("and BUDGET_CODING like ? ");
            researchNumber="%"+researchNumber+"%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)){
            sql.append("and PROVINCE = ? ");
            paramList.add(province);
        }
        if (StringUtils.isNotBlank(city)){
            sql.append("and CITY = ? ");
            paramList.add(city);
        }
        if (StringUtils.isNotBlank(major)){
            sql.append("and PROFESSION in");
            sql.append("(");
            sql.append(major);
            sql.append(")");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)){
            sql.append("and PROFESSIONAL_LINE like ?");
            professionLine="%"+professionLine+"%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityCostType)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(projectStatus)){
            sql.append("and PROJECT_STATUS = ?");
            paramList.add(projectStatus);
        }
        if (StringUtils.isNotBlank(taskName)){
            sql.append("and TASK_NAME like ?");
            taskName="%"+taskName+"%";
            paramList.add(taskName);
        }
        if (StringUtils.isNotBlank(projectForm)){
            sql.append("and ACTIVITY_TYPE = ?");
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append("AND TO_DATE(T.CREATE_, 'YYYY-MM-DD HH24:MI:SS') >= TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append("AND TO_DATE(T.CREATE_, 'YYYY-MM-DD HH24:MI:SS') <= TO_DATE(?, 'YYYY-MM-DD HH24:MI:SS') ");
            paramList.add(createEnd);
        }
        sql.append(")");
        logger.info("创新项目总数"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        DaoUtil.sqlParamIncoming(paramList,sqlQuery);
        return Integer.valueOf(sqlQuery.uniqueResult().toString());
    }

    /**
     * @author power
     *
     * 获取数字字典list
     */
    @SuppressWarnings("unchecked")
    public List<String> getDomainValueList(String domainCode) {
        String sql = "SELECT SDV.DOMAIN_VALUE FROM S_DOMAIN SD, S_DOMAIN_VALUE SDV WHERE SD.DOMAIN_ID = SDV.DOMAIN_ID AND SD.DOMAIN_CODE = ?";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, domainCode);
        return query.list();
    }

    /**
     * 获得最大后六位的数字
     * @return
     */
    public List<String> getCodeSix() {
        String sql = "select tt.BUDGETCODING from INNOVATIVBUDGET_INFO tt where tt.FORMTEMPLATE_='否' order by  ((substr(tt.BUDGETCODING,-6)+0)) DESC ";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list();
    }
    /**
     * 获得后六位的数字
     * @return
     */
    public List<String> getPMSCode() {
        String sql = "SELECT tt.REQUEST_ID FROM INNOVATIVBUDGET_INFO tt  order by case when (( substr( tt.REQUEST_ID,- 6 ) + 0 ))  is null then 1 else 0 end asc,(( substr( tt.REQUEST_ID,- 6 ) + 0 ))  desc\n" +
                "\n ";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list();
    }
    public List<String> getCreatUnit(String code) {
        String sql = "select ORG_NAME from s_organization where Id_=?";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,code);
        return query.list();
    }
    public List<String> getCreatUnit() {
//        String sql = "select org_name from  s_organization_bak where  length(id_)=6 and LENGTH(SUPER_ID)=6 and SUBSTR(id_,6, 1)='1'  \n" +
//                "and SUBSTR(id_,3, 3)='000'\n" +
//                "order by id_";
        String sql = "select org_name from  s_organization where  length(id_)=6 and LENGTH(SUPER_ID)=6 and SUBSTR(id_,6, 1)='1'  \n" +
                "and SUBSTR(id_,3, 3)='000'\n" +
                "order by id_";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list();
    }
    public List<String> getCreatUnitByOrgName(String orgName) {
//        String sql = "select org_name from  s_organization_bak where  length(id_)=6 and LENGTH(SUPER_ID)=6 and SUBSTR(id_,6, 1)='1'  \n" +
//                "and SUBSTR(id_,3, 3)='000' and org_name like ?\n" +
//                "order by id_";
        String sql = "select org_name from  s_organization where  length(id_)=6 and LENGTH(SUPER_ID)=6 and SUBSTR(id_,6, 1)='1'  \n" +
                "and SUBSTR(id_,3, 3)='000' and org_name like ?\n" +
                "order by id_";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,"%"+orgName+"%");
        return query.list();
    }
    public List<String> getCreatUnitCode(String unit) {
//        String sql = "select ID_ from s_organization_bak where ORG_NAME=?";
        String sql = "select ID_ from s_organization where ORG_NAME=?";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,unit);
        return query.list();
    }



    public List<Map<String,Object>> getCreatUnitSuPid(String id) {
        String sql = "select id_,org_name ,SUPER_ID,ORG_DNNAME from  s_organization where SUPER_ID is  not null    order by SUPER_ID ";
        SQLQuery query = getSession().createSQLQuery(sql);
        //query.setParameter(0,id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String,Object>> list = query.list();
        return list;
    }



    public WebServiceLog getPushToFinaceFailByProcessId(Long processId) {
            String sql = "select  t.* from  INNOVATE_WEB_SERVICE_LOG t  where t.process_Id in( select  process_id from INNOVATIVBUDGET_CHILD_INFO where PRIMARY_PROCESSID=?) and t.type_='13'";
        System.out.println(sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WebServiceLog.class);
        sqlQuery.setParameter(0,processId);
        List<WebServiceLog> list = sqlQuery.list();
        return list.isEmpty()? null:list.get(0);
    }

    /**
     * 查询推送财务的数据 (新)
     * @param processId
     * @return
     */
    public WebServiceLog getPushToFinaceFailByParentProcessId(Long processId) {
        String sql = "select  t.* from  INNOVATE_WEB_SERVICE_LOG t  where t.process_Id=? and t.type_='13'";
        System.out.println(sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WebServiceLog.class);
        sqlQuery.setParameter(0,processId);
        List<WebServiceLog> list = sqlQuery.list();
        return list.isEmpty()? null:list.get(0);
    }
    public WebServiceLog getPushToPmsFailByProcessId(Long processId) {
            String sql = "SELECT * " +
                     "FROM (select  t.* from  INNOVATE_WEB_SERVICE_LOG t  where t.process_Id in" +
                    "( select  process_id from INNOVATIVBUDGET_CHILD_INFO where PRIMARY_PROCESSID=?) and t.type_='10' ORDER BY t.create_time DESC  \n" +
                    ")  \n" +
                    "WHERE ROWNUM = 1";
        System.out.println(sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WebServiceLog.class);
        sqlQuery.setParameter(0,processId);
        List<WebServiceLog> list = sqlQuery.list();
        return list.isEmpty()? null:list.get(0);
    }

    /**
     * 查询推送pms的数据 (新)
     * @param processId
     * @return
     */
    public WebServiceLog getPushToPmsFailByPatentProcessId(Long processId) {
        String sql = "SELECT *  \n" +
                "FROM ( select  t.* from  INNOVATE_WEB_SERVICE_LOG t  where t.process_Id=? and t.type_='10' ORDER BY t.create_time DESC  \n" +
                ")  \n" +
                "WHERE ROWNUM = 1";
        System.out.println(sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WebServiceLog.class);
        sqlQuery.setParameter(0,processId);
        List<WebServiceLog> list = sqlQuery.list();
        return list.isEmpty()? null:list.get(0);
    }

    public List<String> getFlowNodeValueList(Long pid) {
        String sql = "select id_ from JBPM_TASK t where t.PROCESSDEFINITION_ = ? and t.name_='立项确认'";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, pid);
        return query.list();
    }

}
