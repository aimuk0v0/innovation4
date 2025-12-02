package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReview;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriod;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.*;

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
public class ExpertReviewDao extends HibernateBaseDao<ExpertReview> {

    /**
     * 待评审项目查询
     * @param params
     * @return
     */
    public int expertReviewProCount(Map<String, String> params) {
        Map<String,Object> map = getListSqlexpertProReview(params);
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

    public List<Map<String, Object>> expertReviewProResult(Map<String, String> params, int pageNo, int pageSize) {
        Map<String,Object> map = getListSqlexpertProReview(params);
        List<String> param = (List<String>)map.get("param");
        SQLQuery query = getSession().createSQLQuery(DaoUtil.getPagingSql(map.get("listSql").toString(), pageNo, pageSize));
        for (int i = 0; i < param.size(); i++) {
            query.setString(i, param.get(i) + "");
        }
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    private Map<String,Object> getListSqlexpertProReview(Map<String, String> params) {
        Map<String,Object> map = new HashMap<String, Object>();
        List<String> list = new ArrayList<String>();
        String projectName = params.get("projectName");
        String meetingName =  params.get("meetingName");
        String major =  params.get("major");
        String status =  params.get("status");

        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append(" select distinct b.title_, b.process_id, b.meeting_status,b.startTime\n" +
                "  from (select aa.*, er.meeting_status\n" +
                "          from (select t.title_, t.id_ process_id,to_char(idr.starttime, 'yyyy-MM-dd hh24:mi') startTime\n" +
                "                  from process_info t, innovateDeclareReview idr\n" +
                "                 where t.pd_name_ = '创新项目申报预发起'\n" +
                "                   and t.id_ = idr.item_) aa ,  EXPERT_REVIEW er ,\n" +
                "    EXPERT_REVIEW_PROJECT erp ,\n" +
                "    INNOVATE_DECLARE_INFO ini,\n" +
                "    TECHNOLOGY_EXPERT te\n" +
                "    where aa.process_id=er.project_process_id\n" +
                "    and er.process_id=erp.process_id\n" +
                "    and erp.project_process_id=ini.process_id\n" +
                "    and te.id_=er.expert_id\n");
        if (StringUtils.isNotBlank(projectName)) {
            sql.append(" and ini.project_Name like '%");
            sql.append(projectName+"%'");
        }
        if (StringUtils.isNotBlank(meetingName)) {
            sql.append(" and aa.title_  like '%");
            sql.append(meetingName+"%'");
        }
        if (StringUtils.isNotBlank(status)) {
            sql.append(" and  er.meeting_status  = '");
            sql.append(status+"'");
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and te.major_= '");
            sql.append(major+"'");
        }
       sql.append(") b");

        logger.info("待评审项目综合结果查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",paramList);
        return map;

    }

    public Map<String, Object> getData(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT \n" +
                "    LISTAGG( te.expert_name, ',') WITHIN GROUP (ORDER BY te.expert_name) AS expert_names,\n" +
                "    LISTAGG( te.major_, ',') WITHIN GROUP (ORDER BY te.expert_name) AS majors\n" +
                "FROM EXPERT_REVIEW t, TECHNOLOGY_EXPERT te  \n" +
                "WHERE te.id_ = t.expert_id \n" +
                "  AND t.project_process_id = '" );
        sql.append(processId);
        sql.append("'");
        logger.info("参与专家sql"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list.size()>0? list.get(0):null;
    }


    public List<Map<String, Object>> getMaterialByProcessId(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select tt.*,idr.attendmeeting,idr.reason,\n" +
                "       (select t.expert_name\n" +
                "          from TECHNOLOGY_EXPERT t\n" +
                "         where t.id_ = tt.expert_id) expert,\n" +
                "        (select t.major_\n" +
                "          from TECHNOLOGY_EXPERT t\n" +
                "         where t.id_ = tt.expert_id) major_,\n" +
                "         (select t.unit_name\n" +
                "          from TECHNOLOGY_EXPERT t\n" +
                "         where t.id_ = tt.expert_id) unit_name\n" +
                "  from EXPERT_REVIEW tt left join innovateDeclareReview idr on tt.process_id=idr.item_ where tt.PROJECT_PROCESS_ID='" );
        sql.append(processId);
        sql.append("'");
        logger.info("sql:======================"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }


    public List<Map<String, Object>> getAllData(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT te.expert_code,t.id_,t.meeting_status\n" +
                "                  \n" +
                "                FROM EXPERT_REVIEW t, TECHNOLOGY_EXPERT te  \n" +
                "                WHERE te.id_ = t.expert_id \n" +
                "                  AND t.project_process_id ='" );
        sql.append(processId);
        sql.append("'");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }


    public List<Map<String, Object>> getMeetingOverTime() {
        StringBuffer sql = new StringBuffer();
        sql.append("SELECT t.item_,count(t.item_) GS\n" +
                "  FROM innovateDeclareReview t, EXPERT_REVIEW er,process_info pi \n" +
                " WHERE t.starttime < SYSDATE\n" +
                "   and t.item_ = er.project_process_id\n" +
                "   and t.item_=pi.id_\n" +
                "   and pi.pd_name_='创新项目申报预发起'\n" +
                "   and er.meeting_status='待确认'\n" +
                "    group by t.item_\n" );
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }


    public String getConfirmCount(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT NVL(TO_CHAR(COUNT(t.attendmeeting)), '0') as gs\n" +
                "FROM EXPERT_REVIEW er, innovateDeclareReview t\n" +
                "WHERE t.item_ = er.process_id\n" +
                "       and er.project_process_id = ?\n" +
                "       and t.attendmeeting = '是'\n" +
                "     group by t.attendmeeting ");
        logger.info("查询会议sql======================"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, processId);
        List list = query.list();
        return list.isEmpty() ? null : (String) list.get(0);
    }


    public List<ExpertReview> getMeetingData(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT er.*\n" +
                "  FROM  EXPERT_REVIEW er\n" +
                " WHERE er.project_process_id=? ");
        logger.info("查询会议sql======================"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ExpertReview.class);
        sqlQuery.setParameter(0,processId);
        List<ExpertReview> list = sqlQuery.list();
        return list;
    }

    public List<ExpertReview> getMeetingDataByParam(Long processId, String expertId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT er.*\n" +
                "  FROM  EXPERT_REVIEW er\n" +
                " WHERE er.project_process_id=?  and  er.expert_id=?");
        logger.info("查询会议sql======================"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ExpertReview.class);
        sqlQuery.setParameter(0,processId);
        sqlQuery.setParameter(1,expertId);
        List<ExpertReview> list = sqlQuery.list();
        return list;
    }

    public List<Map<String, Object>> getDataCheckMeeting(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append("select s.* ,a.project_process_id from innovateDeclareReview s ,(select *\n" +
                "  from EXPERT_REVIEW tt\n" +
                " where tt.project_process_id =\n" +
                "       (select t.project_process_id\n" +
                "          from EXPERT_REVIEW t\n" +
                "         where t.process_id = ? )\n" +
                "   and tt.process_id!=?) a where s.item_=a.process_id" );
        logger.info("参与专家sql"+sql.toString());
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0,processId);
        query.setParameter(1,processId);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }

    public ExpertReview getMeetingDataByProcessId(String processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" SELECT er.*\n" +
                "  FROM  EXPERT_REVIEW er\n" +
                " WHERE er.process_id=? ");
        logger.info("查询会议sql======================"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ExpertReview.class);
        sqlQuery.setParameter(0,processId);
        List<ExpertReview> list = sqlQuery.list();
        return list.size()>0? list.get(0) :null;
    }


}
