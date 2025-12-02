package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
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
 * @author liZhiRong
 */
@Repository
public class ChiefEngineerDetailsDao extends HibernateBaseDao<ChiefEngineerDetails> {

    public Page<HashMap<String, Object>> zgDetailsQuery(Map<String, String> params, int pageNo, int pageSize) {
        String staffName = params.get("staffName");//总工姓名
        String unit = params.get("unit");//研发单位
        String politicalStatus = params.get("politicalStatus");//政治面貌
        String gender = params.get("gender");//性别
        String xueLi = params.get("xueLi");//学历
        String professionalField = params.get("professionalField");//专业领域
        String technicalTitle = params.get("technicalTitle");//职称
        String selectedExperts = params.get("selectedExperts");//入选专家
        String intoTime = params.get("intoTime");//入库开始时间
        String intoTimeEnd = params.get("intoTimeEnd");//入库结束时间
        String changeTime = params.get("changeTime");//变更开始时间
        String changeTimeEnd = params.get("changeTimeEnd");//变更结束时间
        StringBuilder sql = new StringBuilder();
        sql.append(" select t2.id,\n" +
                "       t2.chief_engineer_name,\n" +
                "       t2.chief_engineer_code,\n" +
                "       t2.unit_name,\n" +
                "       t2.unit_id,\n" +
                "       t2.gender,\n" +
                "       t2.political_status,\n" +
                "       t2.date_of_birth,\n" +
                "       t2.educational_background,\n" +
                "       t2.technical_title,\n" +
                "       t2.professional_field,\n" +
                "       t2.PROJECT_NUMBER,\n" +
                "       t2.INVENTION_PATENT_NUMBER,\n" +
                "       t2.AWARD_NUMBER,\n" +
                "       t2.states,t2.expert_name_list,t2.expert_id_list,t2.process_id,t2.create_time,t2.change_time from\n" +
                "(select t.id,\n" +
                "       t.chief_engineer_name,\n" +
                "       t.chief_engineer_code,\n" +
                "       rd.unit_name,\n" +
                "       rd.ID_ unit_id,\n" +
                "       t.gender,\n" +
                "       t.political_status,\n" +
                "       to_char(t.date_of_birth,'yyyy-mm-dd')as date_of_birth,\n" +
                "       t.educational_background,\n" +
                "       t.technical_title,\n" +
                "       t.professional_field,\n" +
                "       (select count(spi.id) from sediment_project_information spi where spi.staff_code=t.chief_engineer_code)PROJECT_NUMBER,\n" +
                "       (select count(sip.id) from sediment_invention_patent sip where sip.staff_code=t.chief_engineer_code)INVENTION_PATENT_NUMBER,\n" +
                "       (select count(sai.id) from sediment_award_information sai where sai.staff_code=t.chief_engineer_code)AWARD_NUMBER,\n" +
                "       t.states,\n" +
                "       LISTAGG(t1.expert_name, ',') WITHIN GROUP(ORDER BY t1.expert_name) expert_name_list,\n" +
                "       LISTAGG(t1.selected_expert_id, ',') WITHIN GROUP(ORDER BY t1.selected_expert_id) expert_id_list,\n" +
                "       t.process_id,\n" +
                "       to_char(t.create_time,'yyyy-mm-dd')as create_time,\n" +
                "       to_char(t.change_time,'yyyy-mm-dd')as change_time\n" +
                "  from Chief_Engineer_Details t\n" +
                "  left join RESEARCH_DEUNIT rd\n" +
                "    on t.unit_id = rd.id_\n" +
                "  left join (select pse.process_id,\n" +
                "                    pse.selected_expert_id,\n" +
                "                    pse.num_order,\n" +
                "                    se.expert_name\n" +
                "               from PROCESS_SELECTED_EXPERT pse, SELECTED_EXPERT se\n" +
                "              where pse.selected_expert_id = se.id_\n" +
                "              order by pse.num_order) t1\n" +
                "    on t.process_id = t1.process_id\n" +
                " group by t.id,\n" +
                "          t.chief_engineer_name,\n" +
                "          t.chief_engineer_code,\n" +
                "          rd.unit_name,\n" +
                "          rd.ID_,\n" +
                "          t.gender,\n" +
                "          t.political_status,\n" +
                "          t.date_of_birth,\n" +
                "          t.educational_background,\n" +
                "          t.technical_title,\n" +
                "          t.professional_field,\n" +
                "          t.PROJECT_NUMBER,\n" +
                "          t.INVENTION_PATENT_NUMBER,\n" +
                "          t.AWARD_NUMBER,\n" +
                "          t.states, \n" +
                "          t.process_id,\n" +
                "          t.create_time,\n" +
                "          t.change_time\n" +
                " order by t.id)t2 where 1=1 ");
        if (StringUtils.isNotBlank(politicalStatus)) {
            sql.append("and t2.political_status = '" + politicalStatus + "' ");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append("and t2.chief_engineer_name like '%" + staffName + "%' ");
        }
        if (StringUtils.isNotBlank(xueLi)) {
            sql.append("and t2.educational_background = '" + xueLi + "' ");
        }
        if (StringUtils.isNotBlank(gender)) {
            sql.append("and t2.gender = '" + gender + "' ");
        }
        if (StringUtils.isNotBlank(technicalTitle)) {
            sql.append("and t2.technical_title = '" + technicalTitle + "' ");
        }
        if (StringUtils.isNotBlank(professionalField)) {
            sql.append("and t2.professional_field = '" + professionalField + "' ");
        }
        if (StringUtils.isNotBlank(unit)) {
            sql.append("and t2.unit_id = '" + unit + "' ");
        }
        if (StringUtils.isNotBlank(selectedExperts)) {
            String[] split = selectedExperts.split(",");
            sql.append(" and  ( \n");
            for (int i = 0; i < split.length; i++) {
                sql.append("  t2.expert_name_list  like    '%" + split[i]).append("%'");
                if (i < split.length - 1) {
                    sql.append(" or  \n");
                }
            }
            sql.append(" )  \n");
        }
        //入库时间
        //如果入库intoTime和intoTimeEnd只有一个参数存在 则查询该天的数据否则查询范围
        if(StringUtils.isNotBlank(intoTime) && StringUtils.isBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  = '" + intoTime + "' ");
        }
        if(StringUtils.isBlank(intoTime) && StringUtils.isNotBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  = '" + intoTimeEnd + "' ");
        }

        if(StringUtils.isNotBlank(intoTime) && StringUtils.isNotBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  >= '" + intoTime + "' ");
            sql.append("and t2.CREATE_TIME  <= '" + intoTimeEnd + "' ");
        }

        //变更时间
        //如果变更changeTime和changeTimeEnd只有一个参数存在 则查询该天的数据否则查询范围
        if(StringUtils.isNotBlank(changeTime) && StringUtils.isBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  = '" + changeTime + "' ");
        }
        if(StringUtils.isBlank(changeTime) && StringUtils.isNotBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  = '" + changeTimeEnd + "' ");
        }

        if(StringUtils.isNotBlank(changeTime) && StringUtils.isNotBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  >= '" + changeTime + "' ");
            sql.append("and t2.CHANGE_TIME  <= '" + changeTimeEnd + "' ");
        }
        sql.append(" order by DECODE(t2.process_id, NULL, 1, 0), t2.process_id,t2.chief_engineer_name ");
        logger.info(" 总工明细查询的sql: " + sql);
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        sqlQuery.setFirstResult((pageNo - 1) * pageSize);
        sqlQuery.setMaxResults(pageSize);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        int count = resultCount(sql.toString());
        return new Page(pageNo, pageSize, count, sqlQuery.list());
    }

