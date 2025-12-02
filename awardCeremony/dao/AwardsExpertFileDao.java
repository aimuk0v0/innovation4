package com.ultra.uflow.extend.innovatev4.awardCeremony.dao;

import com.ultra.uflow.common.dao.HibernateBaseDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertFile;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractFile;
import com.ultra.uflow.module.file.model.Attach;
import org.hibernate.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Repository
public class AwardsExpertFileDao extends HibernateBaseDao<AwardsExpertFile> {

    public AwardsExpertFile getFileByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from AwardsExpertFile t where t.attachId=? ").setParameter(0, attachId);
        List<AwardsExpertFile> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }
    public List<AwardsExpertFile> getContractFileByContractId(Long awardExpertId) {
        Query query = this.getSession().createQuery("from AwardsExpertFile t where t.states='1' and t.expertId=? order by t.createTime").setParameter(0, awardExpertId);
        List<AwardsExpertFile> list = query.list();
        return list;
    }

    public Attach getAttachByAttachId(long attachId) {
        Query query = this.getSession().createQuery("from Attach t where t.attachId=? ").setParameter(0, attachId);
        List<Attach> list = query.list();
        return list.size() == 0 ? null : list.get(0);
    }

    public void deleteAwardFileByExpertId(String id) {
        this.getSession().createSQLQuery("delete from AWARDS_EXPERT_FILE where EXPERT_ID='" + id + "'").executeUpdate();
    }
}
