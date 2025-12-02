package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskDeclaraInfoDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardsExpertExtCertDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.model.FormalCollectTable;
import com.ultra.uflow.extend.innovatev4.awardCeremony.formalExamination.service.FormalCollectService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskDeclaraInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTemplateAttach;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardsExpertExtCert;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.model.ExpertGroupAssign;
import com.ultra.uflow.extend.innovatev4.awardCeremony.preliminaryAward.service.ExpertGroupAssignService;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.hibernate.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * Description:任务申报
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AwardTaskDeclaraInfoService extends BaseService<AwardTaskDeclaraInfo> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardTaskDeclaraInfoDao awardTaskDeclaraInfoDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private FormalCollectService formalCollectService;
    @Autowired
    private ExpertGroupAssignService expertGroupAssignService;
    @Override
    protected BaseDao<AwardTaskDeclaraInfo> getDao() {
        return awardTaskDeclaraInfoDao;
    }


    public List<HashMap<String,Object>> getExpertExtCertList() {
        ArrayList<HashMap<String, Object>> list= new ArrayList<HashMap<String, Object>>();

        List<AwardTaskDeclaraInfo> expertExtCertList = awardTaskDeclaraInfoDao.getExpertExtCertList();
        if (expertExtCertList.size()>0){
            for (AwardTaskDeclaraInfo awardTaskDeclaraInfo : expertExtCertList) {
                HashMap<String, Object> hashMap = new HashMap<String, Object>();
                hashMap.put("id",awardTaskDeclaraInfo.getProcessId());
                hashMap.put("name",awardTaskDeclaraInfo.getProcessTitle()+"年-评奖任务申报-"+awardTaskDeclaraInfo.getProcessName());
                list.add(hashMap);
            }
        }
        return list;
    }

    /**
     * 查询整个流程的状态,后续更加新增流程进行添加
     * @param processId
     * @return
     */
    public HashMap<String,Object> queryAwardStatus(String processId) {

        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if (processInfo.getTaskId()==-1){
            //审批结束
            hashMap.put("awardStatus","1");
        }else{
            //正在审批
            hashMap.put("awardStatus","0");
        }
        //形式审查
        List<FormalCollectTable> tableAll = formalCollectService.getTableByAwardProcessId(Long.valueOf(processInfo.getId().toString()));
        if (tableAll.size()>0){
            Long aLong = tableAll.get(0).getpProcessId();
            ProcessInfo processInfoXSSC = processService.get(Long.valueOf(aLong));
            if (processInfoXSSC.getTaskId()==-1){
                //审批结束
                hashMap.put("awardStatusSC","1");
            }else{
                //正在审批
                hashMap.put("awardStatusSC","0");
            }
        }else {
            //没有发起形式审查流程
            hashMap.put("awardStatusSC","2");
        }
        //初评
        List<ExpertGroupAssign> tableCp = expertGroupAssignService.getDataByawardProcessId(Long.valueOf(processInfo.getId().toString()));
        if (tableCp.size()>0){
            Long aLong = tableCp.get(0).getParentProcessId();
            ProcessInfo processInfoCp = processService.get(Long.valueOf(aLong));
            if (processInfoCp.getTaskId()==-1){
                //审批结束
                hashMap.put("awardStatusCp","1");
            }else{
                //正在审批
                hashMap.put("awardStatusCp","0");
            }
        }else {
            //没有发起形式审查流程
            hashMap.put("awardStatusCp","2");
        }
        return hashMap;
    }



    public AwardTemplateAttach getTemplate(String type) {
        return awardTaskDeclaraInfoDao.getTemplate(type);

    }






}
