package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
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
 * @author liZhiRong
 */
@Repository
public class ContractMessageDao extends HibernateBaseDao<ContractMessage> {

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

    /**
     * 根据合同编号查找合同信息
     * @param contractNumber
     * @return
     */
    public ContractMessage findContractMessageByContractId(String contractId) {
        String hql = "from ContractMessage t where t.contractId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, contractId);
        List<ContractMessage> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public List<HashMap<String, Object>> getExportContractMessage(int pageNo, int pageSize, String date) {
        StringBuffer sql = new StringBuffer();

        if (StringUtils.isNotBlank(date)){
            sql.append("SELECT t.CONTRACT_NAME,t.CONTRACT_NUMBER,t.CONTRACT_TYPE,t.SIGNING_DATE,t.OTHER_MAIN_BODY,t.OUR_MAIN_BODY,t.CONTRACT_MONEY_TAX,t.CONTRACT_MONEY from contract_message t");
            String[] type = date.split(",");
            String ty = "";
            for (String typeNew : type) {
                ty = ty + "'" + typeNew + "',";
            }
            String str = ty.substring(0, ty.length() - 1).trim();
            sql.append(" where  t.CONTRACT_ID in (" + str + ")");
        }else {

        }


        logger.info("getProRankingFive:"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        Page<HashMap<String, Object>> page = new Page<HashMap<String, Object>>(pageNo, pageSize, count, sqlQuery.list());
        return page.getData();
    }

    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    /**
     *通过流程ID，联查contract_info、contract_message两个表，查出最晚合同签订日期
     * @param processId
     * @return
     */
    public List<Map<Object, Object>> queryContractMessageByProcessId(Long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select  to_char(ct.signing_date, 'yyyy-mm-dd') signing_date  from contract_info t,contract_message ct where t.process_id=? "+
                "and t.contract_id=ct.contract_id order by ct.signing_date desc");
        logger.info("查询sql" + sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, processId);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
}
