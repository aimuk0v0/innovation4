package com.ultra.uflow.extend.innovatev4.workloadReport2.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormTemplateService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.workloadReport2.model.WorkloadReportThresholdValue;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.integration.knowledge.model.KnowledgeConfig;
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
import java.util.*;
import java.util.Date;

@Repository
public class WorkloadReportThresholdValueDao extends HibernateBaseDao<WorkloadReportThresholdValue> {



    /**
     * 工作量上报阈值综合查询总数
     * @param params
     * @return
     */
    public int preQueryCount(Map<String, String> params) {
        Map<String,Object> map = getListSql(params);
        List<String> param = (List<String>)map.get("param");
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT COUNT(*) FROM (");
        sql.append(map.get("listSql"));
        sql.append(")");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        for (int i = 0; i < param.size(); i++) {
            query.setString(i, param.get(i) + "");
        }
        return Integer.valueOf(query.uniqueResult().toString());
    }

    /**
     * 工作量上报阈值综合查询
     * @param params
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> preQuery(Map<String, String> params, int pageNo, int pageSize) {
        Map<String,Object> map = getListSql(params);
        List<String> param = (List<String>)map.get("param");
        SQLQuery query = getSession().createSQLQuery(DaoUtil.getPagingSql(map.get("listSql").toString(), pageNo, pageSize));
        for (int i = 0; i < param.size(); i++) {
            query.setString(i, param.get(i) + "");
        }
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }



    /**
     * 工作量上报阈值综合查询sql
     * @param params
     * @return
     */
    private Map<String,Object> getListSql(Map<String, String> params) {
        Map<String,Object> map = new HashMap<String, Object>();
        List<String> list = new ArrayList<String>();
        String year = params.get("year");
        String month = params.get("month");
        StringBuffer sql = new StringBuffer();
        sql.append("select  t.id_, t.YEAR_  YEAR , t.MONTH_ MONTH, t.VALUE_ VALUE ,t.IS_DELETE \n");
        sql.append(" from WORKLOAD_THRESHOLD_VALUE t \n");
        sql.append("  where t.IS_DELETE=0 \n");
        if (StringUtils.isNotEmpty(year)) {
            sql.append(" and t.YEAR_ = ? ");
            list.add(year);
        }
        if (StringUtils.isNotEmpty(month)) {
            sql.append(" and t.MONTH_ = ? ");
            list.add(month);
        }
        sql.append("order by TO_NUMBER(replace(t.YEAR_,'年','')) ,TO_NUMBER(replace(t.MONTH_,'月','')) ");
        logger.info("工作量上报阈值综合查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",list);
        return map;

    }

    /**
     * 删除数据通过id
     * @param id
     */
    public void deleteExpertById(Long id) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("update WorkloadReportThresholdValue c set c.isDelete = 1 where c.id_ = ?");
        this.getHibernateTemplate().bulkUpdate(stringBuffer.toString(), id);
    }

