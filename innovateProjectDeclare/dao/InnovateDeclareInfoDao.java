package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentApplicationMaterialDS;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * <p>
 * Description: 创新项目申报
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
public class InnovateDeclareInfoDao extends HibernateBaseDao<InnovateDeclareInfo> {


    public List<InnovateSite> getDataByProcessId(Long processId) {
        Query query = this.getSession().createQuery("from InnovateSite t where t.processId=?  and delStatus='1' order by t.id_")
                .setParameter(0, processId);
        List<InnovateSite> list = query.list();
        return list;
    }

    public void deleteOldData(Long processId) {
        String hql = " delete from InnovateSite t where t.processId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.executeUpdate();
    }

    public List<InnovateSite> getDataByProcessIdAll(Long processId) {
        Query query = this.getSession().createQuery("from InnovateSite t where t.processId=?  order by t.id_")
                .setParameter(0, processId);
        List<InnovateSite> list = query.list();
        return list;
    }

    public InnovateDeclareInfo getDataOne(Long processId) {
        Query query = this.getSession().createQuery("from InnovateDeclareInfo t where  t.processId=?")
                .setParameter(0, processId);
        List<InnovateDeclareInfo> list = query.list();
        return list.size()>0? list.get(0):null;
    }

    public InnovateDeclareInfo getDataOneOrder(String key) {
        Query query = this.getSession().createQuery("from InnovateDeclareInfo t    where t.key_ is not null  and t.key_ like ? order by t.key_ desc");
        query.setParameter(0, "%" + key + "%");
        List<InnovateDeclareInfo> list = query.list();
        return list.size()>1? list.get(1):null;
    }

    public List<Map<String, Object>> getMaterialByProcessId(String processIds) {
        StringBuffer sql = new StringBuffer();
        sql.append("select info.ID_,\n" +
                "info.PROCESS_ID,\n" +
                "info.SELFIF,\n" +
                "case when info.PROJECT_NAME is null then '' else info.PROJECT_NAME end PROJECT_NAME,\n" +
                "info.BUDGET_CODING,\n" +
                "(select ss.ORG_NAME from S_ORGANIZATION ss where ss.ID_=info.RESEARCHANDDEUNIT) RESEARCHANDDEUNIT,\n" +
                "info.INSERTRESERVE,\n" +
                "info.PROJECTCONDITION,\n" +
                "info.TECHNOLOGICALINNOVATION,\n" +
                "info.EXPECTEDRESULTS,\n" +
                "info.PROFESSION,\n" +
                "info.ACTIVITYTYPE,\n" +
                "info.PROJECTFORM,\n" +
                "case when info.EXPENDTYPE='01' then '资本性支出类' when info.EXPENDTYPE='02' then '管理支出类' else '' end EXPENDTYPE,\n" +
                "info.AFFIRMIDEA,\n" +
                "info.KEY_,\n" +
                "info.OTHER_COST,\n" +
                "info.REQUEST_ID,\n" +
                "info.PROJECT_APPROVAL_DATE,\n" +
                "info.COOPERATION_NUMBER,\n" +
                "info.PROJECT_TYPE,\n" +
                "info.VESTING_BUSINESS,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=info.PROJECT_MANAGER ) PROJECT_M" +
                "      from INNOVATE_DECLARE_INFO info where info.process_id in (\n" );
        sql.append(processIds);
        sql.append(")");
        SQLQuery query = getSession().createSQLQuery(sql.toString());
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = query.list();
        return list;
    }



