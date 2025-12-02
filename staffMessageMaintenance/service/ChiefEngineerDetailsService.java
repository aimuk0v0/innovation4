package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.email.model.SendMailMessage;
import com.ultra.uflow.email.service.EmailMessageLogService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.ChiefEngineerDetailsDao;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetails;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.ChiefEngineerDetailsLog;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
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
@Transactional
public class ChiefEngineerDetailsService extends BaseService<ChiefEngineerDetails> {

    @Autowired
    private ChiefEngineerDetailsDao chiefEngineerDetailsDao;
    @Autowired
    private ChiefEngineerDetailsLogService chiefEngineerDetailsLogService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private EmailMessageLogService emailMessageLogService;

    @Override
    protected BaseDao<ChiefEngineerDetails> getDao() {
        return chiefEngineerDetailsDao;
    }

    /**
     * 总工明细查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page zgDetailsQuery(int pageNo, int pageSize, Map<String, String> params) {
//        String intoTime = params.get("intoTime");//入库时间
//        String intoTimeEnd =null;
//        if (StringUtils.isNotBlank(intoTime)){
//            if (intoTime.contains("至")){
//                String[] temp = intoTime.split("至");
//                intoTime = temp[0];
//                intoTimeEnd = temp[1];
//            }
//        }
//        params.put("intoTime",intoTime);
//        params.put("intoTimeEnd",intoTimeEnd);
        Page<HashMap<String, Object>> page = chiefEngineerDetailsDao.zgDetailsQuery(params, pageNo, pageSize);
        return page;
    }

    public String updateStatus(String id,String status) {
        ChiefEngineerDetails chiefEngineerDetails = chiefEngineerDetailsDao.get(Long.valueOf(id));
        chiefEngineerDetails.setStates(status);
        chiefEngineerDetailsDao.update(chiefEngineerDetails);
        //操作日志记录
        ChiefEngineerDetailsLog detailsLog = new ChiefEngineerDetailsLog();
        Staff currentStaff = null;
        try {
            currentStaff = userCenterService.getCurrentStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        detailsLog.setChiefEngineerName(chiefEngineerDetails.getChiefEngineerName());
        detailsLog.setChiefEngineerCode(chiefEngineerDetails.getChiefEngineerCode());
        detailsLog.setModificationTime(new Date());
        detailsLog.setModifyName(currentStaff.getName());
        detailsLog.setModifyCode(currentStaff.getCode());
        StringBuilder sb = new StringBuilder();
        sb.append(currentStaff.getName()+"将"+chiefEngineerDetails.getChiefEngineerName()+"的状态");
        if (status.equals("生效")){
            sb.append("从失效置为生效状态");
        }else {
            sb.append("从生效置为失效状态");
        }
        detailsLog.setOperationRecord(sb.toString());
        chiefEngineerDetailsLogService.save(detailsLog);
        return "true";
    }

    public ChiefEngineerDetails getChiefEngineerDetailsByCode(String account) {
        ChiefEngineerDetails details = chiefEngineerDetailsDao.getChiefEngineerDetailsByCode(account);
        return details;
    }

    /**
     * 导出总工明细
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> zgDetailsExportData(Map<String, String> params, Integer pageNo, Integer pageSize){
//        String intoTime = params.get("intoTime");//入库时间
//        String intoTimeEnd =null;
//        if (StringUtils.isNotBlank(intoTime)){
//            if (intoTime.contains("至")){
//                String[] temp = intoTime.split("至");
//                intoTime = temp[0];
//                intoTimeEnd = temp[1];
//            }
//        }
//        params.put("intoTime",intoTime);
//        params.put("intoTimeEnd",intoTimeEnd);
        List<Map<Object, Object>> zgDetailsExportData = chiefEngineerDetailsDao.zgDetailsExportData(params);
        return zgDetailsExportData;
    }

    public String initialSendEmail() {
        List<Map<Object, Object>> list = chiefEngineerDetailsDao.initialSendEmail();
        if (list.size()>0){
            for (Map<Object, Object> map : list) {
                String id = map.get("ID").toString();
                String chiefEngineerCode = map.get("CHIEF_ENGINEER_CODE").toString();
                StringBuffer message=new StringBuffer();
                Staff staff = userCenterService.getStaff(chiefEngineerCode);
                if (staff != null){
                    message.append(staff.getName()+"，");
                    message.append("您好，");
                    String title = "总工信息维护通知";
                    message.append("项目总工系统已上线，请补充完善个人信息");
                    SendMailMessage sendMailMessage = new SendMailMessage();
                    sendMailMessage.setReToEmail(staff.getEmail());
                    sendMailMessage.setSubject(title);
                    sendMailMessage.setText(message.toString());
                    sendMailMessage.setIsSSL(1);
                    String email1 = staff.getEmail();
                    if (email1 != null) {
                        try {
                            emailMessageLogService.sendEmail(sendMailMessage, null);
                            ChiefEngineerDetails details = chiefEngineerDetailsDao.get(Long.valueOf(id));
                            details.setSendEmail("2");
                            chiefEngineerDetailsDao.update(details);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
        return "success";
    }
}
