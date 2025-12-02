package com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev3.developmentbudget.model.BudgetCostDetail;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.TStaffArrangement;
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
 * Description:
 * </p>
 *
 * @author lsl
 */
@Repository
public class TStaffArrangementDao extends HibernateBaseDao<TStaffArrangement> {

    public List<TStaffArrangement> listCostDetails(String id) {
        String sql = "select * from T_STAFF_ARRANGEMENT where INNOVATIVE_PRODUCT_ID = ?";
        Query query = getSession().createSQLQuery(sql).addEntity(TStaffArrangement.class);
        query.setParameter(0, id);
        return query.list();
    }

}
