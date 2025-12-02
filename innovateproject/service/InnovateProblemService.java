package com.ultra.uflow.extend.innovatev4.innovateproject.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateProblemDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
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
 * 2022年 05 月 21日   22:33         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InnovateProblemService extends BaseService<InnovateProblem> {
    @Autowired
    private InnovateProblemDao innovateProblemDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;

    @Override
    protected BaseDao<InnovateProblem> getDao() {
        return innovateProblemDao;
    }


    public Object getInnovateProblemJsons(Long processId) {
        List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public List<InnovateProblem> getInnovateProblem(Long processId) {
        return innovateProblemDao.getDataByProcessId(processId);

    }

    public void addInnovateProblemTable(Long processId,  String value) {
        boolean datas = StringUtils.contains(value, "datas");
        boolean flag=false;
        if (datas) {
            Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
            if (valueMap != null && !valueMap.isEmpty()) {
                List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                if (valueList != null && !valueList.isEmpty()) {
                    //重新发起的时候删除之前添加的记录
                    innovateProblemDao.deleteOldData(processId);
                    if (valueList.get(0)!=null){
                        for (Map<String, Object> values : valueList) {
                            InnovateProblem innovateProblem = new InnovateProblem();
                            Object staffCode = values.get("staffCode");
                            Object problemName= values.get("problemName");

                            if (!"".equals(problemName)){
                                innovateProblem.setProblemName(problemName.toString());
                                flag=true;
                            }
                            if (!"".equals(staffCode)){
                                innovateProblem.setStaffAccount(staffCode.toString());
                                Staff staff = userCenterService.getStaff(staffCode.toString());
                                if (staff!=null){
                                    innovateProblem.setStaffName(staff.getName());
                                }
                                flag=true;
                            }
                            innovateProblem.setProcessId(processId);
                            if (flag){
                                innovateProblemDao.save(innovateProblem);
                            }

                        }
                    }else {
                        innovateProblemDao.deleteOldData(processId);
                    }

                }
            }
        }

    }

    /**
     * @param account
     * @return
     */
    public HashMap<String,Object> getStaffByAccount(String account) {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        if (StringUtils.isBlank(account)) {
            return hashMap;
        }
        Staff staff = userCenterService.getStaff(account);
        hashMap.put("name",staff.getName());
        hashMap.put("code",staff.getCode());
        hashMap.put("province",staff.getProvince());
        hashMap.put("userOrgs",staff.getUserOrgs());
        hashMap.put("mobilePhone",staff.getMobilePhone());
        hashMap.put("email",staff.getEmail());
        return hashMap;
    }

}