    /**
     *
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
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String major = params.get("major");//专业
        String activityType = params.get("activityType");//研发活动类型
        String activityCostType = params.get("costType");//研发项目支出类型
        String projectStatus = params.get("status");//项目状态
        String taskName = params.get("taskName");//当前任务
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String projectForm = params.get("form");//研发项目形式
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        String currentAccount = params.get("currentAccount");//当前登录人
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select info.ID_,\n" +
                "info.PROCESS_ID,\n" +
                "info.SELFIF,\n" +
                "case when info.PROJECT_NAME is null then '' else info.PROJECT_NAME end PROJECT_NAME,\n" +
                "info.BUDGET_CODING,\n" +
                "(select ss.ORG_NAME from S_ORGANIZATION ss where ss.ID_=info.RESEARCHANDDEUNIT) RESEARCHANDDEUNIT,\n" +
                "info.INSERTRESERVE,\n" +
                "info.PROJECTCONDITION,\n" +
                "info.TECHNOLOGICALINNOVATION,\n" +
                "info.EXPECTEDRESULTS,\n" +
                "info.PROFESSION,\n" +
                "info.ACTIVITYTYPE,\n" +
                "info.PROJECTFORM,\n" +
                "case when info.EXPENDTYPE='01' then '资本性支出类' when info.EXPENDTYPE='02' then '管理支出类' else '' end EXPENDTYPE,\n" +
                "info.AFFIRMIDEA,\n" +
                "info.KEY_,\n" +
                "info.OTHER_COST,\n" +
                "info.REQUEST_ID,\n" +
                "info.PROJECT_APPROVAL_DATE,\n" +
                "info.COOPERATION_NUMBER,\n" +
                "info.PROJECT_TYPE,\n" +
                "info.VESTING_BUSINESS,\n" +
                "info.PROJECT_MANAGER,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=p.CREATOR_ )CREATOR,\n" +
                "to_char(p.CREATE_,'yyyy-MM-dd hh24:mi') CREATETIME,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=p.TASK_ACTOR_ )TASK_ACTOR,\n" +
                "case when p.TASK_ID_ is null then '草稿' else (case when p.TASK_ID_=-1 then (case when t.cxManagerEndResult='同意'\n" +
                "    then '申报通过' when t.cxManagerEndResult='不同意' then '重新申报' else '申报终止'end )\n" +
                "    else p.TASK_NAME_ end) end taskName,\n" +
                "p.TASK_ID_,\n" +
                "(select sum(1) from INNOVATE_STUDY_PERSON inp1 where inp1.PROCESS_ID=info.PROCESS_ID and inp1.STAFF_ACCOUNT='"+loginAccount+"') havePeople\n" +
        "      from INNOVATE_DECLARE_INFO info\n" +
                "left join   innovativeProjectDeclare t on\n" +
                "info.PROCESS_ID=t.ITEM_,\n" +
                "  process_info p\n" +
                "where info.PROCESS_ID=p.ID_ and p.task_id_ is Not null");

        //不是管理员
        if (StringUtils.isNotBlank(loginAccount)) {
            if (StringUtils.isNotBlank(loginDeptId)){
                sql.append(" and (");
                sql.append("info.RESEARCHANDDEUNIT='"+loginDeptId+"'");
                sql.append(" or (select sum(1) from INNOVATE_STUDY_PERSON inp1 where inp1.PROCESS_ID=info.PROCESS_ID and inp1.STAFF_ACCOUNT='"+loginAccount+"') is not null");
                sql.append(" or (select sum(1) from process_join  pj where pj.process_=p.id_ and pj.join_='"+loginAccount+"') is not null");
                sql.append(" or p.creator_ = '"+loginAccount+"')");
            }else {
                sql.append(" and ((select sum(1) from INNOVATE_STUDY_PERSON inp1 where inp1.PROCESS_ID=info.PROCESS_ID and inp1.STAFF_ACCOUNT='"+loginAccount+"') is not null");
                sql.append(" or (select sum(1) from process_join  pj where pj.process_=p.id_ and pj.join_='"+loginAccount+"') is not null");
                sql.append(" or p.creator_ = '"+loginAccount+"')");
            }
        }
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and p.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and p.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append(" and info.ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append(" and info.EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append(" and info.PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND p.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND p.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        if (StringUtils.isNotBlank(taskName)) {
            if ("草稿".equals(taskName)) {
                sql.append(" and info.key_  is null");
            } else if ("申报通过".equals(taskName)){
                sql.append(" and p.task_id_=-1 and t.cxManagerEndResult='同意'");
            }else if ("申报终止".equals(taskName)){
                sql.append(" and p.task_id_=-1 and t.cxManagerEndResult not in('同意','不同意')");
            }else{
                sql.append(" and p.TASK_NAME_  = ?");
                paramList.add(taskName);
            }
        }
        sql.append(" order by p.CREATE_ desc");
        logger.info("申报周期综合查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",paramList);
        return map;

    }

    /**
     *
     * @param params
     * @return
     */
    public int preQueryResultCount(Map<String, String> params) {
        Map<String,Object> map = getListSqlResult(params);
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

    public List<Map<String, Object>> preQueryResult(Map<String, String> params, int pageNo, int pageSize) {
        Map<String,Object> map = getListSqlResult(params);
        List<String> param = (List<String>)map.get("param");
        SQLQuery query = getSession().createSQLQuery(DaoUtil.getPagingSql(map.get("listSql").toString(), pageNo, pageSize));
        for (int i = 0; i < param.size(); i++) {
            query.setString(i, param.get(i) + "");
        }
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    private Map<String,Object> getListSqlResult(Map<String, String> params) {
        Map<String,Object> map = new HashMap<String, Object>();
        List<String> list = new ArrayList<String>();
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String province = params.get("province");//省份
        String activityType = params.get("activityType");//研发活动类型
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String loginAccount = params.get("loginAccount");//登录人账号
        String loginProvince = params.get("loginProvince");//登录人省分
        String loginDeptId = params.get("loginDeptId");//登录人部门
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select info.ID_,\n" +
                "info.PROCESS_ID,\n" +
                "info.SELFIF,\n" +
                "case when info.PROJECT_NAME is null then '' else info.PROJECT_NAME end PROJECT_NAME,\n" +
                "info.BUDGET_CODING,\n" +
                "(select ss.ORG_NAME from S_ORGANIZATION ss where ss.ID_=info.RESEARCHANDDEUNIT) RESEARCHANDDEUNIT,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=p.CREATOR_ )CREATOR,\n" +
                "to_char(p.CREATE_,'yyyy-MM-dd hh24:mi') CREATETIME,\n" +
                "(select sum(1) from INNOVATE_STUDY_PERSON isp where isp.process_id=info.process_id) CYRS,\n" +
                "(select s.STAFF_NAME from s_staff s where s.STAFF_CODE=p.TASK_ACTOR_ )TASK_ACTOR,\n" +
                "(case when t.cxManagerEndResult='同意'"+
                "then '通过' when t.cxManagerEndResult='不同意' then '退回' when t.cxManagerEndResult='终止项目' then '终止'  else ''end) status,\n" +
                "p.TASK_ID_\n" +
                "      from INNOVATE_DECLARE_INFO info\n" +
                "left join   innovativeProjectDeclare t on\n" +
                "info.PROCESS_ID=t.ITEM_,\n" +
                "  process_info p\n" +
                "where info.PROCESS_ID=p.ID_  and ( p.task_id_ ='-1' or (t.cxManagerEndResult='不同意' and p.TASK_NAME_='重新申报')   ) ");
        //不是管理员
        if (StringUtils.isNotBlank(loginAccount)) {
            if (StringUtils.isNotBlank(loginDeptId)){
                sql.append(" and (");
                sql.append("info.RESEARCHANDDEUNIT='"+loginDeptId+"'");
                sql.append(" or (select sum(1) from INNOVATE_STUDY_PERSON inp1 where inp1.PROCESS_ID=info.PROCESS_ID and inp1.STAFF_ACCOUNT='"+loginAccount+"') is not null");
                sql.append(" or (select sum(1) from process_join  pj where pj.process_=p.id_ and pj.join_='"+loginAccount+"') is not null");
                sql.append(" or p.creator_ = '"+loginAccount+"')");
            }else {
                sql.append(" and ((select sum(1) from INNOVATE_STUDY_PERSON inp1 where inp1.PROCESS_ID=info.PROCESS_ID and inp1.STAFF_ACCOUNT='"+loginAccount+"') is not null");
                sql.append(" or (select sum(1) from process_join  pj where pj.process_=p.id_ and pj.join_='"+loginAccount+"') is not null");
                sql.append(" or p.creator_ = '"+loginAccount+"')");
            }
        }
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and p.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and p.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }

        if (StringUtils.isNotBlank(activityType)) {
            if ("通过".equals(activityType)){
                sql.append(" and  t.cxManagerEndResult='同意'");
            }
            if ("退回".equals(activityType)){
                sql.append(" and t.cxManagerEndResult='不同意'");
            }
            if ("终止".equals(activityType)){
                sql.append(" and t.cxManagerEndResult='终止项目'");
            }

        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND p.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND p.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append(" order by p.CREATE_ desc");
        logger.info("申报周期综合结果查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",paramList);
        return map;

    }


    /**
     * 待评审项目查询
     * @param params
     * @return
     */
    public int expertReviewCount(Map<String, String> params) {
        Map<String,Object> map = getListSqlexpertReview(params);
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

    public List<Map<String, Object>> expertReviewResult(Map<String, String> params, int pageNo, int pageSize) {
        Map<String,Object> map = getListSqlexpertReview(params);
        List<String> param = (List<String>)map.get("param");
        SQLQuery query = getSession().createSQLQuery(DaoUtil.getPagingSql(map.get("listSql").toString(), pageNo, pageSize));
        for (int i = 0; i < param.size(); i++) {
            query.setString(i, param.get(i) + "");
        }
        query.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }

    private Map<String,Object> getListSqlexpertReview(Map<String, String> params) {
        Map<String,Object> map = new HashMap<String, Object>();
        List<String> list = new ArrayList<String>();
        String researchName = params.get("projectName");//研发项目名称
        String province = params.get("province");//省份
        String major = params.get("major");

        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append(" select aa.* from (select info.ID_,\n" +
                "       info.PROCESS_ID,\n" +
                "       info.SELFIF,\n" +
                "       case\n" +
                "         when info.PROJECT_NAME is null then\n" +
                "          ''\n" +
                "         else\n" +
                "          info.PROJECT_NAME\n" +
                "       end PROJECT_NAME,\n" +
                "       info.BUDGET_CODING,\n" +
                "       info.PROFESSION,\n" +
                "       info.ACTIVITYTYPE,\n" +
                "       info.PROJECTFORM,\n" +
                "       case\n" +
                "         when info.EXPENDTYPE = '01' then\n" +
                "          '资本性支出类'\n" +
                "         when info.EXPENDTYPE = '02' then\n" +
                "          '管理支出类'\n" +
                "         else\n" +
                "          ''\n" +
                "       end EXPENDTYPE,\n" +
                "       (select ss.ORG_NAME\n" +
                "          from S_ORGANIZATION ss\n" +
                "         where ss.ID_ = info.RESEARCHANDDEUNIT) RESEARCHANDDEUNIT,\n" +
                "       (select s.STAFF_NAME from s_staff s where s.STAFF_CODE = p.CREATOR_) CREATOR,\n" +
                "       (select s.STAFF_NAME\n" +
                "          from s_staff s\n" +
                "         where s.STAFF_CODE = info.PROJECT_MANAGER) PROJECT_M,\n" +
                "       (select sum(1)\n" +
                "          from INNOVATE_STUDY_PERSON isp\n" +
                "         where isp.process_id = info.process_id) CYRS,\n" +
                "       (select s.STAFF_NAME\n" +
                "          from s_staff s\n" +
                "         where s.STAFF_CODE = p.TASK_ACTOR_) TASK_ACTOR,\n" +
                "       p.TASK_ID_\n" +
                "  from INNOVATE_DECLARE_INFO info\n" +
                "  left join EXPERT_REVIEW_PROJECT tt\n" +
                "    on tt.PROJECT_PROCESS_ID = info.process_id, process_info p\n" +
                " where info.PROCESS_ID = p.ID_\n" +
                "   and p.task_id_ is Not null\n" +
                "  AND (p.task_id_ = '-1' OR p.task_name_ = '创新管理员终审')\n" +
                " AND not exists (select 1 \n" +
                "  from \n"+
                " EXPERT_REVIEW er \n"+
                " left join EXPERT_REVIEW_PROJECT erp on er.PROCESS_ID = erp.PROCESS_ID \n"+
                "      where  \n"+
                "      erp.PROJECT_PROCESS_ID = info.process_id \n"+
                " and er.MEETING_STATUS in('待确认','会议确认'))");

        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and p.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }

        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }

        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        sql.append(" order by p.CREATE_ desc");
        sql.append(" ) aa \n" +
                "GROUP BY aa.ID_,\n" +
                "         aa.PROCESS_ID,\n" +
                "         aa.SELFIF,\n" +
                "         aa.PROJECT_NAME,\n" +
                "         aa.BUDGET_CODING,\n" +
                "         aa.PROFESSION,\n" +
                "         aa.ACTIVITYTYPE,\n" +
                "         aa.PROJECTFORM,\n" +
                "         aa.EXPENDTYPE,\n" +
                "         aa.RESEARCHANDDEUNIT,\n" +
                "         aa.CREATOR,\n" +
                "         aa.PROJECT_M,\n" +
                "         aa.CYRS,\n" +
                "         aa.TASK_ACTOR,\n" +
                "         aa.TASK_ID_");
        logger.info("待评审项目综合结果查询sql++++++++++++++++++++++++++++++++++++" + sql);
        map.put("listSql",sql.toString());
        map.put("param",paramList);
        return map;

    }

    /**
     * 通过递归方式查询当前编码以及父级编码
     * @param id
     * @return
     */
    public List<String> queryParentOrgId(String id) {
        String sql = "select s.id_\n" +
                "from (select a.*\n" +
                "      from (SELECT t.*, REGEXP_COUNT(ORG_DNNAME, '\\.') level1\n" +
                "            FROM S_ORGANIZATION t\n" +
                "            START WITH id_ = ?\n" +
                "            CONNECT BY PRIOR t.SUPER_ID = id_) a\n" +
                "      where a.level1 = '4') ttt,\n" +
                "     S_ORGANIZATION s\n" +
                "where ttt.super_id = s.super_id";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, id);
        return query.list().isEmpty() ? null : query.list();
    }

}
