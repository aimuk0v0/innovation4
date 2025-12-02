package com.ultra.uflow.extend.innovatev4.workloadReport2.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.ThresholdValueFile;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ThresholdValueFileDao extends HibernateBaseDao<ThresholdValueFile> {

    public ThresholdValueFile getNewestThresholdValueFile(){
        String sql = "SELECT * FROM (SELECT * FROM THRESHOLD_VALUE_FILE ORDER BY CREATE_TIME DESC) WHERE ROWNUM = 1";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(ThresholdValueFile.class);
        List<ThresholdValueFile> list = sqlQuery.list();
        return list.size() == 0 ? null : list.get(0);
    }
}
