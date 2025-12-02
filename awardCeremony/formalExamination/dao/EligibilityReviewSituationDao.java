/**
 * 
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.EligibilityReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalReviewSituation;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialSF;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TaskCheckTable;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import javax.jdo.annotations.Transactional;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>fileName
 * Description:形式审查流程
 * </p>
 *
 * @author lsl
 */
@Repository
public class EligibilityReviewSituationDao extends HibernateBaseDao<EligibilityReviewSituation> {

    public List<EligibilityReviewSituation> getDataEligibilityReviewSituation(Long processId, String fieldName ) {
        Query query = this.getSession().createQuery("from EligibilityReviewSituation t where t.processId=? and t.type=?  order by orderNumber ").
                setParameter(0, processId).setParameter(1,fieldName);
        List<EligibilityReviewSituation> list = query.list();
        return list;
    }




    public List<EligibilityReviewSituation> getDataEligibilityReviewSituationSon(Long processId,String fieldName) {
        StringBuilder sql = new StringBuilder();
        sql.append("select *\n" +
                "       from ELIGIBILITY_REVIEW_SITUATION t\n" +
                "      where t.process_id in\n" +
                "            (select t.process_id\n" +
                "               from FORMAL_COLLECT_TABLE t\n" +
                "              where t.award_process_id_son = (select award_process_id_son\n" +
                "                                  from FORMAL_INTERFACE_TABLE t\n" +
                "                                 where t.interface_new_id = ?)\n" +
                "                and t.flow_name != '专家再次形式审查流程')  and t.type_=? order by t.ORDER_NUMBER") ;
        logger.info("接口人处理汇总表查询sql========================================:" + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(EligibilityReviewSituation.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,fieldName);
        List<EligibilityReviewSituation> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

}
