package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractInfo;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:合同组件表
 * </p>
 *
 * @author lsl
 */
@Repository
public class ContractInfoDao extends HibernateBaseDao<ContractInfo> {

    public List<ContractInfo> getContractInfoByProcessId(Long processId) {
        String hql = "from ContractInfo t where t.processId=? order by t.createTime ";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        List<ContractInfo> list = query.list();
        return list.isEmpty() ? null : list;
    }

    public ContractInfo findContractInfoByContractId(String contractId) {
        String hql = "from ContractInfo t where t.contractId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, contractId);
        List<ContractInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }

    public ContractInfo getContractInfo(Long processId,String contractId) {
        String hql = "from ContractInfo t where t.processId=? and t.contractId=?";
        Query query = getSession().createQuery(hql);
        query.setParameter(0, processId);
        query.setParameter(1, contractId);
        List<ContractInfo> list = query.list();
        return list.isEmpty() ? null : list.get(0);
    }
}
