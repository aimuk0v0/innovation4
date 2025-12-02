package com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.dao.ContractMessageDao;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ContractMessage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.integration.pasm.dao.OrganizationDao;
import com.ultra.uflow.integration.pasm.model.Organise4Sv;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
public class ContractMessageService extends BaseService<ContractMessage> {

    @Autowired
    private ContractMessageDao contractMessageDao;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private OrganizationDao organizationDao;
    @Override
    protected BaseDao<ContractMessage> getDao() {
        return contractMessageDao;
    }

    public Map<String, Object> queryContract(String pageNo,String pageSize,String test,String processId){
        String createUnit=null;
        if (StringUtils.isNotEmpty(processId)){
            ProjectScheduleManage psm = projectScheduleManagementService.findByProcessId(Long.valueOf(processId));
            if (psm!=null){
                InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(psm.getCxProcessId()));
                if (innovativeInfo!=null){
                    createUnit=innovativeInfo.getResearchanddeunit();
                }
            }

        }
        Map<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        String type=null;
        if (StringUtils.isNotBlank(createUnit)){
            Organise4Sv orgModel = organizationDao.getOrganise(createUnit);

            if (orgModel!=null) {
                //如果是总部,固定查询
                // 02100000	铁塔能源有限公司
                //03100000	铁塔智联技术有限公司
                //100001	总部
                //100000	中国铁塔
                if (orgModel.getDnName().contains("总部")){
                    //createUnit="'100001','02100000','03100000','100000'";
                    type="1";
                }
            }

        }
        List<Map<Object, Object>> returnResult = contractMessageDao.queryContract(Integer.parseInt(pageNo), Integer.parseInt(pageSize), test,createUnit,type);
        for (int i = 0; i < returnResult.size(); i++) {
            Map<String, Object> results = new HashMap<String, Object>();
            Map<Object, Object> map = returnResult.get(i);
            results.put("id", map.get("CONTRACT_ID"));
            results.put("name", map.get("CONTRACT_NAME"));
            result.add(results);
        }
        hashMap.put("list", result);
        return hashMap;
    }

    public ContractMessage findContractMessageByContractId(String contractId) {
        ContractMessage contractMessageByContractNumber = contractMessageDao.findContractMessageByContractId(contractId);
        return contractMessageByContractNumber;
    }

    public List<Map<Object, Object>> queryContractMessageByProcessId(Long processId) {
        List<Map<Object, Object>> list = contractMessageDao.queryContractMessageByProcessId(processId);
        return list;
    }
}
