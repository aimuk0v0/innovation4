package com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.service;


import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ExpertReviewProjectDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.dao.ReportingPeriodLogDao;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ExpertReviewProject;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.InnovateDeclareInfo;
import com.ultra.uflow.extend.innovatev4.innovateProjectDeclare.model.ReportingPeriodLog;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.jaxrs.client.Client;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Properties;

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
public class ExpertReviewProjectService extends BaseService<ExpertReviewProject> {
    private static final SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private ExpertReviewProjectDao expertReviewProjectDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private ProcessService processService;


    @Override
    protected BaseDao<ExpertReviewProject> getDao() {
        return expertReviewProjectDao;
    }

    public  String  createKey(String user){
        //设置编号

        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append("DX-");
        //根据省分 获取省分code
        Staff staff = userCenterService.getStaff(user);
        Properties sp = new Properties();
        String province=null;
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
        Integer number=1;
        nextSerial.append(number);
        Integer treeNumber=001;
        nextSerial.append("-");
        ProcessInfo dataOneOrder = expertReviewProjectDao.getDataOneOrder();
        if (dataOneOrder!=null){
            String key = dataOneOrder.getKey();
            if (key.contains(format.format(new Date()))){
                int lastIndex = key.lastIndexOf("-");
                String result = key.substring(lastIndex + 1);
                treeNumber=Integer.valueOf(result)+1;
                nextSerial.append(String.format("%03d", treeNumber));
            }else {
                nextSerial.append(String.format("%03d", treeNumber));
            }
        }else {
            nextSerial.append(String.format("%03d", treeNumber));
        }
        return nextSerial.toString();
    }
    public List<Map<String, Object>> getMaterialByProcessId(String processId) {
        ProcessInfo processInfo = processService.get(Long.valueOf(processId));
        if ("创新项目申报预发起".equals(processInfo.getPdName())){
            List<Map<String, Object>> list = expertReviewProjectDao.getMaterialByMainProcessId(processId);
            if (list.size()>0){
                return expertReviewProjectDao.getMaterialByProcessId(list.get(0).get("PROCESS_ID").toString());
            }
        }
        return expertReviewProjectDao.getMaterialByProcessId(processId);
    }



    }