    /**
     * 查询所有的数据
     * @return
     */
    public List<WorkloadReportThresholdValue> getAllData() {
        String sql = null;
        sql="SELECT * FROM WORKLOAD_THRESHOLD_VALUE where is_delete=0  ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportThresholdValue.class);
        List<WorkloadReportThresholdValue> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 查询所有的数据
     * @return
     */
    public List<WorkloadReportThresholdValue> getAllDataById(Long id) {
        String sql = null;
        sql="SELECT * FROM WORKLOAD_THRESHOLD_VALUE where is_delete=0 and id_=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportThresholdValue.class);
        sqlQuery.setParameter(0,id);
        List<WorkloadReportThresholdValue> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }


    /**
     * 查询所有的数据
     * @return
     */
    public List<ProcessInfo> getCanCreateWorkLoadData() {
        String sql="SELECT\n" +
                "                  * \n" +
                "                FROM\n" +
                "                  process_info \n" +
                "                WHERE\n" +
                "                  pd_name_ = '创新项目' \n" +
                "                  AND task_id_ IS NOT NULL \n" +
                "                  AND task_id_ !=- 1 \n" +
                "                  AND ( task_name_ = '立项确认'\n" +
                "                  OR task_name_ = '科技创新部总监审批' \n" +
                "                  OR task_name_ = '发起人结题' \n" +
                "                  OR task_name_ = '技术部总监审批' \n" +
                "                  OR task_name_ = '技术部总经理审批' \n" +
                "                  OR task_name_ = '科技创新部总经理审批' ) \n" +
                "                  AND fname_ = 'innovativeProjectNew' and to_char(CREATE_ , 'yyyy-mm-dd') <'2025-01-01' " +
                "                  UNION ALL\n" +
                "                SELECT\n" +
                "                  * \n" +
                "                FROM\n" +
                "                  process_info \n" +
                "                WHERE\n" +
                "                  pd_name_ = '创新项目' \n" +
                "                  AND task_id_ IS NOT NULL \n" +
                "                  AND task_id_ !=- 1 \n" +
                "                  AND ( task_name_ = '立项确认' \n" +
                "                  OR task_name_ = '部门领导审批'\n" +
                "                  OR task_name_ = '发起人结题' ) \n" +
                "                  AND fname_ = 'innovativeProject'  UNION ALL\n" +
                "                SELECT\n" +
                "                  * \n" +
                "                FROM\n" +
                "                  process_info \n" +
                "                WHERE\n" +
                "                  pd_name_ = '创新项目承接' \n" +
                "                  AND (\n" +
                "                    task_name_ = '承接' \n" +
                "                  OR task_name_ = '结题' \n" +
                "                  )  UNION ALL\n" +
                "                  \n" +
                "                  SELECT t.*\n" +
                "                                  FROM process_info t,INNOVATIVBUDGET_INFO info\n" +
                "                                 WHERE t.pd_name_ = '创新项目'\n" +
                "                                   AND t.STATUS_ = 5\n" +
                "                                   AND t.task_id_ = - 1\n" +
                "                                   and info.process_id=t.id_\n" +
                "                                   and to_char(t.CREATE_ , 'yyyy-mm-dd') > '2025-01-01'";
        logger.info("查询工作量发起的sql:"+sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(ProcessInfo.class);
        List<ProcessInfo> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public Page<HashMap<String, Object>> findWorkload(Long processId,String month, int pageNo, int pageSize) {
        String listSql=null;
        if (StringUtils.isNotEmpty(month)){
             listSql = "SELECT * FROM INNOVATE_WORKLOAD_REPORT  t where  t.PROJECT_PROCSS_="+ "'" + processId + "'" +" and t.REPORT_MONTH="+ "'" + month + "'" +"and  t.REPORT_MONTH is not null order by t.REPORT_MONTH desc";
        }else {
            listSql = "SELECT * FROM INNOVATE_WORKLOAD_REPORT  t where  t.PROJECT_PROCSS_="+ "'" + processId + "'" +" and  t.REPORT_MONTH is not null  order by t.REPORT_MONTH desc";
        }
        int totalCount;
        System.out.println(listSql);
        final String countQueryString = "select count(*) from (" + listSql + ") ";
        totalCount = (Integer) getHibernateTemplate().execute(new HibernateCallback() {
            @Override
            public Object doInHibernate(Session session) {
                Query query = session.createSQLQuery(countQueryString);
                return ((BigDecimal) query.uniqueResult()).intValue();
            }
        });
        if (totalCount < 1) {
            return new Page();
        }
        String sql;
        int start = (pageNo - 1) * pageSize + 1;
        int end = pageNo * pageSize;
        sql = "select * from ( select rownum as row_num,tb2.* from( select tb1.* from(" + listSql;
        sql += ") tb1) tb2 ";
        sql += ")where row_num>=" + start + " and row_num <=" + end;
        logger.debug(sql);
        final String finalSql = sql;
        List<HashMap<String, Object>> list = getHibernateTemplate().executeFind(new HibernateCallback() {

            @Override
            public List<HashMap<String, Object>> doInHibernate(Session session) throws HibernateException, SQLException {
                Connection conn = null;
                Statement stmt = null;
                ResultSet rs = null;
                try {
                    conn = SessionFactoryUtils.getDataSource(getSessionFactory()).getConnection();
                    stmt = conn.createStatement();
                    rs = stmt.executeQuery(finalSql);
                    ResultSetMetaData metaData = rs.getMetaData();
                    List<HashMap<String, Object>> result = new ArrayList<HashMap<String, Object>>();
                    while (rs.next()) {
                        HashMap<String, Object> data = new HashMap<String, Object>();
                        for (int i = 0; i < metaData.getColumnCount(); i++) {
                            String columnName = metaData.getColumnName(i + 1);
                            Object value = null;
                            if (columnName.startsWith(FormTemplateService.CHARCOLNAME)) {
                                value = rs.getString(columnName);
                            } else if (columnName.startsWith(FormTemplateService.TEXTCOLNAME)) {
                                value = rs.getString(columnName);
                            } else if (columnName.startsWith(FormTemplateService.NUMCOLNAME)) {
                                value = rs.getDouble(columnName);
                            } else if (columnName.startsWith(FormTemplateService.DATECOLNAME)) {
                                Timestamp d = rs.getTimestamp(columnName);
                                if (d != null) {
                                    value = new java.util.Date(d.getTime());
                                }
                            } else {
                                int columnType = metaData.getColumnType(i + 1);
                                if (columnType == Types.NUMERIC) {
                                    value = rs.getLong(columnName);
                                } else if (columnType == Types.VARCHAR) {
                                    value = rs.getString(columnName);
                                } else if (columnType == Types.TIMESTAMP || columnType == Types.DATE) {
                                    Timestamp d = rs.getTimestamp(columnName);
                                    if (d != null) {
                                        value = new Date(d.getTime());
                                    }
                                } else if (columnType == Types.DOUBLE) {
                                    value = rs.getDouble(columnName);
                                } else if (columnType == Types.CHAR) {
                                    value = rs.getString(columnName);
                                }

                                //Sybase：Bug修复遗漏特殊数据类型无法展现前台
                                else {
                                    value = rs.getString(columnName);
                                }
                            }
                            if (value != null) {
                                data.put(columnName, value);
                                if (columnName.length() >= 2 && columnName.endsWith("_")) {
                                    data.put(columnName.substring(0, columnName.lastIndexOf("_")), value);
                                }
                            }
                        }
                        result.add(data);
                    }
                    return result;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        rs.close();
                    } catch (Exception e2) {

                    } finally {
                        try {
                            stmt.close();
                        } catch (Exception e3) {
                        } finally {
                            conn.close();
                        }
                    }
                }
                return null;
            }

        });
        return new Page(pageNo, pageSize, totalCount, list);
    }

    /**
     * 下拉框上报月
     * @param processId
     * @return
     */
    public List<String> getReportMonth(Long  processId) {
        String sql = "select t.REPORT_MONTH from INNOVATE_WORKLOAD_REPORT t where t.PROJECT_PROCSS_=? group by t.REPORT_MONTH order by t.REPORT_MONTH";
        Query query = getSession().createSQLQuery(sql);
        query.setParameter(0, processId);
        return query.list();
    }


    /**
     * 通过创新编码查询所有的人工费用
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKey(String key){
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  innovate_workload_report_hr h\n" +
                "  WHERE 1=1  and project_code=?\n" +
                " GROUP BY\n" +
                " h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date order by h.project_code desc, h.region, h.report_date desc\n");
        logger.info("通过创新编码查询所有的人工费用"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    public List<Map<Object, Object>> queryWorkLoadManCostSumByKey(String key){
        StringBuffer sql = new StringBuffer();
        sql.append("select sum (tt.project_cost) project_costSUM from (SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) " +
                "+ cast( h.endowment AS NUMBER ) " +
                "+ cast( h.medical AS NUMBER ) " +
                "+ cast( h.unemployment AS NUMBER ) " +
                "+ cast( h.employment_injury AS NUMBER ) " +
                "+ cast( h.birth_insurance AS NUMBER ) " +
                "+ cast( h.accumulation_fund AS NUMBER ) " +
                "+ cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  innovate_workload_report_hr h\n" +
                "  WHERE 1=1  and project_code=?\n" +
                " GROUP BY\n" +
                " h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date order by h.project_code desc, h.region, h.report_date desc) tt\n");
        logger.info("通过创新编码查询所有的人工费用"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    /**
     * 通过账号和上报月查询工作量数据
     * @param code
     * @param month
     * @return
     */
    public List<InnovateWorkloadReport> queryByCodeAndReportMonth(String code,String month,Long processId) {
        String sql = " select  t1.* from INNOVATE_WORKLOAD_REPORT t1,process_info t2 where t1.PROCSS_=t2.id_ and t1.REPORT_MONTH is  not null  and t1.STAFF_ACCOUNT=?   and  t1.REPORT_MONTH=?  and t1.procss_!=? ";
        Query query =  getSession().createSQLQuery(sql).addEntity(InnovateWorkloadReport.class);
        query.setParameter(0, code);
        query.setParameter(1, month);
        query.setParameter(2, processId);
        List<InnovateWorkloadReport> list = query.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 通过上报月查询数据
     * @param year
     * @param month
     * @return
     */
    public WorkloadReportThresholdValue queryThresholdByMontAndYear(String year,String month) {
        String sql = null;
        sql="SELECT * FROM WORKLOAD_THRESHOLD_VALUE where is_delete=0 and YEAR_=? and MONTH_=? ";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql).addEntity(WorkloadReportThresholdValue.class);
        sqlQuery.setParameter(0,year);
        sqlQuery.setParameter(1,month);
        List<WorkloadReportThresholdValue> list = sqlQuery.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 通过创新编码和当前年份查询所有的人工费用
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKey(String key,String year){
        StringBuffer sql = new StringBuffer();
        sql.append("select sum(tt.project_cost) PROJECT_COST,tt.REPORT_DATE from (SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  innovate_workload_report_hr h\n" +
                "  WHERE 1=1  and project_code=?\n" +
                " and SUBSTR(report_date, 0, 4)=?\n" +
                " GROUP BY\n" +
                " h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date order by h.project_code desc, h.region, h.report_date desc ) tt GROUP BY tt.REPORT_DATE");
        logger.info("通过创新编码和当前年份查询所有的人工费用"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setParameter(1, year);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
    /**
     * 通过创新编码和当前年份查询所有的人工费用总计(当年)
     * @param key
     * @return
     */
    public List<Map<Object, Object>> queryWorkLoadManCostByKeySum(String key,String year){
        StringBuffer sql = new StringBuffer();
        sql.append("select TO_CHAR(nvl(sum(a.project_cost),'0')) sum\n" +
                "from (SELECT h.id_,\n" +
                "  h.project_name,\n" +
                "  h.project_code,\n" +
                "  h.region,\n" +
                "  h.report_date,\n" +
                "  sum(\n" +
                "          cast( h.pay AS NUMBER ) + cast( h.endowment AS NUMBER ) + cast( h.medical AS NUMBER ) + cast( h.unemployment AS NUMBER ) + cast( h.employment_injury AS NUMBER ) + cast( h.birth_insurance AS NUMBER ) + cast( h.accumulation_fund AS NUMBER ) + cast( h.annuity AS NUMBER )) project_cost\n" +
                "  FROM\n" +
                "  innovate_workload_report_hr h\n" +
                "  WHERE 1=1  and project_code=?\n" +
                "\tand SUBSTR(report_date, 0, 4)=?\n" +
                " GROUP BY\n" +
                " h.id_,\n" +
                " h.project_name,\n" +
                " h.project_code,\n" +
                " h.region,\n" +
                " h.report_date order by h.project_code desc, h.region, h.report_date desc)a  \n" +
                " \n" +
                " \n" +
                " \n");
        logger.info("通过创新编码和当前年份查询所有的人工费用"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, key);
        query.setParameter(1, year);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    public Page<HashMap<String, Object>> findWorkLoadExportData(Long pageId, int pageNo, int pageSize) {
        String listSql="select * from WORKLOAD_REPORT_DATA where page_id="+pageId+"order by SUBSTR(project_code, 7, 17) desc";
        int totalCount;
        System.out.println(listSql);
        final String countQueryString = "select count(*) from (" + listSql + ") ";
        totalCount = (Integer) getHibernateTemplate().execute(new HibernateCallback() {
            @Override
            public Object doInHibernate(Session session) {
                Query query = session.createSQLQuery(countQueryString);
                return ((BigDecimal) query.uniqueResult()).intValue();
            }
        });
        if (totalCount < 1) {
            return new Page();
        }
        String sql;
        int start = (pageNo - 1) * pageSize + 1;
        int end = pageNo * pageSize;
        sql = "select * from ( select rownum as row_num,tb2.* from( select tb1.* from(" + listSql;
        sql += ") tb1) tb2 ";
        sql += ")where row_num>=" + start + " and row_num <=" + end;
        logger.debug(sql);
        final String finalSql = sql;
        List<HashMap<String, Object>> list = getHibernateTemplate().executeFind(new HibernateCallback() {

            @Override
            public List<HashMap<String, Object>> doInHibernate(Session session) throws HibernateException, SQLException {
                Connection conn = null;
                Statement stmt = null;
                ResultSet rs = null;
                try {
                    conn = SessionFactoryUtils.getDataSource(getSessionFactory()).getConnection();
                    stmt = conn.createStatement();
                    rs = stmt.executeQuery(finalSql);
                    ResultSetMetaData metaData = rs.getMetaData();
                    List<HashMap<String, Object>> result = new ArrayList<HashMap<String, Object>>();
                    while (rs.next()) {
                        HashMap<String, Object> data = new HashMap<String, Object>();
                        for (int i = 0; i < metaData.getColumnCount(); i++) {
                            String columnName = metaData.getColumnName(i + 1);
                            Object value = null;
                            if (columnName.startsWith(FormTemplateService.CHARCOLNAME)) {
                                value = rs.getString(columnName);
                            } else if (columnName.startsWith(FormTemplateService.TEXTCOLNAME)) {
                                value = rs.getString(columnName);
                            } else if (columnName.startsWith(FormTemplateService.NUMCOLNAME)) {
                                value = rs.getDouble(columnName);
                            } else if (columnName.startsWith(FormTemplateService.DATECOLNAME)) {
                                Timestamp d = rs.getTimestamp(columnName);
                                if (d != null) {
                                    value = new java.util.Date(d.getTime());
                                }
                            } else {
                                int columnType = metaData.getColumnType(i + 1);
                                if (columnType == Types.NUMERIC) {
                                    value = rs.getLong(columnName);
                                } else if (columnType == Types.VARCHAR) {
                                    value = rs.getString(columnName);
                                } else if (columnType == Types.TIMESTAMP || columnType == Types.DATE) {
                                    Timestamp d = rs.getTimestamp(columnName);
                                    if (d != null) {
                                        value = new Date(d.getTime());
                                    }
                                } else if (columnType == Types.DOUBLE) {
                                    value = rs.getDouble(columnName);
                                } else if (columnType == Types.CHAR) {
                                    value = rs.getString(columnName);
                                }

                                //Sybase：Bug修复遗漏特殊数据类型无法展现前台
                                else {
                                    value = rs.getString(columnName);
                                }
                            }
                            if (value != null) {
                                data.put(columnName, value);
                                if (columnName.length() >= 2 && columnName.endsWith("_")) {
                                    data.put(columnName.substring(0, columnName.lastIndexOf("_")), value);
                                }
                            }
                        }
                        result.add(data);
                    }
                    return result;
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    try {
                        rs.close();
                    } catch (Exception e2) {

                    } finally {
                        try {
                            stmt.close();
                        } catch (Exception e3) {
                        } finally {
                            conn.close();
                        }
                    }
                }
                return null;
            }

        });
        return new Page(pageNo, pageSize, totalCount, list);
    }
    /**
     * 查询参与人数
     * @return
     */
    public List<Map<String, Object>> queryParticipantNumber(Long processId) {
        String sql = null;
        sql="select tt.PROJECT_PROCSS_,\n" +
                "       tt.STAFF_NAME,\n" +
                "       tt.PROJECT_LEVEL,\n" +
                "       tt.MAJOR,\n" +
                "       tt.STAFF_ACCOUNT,\n" +
                "       tt.MONTH_DATE,\n" +
                " tt.PROJECT_NAME, \n" +
                " tt.PROJECT_CODE  \n"+
                "  from (select t.project_procss_,\n" +
                "               t.staff_name_ staff_name,\n" +
                "               t.project_level,\n" +
                "               t.major_ major,\n" +
                "               t.staff_account,\n" +
                " t.PROJECT_NAME, \n" +
                " t.PROJECT_CODE,  \n"+
                "               replace(replace(t.report_month, '年', '-'), '月', '') month_date,\n" +
                "               row_number() OVER(PARTITION BY t.staff_account ORDER BY to_date(replace(replace(t.report_month, '年', '-'), '月', ''), 'yyyy-MM') asc) as row_flg\n" +
                "          from INNOVATE_WORKLOAD_REPORT t\n" +
                "         where t.project_procss_ = ?\n" +
                "           and t.report_month is not null) tt\n" +
                " where tt.row_flg = '1' order by tt.MONTH_DATE desc ";
        logger.info("查询研发项目参与人员++++++++++++++++++++++++++++"+sql);
        SQLQuery sqlQuery = this.getSession().createSQLQuery(sql.toString());
        sqlQuery.setParameter(0,processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list;
    }
}
