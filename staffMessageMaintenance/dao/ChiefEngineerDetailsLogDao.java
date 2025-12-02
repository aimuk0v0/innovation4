package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetailsLog;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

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
public class ChiefEngineerDetailsLogDao extends HibernateBaseDao<ChiefEngineerDetailsLog> {

    public List<Map<Object, Object>> zgDetailsLogExportData(Map<String, String> params) {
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
        StringBuilder sql = new StringBuilder();
        sql.append(" select ced.id,\n" +
                "       ced.chief_engineer_name,\n" +
                "       ced.chief_engineer_code,\n" +
                "       ced.modification_time,\n" +
                "       ced.modify_name,\n" +
                "       ced.modify_code,\n" +
                "       ced.operation_record from chief_engineer_detailslog ced where ced.chief_engineer_code in (");
        sql.append(" select t2.chief_engineer_code from\n" +
                "(select t.id,\n" +
                "       t.chief_engineer_code,\n" +
                "       rd.ID_ unit_id,\n" +
                "       t.gender,\n" +
                "        to_char(t.create_time,'yyyy-mm-dd')as create_time,\n" +
                "       t.political_status,\n" +
                "       t.educational_background,\n" +
                "       t.technical_title,\n" +
                "       t.professional_field,\n" +
                "       LISTAGG(t1.expert_name, ',') WITHIN GROUP(ORDER BY t1.expert_name) expert_name_list,\n" +
                "       LISTAGG(t1.selected_expert_id, ',') WITHIN GROUP(ORDER BY t1.selected_expert_id) expert_id_list\n" +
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
                "          t.chief_engineer_code,\n" +
                "          rd.ID_,\n" +
                "          t.gender,\n" +
                "          t.create_time,\n" +
                "          t.political_status,\n" +
                "          t.educational_background,\n" +
                "          t.technical_title,\n" +
                "          t.professional_field\n" +
                " order by t.id)t2 where 1=1 ");
        if (StringUtils.isNotBlank(politicalStatus)) {
            sql.append("and t2.political_status = '" + politicalStatus + "' ");
        }
        if (StringUtils.isNotBlank(staffName)) {
            sql.append("and t2.chief_engineer_code = '" + staffName + "' ");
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
        if(StringUtils.isNotBlank(intoTime) && StringUtils.isNotBlank(intoTimeEnd) ){
            sql.append("and t2.CREATE_TIME  >= '" + intoTime + "' ");
            sql.append("and t2.CREATE_TIME  <= '" + intoTimeEnd + "' ");

        }
        sql.append(" )  \n");
        logger.info(" 总工明细操作记录导出的sql: " + sql);
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return query.list();
    }
}
