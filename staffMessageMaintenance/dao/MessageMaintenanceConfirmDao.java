package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import org.hibernate.Query;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.io.Serializable;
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
public class MessageMaintenanceConfirmDao extends HibernateBaseDao<Serializable> {

    /**
     * 查看是否有在途单，在途单的数量有多少
     * @param staffName
     * @return
     */
    public List<Map<Object, Object>> haveInTransitDocuments(String staffName) {
        StringBuilder sql = new StringBuilder();
        sql.append(" select pi.task_name_\n" +
                "  from process_info pi, messageMaintenance mm\n" +
                " where pi.id_ = mm.item_\n" +
                "   and pi.task_name_ is not null ");
        sql.append("and mm.staffAccount = '" + staffName + "' ");
        sql.append(" order by pi.create_ desc");
        Query query = this.getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(sql.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        logger.info(sql);
        return query.list();
    }

    //这个方法的sql，其实和新增研发项目的sql类似，只不过是通过processId来查询出具体的一条单子数据
    public List<Map<String, Object>> queryInnovateProjectByProcessId(Long processId) {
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
                "   and t.id_ = xmjx.cx_process_id(+) \n");
        sb.append(" and t.id_ = ?   \n");
        sb.append(" order by t.create_ desc");
        Query query = this.getSession().createSQLQuery(sb.toString()).setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        query.setParameter(0, processId);
        List<Map<String, Object>> list = query.list();
        return list;
    }
}
