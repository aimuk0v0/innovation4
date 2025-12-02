package com.ultra.uflow.extend.innovatev4.achieveChangePlan.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.AchieveChangeInfo;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.TStaffArrangement;
import com.ultra.uflow.extend.innovatev4.achieveChangePlan.model.TWorkSchedule;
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
public class TWorkScheduleDao extends HibernateBaseDao<TWorkSchedule> {

    public List<TWorkSchedule> listTWork(String id) {
        String sql = "select * from T_WORK_SCHEDULE where INNOVATIVE_PRODUCT_ID = ?";
        Query query = getSession().createSQLQuery(sql).addEntity(TWorkSchedule.class);
        query.setParameter(0, id);
        return query.list();
    }

}