    public int resultCount(String sql) {
        sql = "select count(*) from (" + sql + ")";
        SQLQuery sqlQuery = getSession().createSQLQuery(sql);
        Number num = (Number) sqlQuery.uniqueResult();
        return num.intValue();
    }

    public ChiefEngineerDetails getChiefEngineerDetailsByCode(String account) {
        Query query = this.getSession().createQuery("from ChiefEngineerDetails t where t.chiefEngineerCode=? ").setParameter(0, account);
        List<ChiefEngineerDetails> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public List<Map<Object, Object>> zgDetailsExportData(Map<String, String> params) {
        String staffName = params.get("staffName");//总工姓名
        String unit = params.get("unit");//研发单位
        String politicalStatus = params.get("politicalStatus");//政治面貌
        String gender = params.get("gender");//性别
        String xueLi = params.get("xueLi");//学历
        String professionalField = params.get("professionalField");//专业领域
        String technicalTitle = params.get("technicalTitle");//职称
        String selectedExperts = params.get("selectedExperts");//入选专家
        String intoTime = params.get("intoTime");//入库开始时间
        String intoTimeEnd = params.get("intoTimeEnd");//入库结束时间
        String changeTime = params.get("changeTime");//变更时间
        String changeTimeEnd = params.get("changeTimeEnd");//变更时间结束
        StringBuilder sql = new StringBuilder();
        sql.append(" select t2.id,\n" +
                "       t2.chief_engineer_name,--总工姓名\n" +
                "       t2.chief_engineer_code,--总工账号\n" +
                "       t2.unit_name,--所属研发单位\n" +
                "       t2.unit_id,--所属研发单位\n" +
                "       t2.gender,--性别\n" +
                "       t2.political_status,--政治面貌\n" +
                "       t2.date_of_birth,--出生年月日\n" +
                "       t2.howOld,--年龄\n" +
                "       t2.educational_background,--学历\n" +
                "       t2.technical_title,--职称\n" +
                "       t2.professional_field,--专业领域\n" +
                "       t2.PROJECT_NUMBER,--参与项目数量\n" +
                "       (select LISTAGG(spi.project_name, '\n') WITHIN GROUP(ORDER BY spi.sort_order) from sediment_project_information spi where spi.staff_code=t2.chief_engineer_code)PROJECT_NAME_LIST,--项目信息\n" +
                "       t2.TIME_SPAN_MONTHS,--时间跨度（年月）\n" +
                "       t2.INVENTION_PATENT_NUMBER,--授权发明专利数量\n" +
                "       (select LISTAGG(sip.PROJECT_TITLE, '\n') WITHIN GROUP(ORDER BY sip.SORT_ORDER) from sediment_invention_patent sip where sip.staff_code=t2.chief_engineer_code)PROJECT_TITLE_LIST,--授权发明专利明细\n" +
                "       t2.AWARD_NUMBER,--获奖数量\n" +
                "       (select LISTAGG(sai.AWARD_NAME, '\n') WITHIN GROUP(ORDER BY sai.SORT_ORDER) from sediment_award_information sai where sai.staff_code=t2.chief_engineer_code)AWARD_NAME_LIST,--获奖明细\n" +
                "       t2.states,--状态\n" +
                "       t2.expert_name_list,--入选专家\n" +
                "       t2.expert_id_list,t2.create_time,t2.change_time,t2.process_id from\n" +
                "(select t.id,\n" +
                "       t.chief_engineer_name,\n" +
                "       t.chief_engineer_code,\n" +
                "       rd.unit_name,\n" +
                "       rd.ID_ unit_id,\n" +
                "       t.gender,\n" +
                "       t.political_status,\n" +
                "       to_char(t.date_of_birth,'YYYY-MM-DD')date_of_birth,\n" +
                "       FLOOR(MONTHS_BETWEEN(SYSDATE, t.date_of_birth) / 12)howOld,\n" +
                "       t.educational_background,\n" +
                "       t.technical_title,\n" +
                "       t.professional_field,\n" +
                "       (select count(spi.id) from sediment_project_information spi where spi.staff_code=t.chief_engineer_code)PROJECT_NUMBER,\n" +
                "       (SELECT NVL(TRUNC(MONTHS_BETWEEN(SYSDATE, FIRST_PROJECT_COMPLETE)), 0) AS TIME_SPAN_MONTHS\n" +
                "               FROM (SELECT ced.chief_engineer_code,\n" +
                "               FIRST_PROJECT_COMPLETE,\n" +
                "               ROW_NUMBER() OVER(ORDER BY NVL(FIRST_PROJECT_COMPLETE, TO_DATE('9999-12-31', 'YYYY-MM-DD')) ASC, MONTHS_BETWEEN(SYSDATE, NVL(FIRST_PROJECT_COMPLETE, TO_DATE('0001-01-01', 'YYYY-MM-DD'))) DESC, ID asc) AS rnk\n" +
                "               FROM CHIEF_ENGINEER_DETAILS ced)t3 where t3.chief_engineer_code=t.chief_engineer_code)TIME_SPAN_MONTHS,\n" +
                "       (select count(sip.id) from sediment_invention_patent sip where sip.staff_code=t.chief_engineer_code)INVENTION_PATENT_NUMBER,\n" +
                "       (select count(sai.id) from sediment_award_information sai where sai.staff_code=t.chief_engineer_code)AWARD_NUMBER,\n" +
                "       t.states,\n" +
                "       LISTAGG(t1.expert_name, '\n') WITHIN GROUP(ORDER BY t1.expert_name) expert_name_list,\n" +
                "       LISTAGG(t1.selected_expert_id, ',') WITHIN GROUP(ORDER BY t1.selected_expert_id) expert_id_list, \n" +
                "       to_char(t.create_time,'yyyy-mm-dd')as create_time, \n" +
                "       to_char(t.change_time,'yyyy-mm-dd')as change_time, \n" +
                "       t.process_id \n" +
                "  from Chief_Engineer_Details t\n" +
                "  left join RESEARCH_DEUNIT rd\n" +
                "    on t.unit_id = rd.id_\n" +
                "  left join (select pse.process_id,\n" +
                "                    pse.selected_expert_id,\n" +
                "                    pse.num_order,\n" +
                "                    se.expert_name\n" +
                "               from PROCESS_SELECTED_EXPERT pse, SELECTED_EXPERT se\n" +
                "              where pse.selected_expert_id = se.id_\n" +
                "              order by pse.num_order) t1\n" +
                "    on t.process_id = t1.process_id\n" +
                " group by t.id,\n" +
                "          t.chief_engineer_name,\n" +
                "          t.chief_engineer_code,\n" +
                "          rd.unit_name,\n" +
                "          rd.ID_,\n" +
                "          t.gender,\n" +
                "          t.political_status,\n" +
                "          t.date_of_birth,\n" +
                "          t.educational_background,\n" +
                "          t.technical_title,\n" +
                "          t.professional_field,\n" +
                "          t.PROJECT_NUMBER,\n" +
                "          t.INVENTION_PATENT_NUMBER,\n" +
                "          t.AWARD_NUMBER,\n" +
                "          t.states, \n" +
                "          t.create_time, \n" +
                "          t.change_time, \n" +
                "          t.process_id \n" +
                " order by t.id)t2 where 1=1 ");
        if (StringUtils.isNotBlank(politicalStatus)) {
            sql.append("and t2.political_status = '" + politicalStatus + "' ");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append("and t2.chief_engineer_name like '%" + staffName + "%' ");
        }
        if (StringUtils.isNotBlank(xueLi)) {
            sql.append("and t2.educational_background = '" + xueLi + "' ");
        }
        if (StringUtils.isNotBlank(gender)) {
            sql.append("and t2.gender = '" + gender + "' ");
        }
        if (StringUtils.isNotBlank(technicalTitle)) {
            sql.append("and t2.technical_title = '" + technicalTitle + "' ");
        }
        if (StringUtils.isNotBlank(professionalField)) {
            sql.append("and t2.professional_field = '" + professionalField + "' ");
        }
        if (StringUtils.isNotBlank(unit)) {
            sql.append("and t2.unit_id = '" + unit + "' ");
        }
        if (StringUtils.isNotBlank(selectedExperts)) {
            String[] split = selectedExperts.split(",");
            sql.append(" and  ( \n");
            for (int i = 0; i < split.length; i++) {
                sql.append("  t2.expert_name_list  like    '%" + split[i]).append("%'");
                if (i < split.length - 1) {
                    sql.append(" or  \n");
                }
            }
            sql.append(" )  \n");
        }
        //入库时间
        //如果入库intoTime和intoTimeEnd只有一个参数存在 则查询该天的数据否则查询范围
        if(StringUtils.isNotBlank(intoTime) && StringUtils.isBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  = '" + intoTime + "' ");
        }
        if(StringUtils.isBlank(intoTime) && StringUtils.isNotBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  = '" + intoTimeEnd + "' ");
        }

        if(StringUtils.isNotBlank(intoTime) && StringUtils.isNotBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  >= '" + intoTime + "' ");
            sql.append("and t2.CREATE_TIME  <= '" + intoTimeEnd + "' ");
        }

        //变更时间
        //如果变更changeTime和changeTimeEnd只有一个参数存在 则查询该天的数据否则查询范围
        if(StringUtils.isNotBlank(changeTime) && StringUtils.isBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  = '" + changeTime + "' ");
        }
        if(StringUtils.isBlank(changeTime) && StringUtils.isNotBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  = '" + changeTimeEnd + "' ");
        }

        if(StringUtils.isNotBlank(changeTime) && StringUtils.isNotBlank(changeTimeEnd) ){
            sql.append("and t2.CHANGE_TIME  >= '" + changeTime + "' ");
            sql.append("and t2.CHANGE_TIME  <= '" + changeTimeEnd + "' ");
        }
        sql.append(" order by DECODE(t2.process_id, NULL, 1, 0), t2.process_id,t2.chief_engineer_name  ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(" 总工明细导出： "+sql);
        return query.list();
    }

    public List<Map<Object, Object>> initialSendEmail() {
        StringBuilder sql = new StringBuilder();
        sql.append(" select distinct t.id,t.chief_engineer_code from chief_engineer_details t where t.send_email='1' ");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }
    /**
     * 查询所有没有在途单的总共
     */
    public List<String> getZgk() {
        String sql= "SELECT DISTINCT mm.STAFFACCOUNT\n" +
                "FROM messageMaintenance mm\n" +
                "INNER JOIN process_info pi ON pi.id_ = mm.item_\n" +
                "LEFT JOIN RESEARCH_DEUNIT rd ON rd.id_ = mm.researchanddeunit\n" +
                "WHERE pi.status_ != 8 \n" +
                "  AND pi.key_ IS NOT NULL\n" +
                "  AND pi.task_name_ IS NULL  -- '正常关闭'的状态在原SQL中对应的是task_name_为NULL\n" +
                "  AND mm.STAFFACCOUNT NOT IN (\n" +
                "    -- 排除那些还有其他状态流程的STAFFACCOUNT\n" +
                "    SELECT DISTINCT mm2.STAFFACCOUNT\n" +
                "    FROM messageMaintenance mm2\n" +
                "    INNER JOIN process_info pi2 ON pi2.id_ = mm2.item_\n" +
                "    WHERE pi2.status_ != 8 \n" +
                "      AND pi2.key_ IS NOT NULL\n" +
                "      AND pi2.task_name_ IS NOT NULL  -- 存在非正常关闭的流程\n" +
                "  )\n" +
                "  AND mm.STAFFACCOUNT IS NOT NULL";
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql);
        return query.list();

    }

    /**
     * 查询所有创新项目
     */
    public List<Map<Object, Object>> getInnovateProjectInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append(" select info.process_id,\n" +
                "       to_char(t.create_, 'yyyy-mm-dd hh24:mi:ss') create_,\n" +
                "       info.PROJECTNAME,\n" +
                "       info.KEY_,\n" +
                "       info.BUDGETCODING,\n" +
                "       info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "       (SELECT rd.id_ FROM s_organization so,RESEARCH_DEUNIT rd WHERE so.id_ = info.researchanddeunit and so.org_name=rd.unit_name and rd.states='生效' AND ROWNUM = 1) RESEARCHUNIT,--研发单位\n" +
                "       info.formtemplate_ FORMTEMPLATE_,\n" +
                "       info.INSERTRESERVE,\n" +
                "       to_char(info.PROJECT_APPROVAL_DATE, 'yyyy-mm-dd') PROJECT_APPROVAL_DATE, --项目立项实际完成时间\n" +
                "       to_char(info.PROJECT_SET_END_DATE, 'yyyy-mm-dd') PROJECT_SET_END_DATE,--项目立项计划完成时间\n" +
                "       to_char(info.PROJECT_END_DATE, 'yyyy-mm-dd') xmjx_plan_date, --项目结项计划完成时间\n" +
                "       xmjx.antual_end_date xmjx_antual_end_date, --项目结项实际完成时间\n" +
                "       info.PROJECT_TYPE, --项目类型\n" +
                "       info.COOPERATION_NUMBER,\n" +
                "       info.VESTING_BUSINESS, --项目归属业务\n" +
                "       info.PROFESSION,--专业领域\n" +
                "       case\n" +
                "         when inno.budgetLeader is null then\n" +
                "          t.creator_\n" +
                "         else\n" +
                "          inno.budgetLeader\n" +
                "       end projectManager --项目负责人姓名\n" +
                "  from process_info            t,\n" +
                "       INNOVATIVBUDGET_INFO    info,\n" +
                "       innovativeProjectNew inno,\n" +
                "       (select psm.cx_process_id,\n" +
                "               case\n" +
                "                 when psm.IS_IT_COMPLETED is null then\n" +
                "                  '否'\n" +
                "                 else\n" +
                "                  psm.IS_IT_COMPLETED\n" +
                "               end IS_IT_COMPLETED,\n" +
                "               to_char(psm.PLAN_DATE, 'yyyy-mm-dd') PLAN_DATE,\n" +
                "               to_char(psm.ANTUAL_END_DATE, 'yyyy-mm-dd') ANTUAL_END_DATE, to_char(ttt.end_, 'yyyy-mm-dd') END_TIME,\n" +
                "               psm.PROGRESS_SITUATION\n" +
                "          from PROJECT_SCHEDULE_MANAGE psm ,process_info ttt\n" +
                "         where psm.flow_type = '项目结项进度填报任务流程'\n" +
                "           and (psm.forced_shutdown is null or (psm.forced_shutdown ='0' )) and psm.process_id(+)=ttt.id_) xmjx\n" +
                " where t.id_ = info.process_id\n" +
                " and t.id_ = inno.item_(+)\n" +
                "   and t.pd_name_ = '创新项目'\n" +
                "   and t.status_  = 5 \n" +
                "   and t.id_ = xmjx.cx_process_id(+) \n");
        //t.id_ ==process_id_

        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
    /**
     * 查询总工关联的项目
     *
     */
    public List<Map<Object, Object>> getZgkProjectInfo(Long processId) {
        StringBuilder sb = new StringBuilder();
        sb.append("SELECT zpi.ID,\n" +
                "       zpi.PROCESS_ID,\n" +
                "       zpi.PROJECT_NAME,\n" +
                "       zpi.COMPANY_PROJECT,\n" +
                "       zpi.RESEARCH_UNIT_ID,\n" +
                "       to_char(zpi.PROJECT_PLAN_DATE, 'yyyy-mm-dd') PROJECT_PLAN_DATE,\n" +
                "       to_char(zpi.PROJECT_COMPLETE_DATE, 'yyyy-mm-dd') PROJECT_COMPLETE_DATE,\n" +
                "       to_char(zpi.CONCLUSION_PLAN_DATE, 'yyyy-mm-dd') CONCLUSION_PLAN_DATE,\n" +
                "       to_char(zpi.CONCLUSION_COMPLETE_DATE, 'yyyy-mm-dd') CONCLUSION_COMPLETE_DATE,\n" +
                "       zpi.PROJECT_LEADER,\n" +
                "       zpi.SUB_PROJECT_LEADER,\n" +
                "       zpi.KEY_AREAS,\n" +
                "       zpi.PROJECT_TYPE,\n" +
                "       zpi.PROJECT_BUSINESS,\n" +
                "       zpi.FILE_LINK_ID,\n" +
                "       zpi.SORT_ORDER,\n" +
                "       zpi.PROJECT_KEY\n" +
                "  FROM ZGK_PROJECT_INFORMATION zpi\n" +
                " WHERE  zpi.PROCESS_ID = ?");

        Query query = this.getSession().createSQLQuery(sb.toString())
                .setLong(0, processId)
                .setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }


}
