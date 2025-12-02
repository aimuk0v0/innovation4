package com.ultra.uflow.extend.innovatev4.achievementBase.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.achievementBase.dao.AchieveBaseMessageInfoDao;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.AchieveBaseMessageInfo;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateAchieveTable;
import com.ultra.uflow.extend.innovatev4.achievementBase.model.InnovateProjectAchieve;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.PatentInventorTableDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.PatentInventorTable;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * <p>
 * Description:专利发明人
 * </p>
 *
 * @author lsl
 *
 */
@Service
@Transactional
public class AchieveBaseMessageInfoService extends BaseService<AchieveBaseMessageInfo> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    private final SimpleDateFormat sdfNew = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private AchieveBaseMessageInfoDao achieveBaseMessageInfoDao;
    @Autowired
    private ProcessService processService;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private InnovateAchieveTableService innovateAchieveTableService;
    @Autowired
    private InnovateProjectAchieveService innovateProjectAchieveService;
    @Autowired
    private ProcessLogService processLogService;
    @Override
    protected BaseDao<AchieveBaseMessageInfo> getDao() {
        return achieveBaseMessageInfoDao;
    }

    /**
     * 派发流程生成编号
     * @param user
     * @return
     */

    public  String  createDistributeKey(String user){
        //设置编号
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("CG-DJ-");
        nextSerial.append(format.format(new Date()));
        nextSerial.append("-");
        Integer number=1;
        AchieveBaseMessageInfo achieveBaseMessageInfo = achieveBaseMessageInfoDao.getDataOneOrder();
        if (achieveBaseMessageInfo!=null){
            String key = achieveBaseMessageInfo.getProcessKey();
            if (key.contains(format.format(new Date()))){
                int lastIndex = key.lastIndexOf("-");
                String result = key.substring(lastIndex + 1);
                number=Integer.valueOf(result)+1;
                nextSerial.append(number);
            }else {
                nextSerial.append(number);
            }
        }else {
            nextSerial.append(number);
        }
        return nextSerial.toString();
    }


    /**
     * 新增创新项目的编码生成
     * @param user
     * @return
     */
    public  String  createProjectKey(String user){
        //设置编号
        StringBuilder nextSerial = new StringBuilder();
        Staff staff = userCenterService.getStaff(user);
        nextSerial.append("FCX-");
        String province=null;
        Properties sp = new Properties();
        try {
            province = staff.getProvince();
            //province="湖南省";
            if (StringUtils.isNotBlank(province)) {
                province = province.replace("省", "");

                //解决乱码问题
                sp.load(new InputStreamReader(Client.class.getClassLoader().getResourceAsStream("provinceCode.properties"), "UTF-8"));
                String provinceCode = sp.getProperty(province);
                nextSerial.append(provinceCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("生成编号出错");
        }
        if (StringUtils.isNotBlank(province)) {
            nextSerial.append("-");
        }
        nextSerial.append(format.format(new Date()));
        nextSerial.append("-");
        Integer treeNumber=0000001;
        InnovateAchieveTable innovateAchieveTable = innovateAchieveTableService.getDataOneOrder(nextSerial.toString());
        if (innovateAchieveTable!=null){
            String key = innovateAchieveTable.getKey_();
            if (key.contains(format.format(new Date()))){
                int lastIndex = key.lastIndexOf("-");
                String result = key.substring(lastIndex + 1);
                treeNumber=Integer.valueOf(result)+1;
                nextSerial.append(String.format("%06d", treeNumber));
            }else {
                nextSerial.append(String.format("%06d", treeNumber));
            }
        }else {
            nextSerial.append(String.format("%06d", treeNumber));
        }
        return nextSerial.toString();
    }


    /**
     * 填报流程编码生成
     * @param user
     * @return
     */
    public  String  createWriteKey(String key,int i){
        //设置编号
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(key);
        nextSerial.append("-");
        nextSerial.append(String.format("%03d", i));
        return nextSerial.toString();
    }
    public List<ProcessLog> findProcessesLogs(final Long processId) {
        return achieveBaseMessageInfoDao.findProcessesLogs(processId);
    }
}
