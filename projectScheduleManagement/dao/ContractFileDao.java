package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.module.file.model.Attach;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:合同组件关联附件
 * </p>
 *
 * @author lsl
 */
@Repository
public class ContractFileDao extends HibernateBaseDao<ContractFile> {

    public List<ContractFile> getContractFileByContractId(Long contractId) {
        Query query = this.getSession().createQuery("from ContractFile t where t.states='1' and t.contractId=? order by t.createTime").setParameter(0, contractId);
        List<ContractFile> list = query.list();
        return list;
    }

    public Attach getAttachByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from Attach t where t.attachId=? ").setParameter(0, attachId);
        List<Attach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public ContractFile getContractFileByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from ContractFile t where t.attachId=? ").setParameter(0, attachId);
        List<ContractFile> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }
}
