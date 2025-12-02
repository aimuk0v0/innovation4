package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.adobe.xfa.Obj;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev2.model.Expert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardsExpertDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpert;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.jbpm.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:评奖专家信息
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardsExpertService extends BaseService<AwardsExpert> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardsExpertDao awardsExpertDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Override
    protected BaseDao<AwardsExpert> getDao() {
        return awardsExpertDao;
    }

    /**
     * 查询专家数据
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     * @throws NotLoginException
     */
    public Page queryExpert(int pageNo, int pageSize, Map<String, String> params) throws NotLoginException {
        return awardsExpertDao.queryExpert(pageNo, pageSize, params);
    }

    /**
     * 添加专家
     * @param expert
     */
    public void updateExpert(AwardsExpert expert) {
        awardsExpertDao.saveOrUpdate(expert);
    }

    public HashMap<String, Object> expertCheck(String id,String expertName,String role,String  year,String type,String domain){
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("message","保存成功!");
        hashMap.put("code","200");
        if ("组长".equals(role)){
            List<AwardsExpert> awardsExpert = awardsExpertDao.getAwardsExpert("", role, year, type, domain,id);
            if (awardsExpert.size()>0){
                hashMap.put("message","组长角色仅能保存一位,请确认!!");
                hashMap.put("code","500");
            }
        }
        List<AwardsExpert> awardsExpert = awardsExpertDao.getAwardsExpert(expertName, role, year, type, domain,id);
        if (awardsExpert.size()>0){
            hashMap.put("message","专家信息已经存在,请确认!!");
            hashMap.put("code","500");
        }
        return hashMap;
    }

    public long getNewId() {
        long newId = awardsExpertDao.getNewId();

        return newId+1;
    }


    public Map<String, Object> getExpertInfo(Long id) {
        return awardsExpertDao.getExpertInfo(Long.valueOf(id));

    }

    public AwardsExpert getExpertListById(String id) {
        return awardsExpertDao.getExpertListById(id);
    }

}
