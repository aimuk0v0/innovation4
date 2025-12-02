package com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.InnovativeProductInfo;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author lsl
 */
@Repository
public class InnovativeProductInfoDao extends HibernateBaseDao<InnovativeProductInfo> {

    public Map<String, Object> queryAwardPreliminary(String id) {
        StringBuffer sql = new StringBuffer();
        sql.append("select * from INNOVATIVE_PRODUCT_INFO where ID_ = ?");
        logger.info("评奖初评查询SQL"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        sqlQuery.setParameter(0, id);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }
    public List<Map<Object, Object>> queryContract(Integer pageNo, Integer pageSize,String test,String createUnit,String type) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合

        StringBuffer sql = new StringBuffer();
        sql.append("select t.CONTRACT_ID,\n" +
                "       t.CONTRACT_NAME,\n" +
                "       t.CONTRACT_NUMBER,\n" +
                "       t.SIGNING_DATE,\n" +
                "       t.OTHER_MAIN_BODY,\n" +
                "       t.CONTRACT_MONEY_TAX,\n" +
                "       t.CONTRACT_MONEY,\n" +
                "       t.contract_status,\n" +
                "       t.contract_type \n" +
                "  from contract_message t\n" +
                " where t.contract_status in\n" +
                "       (select tt.domain_value\n" +
                "          from s_Domain t, s_Domain_value tt\n" +
                "         where t.domain_id = tt.domain_id\n" +
                "           and t.domain_code = 'queryContactStatus')\n" +
                "        and (t.contract_type not in(select tt.domain_value\n" +
                "          from s_Domain t, s_Domain_value tt\n" +
                "         where t.domain_id = tt.domain_id\n" +
                "           and t.domain_code = 'notContactType') or t.contract_type is null)  and  t.CONTRACT_NAME is not null \n");
        if (StringUtils.isNotBlank(test)) {
            sql.append("and t.CONTRACT_NAME like ?");
            test="%"+test+"%";
            paramList.add(test);
        }

        if (StringUtils.isNotBlank(type)) {
            //总部 100001','02100000','03100000','100000
            sql.append("and (t.OUR_MAIN_BODY_ENCODING like ");
            sql.append(" '%100001%' ");
            sql.append(" or ");
            sql.append(" t.OUR_MAIN_BODY_ENCODING like ");
            sql.append("  '%02100000%' ");
            sql.append(" or ");
            sql.append(" t.OUR_MAIN_BODY_ENCODING like ");
            sql.append("  '%03100000%' ");
            sql.append(" or ");
            sql.append(" t.OUR_MAIN_BODY_ENCODING like ");
            sql.append("  '%100000%' ");
            sql.append(")");

        }else {
            //其他
            if (StringUtils.isNotBlank(createUnit)) {
                sql.append("and t.OUR_MAIN_BODY_ENCODING like ?");
                createUnit="%"+createUnit+"%";
                paramList.add(createUnit);
            }
        }

        sql.append(" order by CONTRACT_NAME desc ");
        logger.info("合同信息查询sql:" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(DaoUtil.getPagingSql(sql.toString(), pageNo, pageSize));
        DaoUtil.sqlParamIncoming(paramList, sqlQuery);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }
}
