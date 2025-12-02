package com.ultra.uflow.extend.innovatev4.technicalAchieve.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievement;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单主表业务数据查询
 */
@Repository
public class TechAchievementDao extends HibernateBaseDao<TechAchievement> {

    public Page<HashMap<String,Object>> getTechAchievementList(HashMap<String, Object> param, int pageNo, int pageSize) {
        //成果大类
        String type = (String) param.get("big");
        //年份
        String year = (String) param.get("year");
        //研发单位
        String company = (String) param.get("company");
        //成果小类
        String small = (String) param.get("small");
        //研发项目领域
        String land = (String) param.get("land");
        //成果名称
        String techName = (String) param.get("techName");
        //研发项目名称
        String projectName = (String) param.get("projectName");
        StringBuffer sql = new StringBuffer();
        sql.append("select  \n" +
                "ID_,\n" +
                "YEAR_,\n" +
                "RES_DEVE_UNIT,\n" +
                "RES_DEVE_PROJECT_NAME,\n" +
                "ACHI_BROAD_HEADING,\n" +
                "ACHI_SUB_HEADING,\n" +
                "ACHI_NAME,\n" +
                "RES_DEVE_PROJECT_FEILD,\n" +
                "RES_SYNOPSIS,\n" +
                "CREATE_TIME\n" +
                " from TECH_ACHIEVEMENT t ");
        sql.append(" where 1=1 \n");
        if (StringUtils.isNotEmpty(type)) {
            sql.append(" and  t.ACHI_BROAD_HEADING='");
            sql.append(type+"' \n");
        }
        if (StringUtils.isNotEmpty(year)) {
            sql.append(" and t.YEAR_='");
            sql.append(year+"'\n ");
        }
        if (StringUtils.isNotEmpty(company)) {
            sql.append(" and t.RES_DEVE_UNIT='");
            sql.append(company+"' \n");
        }
        if (StringUtils.isNotEmpty(small)) {
            sql.append(" and t.ACHI_SUB_HEADING='");
            sql.append(small+"'  \n");
        }
        if (StringUtils.isNotEmpty(land)) {
            sql.append(" and t.RES_DEVE_PROJECT_FEILD='");
            sql.append(land+"'  \n");
        }
        if (StringUtils.isNotEmpty(techName)) {
            sql.append(" and t.ACHI_NAME like'");
            sql.append("%"+techName+"%' \n ");
        }
        if (StringUtils.isNotEmpty(projectName)) {
            sql.append(" and t.RES_DEVE_PROJECT_NAME like '");
            sql.append("%"+projectName+"%'  \n");
        }
        sql.append("  order by  t.year_ desc ,t.id_ desc");
        logger.info("查询成果展示应用sql-==================="+sql);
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
     * 查询下拉框数据
     * @param
     * @param
     * @return
     */
    public List<Map<String, Object>> getDataGroup() {
        StringBuffer sql = new StringBuffer();
        sql.append("select t.year_,\n" +
                "       t.res_deve_unit,\n" +
                "       t.achi_broad_heading,\n" +
                "       t.achi_sub_heading,\n" +
                "       t.res_deve_project_feild\n" +
                "  from TECH_ACHIEVEMENT t\n" +
                " where t.year_ is not null\n" +
                "   and t.res_deve_unit is not null\n" +
                "   and t.achi_broad_heading is not null\n" +
                "   and t.achi_sub_heading is not null\n" +
                "   and t.res_deve_project_feild is not null\n" +
                " group by t.year_,\n" +
                "          t.res_deve_unit,\n" +
                "          t.achi_broad_heading,\n" +
                "          t.achi_sub_heading,\n" +
                "          t.res_deve_project_feild  order by t.res_deve_unit\n");
        logger.info("查询sql" + sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

}
