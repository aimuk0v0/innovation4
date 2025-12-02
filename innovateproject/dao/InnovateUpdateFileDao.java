package com.ultra.uflow.extend.innovatev4.innovateproject.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateUpdate;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovationUpdateFile;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.model.ProcessAttach;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description: 创新项目变更附件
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
public class InnovateUpdateFileDao extends HibernateBaseDao<InnovationUpdateFile> {


    public List<Attach> getAttach(long processInfo) {
        StringBuffer sql = new StringBuffer();
        boolean flag = false;
        sql.append(" from ProcessAttach t where t.processInfo=? ");
        sql.append(" and t.states='1'  order by t.attachId ");
        List<ProcessAttach> list = null;
        list = this.getHibernateTemplate().find(sql.toString(), processInfo);
        List<Attach> attachList = null;
        if (list != null && list.size() > 0) {
            attachList = new ArrayList<Attach>();
            for (int i = 0; i < list.size(); i++) {
                ProcessAttach processAttach = list.get(i);
                Attach attach = processAttach.getAttach();
                if (attach != null) {
                    attach.setRemark(processAttach.getTaskName());
                    attachList.add(attach);
                }

            }
        }
        return attachList;
    }

    public InnovationUpdateFile getInnovationUpdateFile(long attachId,long cxProcessId,long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.attachId=? ");
        sql.append(" and t.cxProcessId=? and (t.deleteStatus!='1' or t.deleteStatus is null) ");
        sql.append(" and t.processId=?  ");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), attachId,cxProcessId,processId);
        return attachList.size()>0 ?attachList.get(0):null;
    }

    public List<InnovationUpdateFile> getInnovationUpdateFileList(long cxProcessId,String status) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.cxProcessId=? ");
        sql.append(" and t.status=?   and (t.deleteStatus!='1' or t.deleteStatus is null)");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), cxProcessId,status);
        return attachList;
    }

    public Attach getAttachByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from Attach t where t.attachId=? ").setParameter(0, attachId);
        List<Attach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public InnovationUpdateFile getInnovationUpdateFile(long attachId,String type) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.attachId=?");
        if ("1".equals(type)){
            sql.append("and (t.deleteStatus!='1' or t.deleteStatus is null)");
        }
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), attachId);
        return attachList.size()>0 ?attachList.get(0):null;
    }


    public List<InnovationUpdateFile> getInnovationUpdateByCxPList(long cxProcessId,long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.cxProcessId=? ");
        sql.append(" and t.processId=?  ");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), cxProcessId,processId);
        return attachList;
    }

    public List<InnovationUpdateFile> getInnovationUpdateByProcessID(long cxProcessId,long processId,String status) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where  t.cxProcessId=? and t.processId=? ");
        sql.append(" and t.status=?   and (t.deleteStatus!='1' or t.deleteStatus is null)");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), cxProcessId,processId,status);
        return attachList;
    }

    public List<InnovationUpdateFile> getInnovationUpdateByProcessID(long cxProcessId,long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where  t.cxProcessId=? and t.processId=? ");
        sql.append(" and (t.deleteStatus!='1' or t.deleteStatus is null)");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), cxProcessId,processId);
        return attachList;
    }



    public ProcessAttach getFileTaskName(Long attachId) {
        String hql = "SELECT t FROM ProcessAttach t where t.attachId=? and states='1'";
        System.out.println(hql);
        Query query = getSession().createQuery(hql);
        query.setParameter(0, attachId);
        return query.list().size()>0 ?(ProcessAttach)query.list().get(0):null;
    }

    public List<InnovationUpdateFile> getIFileProcessId(long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.processId=? and (t.deleteStatus!='1' or t.deleteStatus is null) ");
        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(),processId);
        return attachList;
    }

    public InnovationUpdateFile getInnovationUpdateFileByProcessId(long attachId,long processId) {
        StringBuffer sql = new StringBuffer();
        sql.append(" from InnovationUpdateFile t where t.attachId=?");
        sql.append("  and t.processId=?");
        sql.append("and (t.deleteStatus!='1' or t.deleteStatus is null)");

        List<InnovationUpdateFile> attachList= this.getHibernateTemplate().find(sql.toString(), attachId,processId);
        return attachList.size()>0 ?attachList.get(0):null;
    }




}
