package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;


import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.email.model.SendMailMessage;
import com.ultra.uflow.email.service.EmailMessageLogService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ExpertReviewDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ExpertReviewProjectDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodLogDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateBudgetInfodao;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.jbpm.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description: 创新项目申报业务日志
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
 * 2025年 10 月 17日   22:17         liuSL        1.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class ExpertReviewService extends BaseService<ExpertReview> {
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private ExpertReviewDao expertReviewDao;
    @Autowired
    private InnovateDeclareInfoService innovateDeclareInfoService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private FlowService flowService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private ExpertReviewProjectService expertReviewProjectService;
    @Autowired
    private ExpertReviewProjectDao expertReviewProjectDao;
    @Autowired
    private EmailMessageLogService emailMessageLogService;
    @Autowired
    private TechnologyExpertConfigService technologyExpertConfigService;

    @Override
    protected BaseDao<ExpertReview> getDao() {
        return expertReviewDao;
    }


    /**
     * 待评审项目查询
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    public Page<HashMap<String, Object>> expertReviewProQuery(Map<String, String> params, int pageNo, int pageSize) throws NotLoginException {

        int totalCount = expertReviewDao.expertReviewProCount(params);
        List<Map<String, Object>> list = expertReviewDao.expertReviewProResult(params, pageNo, pageSize);
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                Map<String, Object> data = expertReviewDao.getData(map.get("PROCESS_ID").toString());
                if (data != null) {
                    map.put("cyzj", data.get("EXPERT_NAMES"));
                    map.put("majors", data.get("MAJORS"));
                }
            }
        }
        return new Page(pageNo, pageSize, totalCount, list);
    }

    /**
     * 待评审项目查询导出
     *
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     * @throws NotLoginException
     */
    public List<HashMap<String, Object>> expertReviewProExportData(Map<String, String> params, Integer pageNo, Integer pageSize) throws NotLoginException {
        pageNo = 1;
        pageSize = 100000;
        return this.expertReviewProQuery(params, pageNo, pageSize).getData();
    }

    public List<Map<String, Object>> getMaterialByProcessId(String processId) {
        return expertReviewDao.getMaterialByProcessId(processId);
    }


    /**
     * 通知专家,发新流程
     *
     * @param processId
     * @param expertId
     * @param expert
     * @return
     * @throws NotLoginException
     */
    public HashMap<String, Object> createProcess(String processId, String expertId, String expert) throws NotLoginException {
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<ExpertReview> meetingDataByParam = expertReviewDao.getMeetingDataByParam(Long.valueOf(processId), expertId);
        if (meetingDataByParam.size()>0){
            hashMap.put("code", 500);
            hashMap.put("message", "已经有该专家,请确认!!");
            return hashMap;
        }
        Staff staff = userCenterService.getCurrentStaff();
        String processName = "创新项目申报评审流程";
        int year = Calendar.getInstance().get(Calendar.YEAR);
        HashMap<String, Object> formData = formDataService.getProcessData(Long.valueOf(processId));
        if (StringUtils.isNotBlank(expert)) {
            ExpertReview expertReview = new ExpertReview();
            Staff expertStaff = userCenterService.getStaff(expert);
            if (expertStaff!=null){
                formData.put("expert", expert);
                Long flowId = flowService.getProcessDefinitionDTO(processName).getId();
                //创新项目申报评审流程流程Id
                Long processIdNew = processService.create(flowId, null, formData, staff.getCode());
                ProcessInfo processInfoNew = processService.get(processIdNew);
                String title = processInfoNew.getTitle();
                title=year+"-"+staff.getProvince()+"-"+title;
                String key = expertReviewProjectService.createKey(expert);
                processInfoNew.setKey(key);
                processInfoNew.setTitle(title);
                processService.update(processInfoNew);
                //将项目保存
                List<Map<String, Object>> list = expertReviewProjectDao.getMaterialByMainProcessId(processId);
                if (list.size() > 0) {
                    for (Map<String, Object> map : list) {
                        ExpertReviewProject expertReviewProject = new ExpertReviewProject();
                        expertReviewProject.setProcessId(processIdNew);
                        expertReviewProject.setProjectProcessId(Long.valueOf(map.get("PROJECT_PROCESS_ID").toString()));
                        expertReviewProjectService.save(expertReviewProject);
                    }
                }
                expertReview.setProcessId(processIdNew);
            }
            expertReview.setMeetingStatus("待确认");
            expertReview.setExpertId(expertId);
            expertReview.setProjectProcessId(Long.valueOf(processId));
            this.save(expertReview);
        }

        hashMap.put("code", 200);
        return hashMap;

    }


    /**
     * 管理员确认
     *
     * @param processId
     * @param type      取消或者确认
     * @param
     * @return
     * @throws NotLoginException
     */
    public HashMap<String, Object> meetingConfirm(String processId, String type) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));

        List<Map<String, Object>> list = expertReviewDao.getAllData(processId);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("code", 200);
        try {
            if ("取消".equals(type)) {
                if (list.size() > 0) {
                    for (Map<String, Object> map : list) {
                        String id =  map.get("ID_") +"";
                        String expertCode = (String) map.get("EXPERT_CODE");
                        logger.info("给" + expertCode + "发送邮件====================");
                        ExpertReview expertReview = expertReviewDao.get(Long.valueOf(id));
                        expertReview.setMeetingStatus("会议取消");
                        expertReviewDao.saveOrUpdate(expertReview);
                        Staff staff = userCenterService.getStaff(expertCode);
                        StringBuffer message = new StringBuffer();
                        message.append("《" + processInfo.getTitle() + "》" + "评审会已取消");

                        if (staff != null) {
                            SendMailMessage sendMailMessage = new SendMailMessage();
                            sendMailMessage.setReToEmail(staff.getEmail());
                            sendMailMessage.setSubject("《" + processInfo.getTitle() + "》" + "评审会取消通知");
                            sendMailMessage.setText(message.toString());
                            sendMailMessage.setIsSSL(1);
                            sendMailMessage.setProcessId(Long.valueOf(processId));
                            String email1 = staff.getEmail();
                            if (email1 != null) {
                                logger.info("开始发送邮件" + message.toString());
                                emailMessageLogService.sendEmail(sendMailMessage, null);
                            }
                        }
                    }
                }
                hashMap.put("message", "会议取消成功!!!");
            } else {
                if (list.size() > 0) {
                    for (Map<String, Object> map : list) {
                        String id =  map.get("ID_")+"";
                        ExpertReview expertReview = expertReviewDao.get(Long.valueOf(id));
                        expertReview.setMeetingStatus("会议确认");
                        expertReviewDao.saveOrUpdate(expertReview);
                    }
                }
                hashMap.put("message", "会议确认成功!!!");
            }
        } catch (Exception e) {
            hashMap.put("code", 500);
            hashMap.put("message", "操作失败,请联系管理员!!");
            e.printStackTrace();
            return hashMap;
        }
        return hashMap;
    }


    /**
     * 查询会议状态
     * @param processId
     * @return
     */
    public String queryStatus(String processId){
        List<Map<String, Object>> list = expertReviewDao.getAllData(processId);
        String status="1";
        if (list.size()>0){
            String meeting_status = (String) list.get(0).get("MEETING_STATUS");
            if ("会议取消".equals(meeting_status) || "会议确认".equals(meeting_status)){
                status="0";
            }
        }
        return status;
    }

    /**
     * 修改所有会议状态
     * @return
     */
    public HashMap<String,Object> updateMeetingStatus(){
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        try {
            //修改创新项目申报周期状态
            List<Map<String, Object>> mapList = expertReviewDao.getMeetingOverTime();
            if (mapList.size()>0){
                for (Map<String, Object> map : mapList) {
                    String processId =  map.get("ITEM_")+ "";
                    ProcessInfo processInfo = processService.get(Long.valueOf(processId));
                    String GS =  map.get("GS")+ "";
                    String confirmCount = expertReviewDao.getConfirmCount(processId);
                    if (confirmCount==null){
                        confirmCount="0";
                    }
                    if (!GS.equals(confirmCount)){
                        List<ExpertReview> expertReviewDaoMeetingData = expertReviewDao.getMeetingData(processId);
                        if (expertReviewDaoMeetingData.size()>0){
                            for (ExpertReview expertReview : expertReviewDaoMeetingData) {
                                expertReview.setMeetingStatus("会议取消");
                                TechnologyExpert technologyExpert = technologyExpertConfigService.get(Long.valueOf(expertReview.getExpertId()));
                                if (technologyExpert!=null){
                                    logger.info("给" + technologyExpert.getExpertCode() + "发送邮件====================");

                                    Staff staff = userCenterService.getStaff(technologyExpert.getExpertCode());
                                    StringBuffer message = new StringBuffer();
                                    message.append("《" + processInfo.getTitle() + "》" + "评审会已取消");

                                    if (staff != null) {
                                        SendMailMessage sendMailMessage = new SendMailMessage();
                                        sendMailMessage.setReToEmail(staff.getEmail());
                                        sendMailMessage.setSubject("《" + processInfo.getTitle() + "》" + "评审会取消通知");
                                        sendMailMessage.setText(message.toString());
                                        sendMailMessage.setIsSSL(1);
                                        sendMailMessage.setProcessId(Long.valueOf(processId));
                                        String email1 = staff.getEmail();
                                        if (email1 != null) {
                                            logger.info("开始发送邮件" + message.toString());
                                            emailMessageLogService.sendEmail(sendMailMessage, null);
                                        }
                                    }
                                }

                            }
                        }
                        this.batchUpdate(expertReviewDaoMeetingData);
                    }else {
                        continue;
                    }

                }
            }

            hashMap.put("code","200");
            hashMap.put("message","success!!!");
            return hashMap;
        } catch (Exception e) {
            hashMap.put("code","500");
            hashMap.put("message",e);
            return hashMap;
        }

    }

    public List<Map<String, Object>> getDataCheckMeeting(String processId) {
        return expertReviewDao.getDataCheckMeeting(processId);
    }

    public List<ExpertReview> getMeetingData(String processId) {
        return expertReviewDao.getMeetingData(processId);
    }

    public ExpertReview getMeetingDataByProcessId(String processId) {
        return expertReviewDao.getMeetingDataByProcessId(processId);
    }
}
