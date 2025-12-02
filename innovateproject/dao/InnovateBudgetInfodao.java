package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.extend.innovate.utils.DaoUtil;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateChildInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.transform.Transformers;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 类名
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
 * 2022年 06 月 02日   16:05         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Repository
public class InnovateBudgetInfodao extends HibernateBaseDao<InnovativeInfo> {
    /**
     * 由processId获取业务信息
     *
     * @param processId
     * @return
     */
    @SuppressWarnings("unchecked")
    public InnovativeInfo findMainInfoByProcessId(Long processId) {
        String hql = "from InnovativeInfo s where s.processId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovativeInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 预算创新查询
     *
     * @param params   查询参数
     * @param pageNo   当前页数
     * @param pageSize 每页大小
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<Object, Object>> InnovateBudgetRearch(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String researchNumber = params.get("processKey");//预算项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
        String major = params.get("major");//专业
        String activityType = params.get("activityType");//研发活动类型
        String activityCostType = params.get("costType");//研发项目支出类型
        String projectStatus = params.get("status");//项目状态
        String taskName = params.get("taskName");//当前任务
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String projectForm = params.get("form");//研发项目形式
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select ID_,\n" +
                "\tPROCESS_ID,\n" +
                "\tFORMTEMPLATE_,\n" +
                "\tSELFIF,\n" +
                "\tCXPROJECTMANAGER,\n" +
                "\tINITIATORDEPART,\n" +
                "\tFILTERTEL,\n" +
                "\tFILTEREMAIL,\n" +
                "\tIFCOMEFINANCE,\n" +
                "\tPROJECTNAME,\n" +
                "\tPROJECTNAMEBUDGET,\n" +
                "\tBUDGETCODING,\n" +
                "\tRESEARCHANDDEUNIT,\n" +
                "\tINSERTRESERVE,\n" +
                "\tPROJECTCONDITION,\n" +
                "\tTECHNOLOGICALINNOVATION,\n" +
                "\tEXPECTEDRESULTS,\n" +
                "\tPROFESSIONALLINE,\n" +
                "\tPROFESSION,\n" +
                "\tACTIVITYTYPE,\n" +
                "\tPROJECTFORM,\n" +
                "\tPLANSTARTTIME,\n" +
                "\tPLANENDTIME,\n" +
                "\tCOSTBUDGET,\n" +
                "\tEXPENDTYPE,\n" +
                "\t FIELDSUMBUDGET FIELDSUMBUDGET,\n" +
                "\tPROJECTMANAGER,\n" +
                "\tREMARK,\n" +
                "\tHQKJMAN,\n" +
                "\tHQJKTIME,\n" +
                "\tDEALTYPE,\n" +
                "\tHQJKIDEA,\n" +
                "\tAPPOVER,\n" +
                "\tAPPROVERTIME,\n" +
                "\tISPASS,\n" +
                "\tAPPROVEROPINION,\n" +
                "\tAFFIRMIDEA,\n" +
                "\tOVERMAN,\n" +
                "\tOVERTIME,\n" +
                "\tREMARKTEXT,\n" +
                "\tCITY,\n" +
                "\tPROVINCE,\n" +
                "\tCURRENT_LINK,\n" +
                "\tCURRENT_TASK,\n" +
                "\tCURRENT_HANDLER,\n" +
                "\tCREATOR,\n" +
                "\tCREAT_NAME,\n" +
                "\tCREATE_DATE,\n" +
                "\tEND_DATE,\n" +
                "\tKEY_,\n" +
                "\tTOTAL_INVEST,\n" +
                "\tCURRENT_INVEST,\n" +
                "\tLABOR_COST,\n" +
                "\tDIRECT_INPUT_COST,\n" +
                "\tDEVELOPMENT_COST,\n" +
                "\tOTHER_COST,\n" +
                "\tUSED_INVEST,\n" +
                "\tREMAININVEST,\n" +
                "\tREQUEST_ID from  INNOVATIVBUDGET_INFO ");
        sql.append("where is_new is   null ");
        //sql.append("where is_new is not  null ");
        if (StringUtils.isNotBlank(researchName)) {
            sql.append("and PROJECTNAME like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append("and KEY_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append("and BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append("and PROVINCE = ? ");
            paramList.add(province);
        }
        if (StringUtils.isNotBlank(city)) {
            sql.append("and CITY = ? ");
            paramList.add(city);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append("and PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append("and PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append("and ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append("and EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(projectStatus)) {
            sql.append("and PROJECT_STATUS = ?");
            paramList.add(projectStatus);
        }
        if (StringUtils.isNotBlank(taskName)) {
            sql.append("and CURRENT_TASK like ?");
            taskName = "%" + taskName + "%";
            paramList.add(taskName);
        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append("and PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append("AND CREATE_DATE >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append("AND CREATE_DATE <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append(" order by CREATE_DATE desc ");
        logger.info("创新项目" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(DaoUtil.getPagingSql(sql.toString(), pageNo, pageSize));
        DaoUtil.sqlParamIncoming(paramList, sqlQuery);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }

    /**
     * 预算创新查询 (新)
     *
     * @param params   查询参数
     * @param pageNo   当前页数
     * @param pageSize 每页大小
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> InnovateBudgetRearchNew(Map<String, String> params, int pageNo, int pageSize) {
        pageNo = pageNo == 0 ? 1 : pageNo;
        pageSize = pageSize == 0 ? 10 : pageSize;
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String researchNumber = params.get("processKey");//预算项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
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
        sql.append("select * from (SELECT t.id_ PROCESS_ID,\n" +
                "\tinfo.BUDGETCODING BUDGETCODING,\n" +
                "\tt.KEY_ KEY_,\n" +
                "\tt.title_ PROJECTNAME,\n" +
                "\tinfo.PROVINCE PROVINCE,\n" +
                "\tinfo.PROFESSION PROFESSION,\n" +
                "  info.CREAT_NAME\tCREAT_NAME,\n" +
                "\tto_char(t.CREATE_, 'yyyy-MM-dd hh24:mi') CREATE_DATE,\n" +
                "\t(select STAFF_name from s_staff where staff_code=t.TASK_ACTOR_) CURRENT_HANDLER,\n" +
                "\tt.TASK_NAME_ CURRENT_TASK,\n" +
                "  info.TOTAL_INVEST FIELDSUMBUDGET,\n" +
                "  info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                " info.formtemplate_  FORMTEMPLATE_, \n" +
                " t.CREATE_ \n" +
                " FROM \n" +
                "\tINNOVATIVBUDGET_INFO info\n" +
                "\tRIGHT JOIN process_info t ON info.PROCESS_ID = t.id_ \n" +
                " LEFT join s_staff s on t.creator_ = s.staff_code  \n" +
                "WHERE\n" +
                "\tis_new IS NOT NULL  ");
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and t.creator_ = ? ");
            paramList.add(loginAccount);
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = ? ");
            paramList.add(loginProvince);
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = ? ");
            paramList.add(loginDeptId);
        }
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and t.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and t.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append(" and info.BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append(" and info.PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append(" and info.ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append(" and info.EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(taskName)) {
            if ("正常关闭".equals(taskName)) {
                sql.append(" and t.status_  = 5");
            } else if ("科技创新部主管审批".equals(taskName)) {
                taskName = "'科技创新部主管审批','技术部主管审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总监审批".equals(taskName)) {
                taskName = "'科技创新部总监审批','技术部总监审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总经理审批".equals(taskName)) {
                taskName = "'科技创新部总经理审批','技术部总经理审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else {
                sql.append(" and t.TASK_NAME_  = ?");
                paramList.add(taskName);
            }

        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append(" and info.PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND t.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND t.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append("\nunion \n" +
                "SELECT t.id_ PROCESS_ID,\n" +
                "\tinfo.BUDGETCODING BUDGETCODING,\n" +
                "\tt.KEY_ KEY_,\n" +
                "\tt.title_ PROJECTNAME,\n" +
                "\tinfo.PROVINCE PROVINCE,\n" +
                "\tinfo.PROFESSION PROFESSION,\n" +
                "  info.CREAT_NAME\tCREAT_NAME,\n" +
                "\tto_char(t.CREATE_, 'yyyy-MM-dd hh24:mi') CREATE_DATE,\n" +
                "\t(select STAFF_name from s_staff where staff_code=t.TASK_ACTOR_) CURRENT_HANDLER,\n" +
                "\tt.TASK_NAME_ CURRENT_TASK,\n" +
                "  info.TOTAL_INVEST FIELDSUMBUDGET,\n" +
                "  info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                " info.formtemplate_  FORMTEMPLATE_, \n" +
                " t.CREATE_ \n" +
                " FROM \n" +
                "\tINNOVATIVBUDGET_INFO info\n" +
                "\tRIGHT JOIN process_info t ON info.PROCESS_ID = t.id_ \n" +
                " INNER join INNOVATE_STUDY_PERSON isp on info.PROCESS_ID = isp.process_id and isp.staff_account = '"+currentAccount+"' \n" +
                "WHERE\n" +
                "\tis_new IS NOT NULL  ");
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and t.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and t.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append(" and info.BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append(" and info.PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append(" and info.ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append(" and info.EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(taskName)) {
            if ("正常关闭".equals(taskName)) {
                sql.append(" and t.status_  = 5");
            } else if ("科技创新部主管审批".equals(taskName)) {
                taskName = "'科技创新部主管审批','技术部主管审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总监审批".equals(taskName)) {
                taskName = "'科技创新部总监审批','技术部总监审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总经理审批".equals(taskName)) {
                taskName = "'科技创新部总经理审批','技术部总经理审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else {
                sql.append(" and t.TASK_NAME_  = ?");
                paramList.add(taskName);
            }

        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append(" and info.PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND t.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND t.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append(") order by CREATE_ desc ");
        logger.info("创新项目" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(DaoUtil.getPagingSql(sql.toString(), pageNo, pageSize));
        DaoUtil.sqlParamIncoming(paramList, sqlQuery);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        return sqlQuery.list();
    }

    /**
     * * 预算创新查询总数
     *
     * @param params 查询参数
     * @return
     */
    @SuppressWarnings("unchecked")
    public int InnovateBudgetCount(Map<String, String> params) {
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String researchNumber = params.get("processKey");//预算编码
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
        String major = params.get("major");//专业
        String activityType = params.get("activityType");//研发活动类型
        String activityCostType = params.get("costType");//研发项目支出类型
        String projectStatus = params.get("status");//项目状态
        String taskName = params.get("taskName");//当前任务
        String createTime = params.get("createStart");//查询开始日期
        String createEnd = params.get("createEnd");//查询结束日期
        String projectForm = params.get("form");//研发项目形式
        LinkedList<Object> paramList = new LinkedList<Object>();//参数集合
        StringBuffer sql = new StringBuffer();
        sql.append("select count(*) from (");
        sql.append("select * from  INNOVATIVBUDGET_INFO ");
        sql.append("where  is_new is  null ");
        //sql.append("where  is_new is not  null ");
        if (StringUtils.isNotBlank(researchName)) {
            sql.append("and PROJECTNAME like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append("and KEY_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append("and BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append("and PROVINCE = ? ");
            paramList.add(province);
        }
        if (StringUtils.isNotBlank(city)) {
            sql.append("and CITY = ? ");
            paramList.add(city);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append("and PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append("and PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append("and ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append("and EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(projectStatus)) {
            sql.append("and PROJECT_STATUS = ?");
            paramList.add(projectStatus);
        }
        if (StringUtils.isNotBlank(taskName)) {
            sql.append("and CURRENT_TASK like ?");
            taskName = "%" + taskName + "%";
            paramList.add(taskName);
        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append("and PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append("AND CREATE_DATE >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append("AND CREATE_DATE <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append(")");
        logger.info("创新项目总数" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        DaoUtil.sqlParamIncoming(paramList, sqlQuery);
        return Integer.valueOf(sqlQuery.uniqueResult().toString());
    }

    /**
     * * 预算创新查询总数(新)
     *
     * @param params 查询参数
     * @return
     */
    @SuppressWarnings("unchecked")
    public int InnovateBudgetCountNew(Map<String, String> params) {
        String researchName = params.get("projectName");//研发项目名称
        String key = params.get("key");//研发项目编号
        String researchNumber = params.get("processKey");//研发项目编号
        String province = params.get("province");//省份
        String city = params.get("city");//地市
        String professionLine = params.get("professionLine");//专业条线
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
        sql.append("select count(*) from (");
        sql.append("SELECT t.id_ PROCESS_ID,\n" +
                "\tinfo.BUDGETCODING BUDGETCODING,\n" +
                "\tt.KEY_ KEY_,\n" +
                "\tt.title_ PROJECTNAME,\n" +
                "\tinfo.PROVINCE PROVINCE,\n" +
                "\tinfo.PROFESSION PROFESSION,\n" +
                "  info.CREAT_NAME\tCREAT_NAME,\n" +
                "\tt.CREATE_ CREATE_DATE,\n" +
                "\t(select STAFF_name from s_staff where staff_code=t.TASK_ACTOR_) CURRENT_HANDLER,\n" +
                "\tt.TASK_NAME_ CURRENT_TASK,\n" +
                "  info.FIELDSUMBUDGET FIELDSUMBUDGET,\n" +
                "  info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "  info.formtemplate_  FORMTEMPLATE_ " +
                "FROM\n" +
                "\tINNOVATIVBUDGET_INFO info\n" +
                "\tRIGHT JOIN process_info t ON info.PROCESS_ID = t.id_ \n" +
                " LEFT join s_staff s on t.creator_ = s.staff_code  \n" +
                "WHERE\n" +
                "\tis_new IS NOT NULL  ");
        if(StringUtils.isNotEmpty(loginAccount)){
            sql.append(" and t.creator_ = ? ");
            paramList.add(loginAccount);
        }
        if(StringUtils.isNotEmpty(loginProvince)){
            sql.append(" and s.province = ? ");
            paramList.add(loginProvince);
        }
        if(StringUtils.isNotEmpty(loginDeptId)){
            sql.append(" and s.dep_id = ? ");
            paramList.add(loginDeptId);
        }
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and t.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and t.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append(" and info.BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append(" and info.PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append(" and info.ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append(" and info.EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(taskName)) {
            if ("正常关闭".equals(taskName)) {
                sql.append(" and t.status_  = 5");
            } else if ("科技创新部主管审批".equals(taskName)) {
                taskName = "'科技创新部主管审批','技术部主管审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总监审批".equals(taskName)) {
                taskName = "'科技创新部总监审批','技术部总监审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总经理审批".equals(taskName)) {
                taskName = "'科技创新部总经理审批','技术部总经理审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else {
                sql.append(" and t.TASK_NAME_  = ?");
                paramList.add(taskName);
            }

        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append(" and info.PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND t.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND t.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append("\nunion \n" +
                "SELECT t.id_ PROCESS_ID,\n" +
                "\tinfo.BUDGETCODING BUDGETCODING,\n" +
                "\tt.KEY_ KEY_,\n" +
                "\tt.title_ PROJECTNAME,\n" +
                "\tinfo.PROVINCE PROVINCE,\n" +
                "\tinfo.PROFESSION PROFESSION,\n" +
                "  info.CREAT_NAME\tCREAT_NAME,\n" +
                "\tt.CREATE_ CREATE_DATE,\n" +
                "\t(select STAFF_name from s_staff where staff_code=t.TASK_ACTOR_) CURRENT_HANDLER,\n" +
                "\tt.TASK_NAME_ CURRENT_TASK,\n" +
                "  info.FIELDSUMBUDGET FIELDSUMBUDGET,\n" +
                "  info.researchanddeunit RESEARCHANDDEUNIT,\n" +
                "  info.formtemplate_  FORMTEMPLATE_ " +
                "FROM\n" +
                "\tINNOVATIVBUDGET_INFO info\n" +
                "\tRIGHT JOIN process_info t ON info.PROCESS_ID = t.id_ \n" +
                " INNER join INNOVATE_STUDY_PERSON isp on info.PROCESS_ID = isp.process_id and isp.staff_account = '"+currentAccount+"' \n" +
                "WHERE\n" +
                "\tis_new IS NOT NULL  ");
        if (StringUtils.isNotBlank(researchName)) {
            sql.append(" and t.title_ like ? ");
            researchName = "%" + researchName + "%";
            paramList.add(researchName);
        }
        if (StringUtils.isNotBlank(key)) {
            sql.append(" and t.key_ like ? ");
            key = "%" + key + "%";
            paramList.add(key);
        }
        if (StringUtils.isNotBlank(researchNumber)) {
            sql.append(" and info.BUDGETCODING like ? ");
            researchNumber = "%" + researchNumber + "%";
            paramList.add(researchNumber);
        }
        if (StringUtils.isNotBlank(province)) {
            sql.append(" and ");
            sql.append(province);
        }
        if (StringUtils.isNotBlank(major)) {
            sql.append(" and info.PROFESSION = ?");
            paramList.add(major);
        }
        if (StringUtils.isNotBlank(professionLine)) {
            sql.append(" and info.PROFESSIONALLINE like ?");
            professionLine = "%" + professionLine + "%";
            paramList.add(professionLine);
        }
        if (StringUtils.isNotBlank(activityType)) {
            sql.append(" and info.ACTIVITYTYPE = ?");
            paramList.add(activityType);
        }
        if (StringUtils.isNotBlank(activityCostType)) {
            sql.append(" and info.EXPENDTYPE = ?");
            paramList.add(activityCostType);
        }
        if (StringUtils.isNotBlank(taskName)) {
            if ("正常关闭".equals(taskName)) {
                sql.append(" and t.status_  = 5");
            } else if ("科技创新部主管审批".equals(taskName)) {
                taskName = "'科技创新部主管审批','技术部主管审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总监审批".equals(taskName)) {
                taskName = "'科技创新部总监审批','技术部总监审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else if ("科技创新部总经理审批".equals(taskName)) {
                taskName = "'科技创新部总经理审批','技术部总经理审批'";
                sql.append(" and t.TASK_NAME_  in  (");
                sql.append(taskName);
                sql.append(")");
            } else {
                sql.append(" and t.TASK_NAME_  = ?");
                paramList.add(taskName);
            }

        }
        if (StringUtils.isNotBlank(projectForm)) {
            sql.append(" and info.PROJECTFORM = ?");
            paramList.add(projectForm);
        }
        if (StringUtils.isNotBlank(createTime)) {
            sql.append(" AND t.CREATE_ >= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createTime);
        }
        if (StringUtils.isNotBlank(createEnd)) {
            sql.append(" AND t.CREATE_ <= TO_DATE(?, 'yyyy-mm-dd hh24:mi:ss') ");
            paramList.add(createEnd);
        }
        sql.append(")");
        logger.info("创新项目总数" + sql.toString());
        SQLQuery sqlQuery = getSession().createSQLQuery(sql.toString());
        DaoUtil.sqlParamIncoming(paramList, sqlQuery);
        return Integer.valueOf(sqlQuery.uniqueResult().toString());
    }

    /**
     * @author power
     * <p>
     * 获取数字字典list
     */
    @SuppressWarnings("unchecked")
    public List<String> getDomainValueList(String domainCode) {
        String sql = "SELECT SDV.DOMAIN_VALUE FROM S_DOMAIN SD, S_DOMAIN_VALUE SDV WHERE SD.DOMAIN_ID = SDV.DOMAIN_ID AND SD.DOMAIN_CODE = ?";
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, domainCode);
        return query.list();
    }

    /**
     * 获取日志
     */
    @SuppressWarnings("unchecked")
    public List<ProcessLog> findProcessesLogs(Long processId) {
        String sql = "select t from ProcessLog t where t.opt in (5,10,11,12,13,14,21,23,25,18,19,20,27,28,29,30,17,31,32) and t.processInfo.id=?  order  by  t.id  asc "; //update  add  17(追回)
        Query query = getSession().createQuery(sql);
        query.setParameter(0, processId);
        return query.list();
    }

    public List<Map<String, Object>> getData(Long processId) {
        StringBuffer hql = new StringBuffer();
        hql.append("SELECT ");
        hql.append(" tt.REQUEST_ID,");
        hql.append("tt.INSERTRESERVE,");
        hql.append("tt.BUDGETCODING,");
        hql.append("tt.PROJECTNAME,");
        hql.append(" tt.AFFIRMIDEA  CREATE_DATE,");
        hql.append("tt.PROFESSIONALLINE,");
        hql.append("tt.EXPENDTYPE,");
        hql.append("tt.RESEARCHANDDEUNIT,");
        hql.append("tt.key_,");
        hql.append(" nvl(tt.TOTAL_INVEST ,0) TOTAL_INVEST,");
        hql.append(" nvl(tt.FIELDSUMBUDGET ,0) FIELDSUMBUDGET,");
        hql.append(" nvl(tt.LABOR_COST ,0) LABOR_COST,");
        hql.append(" nvl(tt.DIRECT_INPUT_COST ,0) DIRECT_INPUT_COST,");
        hql.append(" nvl(tt.DEVELOPMENT_COST ,0)   DEVELOPMENT_COST,");
        hql.append(" nvl(tt.OTHER_COST ,0)  OTHER_COST,");
        hql.append("nvl(tt.USED_INVEST ,0) USED_INVEST,");
        hql.append("nvl(tt.REMAININVEST ,0)  REMAININVEST, tt.PROJECTCONDITION,");
        hql.append("to_char(case when tt.PROJECTFORM='自主+委托研发' then '04'\n" +
                "         when tt.PROJECTFORM='自主研发' then '01' \n" +
                "           when tt.PROJECTFORM='合作研发' then '02'  else '' end) PROJECTFORM");
        hql.append(" FROM ");
        hql.append(" INNOVATIVBUDGET_INFO tt ");
        hql.append("   left join  ");
        hql.append("   INNOVATIVBUDGET_CHILD_INFO ti   ");
        hql.append("  on tt.PROCESS_ID=ti.PRIMARY_PROCESSID  ");
        hql.append("   WHERE ti.PROCESS_ID=?");
        System.out.println(hql + "hql创新");
        SQLQuery sqlQuery = getSession().createSQLQuery(hql.toString());
        sqlQuery.setParameter(0, processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    public List<Map<String, Object>> getSendPmsDataNew(Long processId) {
        StringBuffer hql = new StringBuffer();
        hql.append("SELECT    \n" +
                "    tt.REQUEST_ID,  \n" +
                "    tt.INSERTRESERVE,  \n" +
                "    tt.BUDGETCODING,  \n" +
                "    tt.PROJECTNAME,  \n" +
                "    tt.AFFIRMIDEA,  -- 确保这是您想要的字段，否则可能需要替换  \n" +
                "    tt.AFFIRMIDEA CREATE_DATE, -- 确保这里添加了逗号  \n" +
                "    tt.PROFESSIONALLINE,  \n" +
                "    tt.EXPENDTYPE, "+
                "    CASE   \n" +
                "        WHEN tt.PROJECTFORM = '自主+委托研发' THEN '04'  \n" +
                "        WHEN tt.PROJECTFORM = '自主研发' THEN '01'   \n" +
                "        WHEN tt.PROJECTFORM = '合作研发' THEN '02'    \n" +
                "        ELSE ''   \n" +
                "    END AS PROJECTFORM,  \n" +
                "    CASE  \n" +
                "        WHEN REGEXP_LIKE(tt.RESEARCHANDDEUNIT, '^(-|\\\\+)?([0-9]+\\\\.)?[0-9]+$') THEN  \n" +
                "            tt.RESEARCHANDDEUNIT  \n" +
                "        ELSE  \n" +
                "            (SELECT ID_ FROM s_organization s WHERE s.ORG_NAME = tt.RESEARCHANDDEUNIT AND ROWNUM = 1)  \n" +
                "    END AS RESEARCHANDDEUNIT,  \n" +
                "    tt.key_,  \n" +
                "    NVL(tt.TOTAL_INVEST, 0) AS TOTAL_INVEST,  \n" +
                "    NVL(tt.FIELDSUMBUDGET, 0) AS FIELDSUMBUDGET,  \n" +
                "    NVL(tt.LABOR_COST, 0) AS LABOR_COST,  \n" +
                "    NVL(tt.DIRECT_INPUT_COST, 0) AS DIRECT_INPUT_COST,  \n" +
                "    NVL(tt.DEVELOPMENT_COST, 0) AS DEVELOPMENT_COST,  \n" +
                "    NVL(tt.OTHER_COST, 0) AS OTHER_COST,  \n" +
                "    NVL(tt.USED_INVEST, 0) AS USED_INVEST,  \n" +
                "    NVL(tt.REMAININVEST, 0) AS REMAININVEST,  \n" +
                "    tt.REMARK ,tt.PROJECTCONDITION ,\n" +
                "    NVL(tt.DIRECT_INPUT_COST_CAPITAL_ALL, 0) AS DIRECT_INPUT_COST_CAPITAL_ALL, \n" +
                "    NVL(tt.DIRECT_INPUT_COST_ALL, 0) AS DIRECT_INPUT_COST_ALL, \n" +
                "    NVL(tt.DEVELOPMENT_COST_ALL, 0) AS DEVELOPMENT_COST_ALL, \n" +
                "    NVL(tt.DEVELOPMENT_COST_CAPITAL_ALL, 0) AS DEVELOPMENT_COST_CAPITAL_ALL \n" +
                "FROM    \n" +
                "    INNOVATIVBUDGET_INFO tt  ");

        hql.append("   WHERE tt.PROCESS_ID=?");
        logger.info("查询新创新项目推送pms数据sql:" + hql);
        SQLQuery sqlQuery = getSession().createSQLQuery(hql.toString());
        sqlQuery.setParameter(0, processId);
        sqlQuery.setResultTransformer(Transformers.ALIAS_TO_ENTITY_MAP);
        List<Map<String, Object>> list = sqlQuery.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 通过主流程查询子流程
     *
     * @param processId
     * @return
     */
    @SuppressWarnings("unchecked")
    public List<InnovateChildInfo> findChildByProcess(Long processId) {
        String hql = " from InnovateChildInfo t where t.primaryProcessId = ? ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovateChildInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public List<InnovativeInfo> getInnovate(Long processId) {
        String hql = " from  InnovativeInfo where processId= ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<InnovativeInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public void deleteByProcessId(final Long processId) {
        final String hql = "delete from innovativeProject where item_=?";
        getHibernateTemplate().execute(new HibernateCallback() {
            @Override
            public Object doInHibernate(Session session) throws HibernateException, SQLException {
                session.createSQLQuery(hql).setLong(0, processId).executeUpdate();
                return null;
            }

        });
    }

    public void deleteByProcessIdNew(final Long processId) {
        final String hql = "delete from innovativeProjectNew where item_=?";
        getHibernateTemplate().execute(new HibernateCallback() {
            @Override
            public Object doInHibernate(Session session) throws HibernateException, SQLException {
                session.createSQLQuery(hql).setLong(0, processId).executeUpdate();
                return null;
            }

        });
    }

    /**
     * 查询地域编码
     *
     * @return
     */
    public List<String> getRegionalCodeByProvince(String province) {
        String sql = "SELECT tt.PROVINCE_NUMBER FROM INNOVATE_PROVINCE_DICT tt where tt.NAME_=? ";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, province);
        return query.list();
    }

    public List<String> getManCostCanShow(String processName) {
        String sql = "SELECT tt.USER_CODE FROM MAN_COST_USER tt  where tt.process_name_=?";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processName);
        return query.list();
    }

    /**
     * 通过递归方式查询当前编码以及子级编码
     * @param processName
     * @return
     */
    public List<String> queryChildOrgId(String processName) {
        String sql = "SELECT id_\n" +
                "  FROM s_organization T\n" +
                " START WITH id_ = ?\n" +
                "CONNECT BY PRIOR id_ = super_id";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processName);
        return query.list().isEmpty() ? null : query.list();
    }

    public List<InnovativeInfo> getInfoByBudgetCoding(String budgetCoding) {
        String hql = " from  InnovativeInfo where budgetcoding= ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, budgetCoding);
        List<InnovativeInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }

    /**
     * 通过key查询研发项目
     *
     * @param key
     * @return
     */
    public InnovativeInfo findInfoByKey(String key) {
        String hql = " from  InnovativeInfo where key= ?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, key);
        List<InnovativeInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 查询工作量的数据流程ID集合
     * @param processID
     * @return
     */
    public List<String> queryWorkLoadData(Long processID) {
        String sql = "select to_char(item_) PROCESSID from workload_report_form t where t.projectprocssid=?";
        System.out.println(sql);
        SQLQuery query = getSession().createSQLQuery(sql);
        query.setParameter(0, processID);
        return query.list();
    }
}

