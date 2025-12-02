package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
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
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Repository
public class MessageMaintenanceDao extends HibernateBaseDao<Serializable> {
    private final String chiefEngineerDetails = "CHIEF_ENGINEER_DETAILS";

    public Page<HashMap<String, Object>> zgMessageSpQuery(Map<String, String> params, int pageNo, int pageSize) {
        String key = params.get("key");//工单编号
        String title = params.get("title");//工单标题
        String politicalStatus = params.get("politicalStatus");//政治面貌
        String staffName = params.get("staffName");//总工姓名
        String staffNameNew = params.get("staffNameNew");//总工姓名
        String xueLi = params.get("xueLi");//学历
        String gender = params.get("gender");//性别
        String technicalTitle = params.get("technicalTitle");//职称
        String professionalField = params.get("professionalField");//专业领域
        String unit = params.get("unit");//研发单位
        String taskName = params.get("taskName");//当前任务
        StringBuilder sql = new StringBuilder();
        sql.append(" select pi.key_,pi.id_ process_id,\n" +
                "       pi.title_,\n" +
                "       rd.unit_name,\n" +
                "       mm.staffName,\n" +
                "       to_char(pi.CREATE_, 'yyyy-MM-dd hh24:mi') CREATE_,\n" +
                "       case when pi.task_name_ is null then '正常关闭'\n" +
                "         else pi.task_name_ end task_name_,\n" +
                "       (select STAFF_NAME from S_STAFF where staff_code = pi.task_actor_)task_actor_\n" +
                "  from process_info pi, messageMaintenance mm\n" +
                "  left join RESEARCH_DEUNIT rd\n" +
                "    on rd.id_ = mm.researchanddeunit\n" +
                " where pi.id_ = mm.item_ and pi.status_!=8 and pi.key_ is not null ");
        if (StringUtils.isNotBlank(key)) {
            sql.append("and pi.key_ like '%" + key + "%' ");
        }
        if (StringUtils.isNotBlank(title)) {
            sql.append("and pi.title_ like '%" + title + "%' ");
        }
        if (StringUtils.isNotBlank(politicalStatus)) {
            sql.append("and mm.politicalStatus = '" + politicalStatus + "' ");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append("and mm.staffName like '%" + staffName + "%' ");
        }
        if (StringUtils.isNotBlank(staffNameNew)) {
            sql.append("and mm.staffName like '%" + staffNameNew + "%' ");
        }
        if (StringUtils.isNotBlank(xueLi)) {
            sql.append("and mm.educationalBackground = '" + xueLi + "' ");
        }
        if (StringUtils.isNotBlank(gender)) {
            sql.append("and mm.gender = '" + gender + "' ");
        }
        if (StringUtils.isNotBlank(technicalTitle)) {
            sql.append("and mm.technicalTitle = '" + technicalTitle + "' ");
        }
        if (StringUtils.isNotBlank(professionalField)) {
            sql.append("and mm.professionalField = '" + professionalField + "' ");
        }
        if (StringUtils.isNotBlank(unit)) {
            sql.append("and rd.id_ = '" + unit + "' ");
        }
        if (StringUtils.isNotBlank(taskName)) {
            if (taskName.equals("正常关闭")){
                sql.append("and pi.task_name_ is null ");
            }else {
                sql.append("and pi.task_name_ = '" + taskName + "' ");
            }
        }
        sql.append(" order by pi.create_ desc");
        logger.info(" 总工信息审批查询的sql: " + sql);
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

    /**
     * 统计维度：全集
     * 排序方式
     * @return
     */
    public List<Map<Object, Object>> getQjSl(String sortOrder,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select rd.sort_order,rd.id_,rd.unit_name,count(ced.chief_engineer_code)zgNumber from RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "group by rd.sort_order,rd.id_,rd.unit_name ");
        if (sortOrder.equals("按数量")){
            sql.append("order by zgNumber desc,sort_order ");
        }else {
            sql.append("order by rd.sort_order ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 统计维度：微全集
     * 排序方式
     * @return
     */
    public List<Map<Object, Object>> getWqjSl(String sortOrder,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select sort_order,unit_name,zgNumber from(\n" +
                "select rd.sort_order,rd.unit_name,count(ced.chief_engineer_code)zgNumber from RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where rd.id_ in (1,2,3,4,5,9,17,20,21,22,23,24,25,28,29,30,31,33,34,35,36,37,38,40,41,42,43,44,45,46,47)\n" +
                "group by rd.sort_order,rd.unit_name\n" +
                "union all\n" +
                "SELECT \n" +
                "    6 sort_order,'通信技术研究院' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(6,10)\n" +
                "union all \n" +
                "SELECT \n" +
                "    7 sort_order,'信息技术研究院' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(7,8)\n" +
                "union all\n" +
                "SELECT \n" +
                "    18 sort_order,'天津' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(11,18)\n" +
                "union all\n" +
                "SELECT \n" +
                "    19 sort_order,'河北' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(12,19)\n" +
                "union all\n" +
                "SELECT \n" +
                "    26 sort_order,'江苏' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(13,26)\n" +
                "union all\n" +
                "SELECT \n" +
                "    27 sort_order,'浙江' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(14,27)\n" +
                "union all\n" +
                "SELECT \n" +
                "    33 sort_order,'河南' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(15,33)\n" +
                "union all\n" +
                "SELECT \n" +
                "    39 sort_order,'四川' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(16,39)) ");
        if (sortOrder.equals("按数量")){
            sql.append("order by zgNumber desc,sort_order ");
        }else {
            sql.append("order by sort_order ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 统计维度：总部微全集+省分合集
     * 排序方式
     * @return
     */
    public List<Map<Object, Object>> getZbWqj(String sortOrder,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select sort_order,unit_name,zgNumber from(\n" +
                "select rd.sort_order,rd.unit_name,count(ced.chief_engineer_code)zgNumber from RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where rd.id_ in (1,2,3,4,5,9)\n" +
                "group by rd.sort_order,rd.unit_name\n" +
                "union all\n" +
                "SELECT \n" +
                "    6 sort_order,'通信技术研究院' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(6,10)\n" +
                "union all\n" +
                "SELECT \n" +
                "    7 sort_order,'信息技术研究院' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(7,8)\n" +
                "union all\n" +
                "SELECT \n" +
                "    11 sort_order,'省分公司' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47)\n" +
                ") ");
        if (sortOrder.equals("按数量")){
            sql.append("order by zgNumber desc,sort_order ");
        }else {
            sql.append("order by sort_order ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 统计维度：总部合集+省分微全集
     * 排序方式
     * @return
     */
    public List<Map<Object, Object>> getSfWqj(String sortOrder,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select sort_order,unit_name,zgNumber from(\n" +
                "SELECT \n" +
                "    1 sort_order,'总部' unit_name,count(ced.chief_engineer_code)zgNumber\n" +
                "FROM \n" +
                "    RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where UNIT_ID  in(1,2,3,4,5,6,7,8,9,10)\n" +
                "union all\n" +
                "select rd.sort_order,rd.unit_name,count(ced.chief_engineer_code)zgNumber from RESEARCH_DEUNIT rd\n" +
                "left join "+chiefEngineerDetailsTable+" ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "where rd.id_ in (17,20,21,22,23,24,25,28,29,30,31,33,34,35,36,37,38,40,41,42,43,44,45,46,47)\n" +
                "group by rd.sort_order,rd.unit_name\n" +
                "\n" +
                "union all \n" +
                "SELECT  \n" +
                "    18 sort_order,'天津' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(11,18) \n" +
                "union all \n" +
                "SELECT  \n" +
                "    19 sort_order,'河北' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(12,19) \n" +
                "union all \n" +
                "SELECT  \n" +
                "    26 sort_order,'江苏' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(13,26) \n" +
                "union all \n" +
                "SELECT  \n" +
                "    27 sort_order,'浙江' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(14,27) \n" +
                "union all \n" +
                "SELECT  \n" +
                "    33 sort_order,'河南' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(15,33) \n" +
                "union all \n" +
                "SELECT  \n" +
                "    39 sort_order,'四川' unit_name,count(ced.chief_engineer_code)zgNumber \n" +
                "FROM  \n" +
                "    RESEARCH_DEUNIT rd \n" +
                "left join "+chiefEngineerDetailsTable+" ced \n" +
                "on rd.id_=ced.unit_id \n" +
                "and rd.states='生效' \n" +
                "and ced.states='生效' \n" +
                "where UNIT_ID  in(16,39)) ");
        if (sortOrder.equals("按数量")){
            sql.append("order by zgNumber desc,sort_order ");
        }else {
            sql.append("order by sort_order ");
        }
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 年龄结构饼状图
     * @return
     */
    public List<Map<Object, Object>> getAgeStructure(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH AgeGroups AS (\n" +
                "    SELECT\n" +
                "        CHIEF_ENGINEER_NAME,\n" +
                "        FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) AS AGE,\n" +
                "        CASE\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) < 20 THEN '20岁以下'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 20 AND 25 THEN '21-25岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 26 AND 30 THEN '26-30岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 31 AND 35 THEN '31-35岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 36 AND 40 THEN '36-40岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 41 AND 45 THEN '41-45岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 46 AND 50 THEN '46-50岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 51 AND 55 THEN '51-55岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 56 AND 60 THEN '56-60岁'\n" +
                "            ELSE '60岁以上'\n" +
                "        END AS AGE_GROUP\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" where states='生效'\n" +
                ")\n" +
                "SELECT\n" +
                "    AGE_GROUP,\n" +
                "    COUNT(*) AS NUMBER_OF_ENGINEERS,\n" +
                "    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM "+chiefEngineerDetailsTable+" where states='生效'), 2) AS PERCENTAGE\n" +
                "FROM\n" +
                "    AgeGroups\n" +
                "GROUP BY\n" +
                "    AGE_GROUP\n" +
                "ORDER BY\n" +
                "    CASE AGE_GROUP\n" +
                "        WHEN '20岁以下' THEN 1\n" +
                "        WHEN '21-25岁' THEN 2\n" +
                "        WHEN '26-30岁' THEN 3\n" +
                "        WHEN '31-35岁' THEN 4\n" +
                "        WHEN '36-40岁' THEN 5\n" +
                "        WHEN '41-45岁' THEN 6\n" +
                "        WHEN '46-50岁' THEN 7\n" +
                "        WHEN '51-55岁' THEN 8\n" +
                "        WHEN '56-60岁' THEN 9\n" +
                "        ELSE 10\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    public List<Map<String, Object>> getFortyAgeBelow(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH AgeGroups AS (\n" +
                "    SELECT\n" +
                "        CHIEF_ENGINEER_NAME,\n" +
                "        FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) AS AGE,\n" +
                "        CASE\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) < 40 THEN '40岁以下'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 41 AND 45 THEN '41-45岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 46 AND 50 THEN '46-50岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 51 AND 55 THEN '51-55岁'\n" +
                "            WHEN FLOOR(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 56 AND 60 THEN '56-60岁'\n" +
                "            ELSE '60岁以上'\n" +
                "        END AS AGE_GROUP\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" where states='生效'\n" +
                ")\n" +
                "SELECT\n" +
                "    AGE_GROUP,\n" +
                "    COUNT(*) AS NUMBER_OF_ENGINEERS,\n" +
                "    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM "+chiefEngineerDetailsTable+" where states='生效'), 2) AS PERCENTAGE\n" +
                "FROM\n" +
                "    AgeGroups\n" +
                "GROUP BY\n" +
                "    AGE_GROUP\n" +
                "ORDER BY\n" +
                "    CASE AGE_GROUP\n" +
                "        WHEN '40岁以下' THEN 1\n" +
                "        WHEN '41-45岁' THEN 2\n" +
                "        WHEN '46-50岁' THEN 3\n" +
                "        WHEN '51-55岁' THEN 4\n" +
                "        WHEN '56-60岁' THEN 5\n" +
                "        ELSE 6\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 学历结构饼状图
     * @return
     */
    public List<Map<Object, Object>> getXueLiStructure(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH EducationCounts AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN EDUCATIONAL_BACKGROUND LIKE '%博士%' THEN '博士研究生'\n" +
                "            WHEN EDUCATIONAL_BACKGROUND LIKE '%硕士%' THEN '硕士研究生'\n" +
                "            ELSE '本科及本科以下'\n" +
                "        END AS EDUCATION_LEVEL,\n" +
                "        COUNT(*) AS NUMBER_OF_ENGINEERS\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" where states='生效'\n" +
                "    GROUP BY\n" +
                "        CASE\n" +
                "            WHEN EDUCATIONAL_BACKGROUND LIKE '%博士%' THEN '博士研究生'\n" +
                "            WHEN EDUCATIONAL_BACKGROUND LIKE '%硕士%' THEN '硕士研究生'\n" +
                "            ELSE '本科及本科以下'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    EC.EDUCATION_LEVEL,\n" +
                "    EC.NUMBER_OF_ENGINEERS,\n" +
                "    ROUND(EC.NUMBER_OF_ENGINEERS * 100.0 / TC.TOTAL_COUNT, 2) AS PERCENTAGE\n" +
                "FROM\n" +
                "    EducationCounts EC,\n" +
                "    (SELECT COUNT(*) AS TOTAL_COUNT FROM "+chiefEngineerDetailsTable+" where states='生效') TC\n" +
                "ORDER BY\n" +
                "    EC.EDUCATION_LEVEL ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 职称结构饼状图
     * @return
     */
    public List<Map<Object, Object>> getTitleStructure(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH JobTitleCounts AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN TECHNICAL_TITLE = '正高级工程师' THEN '正高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '高级工程师' THEN '高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '中级工程师' THEN '中级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '初级工程师' THEN '初级工程师'\n" +
                "            ELSE '其他'\n" +
                "        END AS JOB_TITLE,\n" +
                "        COUNT(*) AS NUMBER_OF_ENGINEERS\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" where states='生效'\n" +
                "    GROUP BY\n" +
                "        CASE\n" +
                "            WHEN TECHNICAL_TITLE = '正高级工程师' THEN '正高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '高级工程师' THEN '高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '中级工程师' THEN '中级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '初级工程师' THEN '初级工程师'\n" +
                "            ELSE '其他'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    JTC.JOB_TITLE,\n" +
                "    JTC.NUMBER_OF_ENGINEERS,\n" +
                "    ROUND(JTC.NUMBER_OF_ENGINEERS * 100.0 / TTC.TOTAL_COUNT, 2) AS PERCENTAGE\n" +
                "FROM\n" +
                "    JobTitleCounts JTC,\n" +
                "    (SELECT SUM(NUMBER_OF_ENGINEERS) AS TOTAL_COUNT FROM JobTitleCounts) TTC\n" +
                "ORDER BY\n" +
                "    CASE JTC.JOB_TITLE\n" +
                "        WHEN '正高级工程师' THEN 1\n" +
                "        WHEN '高级工程师' THEN 2\n" +
                "        WHEN '中级工程师' THEN 3\n" +
                "        WHEN '初级工程师' THEN 4\n" +
                "        ELSE 5\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 专业结构饼状图
     * @return
     */
    public List<Map<Object, Object>> getProfessionalStructure(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH FieldCounts AS (\n" +
                "    SELECT\n" +
                "        PROFESSIONAL_FIELD,\n" +
                "        COUNT(*) AS NUMBER_OF_ENGINEERS\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" \n" +
                "    WHERE\n" +
                "        PROFESSIONAL_FIELD IN ('移动通信', '感知及智能计算', '新能源', '数字化及网信安全')\n" +
                "        and states='生效'\n" +
                "    GROUP BY\n" +
                "        PROFESSIONAL_FIELD\n" +
                "),\n" +
                "TotalCount AS (\n" +
                "    SELECT\n" +
                "        SUM(NUMBER_OF_ENGINEERS) AS TOTAL_ENGINEERS\n" +
                "    FROM\n" +
                "        FieldCounts\n" +
                ")\n" +
                "SELECT\n" +
                "    FC.PROFESSIONAL_FIELD,\n" +
                "    FC.NUMBER_OF_ENGINEERS,\n" +
                "    ROUND(FC.NUMBER_OF_ENGINEERS * 100.0 / TC.TOTAL_ENGINEERS, 2) AS PERCENTAGE\n" +
                "FROM\n" +
                "    FieldCounts FC,\n" +
                "    TotalCount TC\n" +
                "ORDER BY\n" +
                "    FC.PROFESSIONAL_FIELD ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 性别结构饼状图
     * @return
     */
    public List<Map<Object, Object>> getGenderStructure(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH GenderCounts AS (\n" +
                "    SELECT\n" +
                "        CASE WHEN GENDER = '男' THEN '男'\n" +
                "             WHEN GENDER = '女' THEN '女'\n" +
                "        END AS GenderCategory,\n" +
                "        COUNT(*) AS NumberOfEngineers\n" +
                "    FROM\n" +
                "        "+chiefEngineerDetailsTable+" \n" +
                "    WHERE\n" +
                "        GENDER IN ('男', '女')\n" +
                "        and states='生效'\n" +
                "    GROUP BY\n" +
                "        CASE WHEN GENDER = '男' THEN '男'\n" +
                "             WHEN GENDER = '女' THEN '女'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    GenderCategory,\n" +
                "    NumberOfEngineers,\n" +
                "    ROUND(NumberOfEngineers * 100.0 / (SELECT SUM(NumberOfEngineers) FROM GenderCounts), 2) AS Percentage\n" +
                "FROM\n" +
                "    GenderCounts ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 项目数量TOP
     * @return
     */
    public List<Map<Object, Object>> getProjectNumberTop(Long top,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select CHIEF_ENGINEER_NAME,unit_name,PROJECT_NUMBER,rownum AS rnk from (SELECT ced.CHIEF_ENGINEER_NAME,rd.unit_name,(select count(spi.id) from sediment_project_information spi where spi.staff_code=ced.chief_engineer_code)PROJECT_NUMBER\n" +
                "    FROM "+chiefEngineerDetailsTable+" ced\n" +
                "    left join RESEARCH_DEUNIT rd\n" +
                "    on ced.unit_id=rd.id_\n" +
                "    where rd.states='生效'\n" +
                "and ced.states='生效' order by PROJECT_NUMBER desc,ced.id )\n" +
                "where rownum <="+top);
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(" 项目数量TOP查询sql "+sql);
        return query.list();
    }

    /**
     * 时间跨度TOP
     * @return
     */
    public List<Map<Object, Object>> getTimeSpanTop(Long top,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" SELECT CHIEF_ENGINEER_NAME,unit_name,FIRST_PROJECT_COMPLETE,\n" +
                "       NVL(TRUNC(MONTHS_BETWEEN(SYSDATE, FIRST_PROJECT_COMPLETE)), 0) AS TIME_SPAN_MONTHS\n" +
                "  FROM (SELECT ced.CHIEF_ENGINEER_NAME,\n" +
                "               rd.unit_name,\n" +
                "               FIRST_PROJECT_COMPLETE,\n" +
                "               ROW_NUMBER() OVER(ORDER BY NVL(FIRST_PROJECT_COMPLETE, TO_DATE('9999-12-31', 'YYYY-MM-DD')) ASC, MONTHS_BETWEEN(SYSDATE, NVL(FIRST_PROJECT_COMPLETE, TO_DATE('0001-01-01', 'YYYY-MM-DD'))) DESC,ID asc) AS rnk\n" +
                "          FROM "+chiefEngineerDetailsTable+" ced\n" +
                "          left join RESEARCH_DEUNIT rd\n" +
                "            on ced.unit_id = rd.id_\n" +
                "         where rd.states = '生效'\n" +
                "           and ced.states = '生效')\n" +
                " WHERE rnk <="+top);
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 发明专利TOP
     * @return
     */
    public List<Map<Object, Object>> getInventionPatentTop(Long top,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select CHIEF_ENGINEER_NAME,unit_name,INVENTION_PATENT_NUMBER,rownum AS rnk from \n" +
                "(SELECT ced.CHIEF_ENGINEER_NAME,rd.unit_name,(select count(sip.id) from sediment_invention_patent sip where sip.staff_code=ced.chief_engineer_code)INVENTION_PATENT_NUMBER\n" +
                "    FROM "+chiefEngineerDetailsTable+" ced\n" +
                "    left join RESEARCH_DEUNIT rd\n" +
                "    on ced.unit_id=rd.id_\n" +
                "    where rd.states='生效'\n" +
                "and ced.states='生效' order by INVENTION_PATENT_NUMBER desc,ced.id )\n" +
                "where rownum <="+top);
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(" 发明专利TOP的sql "+sql);
        return query.list();
    }

    /**
     * 获奖TOP
     * @return
     */
    public List<Map<Object, Object>> getWinAnAwardTop(Long top,String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" select CHIEF_ENGINEER_NAME,unit_name,AWARD_NUMBER,rownum AS rnk from \n" +
                "(SELECT ced.CHIEF_ENGINEER_NAME,rd.unit_name,(select count(sai.id) from sediment_award_information sai where sai.staff_code=ced.chief_engineer_code)AWARD_NUMBER\n" +
                "    FROM "+chiefEngineerDetailsTable+" ced\n" +
                "    left join RESEARCH_DEUNIT rd\n" +
                "    on ced.unit_id=rd.id_\n" +
                "    where rd.states='生效'\n" +
                "and ced.states='生效' order by AWARD_NUMBER desc,ced.id )\n" +
                "where rownum <= "+top);
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(" 获奖TOP的sql "+sql);
        return query.list();
    }

    public List<Map<String, Object>> getByYear(int year) {
        StringBuilder sql = new StringBuilder();
        sql.append(" select rd.sort_order,rd.id_,rd.unit_name,count(ced.chief_engineer_code)zgNumber from RESEARCH_DEUNIT "+
                " rd\n" +
                "left join CHIEF_ENGINEER_DETAILS" +year+
                " ced\n" +
                "on rd.id_=ced.unit_id\n" +
                "and rd.states='生效'\n" +
                "and ced.states='生效'\n" +
                "group by rd.sort_order,rd.id_,rd.unit_name ");
        sql.append("order by rd.sort_order ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 年龄结构柱状图
     * @param yearCode
     * @return
     */
    public List<Map<String, Object>> getChiefEngineerDetailsByYear(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH age_groups AS (\n" +
                "    SELECT '20岁以下' AS age_range FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '21-25岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '26-30岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '31-35岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '36-40岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '41-45岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '46-50岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '51-55岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '56-60岁' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '60岁以上' FROM dual\n" +
                "),\n" +
                "aged_engineers AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) < 20 THEN '20岁以下'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 20 AND 25 THEN '21-25岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 26 AND 30 THEN '26-30岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 31 AND 35 THEN '31-35岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 36 AND 40 THEN '36-40岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 41 AND 45 THEN '41-45岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 46 AND 50 THEN '46-50岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 51 AND 55 THEN '51-55岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 56 AND 60 THEN '56-60岁'\n" +
                "            ELSE '60岁以上'\n" +
                "        END AS age_range,\n" +
                "        COUNT(*) AS count \n");
        sql.append(" FROM "+chiefEngineerDetailsTable+" ");
        sql.append(" where states='生效'\n" +
                "    GROUP BY CASE\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) < 20 THEN '20岁以下'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 20 AND 25 THEN '21-25岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 26 AND 30 THEN '26-30岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 31 AND 35 THEN '31-35岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 36 AND 40 THEN '36-40岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 41 AND 45 THEN '41-45岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 46 AND 50 THEN '46-50岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 51 AND 55 THEN '51-55岁'\n" +
                "            WHEN TRUNC(MONTHS_BETWEEN(SYSDATE, DATE_OF_BIRTH) / 12) BETWEEN 56 AND 60 THEN '56-60岁'\n" +
                "            ELSE '60岁以上'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    a.age_range,\n" +
                "    COALESCE(e.count, 0) AS count\n" +
                "FROM\n" +
                "    age_groups a\n" +
                "LEFT JOIN\n" +
                "    aged_engineers e ON a.age_range = e.age_range\n" +
                "ORDER BY\n" +
                "    CASE a.age_range\n" +
                "        WHEN '20岁以下' THEN 1\n" +
                "        WHEN '21-25岁' THEN 2\n" +
                "        WHEN '26-30岁' THEN 3\n" +
                "        WHEN '31-35岁' THEN 4\n" +
                "        WHEN '36-40岁' THEN 5\n" +
                "        WHEN '41-45岁' THEN 6\n" +
                "        WHEN '46-50岁' THEN 7\n" +
                "        WHEN '51-55岁' THEN 8\n" +
                "        WHEN '56-60岁' THEN 9\n" +
                "        ELSE 10\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    /**
     * 学历结构柱状图
     * @param yearCode
     * @return
     */
    public List<Map<String, Object>> getXueLiByYear(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH age_groups AS (\n" +
                "    SELECT '博士研究生' AS age_range FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '硕士研究生' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '本科及本科以下' FROM dual\n" +
                "),\n" +
                "aged_engineers AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN EDUCATIONAL_BACKGROUND = '博士研究生' THEN '博士研究生'\n" +
                "            WHEN EDUCATIONAL_BACKGROUND = '硕士研究生' THEN '硕士研究生'\n" +
                "            ELSE '本科及本科以下'\n" +
                "        END AS age_range,\n" +
                "        COUNT(*) AS count ");
        sql.append(" FROM "+chiefEngineerDetailsTable+" ");
        sql.append(" where states='生效'\n" +
                "    GROUP BY CASE\n" +
                "            WHEN EDUCATIONAL_BACKGROUND = '博士研究生' THEN '博士研究生'\n" +
                "            WHEN EDUCATIONAL_BACKGROUND = '硕士研究生' THEN '硕士研究生'\n" +
                "            ELSE '本科及本科以下'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    a.age_range,\n" +
                "    COALESCE(e.count, 0) AS count\n" +
                "FROM\n" +
                "    age_groups a\n" +
                "LEFT JOIN\n" +
                "    aged_engineers e ON a.age_range = e.age_range\n" +
                "ORDER BY\n" +
                "    CASE a.age_range\n" +
                "        WHEN '博士研究生' THEN 1\n" +
                "        WHEN '硕士研究生' THEN 2\n" +
                "        ELSE 3\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }
    /**
     * 职称结构柱状图
     * @param yearCode
     * @return
     */
    public List<Map<String, Object>> getTechnicalTitleByYear(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH age_groups AS (\n" +
                "    SELECT '正高级工程师' AS age_range FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '高级工程师' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '中级工程师' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '初级工程师' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '其他' FROM dual\n" +
                "),\n" +
                "aged_engineers AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN TECHNICAL_TITLE = '正高级工程师' THEN '正高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '高级工程师' THEN '高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '中级工程师' THEN '中级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '初级工程师' THEN '初级工程师'\n" +
                "            ELSE '其他'\n" +
                "        END AS age_range,\n" +
                "        COUNT(*) AS count ");
        sql.append(" FROM "+chiefEngineerDetailsTable+" ");
        sql.append(" where states='生效'\n" +
                "    GROUP BY CASE\n" +
                "            WHEN TECHNICAL_TITLE = '正高级工程师' THEN '正高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '高级工程师' THEN '高级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '中级工程师' THEN '中级工程师'\n" +
                "            WHEN TECHNICAL_TITLE = '初级工程师' THEN '初级工程师'\n" +
                "            ELSE '其他'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    a.age_range,\n" +
                "    COALESCE(e.count, 0) AS count\n" +
                "FROM\n" +
                "    age_groups a\n" +
                "LEFT JOIN\n" +
                "    aged_engineers e ON a.age_range = e.age_range\n" +
                "ORDER BY\n" +
                "    CASE a.age_range\n" +
                "        WHEN '正高级工程师' THEN 1\n" +
                "        WHEN '高级工程师' THEN 2\n" +
                "        WHEN '中级工程师' THEN 3\n" +
                "        WHEN '初级工程师' THEN 4\n" +
                "        ELSE 5\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }
    /**
     * 专业结构柱状图
     * @param yearCode
     * @return
     */
    public List<Map<String, Object>> getProfessionalFieldByYear(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH age_groups AS (\n" +
                "    SELECT '移动通信' AS age_range FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '感知及智能计算' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '新能源' FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '数字化及网信安全' FROM dual\n" +
                "),\n" +
                "aged_engineers AS (\n" +
                "    SELECT\n" +
                "        CASE\n" +
                "            WHEN PROFESSIONAL_FIELD = '移动通信' THEN '移动通信'\n" +
                "            WHEN PROFESSIONAL_FIELD = '感知及智能计算' THEN '感知及智能计算'\n" +
                "            WHEN PROFESSIONAL_FIELD = '新能源' THEN '新能源'\n" +
                "            WHEN PROFESSIONAL_FIELD = '数字化及网信安全' THEN '数字化及网信安全'\n" +
                "        END AS age_range,\n" +
                "        COUNT(*) AS count ");
        sql.append(" FROM "+chiefEngineerDetailsTable+" ");
        sql.append(" where states='生效'\n" +
                "    GROUP BY CASE\n" +
                "            WHEN PROFESSIONAL_FIELD = '移动通信' THEN '移动通信'\n" +
                "            WHEN PROFESSIONAL_FIELD = '感知及智能计算' THEN '感知及智能计算'\n" +
                "            WHEN PROFESSIONAL_FIELD = '新能源' THEN '新能源'\n" +
                "            WHEN PROFESSIONAL_FIELD = '数字化及网信安全' THEN '数字化及网信安全'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    a.age_range,\n" +
                "    COALESCE(e.count, 0) AS count\n" +
                "FROM\n" +
                "    age_groups a\n" +
                "LEFT JOIN\n" +
                "    aged_engineers e ON a.age_range = e.age_range\n" +
                "ORDER BY\n" +
                "    CASE a.age_range\n" +
                "        WHEN '移动通信' THEN 1\n" +
                "        WHEN '感知及智能计算' THEN 2\n" +
                "        WHEN '新能源' THEN 3\n" +
                "        WHEN '数字化及网信安全' THEN 4\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }
    /**
     * 性别结构柱状图
     * @param yearCode
     * @return
     */
    public List<Map<String, Object>> getGenderByYear(String yearCode) {
        StringBuilder sql = new StringBuilder();
        String chiefEngineerDetailsTable = chiefEngineerDetails;
        if(StringUtils.isNotEmpty(yearCode)){
            chiefEngineerDetailsTable = chiefEngineerDetails+"_"+yearCode;
        }
        sql.append(" WITH age_groups AS (\n" +
                "    SELECT '男' AS age_range FROM dual\n" +
                "    UNION ALL\n" +
                "    SELECT '女' FROM dual\n" +
                "),\n" +
                "aged_engineers AS (\n" +
                "    SELECT\n" +
                "        CASE WHEN GENDER = '男' THEN '男'\n" +
                "             WHEN GENDER = '女' THEN '女'\n" +
                "        END AS age_range,\n" +
                "        COUNT(*) AS count ");
        sql.append(" FROM "+chiefEngineerDetailsTable+" ");
        sql.append(" where states='生效'\n" +
                "    GROUP BY CASE WHEN GENDER = '男' THEN '男'\n" +
                "             WHEN GENDER = '女' THEN '女'\n" +
                "        END\n" +
                ")\n" +
                "SELECT\n" +
                "    a.age_range,\n" +
                "    COALESCE(e.count, 0) AS count\n" +
                "FROM\n" +
                "    age_groups a\n" +
                "LEFT JOIN\n" +
                "    aged_engineers e ON a.age_range = e.age_range\n" +
                "ORDER BY\n" +
                "    CASE a.age_range\n" +
                "        WHEN '男' THEN 1\n" +
                "        WHEN '女' THEN 2\n" +
                "    END ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    public List<Map<String, Object>> submitCheck(String staffCode) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select pi.key_\n" +
                "  from process_info pi, messageMaintenance mm\n" +
                " where pi.id_ = mm.item_ and pi.task_name_ is not null \n");
        sb.append(" and mm.staffAccount = ?   \n");
        sb.append(" order by pi.create_ desc   \n");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        query.setParameter(0, staffCode);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    /**
     * 新增研发项目
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public Page<HashMap<String, Object>> queryInnovateProject(Map<String, String> params, int pageNo, int pageSize) {
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String budgetCoding = params.get("budgetCoding");//预算项目编号

        StringBuilder sql = new StringBuilder();
        sql.append(" select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       (SELECT rd.id_ FROM s_organization so,RESEARCH_DEUNIT rd WHERE so.id_ = info.researchanddeunit and so.org_name=rd.unit_name and rd.states='生效' AND ROWNUM = 1) RESEARCHUNIT,--研发单位\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE, --项目立项计划完成时间\n" +
                "       to_char(info.PROJECT_SET_END_DATE, 'yyyy-mm-dd') PROJECT_SET_END_DATE,--项目立项实际完成时间\n" +
                "       to_char(info.PROJECT_END_DATE, 'yyyy-mm-dd') xmjx_plan_date, --项目结项计划完成时间\n" +
                "       xmjx.antual_end_date xmjx_antual_end_date, --项目结项实际完成时间\n" +
                "       info.PROJECT_TYPE, --项目类型\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       info.VESTING_BUSINESS, --项目归属业务\n" +
                "       info.PROFESSION,--专业领域\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManager --项目负责人姓名\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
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
                "         where psm.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) xmjx\n" +
                " where t.id_ = info.process_id\n" +
                " and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = xmjx.cx_process_id(+) \n");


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
     * 查询出一定时间范围内的，正常关闭的创新项目，给项目负责人和子课题负责人发送待办
     * @param beginTime
     * @param endTime
     * @return
     */
    public List<Map<String, String>> createByTimeRange(String beginTime,String endTime) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select t.id_\n" +
                "  from process_info t\n" +
                " where t.pd_name_ = '创新项目'\n");
        sb.append(" and t.create_ > date '"+beginTime+"'");
        sb.append(" and t.create_ < date '"+endTime+"'");
        sb.append(" and t.task_id_='-1' and t.status_='5'");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sb);
        return query.list();
    }

    public InnovateConfigRole getInnovateConfigRoleByAccount(String province, String city, String account, String roleName, String flowName) {
        String hql;
        hql = " from InnovateConfigRole t where t.province = ? and t.city = ? and t.account = ? and t.roleName = ? and t.flowName = ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, province);
        query.setParameter(1, city);
        query.setParameter(2, account);
        query.setParameter(3, roleName);
        query.setParameter(4, flowName);
        List<InnovateConfigRole> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 根据项目名检查此创新项目是否属于公司项目
     * @param projectName
     * @return
     */
    public List<Map<String, String>> checkProjectName(String projectName) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select t.ID_,t.KEY_ \n" +
                "  from process_info t\n" +
                " where t.pd_name_ = '创新项目'\n");
        sb.append(" and t.TITLE_ = '"+projectName+"'");
        sb.append(" and t.task_id_='-1' and t.status_='5'");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sb);
        return query.list();
    }

    /**
     * 根据项目名、项目编号检查此创新项目是否属于公司项目
     * @param projectName
     * @return
     */
    public List<Map<String, String>> checkProjectNameKey(String projectName,String projectKey) {
        StringBuilder sb = new StringBuilder();
        sb.append(" select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       (SELECT rd.id_ FROM s_organization so,RESEARCH_DEUNIT rd WHERE so.id_ = info.researchanddeunit and so.org_name=rd.unit_name and rd.states='生效' AND ROWNUM = 1) RESEARCHUNIT,--研发单位\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE, --项目立项计划完成时间\n" +
                "       to_char(info.PROJECT_SET_END_DATE, 'yyyy-mm-dd') PROJECT_SET_END_DATE,--项目立项实际完成时间\n" +
                "       to_char(info.PROJECT_END_DATE, 'yyyy-mm-dd') xmjx_plan_date, --项目结项计划完成时间\n" +
                "       xmjx.antual_end_date xmjx_antual_end_date, --项目结项实际完成时间\n" +
                "       info.PROJECT_TYPE, --项目类型\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       info.VESTING_BUSINESS, --项目归属业务\n" +
                "       info.PROFESSION,--专业领域\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManager --项目负责人姓名\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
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
                "         where psm.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) xmjx\n" +
                " where t.id_ = info.process_id\n" +
                " and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and (t.task_name_ = '发起人结题' or t.task_id_ = '-1'  or t.task_name_ = '立项确认'  or\n" +
                "       info.current_link = '承接')\n" +
                "   and t.id_ = xmjx.cx_process_id(+) \n");
        sb.append(" and info.PROJECTNAME = '"+projectName+"'");
        sb.append(" and info.KEY_ = '"+projectKey+"'");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sb);
        return query.list();
    }
}
