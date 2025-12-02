package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardDeclarePersonDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardTaskActionDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardDeclarePerson;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskDeclaraInfo;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardTaskTable;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
@Service
@Transactional
public class AwardDeclarePersonService extends BaseService<AwardDeclarePerson> {

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final Logger logger = Logger.getLogger(AwardDeclarePersonService.class);
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AwardDeclarePersonDao awardDeclarePersonDao;
    @Autowired
    private AuditSummaryDao auditSummaryDao;
    @Autowired
    private AwardTaskDeclaraInfoService awardTaskDeclaraInfoService;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService logService;
    @Autowired
    private AwardTaskActionDao awardTaskActionDao;
    @Override
    protected BaseDao<AwardDeclarePerson> getDao() {
        return awardDeclarePersonDao;
    }

    /**
     * 评奖任务申报流程发起
     * @param processInfo 评奖任务申报流程
     * @param mapList       奖项申报接口人组件信息
     */
    public void createAwardTask(ProcessInfo processInfo, List<Map> mapList) throws NotLoginException {
        String parentKey = nextSerial(processInfo.getKey());
        processInfo.setKey(parentKey);
        Long processInfoId = processInfo.getId();
        //先生成评奖任务申报流程
        Object awardTaskYear = formDataService.getProcessFieldValue(processInfoId, "awardTaskYear");
        Object taskEndTime = formDataService.getProcessFieldValue(processInfoId, "taskEndTime");
        Object awardTaskName = formDataService.getProcessFieldValue(processInfoId, "awardTaskName");
        Date date = new Date();
        //为什么写了两个评奖任务年份，是因为有一个是下拉列表，只会展示当前年份前五年至后五年，如果年份已经过了，那么旧数据就不会显示，因此写了两个
        formDataService.setProcessFieldValue(processInfoId,"awardTaskYearText",awardTaskYear);
        formDataService.setProcessFieldValue(processInfoId,"taskEndTimeActual",sdf.format(taskEndTime));
        formDataService.setProcessFieldValue(processInfoId,"taskStartTime",sdf.format(date));
        formDataService.setProcessFieldValue(processInfoId,"reqUser",processInfo.getCreator());
        Staff staff = userCenterService.getStaff(processInfo.getCreator());
        formDataService.setProcessFieldValue(processInfoId,"reqDept",staff.getUserOrgs());
        formDataService.setProcessFieldValue(processInfoId,"reqPhone",staff.getMobilePhone());
        formDataService.setProcessFieldValue(processInfoId,"reqMail",staff.getEmail());
        logger.info("评奖任务申报流程发起流程ID"+processInfoId);
        ArrayList<Map> list = new ArrayList<Map>();
        AwardTaskDeclaraInfo awardTaskDeclaraInfo = new AwardTaskDeclaraInfo();
        awardTaskDeclaraInfo.setProcessId(processInfo.getId());
        awardTaskDeclaraInfo.setProcessKey(parentKey);
        awardTaskDeclaraInfo.setProcessTitle(awardTaskYear.toString());
        awardTaskDeclaraInfo.setProcessName(awardTaskName.toString());
        for (Map value : mapList) {
            String awardType= (String) value.get("awardType");//奖项类别
            String allowableNumber=(String) value.get("allowableNumber");//各单位允许申报数量
            String interfacePerson2= (String) value.get("interfacePerson");//接口人
            String[] split = interfacePerson2.split(",");
            for (String account : split) {
                Map<String, String> role = new HashMap<String, String>();
                role.put("awardType",awardType);
                role.put("allowableNumber",allowableNumber);
                role.put("account",account);
                list.add(role);
            }
            if ("优秀专利奖".equals(awardType)){
                if (StringUtils.isNotEmpty(allowableNumber)){
                    awardTaskDeclaraInfo.setExcellentNumber(Long.valueOf(allowableNumber));
                }

                awardTaskDeclaraInfo.setExcellentMan(interfacePerson2);
            }
            if ("科学技术进步奖".equals(awardType)){
                if (StringUtils.isNotEmpty(allowableNumber)){
                    awardTaskDeclaraInfo.setScienceNumber(Long.valueOf(allowableNumber));
                }
                awardTaskDeclaraInfo.setScienceMan(interfacePerson2);
            }
            if ("创新组织奖".equals(awardType)){
                if (StringUtils.isNotEmpty(allowableNumber)){
                    awardTaskDeclaraInfo.setInnovateNumber(Long.valueOf(allowableNumber));
                }
                awardTaskDeclaraInfo.setInnovate(interfacePerson2);
            }
            }
        awardTaskDeclaraInfoService.save(awardTaskDeclaraInfo);
        Map<String, Object> formData = new HashMap<String, Object>();
        formData.put("awardTaskYearText",awardTaskYear);
        formData.put("awardTaskName",awardTaskName);
        formData.put("taskStartTime",sdf.format(date));
        formData.put("taskEndTime",sdf.format(taskEndTime));
        formData.put("reqUser",processInfo.getCreator());
        formData.put("reqDept",staff.getUserOrgs());
        formData.put("reqPhone",staff.getMobilePhone()==null ? "" : staff.getMobilePhone());
        formData.put("reqMail",staff.getEmail() ==null ? "" : staff.getEmail());

        //发起奖项类别派发流程
        createDistributeSon(list,formData,parentKey,awardTaskYear,processInfoId);

    }

