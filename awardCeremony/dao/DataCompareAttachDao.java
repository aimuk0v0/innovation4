package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.module.file.model.Attach;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:数据对比组件表-附件管理表
 * </p>
 *
 * @author lsl
 */
@Repository
public class DataCompareAttachDao extends HibernateBaseDao<DataCompareAttach> {

    public List<DataCompareAttach> getFileByContractId(String fileName) {
        Query query = this.getSession().createQuery("from DataCompareAttach t where t.states_='1' and t.fileName_=? order by t.createTime_").setParameter(0, fileName);
        List<DataCompareAttach> list = query.list();
        return list;
    }

    public Attach getAttachByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from Attach t where t.attachId=? ").setParameter(0, attachId);
        List<Attach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public DataCompareAttach getFileByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from DataCompareAttach t where t.attachId_=? ").setParameter(0, attachId);
        List<DataCompareAttach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public DataCompareAttach getFileByAttachIdFileName(long attachId,String fileName) {
        Query query = this.getSession().createQuery("from DataCompareAttach t where t.attachId_=? and t.fileName_=? ").setParameter(0, attachId).setParameter(1, fileName);
        List<DataCompareAttach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }
}
