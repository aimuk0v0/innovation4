package com.ultra.uflow.extend.innovatev4.workloadReport2.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormTemplateService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportData;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.transform.Transformers;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.orm.hibernate3.SessionFactoryUtils;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Date;
import java.util.*;

/**
 * @author lsl
 * @date 2023-07-26
 */
@Repository
public class WorkloadReportDataDao extends HibernateBaseDao<WorkloadReportData> {
    /**
     * 通过页面id和研发项目编码查询导入数据
     * @return
     */
    public List<WorkloadReportData>  getDataByPageIdAndCode(Long pageId,String code) {
        String sql ="select * from WORKLOAD_REPORT_DATA where page_id=? and project_code=?  ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportData.class);
        sqlQuery.setParameter(0,pageId);
        sqlQuery.setParameter(1,code);
        List<WorkloadReportData> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 查询数据库中当前最大的页面id
     * @return
     */
    public WorkloadReportData getPageId() {
        String sql ="SELECT * FROM WORKLOAD_REPORT_DATA   where page_id is not null order by page_id desc  ";
        logger.info("查询sql+:"+sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportData.class);
        List<WorkloadReportData> list = sqlQuery.list();
        return list.isEmpty()? null : list.get(0);
    }


    /**
     * 通过页面id和研发项目编码查询导入数据
     * @return
     */
    public List<WorkloadReportData>  getDataByPageId(Long pageId) {
        String sql ="select * from WORKLOAD_REPORT_DATA where page_id=?  order by SUBSTR(project_code, 7, 17) desc ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportData.class);
        sqlQuery.setParameter(0,pageId);
        List<WorkloadReportData> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<Map<Object, Object>> queryWorkLoadManCostByKeyAndMonth(String key,String month) {
        StringBuffer sql = new StringBuffer();
        sql.append("select a.* from  workload_report_form a ,process_info p where  a.projectCode=? "+
                "\tand a.reportMonth= ? \n" +
                "\tand a.item_=p.id_ ");
        logger.info("查询sql" + sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setParameter(1, month);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
}