    /**
     * 派发流程发起
     * @param list
     * @param formData
     * @param parentKey
     * @param awardTaskYear
     */
    public void createDistributeSon(ArrayList<Map> list,Map<String, Object> formData,String parentKey,Object awardTaskYear,Long pProcessInfoId) throws NotLoginException {
        for (int i = 0; i < list.size(); i++) {
            Object awardType = list.get(i).get("awardType");
            Object allowableNumber = list.get(i).get("allowableNumber");
            Object account = list.get(i).get("account");
            Staff interfaceStaff = userCenterService.getStaff(account.toString());
            String province = interfaceStaff.getProvince();
            if (!province.equals("总部")){
                province = province+"省";
            }
            formData.put("interfaceName",account);
            formData.put("interfaceDept",interfaceStaff.getUserOrgs());
            formData.put("interfacePhone",interfaceStaff.getMobilePhone()==null ? "" : interfaceStaff.getMobilePhone());
            formData.put("interfaceMail",interfaceStaff.getEmail()==null ? "" : interfaceStaff.getEmail());
            formData.put("allowableNumber",allowableNumber);
            String sonTitle = awardTaskYear+"年-"+province+'-'+awardType+"派发";
            formData.put("&title",sonTitle);
            String distributeKey = createDistributeKey(parentKey, i);
            logger.info(awardType+distributeKey);
            String flowName = awardType+"派发流程";
            //把生成的派发流程信息保存进审核汇总表
            AuditSummary auditSummary = new AuditSummary();
            try {
                Long newProcessId = processService.create(flowName, -1L, formData);
                ProcessInfo sonProcessInfo = processService.get(newProcessId);
                sonProcessInfo.setKey(distributeKey);
                auditSummary.setProcessId(newProcessId);
                //派发流程日志
                ProcessLog processLog=null;
                StringBuffer log = new StringBuffer();
                List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(newProcessId);
                if (logList.size() > 0) {
                    processLog = logList.get(logList.size() - 1);
                }
                log.append("发起评奖任务申报流程,评奖任务申报编号:");
                log.append(parentKey);
                log.append(",同时给接口人");
                log.append(interfaceStaff.getName()+"("+interfaceStaff.getCode()+")");
                log.append("发起"+flowName+",");
                log.append("奖项派发编号:");
                log.append(distributeKey);
                processLog.setOptMsg(log.toString());
                logService.update(processLog);

                //将附件传递
                List<AwardTaskTable> materialByProcessId = awardTaskActionDao.getMaterialByProcessId(pProcessInfoId);
                if (materialByProcessId.size()>0){
                    for (AwardTaskTable awardTaskTable : materialByProcessId) {
                        AwardTaskTable awardTaskTable1 = new AwardTaskTable();
                        awardTaskTable1.setAttachId(awardTaskTable.getAttachId());
                        awardTaskTable1.setAttachmentName(awardTaskTable.getAttachmentName());
                        awardTaskTable1.setFileLinkId(awardTaskTable.getFileLinkId());
                        awardTaskTable1.setFileType(awardTaskTable.getFileType());
                        awardTaskTable1.setProcessId(newProcessId);
                        awardTaskTable1.setUploader(awardTaskTable.getUploader());
                        awardTaskTable1.setUploaderLink(awardTaskTable.getUploaderLink());
                        awardTaskTable1.setUploaderTime(awardTaskTable.getUploaderTime());
                        awardTaskTable1.setType(awardTaskTable.getType());
                        awardTaskActionDao.save(awardTaskTable1);
                    }
                }
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
            auditSummary.setpProcessId(pProcessInfoId);
            auditSummary.setInterfaceApplicantPerson(account.toString());
            auditSummary.setInterfaceApplicantPersonName(interfaceStaff.getName());
            auditSummary.setAwardType(awardType.toString());
            auditSummary.setProcessKey(distributeKey);
            auditSummary.setStatus("接口人任务派发");
            auditSummary.setNum(Long.valueOf(i));
            auditSummaryDao.save(auditSummary);
            //把评奖任务申报环节，选的奖项申报接口人保存入表
            AwardDeclarePerson adp = new AwardDeclarePerson();
            adp.setProcessId(pProcessInfoId);
            adp.setAwardType(awardType.toString());
            adp.setAllowableNumber(allowableNumber.toString());
            adp.setInterfacePerson(account.toString());
            adp.setNum(Long.valueOf(i));
            awardDeclarePersonDao.save(adp);

        }

    }

    /**
     * 生成评奖任务申报流程工单编号
     * @return
     */
    public String nextSerial(String processKey) {
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("PJ-");
        nextSerial.append(dateFormat.format(new Date()));
        nextSerial.append("-");

        String sixNumber="";
        ProcessInfo newProcessInfo = awardDeclarePersonDao.findNewProcessInfo(processKey);
        if (newProcessInfo == null){
            sixNumber="000001";
        }else {
            String key = newProcessInfo.getKey();
            sixNumber = key.substring(key.length() - 6);
            sixNumber = String.valueOf(Integer.parseInt(sixNumber)+1);

            int prefixLength = 6 - sixNumber.length();
            if (prefixLength > 0) {
                for (int i = 0; i < prefixLength; i++) {
                    nextSerial.append("0");
                }
            }
        }
        nextSerial.append(sixNumber);
        logger.info("自动生成编号成功------------>>" + nextSerial.toString());
        return nextSerial.toString();
    }

    /**
     * 生成派发流程工单编号
     * @return
     */
    public String createDistributeKey(String processKey,int i) {
        int lastIndex = processKey.lastIndexOf('-');
        String firstPart = processKey.substring(0, lastIndex);
        String secondPart = processKey.substring(lastIndex + 1);

        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(firstPart);
        nextSerial.append("-"+i+"-");
        nextSerial.append(secondPart);

        return nextSerial.toString();
    }
}
