package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovate.orginnovate.model.InnovateAnnouncement;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriod;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.module.file.model.Attach;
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
public class ReportingPeriodDao extends HibernateBaseDao<ReportingPeriod> {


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

    private Map<String,Object> getListSql(Map<String, String> params) {
        Map<String,Object> map = new HashMap<String, Object>();
        List<String> list = new ArrayList<String>();
        String title = params.get("title");
        String status = params.get("status");
        StringBuffer sql = new StringBuffer();
        sql.append("select  t.ID_, PROJECT_TITLE, to_char(t.DECLARE_START_TIME, 'yyyy-mm-dd HH24:mi') as DECLARE_START_TIME ,to_char(t.DECLARE_END_TIME, 'yyyy-mm-dd HH24:mi')   " +
                "DECLARE_END_TIME ,PROJECT_CYCLE, REMARK_, STATUS_ from REPORTING_PERIOD  t\n");
        sql.append("  where 1=1  \n");
        if (StringUtils.isNotEmpty(title)) {
            sql.append(" and t.PROJECT_TITLE like  '%");
            sql.append(title);
            sql.append("%'");
        }
        if(StringUtils.isNotEmpty(status)){
            sql.append("and t.STATUS_='发布'");
        }

        sql.append("order by DECLARE_END_TIME desc,DECLARE_START_TIME desc");
        logger.info("申报周期综合查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",list);
        return map;

    }

    public Map<String, Object> getExpertInfo(Long id) {
        StringBuilder sql = new StringBuilder("select  t.ID_, PROJECT_TITLE, to_char(t.DECLARE_START_TIME, 'yyyy-mm-dd HH24:mi')"+
                "as DECLARE_START_TIME ,to_char(t.DECLARE_END_TIME, 'yyyy-mm-dd HH24:mi')   DECLARE_END_TIME, PROJECT_CYCLE, REMARK_, STATUS_ from  REPORTING_PERIOD t  where t.id_=? ");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setParameter(0, id);
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public ReportingPeriod getReData(long id) {
        Query query = this.getSession().createQuery("from ReportingPeriod where id_=? ").setParameter(0, id);
        List<ReportingPeriod> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }



    public long getNewId() {
        String sql = "select  * from (select  t.id_ from REPORTING_PERIOD t order by t.id_ desc) where rownum=1";
        SQLQuery query = getSession().createSQLQuery(sql);
        return query.list().isEmpty() ? 1L :  Long.valueOf(query.list().get(0).toString());
    }

    public ReportingPeriodFile getFileByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from ReportingPeriodFile t where t.attachId=? ").setParameter(0, attachId);
        List<ReportingPeriodFile> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }
    public List<ReportingPeriodFile> getContractFileByContractId(Long awardExpertId) {
        Query query = this.getSession().createQuery("from ReportingPeriodFile t where t.states='1' and t.expertId=? order by t.createTime").setParameter(0, awardExpertId);
        List<ReportingPeriodFile> list = query.list();
        return list;
    }

    public Attach getAttachByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from Attach t where t.attachId=? ").setParameter(0, attachId);
        List<Attach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public void deleteAwardFileByExpertId(String id) {
        this.getSession().createSQLQuery("delete from ReportingPeriodFile where EXPERT_ID='" + id + "'").executeUpdate();
    }

    /**
     * 查询创新项目申报周期公告未结束的
     * @return
     */
    public List<InnovateAnnouncement> getReportingGGData() {
        StringBuffer sql = new StringBuffer();
        sql.append(" select t.* from REPORTING_PERIOD t  where t.DECLARE_END_TIME < SYSDATE  ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(InnovateAnnouncement.class);
        List<InnovateAnnouncement> list = sqlQuery.list();
        return list;
    }

    public List<ReportingPeriod> getReportingData() {
        StringBuffer sql = new StringBuffer();
        sql.append(" select t.* from REPORTING_PERIOD t where t.DECLARE_END_TIME < SYSDATE and t.STATUS_='发布' ");
        logger.info("根据流程id查询应用范围信息sql"+sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString()).addEntity(ReportingPeriod.class);
        List<ReportingPeriod> list = sqlQuery.list();
        return list;
    }
}
