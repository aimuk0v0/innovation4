package com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveMessageFile;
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
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Repository
public class AchieveChangeInfoDao extends HibernateBaseDao<AchieveChangeInfo> {

    /**
     * 查询数据字典数据
     * @param type
     * @return
     */
    public List<String> listDomainValues(String type) {
        String sql = "select sv.VALUE_MEANING from   s_Domain  sd  right join S_DOMAIN_VALUE sv  on sv.DOMAIN_ID=sd.DOMAIN_ID where sd.DOMAIN_CODE=? order by sv.VALUE_ORDER";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0,type);
        return query.list();
    }

    public Page<HashMap<String, Object>> queryAchieve(Map<String, String> params, int pageNo, int pageSize) {
        String projectName = params.get("projectName");//研发项目名称
        String projectKey = params.get("projectKey");//研发项目编号
        String achieveKey = params.get("achieveKey");//成果编号
        String province = params.get("province");//成果完成单位（研发单位)
        String form = params.get("form");//成果形式
        String achievementType = params.get("achievementType");//成果形态

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT\n" +
                "  t.RELATED_PROJECT_NO,\n" +
                "  t.FROM_INNOV_PLATFORM,\n" +
                "  t.CX_PROCESS_ID,\n" +
                "  t.ID_,\n" +
                "  t.PROCESS_KEY,\n" +
                "  t.PROJECT_NAME,\n" +
                "  t.ACHIEVEMENT_NAME,\n" +
                "  t.ACHIEVEMENT_FORM,\n" +
                "  t.ACHIEVEMENT_TYPE,\n" +
                "  t.PROMOTION_CONTACT,\n" +
                "  iat.PROJECTFORM,\n" +
                "  iat.TOTAL_INVEST,\n" +
                "  (SELECT abm.contactPerson FROM achieveBaseMessageForm abm WHERE abm.ITEM_ = t.process_id) contactPerson,\n" +
                "  (\n" +
                "    SELECT\n" +
                "      s.STAFF_NAME\n" +
                "    FROM\n" +
                "      s_staff s\n" +
                "    WHERE\n" +
                "      s.STAFF_CODE = (SELECT abm.contactPerson FROM achieveBaseMessageForm abm WHERE abm.ITEM_ = t.process_id)\n" +
                "  ) contactPerson_name,\n" +
                "  (SELECT s.STAFF_NAME FROM s_staff s WHERE s.STAFF_CODE = t.PROMOTION_CONTACT) PROMOTION_CONTACT_NAME,\n" +
                "  iat.RESEARCHANDDEUNIT UNIT_ID,\n" +
                "  (SELECT so.ORG_NAME FROM S_ORGANIZATION so WHERE so.ID_ = iat.RESEARCHANDDEUNIT) UNIT_NAME\n" +
                "FROM\n" +
                "  ACHIEVEMENT_STATISTICS t\n" +
                "  LEFT JOIN ACHIEVE_CHANGE_INFO aci ON t.ID_ = aci.ACHIEVE_ID\n" +
                "  LEFT JOIN INNOVATE_ACHIEVE_TABLE iat ON iat.key_ = t.RELATED_PROJECT_NO\n" +
                "WHERE\n" +
                "  t.ACHIEVE_STATUS = '已完成'\n" +
                "  AND aci.ACHIEVE_ID IS NULL ");
        if (StringUtils.isNotBlank(projectName)){
            sql.append("and  t.PROJECT_NAME like '%"+projectName+"%'");
        }
        if (StringUtils.isNotBlank(projectKey)){
            sql.append("and  t.RELATED_PROJECT_NO like '%"+projectKey+"%'");
        }
        if (StringUtils.isNotBlank(achieveKey)){
            sql.append("and  t.PROCESS_KEY like '%"+achieveKey+"%'");
        }
        if (StringUtils.isNotBlank(province)){
            sql.append("and  ipa.unit_id = '"+province+"'");
        }
        if (StringUtils.isNotBlank(form)){
            sql.append("and  t.ACHIEVEMENT_FORM = '"+form+"'");
        }
        if (StringUtils.isNotBlank(achievementType)){
            sql.append("and  t.ACHIEVEMENT_TYPE = '"+achievementType+"'");
        }
        logger.info("查询成果数据sql:" + sql);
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

}
