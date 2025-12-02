package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReviewProject;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 申报周期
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
public class ExpertReviewProjectDao extends HibernateBaseDao<ExpertReviewProject> {



    public ProcessInfo getDataOneOrder() {
        Query query = this.getSession().createQuery("from ProcessInfo t   where t.pdName='创新项目申报评审流程' order by t.id desc");
        List<ProcessInfo> list = query.list();
        return list.size()>1? list.get(1):null;
    }

    public List<Map<String, Object>> getMaterialByProcessId(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select info.ID_,\n" +
                "info.PROCESS_ID,\n" +
                "info.SELFIF,\n" +
                "case when info.PROJECT_NAME is null then '' else info.PROJECT_NAME end PROJECT_NAME,\n" +
                "info.BUDGET_CODING,\n" +
                "(select ss.ORG_NAME from S_ORGANIZATION ss where ss.ID_=info.RESEARCHANDDEUNIT) RESEARCHANDDEUNIT,\n" +
                "info.INSERTRESERVE,\n" +
                "info.PROJECTCONDITION,\n" +
                "info.TECHNOLOGICALINNOVATION,\n" +
                "info.EXPECTEDRESULTS,\n" +
                "info.PROFESSION,\n" +
                "info.ACTIVITYTYPE,\n" +
                "info.PROJECTFORM,\n" +
                "case when info.EXPENDTYPE='01' then '资本性支出类' when info.EXPENDTYPE='02' then '管理支出类' else '' end EXPENDTYPE,\n" +
                "info.AFFIRMIDEA,\n" +
                "info.KEY_,\n" +
                "info.OTHER_COST,\n" +
                "info.REQUEST_ID,\n" +
                "info.PROJECT_APPROVAL_DATE,\n" +
                "info.COOPERATION_NUMBER,\n" +
                "info.PROJECT_TYPE,\n" +
                "info.VESTING_BUSINESS,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=info.PROJECT_MANAGER ) PROJECT_M" +
                "      from INNOVATE_DECLARE_INFO info ,EXPERT_REVIEW_PROJECT t where info.process_id=t.PROJECT_PROCESS_ID " );
        sql.append("and t.process_id='"+processId+"'");
        logger.info("项目sql=============="+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }


    public List<Map<String, Object>> getMaterialByMainProcessId(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select tt.* from (SELECT *\n" +
                "FROM (\n" +
                "    SELECT t.*\n" +
                "    FROM EXPERT_REVIEW t \n" +
                "    WHERE " );
        sql.append(" t.project_process_id ='"+processId+"'");
        sql.append(
                "    ORDER BY t.id_  -- 按某个字段排序，确保结果一致性\n" +
                ")\n" +
                "WHERE ROWNUM = 1) a,EXPERT_REVIEW_project tt where a.process_id=tt.process_id " );


        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }
}
