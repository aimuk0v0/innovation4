package com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.service;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.dao.ProcessInfoDao;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.DataCompareAttachDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.DataCompareAttach;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateProblemDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateProblem;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.model.ProjectScheduleManage;
import com.ultra.uflow.extend.innovatev4.projectScheduleManagement.service.ProjectScheduleManagementService;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.dao.*;
import com.ultra.uflow.extend.innovatev4.staffMessageMaintenance.model.*;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.file.model.Attach;
import com.ultra.uflow.module.file.service.FileService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.ParseException;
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
public class MessageMaintenanceService extends BaseService<Serializable> {

    @Autowired
    private MessageMaintenanceDao messageMaintenanceDao;
    @Autowired
    private ZgkProjectInformationService zgkProjectInformationService;
    @Autowired
    private ZgkInventionPatentService zgkInventionPatentService;
    @Autowired
    private ZgkAwardInformationService zgkAwardInformationService;
    @Autowired
    private SedimentInventionPatentDao sedimentInventionPatentDao;
    @Autowired
    private SedimentProjectInformationDao sedimentProjectInformationDao;
    @Autowired
    private SedimentAwardInformationDao sedimentAwardInformationDao;
    @Autowired
    private SubTopicInformationService subTopicInformationService;
    @Autowired
    private ProcessSelectedExpertService processSelectedExpertService;
    @Autowired
    private SedimentSelectedExpertDao sedimentSelectedExpertDao;
    @Autowired
    private ChiefEngineerDetailsService chiefEngineerDetailsService;
    @Autowired
    private ResearchDeUnitService researchDeUnitService;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private InnovateProblemDao innovateProblemDao;
    @Autowired
    private FormDataService formDataService;
    @Autowired
    private ProcessService processService;
    @Autowired
    private InnovateMainInfoService innovateMainInfoService;
    @Autowired
    private ProcessLogService processLogService;
    @Autowired
    private MessageMaintenanceConfirmDao messageMaintenanceConfirmDao;
    @Autowired
    private FileService fileService;
    @Autowired
    private DataCompareAttachDao dataCompareAttachDao;
    @Autowired
    private ProjectScheduleManagementService projectScheduleManagementService;
    @Autowired
    private SedimentTopicInformationDaoService sedimentTopicInformationDaoService;

    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }

    /**
     *
     * @return
     */
    public String nextSerial(String beginCode) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        //生成工单编号
        StringBuilder nextSerial = new StringBuilder();
        nextSerial.append(beginCode);
        nextSerial.append(dateFormat.format(new Date()));
        nextSerial.append("-");
        nextSerial.append("0");
        nextSerial.append("-");
        Long serial = null;
        ProcessInfoDao dao = (ProcessInfoDao) Constants.WEB_APPLICATION_CONTEXT.getBean("processInfoDao");
        if (Constants.DB_TYPE.equals("sybase")) {
            //                //Sybase:
            //                Random rand = new Random();
            //                return new Long(rand.nextInt(100)); //生成的随机数
            serial = dao.getHibernateTemplate().execute(new HibernateCallback<Long>() {
                @Override
                public Long doInHibernate(Session session) throws HibernateException, SQLException {
                    BigDecimal d = (BigDecimal) session.createSQLQuery(" SELECT ISNULL(MAX(T.NUM_)+1,1)  FROM S_SEQ_SEQUENCE_PROCESS T  WHERE  convert(char,T.DATE_,112)=convert(char,getdate(),112) ").uniqueResult();
                    Long result = d.longValue();
                    if (result == 1L) {
                        session.createSQLQuery(" INSERT INTO S_SEQ_SEQUENCE_PROCESS(DATE_,NUM_) values (getdate(),1)").executeUpdate();
                    } else {
                        session.createSQLQuery(" UPDATE S_SEQ_SEQUENCE_PROCESS SET NUM_=" + result + " WHERE convert(char,DATE_,112)=convert(char,getdate(),112) ").executeUpdate();
                    }
                    return result;
                }
            });
        } else if (Constants.DB_TYPE.equals("oracle")) {
            serial = dao.getHibernateTemplate().execute(new HibernateCallback<Long>() {
                @Override
                public Long doInHibernate(Session session) throws HibernateException, SQLException {
                    String sql = "select PROCESS_SERIAL_SEQUENCE.NEXTVAL from dual";
                    Number d = (BigDecimal) session.createSQLQuery(sql).uniqueResult();
                    return d.longValue();
                }
            });
        }
        int prefixLength = 6 - serial.toString().length();
        if (prefixLength > 0) {
            for (int i = 0; i < prefixLength; i++) {
                nextSerial.append("0");
            }
        }
        nextSerial.append(serial);
        return nextSerial.toString();
    }

    public List<Map<String, Object>> getExpertsByStaffCode(String staffCode) {
        List<Map<String, Object>> mapList = sedimentSelectedExpertDao.getExpertsByStaffCode(staffCode);
        return mapList;
    }

    /**
     * 总工信息审批查询
     * @param pageNo
     * @param pageSize
     * @param params
     * @return
     */
    public Page zgMessageSpQuery(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> page = messageMaintenanceDao.zgMessageSpQuery(params, pageNo, pageSize);
        return page;
    }

    /**
     * 各单位研发项目总工数量分布情况
     * @param statisticalDimension 统计维度
     * @param sortOrder 排序方式
     * @return
     */
    public Map<String, Object> getZgSlFbQk(String statisticalDimension,String sortOrder,String year) {
        List<String> unitNameList = new ArrayList<String>();
        List<String> zgNumberList = new ArrayList<String>();
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        if (statisticalDimension.equals("全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getQjSl(sortOrder,yearCode);
            for (Map<Object, Object> stringObjectMap : qjSl) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                unitNameList.add(unitName.toString());
                zgNumberList.add(zgNumber.toString());
            }
        }else if (statisticalDimension.equals("微全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getWqjSl(sortOrder,yearCode);
            for (Map<Object, Object> stringObjectMap : qjSl) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                unitNameList.add(unitName.toString());
                zgNumberList.add(zgNumber.toString());
            }
        }else if (statisticalDimension.contains("总部微全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getZbWqj(sortOrder,yearCode);
            for (Map<Object, Object> stringObjectMap : qjSl) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                unitNameList.add(unitName.toString());
                zgNumberList.add(zgNumber.toString());
            }
        }else if (statisticalDimension.contains("省分微全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getSfWqj(sortOrder,yearCode);
            for (Map<Object, Object> stringObjectMap : qjSl) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                unitNameList.add(unitName.toString());
                zgNumberList.add(zgNumber.toString());
            }
        }

        map.put("unitNameList", unitNameList);
        map.put("zgNumberList", zgNumberList);
        return map;
    }

    public Map<String, Object> getAgeStructure(String year) {
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> ageStructure = messageMaintenanceDao.getAgeStructure(yearCode);
        for (Map<Object, Object> stringObjectMap : ageStructure) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("name", stringObjectMap.get("AGE_GROUP").toString());
            m.put("value", stringObjectMap.get("NUMBER_OF_ENGINEERS").toString());
            list.add(m);
        }
        List<Map<String, Object>> fortyAgeBelow = messageMaintenanceDao.getFortyAgeBelow(yearCode);
        map.put("fortyAgeBelow", 0);
        for (Map<String, Object> stringObjectMap : fortyAgeBelow) {
            String ageGroup = stringObjectMap.get("AGE_GROUP").toString();
            if (ageGroup.equals("40岁以下")){
                map.put("fortyAgeBelow", stringObjectMap.get("PERCENTAGE").toString());
            }
        }
        map.put("data", list);
        return map;
    }

    public Map<String, Object> getXueLiStructure(String year) {
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> xueLiStructure = messageMaintenanceDao.getXueLiStructure(yearCode);
        for (Map<Object, Object> stringObjectMap : xueLiStructure) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("name", stringObjectMap.get("EDUCATION_LEVEL").toString());
            m.put("value", stringObjectMap.get("NUMBER_OF_ENGINEERS").toString());
            list.add(m);
        }
        map.put("data", list);
        return map;
    }

    public Map<String, Object> getTitleStructure(String year) {
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> titleStructure = messageMaintenanceDao.getTitleStructure(yearCode);
        for (Map<Object, Object> stringObjectMap : titleStructure) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("name", stringObjectMap.get("JOB_TITLE").toString());
            m.put("value", stringObjectMap.get("NUMBER_OF_ENGINEERS").toString());
            list.add(m);
        }
        map.put("data", list);
        return map;
    }

    public Map<String, Object> getProfessionalStructure(String year) {
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> professionalStructure = messageMaintenanceDao.getProfessionalStructure(yearCode);
        for (Map<Object, Object> stringObjectMap : professionalStructure) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("name", stringObjectMap.get("PROFESSIONAL_FIELD").toString());
            m.put("value", stringObjectMap.get("NUMBER_OF_ENGINEERS").toString());
            list.add(m);
        }
        map.put("data", list);
        return map;
    }

    public Map<String, Object> getGenderStructure(String year) {
        Map<String, Object> map = new HashMap<String, Object>();
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> genderStructure = messageMaintenanceDao.getGenderStructure(yearCode);
        for (Map<Object, Object> stringObjectMap : genderStructure) {
            Map<String, Object> m = new HashMap<String, Object>();
            m.put("name", stringObjectMap.get("GENDERCATEGORY").toString());
            m.put("value", stringObjectMap.get("NUMBEROFENGINEERS").toString());
            list.add(m);
        }
        map.put("data", list);
        return map;
    }

    public List<Map<Object, Object>> getProjectNumberTop(Long top,String year) {
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> projectNumberTop = messageMaintenanceDao.getProjectNumberTop(top,yearCode);
        return projectNumberTop;
    }

    public List<Map<Object, Object>> getTimeSpanTop(Long top,String year) {
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> timeSpanTop = messageMaintenanceDao.getTimeSpanTop(top,yearCode);
        return timeSpanTop;
    }

    public List<Map<Object, Object>> getInventionPatentTop(Long top,String year) {
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> inventionPatentTop = messageMaintenanceDao.getInventionPatentTop(top,yearCode);
        return inventionPatentTop;
    }

    public List<Map<Object, Object>> getWinAnAwardTop(Long top,String year) {
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> winAnAwardTop = messageMaintenanceDao.getWinAnAwardTop(top,yearCode);
        return winAnAwardTop;
    }

    /**
     * 各研发单位项目总工数量分布预计变化情况
     * 数据分布维度
     * @param dataDimension
     * @return
     */
    public Map<String, Object> getYearChangeSituation(String dataDimension,String statisticalDimension) {
        // 获取当前年份
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int previousYear = currentYear - 1;
        int twoYearsAgo = currentYear - 2;
        int threeYearAgo = currentYear - 3;
        int fourYearAgo = currentYear - 4;

        List<String> nameList = new ArrayList<String>();
        List<String> currentYearUnitNameList = new ArrayList<String>();
        List<String> currentYearZgNumberList = new ArrayList<String>();
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        LinkedHashMap<String, Object> yearMap = new LinkedHashMap<String, Object>();
        LinkedHashMap<String, Object> map1 = new LinkedHashMap<String, Object>();
        if (statisticalDimension.contains("总部微全集")){
            List<Map<Object, Object>> currentYearList = messageMaintenanceDao.getZbWqj("按部门","");
            for (Map<Object, Object> stringObjectMap : currentYearList) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                currentYearUnitNameList.add(unitName.toString());
                currentYearZgNumberList.add(zgNumber.toString());
            }
            map1.put("name",currentYearUnitNameList);
            map1.put("value",currentYearZgNumberList);
            yearMap.put(currentYear+"年项目总工数量",map1);
            nameList.add(currentYear+"年项目总工数量");
            try {
                List<String> previousYearUnitNameList = new ArrayList<String>();
                List<String> previousYearZgNumberList = new ArrayList<String>();
                LinkedHashMap<String, Object> map2 = new LinkedHashMap<String, Object>();
                List<Map<Object, Object>> previousYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(previousYear));
                for (Map<Object, Object> stringObjectMap : previousYearList) {
                    Object unitName = stringObjectMap.get("UNIT_NAME");
                    Object zgNumber = stringObjectMap.get("ZGNUMBER");
                    previousYearUnitNameList.add(unitName.toString());
                    previousYearZgNumberList.add(zgNumber.toString());
                }
                map2.put("name",previousYearUnitNameList);
                map2.put("value",previousYearZgNumberList);
                yearMap.put(previousYear+"年项目总工数量",map2);
                nameList.add(previousYear+"年项目总工数量");
                if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                    List<String> twoYearsUnitNameList = new ArrayList<String>();
                    List<String> twoYearsZgNumberList = new ArrayList<String>();
                    LinkedHashMap<String, Object> map3 = new LinkedHashMap<String, Object>();
                    List<Map<Object, Object>> twoYearsList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(twoYearsAgo));
                    for (Map<Object, Object> stringObjectMap : twoYearsList) {
                        Object unitName = stringObjectMap.get("UNIT_NAME");
                        Object zgNumber = stringObjectMap.get("ZGNUMBER");
                        twoYearsUnitNameList.add(unitName.toString());
                        twoYearsZgNumberList.add(zgNumber.toString());
                    }
                    map3.put("name",twoYearsUnitNameList);
                    map3.put("value",twoYearsZgNumberList);
                    yearMap.put(twoYearsAgo+"年项目总工数量",map3);
                    nameList.add(twoYearsAgo+"年项目总工数量");
                    if (dataDimension.equals("5年数据对比")){
                        List<String> threeYearUnitNameList = new ArrayList<String>();
                        List<String> threeYearZgNumberList = new ArrayList<String>();
                        LinkedHashMap<String, Object> map4= new LinkedHashMap<String, Object>();
                        List<Map<Object, Object>> threeYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(threeYearAgo));
                        for (Map<Object, Object> stringObjectMap : threeYearList) {
                            Object unitName = stringObjectMap.get("UNIT_NAME");
                            Object zgNumber = stringObjectMap.get("ZGNUMBER");
                            threeYearUnitNameList.add(unitName.toString());
                            threeYearZgNumberList.add(zgNumber.toString());
                        }
                        map4.put("name",threeYearUnitNameList);
                        map4.put("value",threeYearZgNumberList);
                        yearMap.put(threeYearAgo+"年项目总工数量",map4);
                        nameList.add(threeYearAgo+"年项目总工数量");
                        List<String> fourYearUnitNameList = new ArrayList<String>();
                        List<String> fourYearZgNumberList = new ArrayList<String>();
                        LinkedHashMap<String, Object> map5 = new LinkedHashMap<String, Object>();
                        List<Map<Object, Object>> fourYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(fourYearAgo));
                        for (Map<Object, Object> stringObjectMap : fourYearList) {
                            Object unitName = stringObjectMap.get("UNIT_NAME");
                            Object zgNumber = stringObjectMap.get("ZGNUMBER");
                            fourYearUnitNameList.add(unitName.toString());
                            fourYearZgNumberList.add(zgNumber.toString());
                        }
                        map5.put("name",fourYearUnitNameList);
                        map5.put("value",fourYearZgNumberList);
                        yearMap.put(fourYearAgo+"年项目总工数量",map5);
                        nameList.add(fourYearAgo+"年项目总工数量");
                    }
                }

            }catch (Exception exception){
                exception.printStackTrace();
                map.put("name", nameList);
                map.put("map", yearMap);
                return map;
            }

        } else {
            List<Map<Object, Object>> currentYearList = messageMaintenanceDao.getSfWqj("按部门","");
            for (Map<Object, Object> stringObjectMap : currentYearList) {
                Object unitName = stringObjectMap.get("UNIT_NAME");
                Object zgNumber = stringObjectMap.get("ZGNUMBER");
                currentYearUnitNameList.add(unitName.toString());
                currentYearZgNumberList.add(zgNumber.toString());
            }
            map1.put("name",currentYearUnitNameList);
            map1.put("value",currentYearZgNumberList);
            yearMap.put(currentYear+"年项目总工数量",map1);
            nameList.add(currentYear+"年项目总工数量");
            try {
                List<String> previousYearUnitNameList = new ArrayList<String>();
                List<String> previousYearZgNumberList = new ArrayList<String>();
                LinkedHashMap<String, Object> map2 = new LinkedHashMap<String, Object>();
                List<Map<Object, Object>> previousYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(previousYear));
                for (Map<Object, Object> stringObjectMap : previousYearList) {
                    Object unitName = stringObjectMap.get("UNIT_NAME");
                    Object zgNumber = stringObjectMap.get("ZGNUMBER");
                    previousYearUnitNameList.add(unitName.toString());
                    previousYearZgNumberList.add(zgNumber.toString());
                }
                map2.put("name",previousYearUnitNameList);
                map2.put("value",previousYearZgNumberList);
                yearMap.put(previousYear+"年项目总工数量",map2);
                nameList.add(previousYear+"年项目总工数量");
                if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                    List<String> twoYearsUnitNameList = new ArrayList<String>();
                    List<String> twoYearsZgNumberList = new ArrayList<String>();
                    LinkedHashMap<String, Object> map3 = new LinkedHashMap<String, Object>();
                    List<Map<Object, Object>> twoYearsList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(twoYearsAgo));
                    for (Map<Object, Object> stringObjectMap : twoYearsList) {
                        Object unitName = stringObjectMap.get("UNIT_NAME");
                        Object zgNumber = stringObjectMap.get("ZGNUMBER");
                        twoYearsUnitNameList.add(unitName.toString());
                        twoYearsZgNumberList.add(zgNumber.toString());
                    }
                    map3.put("name",twoYearsUnitNameList);
                    map3.put("value",twoYearsZgNumberList);
                    yearMap.put(twoYearsAgo+"年项目总工数量",map3);
                    nameList.add(twoYearsAgo+"年项目总工数量");
                    if (dataDimension.equals("5年数据对比")){
                        List<String> threeYearUnitNameList = new ArrayList<String>();
                        List<String> threeYearZgNumberList = new ArrayList<String>();
                        LinkedHashMap<String, Object> map4= new LinkedHashMap<String, Object>();
                        List<Map<Object, Object>> threeYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(threeYearAgo));
                        for (Map<Object, Object> stringObjectMap : threeYearList) {
                            Object unitName = stringObjectMap.get("UNIT_NAME");
                            Object zgNumber = stringObjectMap.get("ZGNUMBER");
                            threeYearUnitNameList.add(unitName.toString());
                            threeYearZgNumberList.add(zgNumber.toString());
                        }
                        map4.put("name",threeYearUnitNameList);
                        map4.put("value",threeYearZgNumberList);
                        yearMap.put(threeYearAgo+"年项目总工数量",map4);
                        nameList.add(threeYearAgo+"年项目总工数量");
                        List<String> fourYearUnitNameList = new ArrayList<String>();
                        List<String> fourYearZgNumberList = new ArrayList<String>();
                        LinkedHashMap<String, Object> map5 = new LinkedHashMap<String, Object>();
                        List<Map<Object, Object>> fourYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(fourYearAgo));
                        for (Map<Object, Object> stringObjectMap : fourYearList) {
                            Object unitName = stringObjectMap.get("UNIT_NAME");
                            Object zgNumber = stringObjectMap.get("ZGNUMBER");
                            fourYearUnitNameList.add(unitName.toString());
                            fourYearZgNumberList.add(zgNumber.toString());
                        }
                        map5.put("name",fourYearUnitNameList);
                        map5.put("value",fourYearZgNumberList);
                        yearMap.put(fourYearAgo+"年项目总工数量",map5);
                        nameList.add(fourYearAgo+"年项目总工数量");
                    }
                }

            }catch (Exception exception){
                exception.printStackTrace();
                map.put("name", nameList);
                map.put("map", yearMap);
                return map;
            }
        }
        map.put("name", nameList);
        map.put("map", yearMap);
        return map;
    }

    /**
     * 各结构柱状图，type不同，查询不同sql
     * @param dataDimension
     * @return
     */
    public Map<String, Object> getAgeSituation(String dataDimension,String type) {
        // 获取当前年份
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int previousYear = currentYear - 1;
        int twoYearsAgo = currentYear - 2;
        int threeYearAgo = currentYear - 3;
        int fourYearAgo = currentYear - 4;

        List<String> nameList = new ArrayList<String>();
        List<String> currentYearUnitNameList = new ArrayList<String>();
        List<String> currentYearZgNumberList = new ArrayList<String>();
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        LinkedHashMap<String, Object> yearMap = new LinkedHashMap<String, Object>();
        LinkedHashMap<String, Object> map1 = new LinkedHashMap<String, Object>();
        List<Map<String, Object>> currentYearList = new ArrayList<Map<String, Object>>();
        if (type.equals("年龄")){
            currentYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear("");
        }else if (type.equals("学历")){
            currentYearList = messageMaintenanceDao.getXueLiByYear("");
        }else if (type.equals("职称")){
            currentYearList = messageMaintenanceDao.getTechnicalTitleByYear("");
        }else if (type.equals("专业")){
            currentYearList = messageMaintenanceDao.getProfessionalFieldByYear("");
        }else if (type.equals("性别")){
            currentYearList = messageMaintenanceDao.getGenderByYear("");
        }
        for (Map<String, Object> stringObjectMap : currentYearList) {
            Object unitName = stringObjectMap.get("AGE_RANGE");
            Object zgNumber = stringObjectMap.get("COUNT");
            currentYearUnitNameList.add(unitName.toString());
            currentYearZgNumberList.add(zgNumber.toString());
        }
        map1.put("name",currentYearUnitNameList);
        map1.put("value",currentYearZgNumberList);
        yearMap.put(currentYear+"年",map1);
        nameList.add(currentYear+"年");
        try {
            List<String> previousYearUnitNameList = new ArrayList<String>();
            List<String> previousYearZgNumberList = new ArrayList<String>();
            LinkedHashMap<String, Object> map2 = new LinkedHashMap<String, Object>();
            List<Map<String, Object>> previousYearList = new ArrayList<Map<String, Object>>();
            if (type.equals("年龄")){
                previousYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(previousYear));
            }else if (type.equals("学历")){
                previousYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(previousYear));
            }else if (type.equals("职称")){
                previousYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(previousYear));
            }else if (type.equals("专业")){
                previousYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(previousYear));
            }else if (type.equals("性别")){
                previousYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(previousYear));
            }
            for (Map<String, Object> stringObjectMap : previousYearList) {
                Object unitName = stringObjectMap.get("AGE_RANGE");
                Object zgNumber = stringObjectMap.get("COUNT");
                previousYearUnitNameList.add(unitName.toString());
                previousYearZgNumberList.add(zgNumber.toString());
            }
            map2.put("name",previousYearUnitNameList);
            map2.put("value",previousYearZgNumberList);
            yearMap.put(previousYear+"年",map2);
            nameList.add(previousYear+"年");
            if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                List<String> twoYearsUnitNameList = new ArrayList<String>();
                List<String> twoYearsZgNumberList = new ArrayList<String>();
                LinkedHashMap<String, Object> map3 = new LinkedHashMap<String, Object>();
                List<Map<String, Object>> twoYearsList = new ArrayList<Map<String, Object>>();
                if (type.equals("年龄")){
                    twoYearsList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(twoYearsAgo));
                }else if (type.equals("学历")){
                    twoYearsList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(twoYearsAgo));
                }else if (type.equals("职称")){
                    twoYearsList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(twoYearsAgo));
                }else if (type.equals("专业")){
                    twoYearsList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(twoYearsAgo));
                }else if (type.equals("性别")){
                    twoYearsList = messageMaintenanceDao.getGenderByYear(yearToYearCode(twoYearsAgo));
                }
                for (Map<String, Object> stringObjectMap : twoYearsList) {
                    Object unitName = stringObjectMap.get("AGE_RANGE");
                    Object zgNumber = stringObjectMap.get("COUNT");
                    twoYearsUnitNameList.add(unitName.toString());
                    twoYearsZgNumberList.add(zgNumber.toString());
                }
                map3.put("name",twoYearsUnitNameList);
                map3.put("value",twoYearsZgNumberList);
                yearMap.put(twoYearsAgo+"年",map3);
                nameList.add(twoYearsAgo+"年");
                if (dataDimension.equals("5年数据对比")){
                    List<String> threeYearUnitNameList = new ArrayList<String>();
                    List<String> threeYearZgNumberList = new ArrayList<String>();
                    LinkedHashMap<String, Object> map4= new LinkedHashMap<String, Object>();
                    List<Map<String, Object>> threeYearList = new ArrayList<Map<String, Object>>();
                    if (type.equals("年龄")){
                        threeYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(threeYearAgo));
                    }else if (type.equals("学历")){
                        threeYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(threeYearAgo));
                    }else if (type.equals("职称")){
                        threeYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(threeYearAgo));
                    }else if (type.equals("专业")){
                        threeYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(threeYearAgo));
                    }else if (type.equals("性别")){
                        threeYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(threeYearAgo));
                    }
                    for (Map<String, Object> stringObjectMap : threeYearList) {
                        Object unitName = stringObjectMap.get("AGE_RANGE");
                        Object zgNumber = stringObjectMap.get("COUNT");
                        threeYearUnitNameList.add(unitName.toString());
                        threeYearZgNumberList.add(zgNumber.toString());
                    }
                    map4.put("name",threeYearUnitNameList);
                    map4.put("value",threeYearZgNumberList);
                    yearMap.put(threeYearAgo+"年",map4);
                    nameList.add(threeYearAgo+"年");
                    List<String> fourYearUnitNameList = new ArrayList<String>();
                    List<String> fourYearZgNumberList = new ArrayList<String>();
                    LinkedHashMap<String, Object> map5 = new LinkedHashMap<String, Object>();
                    List<Map<String, Object>> fourYearList = new ArrayList<Map<String, Object>>();
                    if (type.equals("年龄")){
                        fourYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(fourYearAgo));
                    }else if (type.equals("学历")){
                        fourYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(fourYearAgo));
                    }else if (type.equals("职称")){
                        fourYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(fourYearAgo));
                    }else if (type.equals("专业")){
                        fourYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(fourYearAgo));
                    }else if (type.equals("性别")){
                        fourYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(fourYearAgo));
                    }
                    for (Map<String, Object> stringObjectMap : fourYearList) {
                        Object unitName = stringObjectMap.get("AGE_RANGE");
                        Object zgNumber = stringObjectMap.get("COUNT");
                        fourYearUnitNameList.add(unitName.toString());
                        fourYearZgNumberList.add(zgNumber.toString());
                    }
                    map5.put("name",fourYearUnitNameList);
                    map5.put("value",fourYearZgNumberList);
                    yearMap.put(fourYearAgo+"年",map5);
                    nameList.add(fourYearAgo+"年");
                }
            }

        }catch (Exception exception){
            exception.printStackTrace();
            map.put("name", nameList);
            map.put("map", yearMap);
            return map;
        }
        map.put("name", nameList);
        map.put("map", yearMap);
        return map;
    }

    /**
     * 导出各单位研发项目总工数量分布情况
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportZgSlFbQk(Map<String, String> params, Integer pageNo, Integer pageSize){
        String statisticalDimension = params.get("statisticalDimension");
        String sortOrder = params.get("sortOrder");
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        if (statisticalDimension.equals("全集")) {
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getQjSl(sortOrder,yearCode);
            return qjSl;
        }else if (statisticalDimension.equals("微全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getWqjSl(sortOrder,yearCode);
            return qjSl;
        }else if (statisticalDimension.contains("总部微全集")){
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getZbWqj(sortOrder,yearCode);
            return qjSl;
        }else {
            List<Map<Object, Object>> qjSl = messageMaintenanceDao.getSfWqj(sortOrder,yearCode);
            return qjSl;
        }
    }

    /**
     * 导出年龄结构饼状图数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportAgeStructure(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> ageStructure = messageMaintenanceDao.getAgeStructure(yearCode);
        return ageStructure;
    }

    /**
     * 导出学历结构饼状图数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportXueLiStructure(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> xueLiStructure = messageMaintenanceDao.getXueLiStructure(yearCode);
        return xueLiStructure;
    }

    /**
     * 导出-职称结构饼状图-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportTitleStructure(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> titleStructure = messageMaintenanceDao.getTitleStructure(yearCode);
        return titleStructure;
    }

    /**
     * 导出-专业结构饼状图-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportProfessionalStructure(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> professionalStructure = messageMaintenanceDao.getProfessionalStructure(yearCode);
        return professionalStructure;
    }

    /**
     * 导出-性别结构饼状图-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportGenderStructure(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> genderStructure = messageMaintenanceDao.getGenderStructure(yearCode);
        return genderStructure;
    }

    /**
     * 导出-项目数量TOP-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportProjectNumberTop(Map<String, String> params, Integer pageNo, Integer pageSize){
        String top = params.get("top");
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> projectNumberTop = messageMaintenanceDao.getProjectNumberTop(Long.valueOf(top),yearCode);
        return projectNumberTop;
    }

    /**
     * 导出-时间跨度TOP-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportTimeSpanTop(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String top = params.get("top");
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> timeSpanTop = messageMaintenanceDao.getTimeSpanTop(Long.valueOf(top),yearCode);
        return timeSpanTop;
    }

    /**
     * 导出-发明专利TOP-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportInventionPatentTop(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String top = params.get("top");
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> timeSpanTop = messageMaintenanceDao.getInventionPatentTop(Long.valueOf(top),yearCode);
        return timeSpanTop;
    }

    /**
     * 导出-获奖TOP-数据
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportWinAnAwardTop(Map<String, String> params, Integer pageNo, Integer pageSize) {
        String top = params.get("top");
        String year = params.get("year");
        int nowyear = Calendar.getInstance().get(Calendar.YEAR);
        int yearnew = Integer.parseInt(year);
        String yearCode = "";
        if(yearnew > nowyear){
            yearCode = "TEMP";
        }else if(nowyear != yearnew){
            yearCode = yearToYearCode(yearnew);
        }
        List<Map<Object, Object>> timeSpanTop = messageMaintenanceDao.getWinAnAwardTop(Long.valueOf(top),yearCode);
        return timeSpanTop;
    }

    /**
     * 导出各研发单位项目总工数量分布预计变化情况
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportChangeSituation(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        String statisticalDimension = params.get("statisticalDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "预计变化情况",statisticalDimension);
        return list;
    }

    /**
     * 导出年龄结构柱状图
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportAgeSituation(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "年龄","");
        return list;
    }

    /**
     * 导出学历结构柱状图
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportXueLiSituation(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "学历","");
        return list;
    }

    /**
     * 导出职称结构柱状图
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportTechnicalTitleSituation(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "职称","");
        return list;
    }

    /**
     * 导出专业结构柱状图
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportProfessionalField(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "专业","");
        return list;
    }

    /**
     * 导出性别结构柱状图
     * @param params
     * @param pageNo
     * @param pageSize
     * @return
     */
    public List<Map<Object, Object>> exportGender(Map<String, String> params, Integer pageNo, Integer pageSize){
        String dataDimension = params.get("dataDimension");
        List<Map<Object, Object>> list = this.exportByDataDimension(dataDimension, "性别","");
        return list;
    }

    /**
     * 各研发单位项目总工数量分布预计变化情况-中的几个通用导出，根据type不同，查询不同sql
     * @param dataDimension
     * @param type
     * @return
     */
    public List<Map<Object, Object>> exportByDataDimension(String dataDimension,String type,String statisticalDimension){
        List<Map<Object, Object>> list = new ArrayList<Map<Object, Object>>();
        // 获取当前年份
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int previousYear = currentYear - 1;
        int twoYearsAgo = currentYear - 2;
        int threeYearAgo = currentYear - 3;
        int fourYearAgo = currentYear - 4;
        List<Map<String, Object>> currentYearList = new ArrayList<Map<String, Object>>();
        if (type.equals("年龄")){
            currentYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear("");
        }else if (type.equals("学历")){
            currentYearList = messageMaintenanceDao.getXueLiByYear("");
        }else if (type.equals("职称")){
            currentYearList = messageMaintenanceDao.getTechnicalTitleByYear("");
        }else if (type.equals("专业")){
            currentYearList = messageMaintenanceDao.getProfessionalFieldByYear("");
        }else if (type.equals("性别")){
            currentYearList = messageMaintenanceDao.getGenderByYear("");
        }
        if (type.equals("预计变化情况")){
            if(statisticalDimension.contains("总部微全集")){
                List<Map<Object, Object>> currentList = messageMaintenanceDao.getZbWqj("按部门","");
                for (Map<Object, Object> map : currentList) {
                    HashMap<Object, Object> hashMap = new HashMap<Object, Object>();
                    hashMap.put("NAME",map.get("UNIT_NAME"));
                    hashMap.put("ZGNUMBER",map.get("ZGNUMBER"));
                    list.add(hashMap);
                }
            }else{
                List<Map<Object, Object>> currentList = messageMaintenanceDao.getSfWqj("按部门","");
                for (Map<Object, Object> map : currentList) {
                    HashMap<Object, Object> hashMap = new HashMap<Object, Object>();
                    hashMap.put("NAME",map.get("UNIT_NAME"));
                    hashMap.put("ZGNUMBER",map.get("ZGNUMBER"));
                    list.add(hashMap);
                }
            }
        }else {
            for (Map<String, Object> stringObjectMap : currentYearList) {
                HashMap<Object, Object> hashMap = new HashMap<Object, Object>();
                hashMap.put("NAME",stringObjectMap.get("AGE_RANGE"));
                hashMap.put("ZGNUMBER",stringObjectMap.get("COUNT"));
                list.add(hashMap);
            }
        }
        try {
            if (type.equals("预计变化情况")){
                if(statisticalDimension.contains("总部微全集")){
                    List<Map<Object, Object>> previousYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(previousYear));
                    for (int i = 0; i < previousYearList.size(); i++) {
                        list.get(i).put("ONEYEARZGNUMBER",previousYearList.get(i).get("ZGNUMBER"));
                    }
                    if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                        List<Map<Object, Object>> twoYearsList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(twoYearsAgo));
                        for (int i = 0; i < twoYearsList.size(); i++) {
                            list.get(i).put("TWOYEARZGNUMBER",twoYearsList.get(i).get("ZGNUMBER"));
                        }
                        if (dataDimension.equals("5年数据对比")){
                            List<Map<Object, Object>> threeYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(threeYearAgo));
                            for (int i = 0; i < threeYearList.size(); i++) {
                                list.get(i).put("THREEYEARZGNUMBER",threeYearList.get(i).get("ZGNUMBER"));
                            }
                            List<Map<Object, Object>> fourYearList = messageMaintenanceDao.getZbWqj("按部门",yearToYearCode(fourYearAgo));
                            for (int i = 0; i < fourYearList.size(); i++) {
                                list.get(i).put("FOURYEARZGNUMBER",fourYearList.get(i).get("ZGNUMBER"));
                            }
                        }
                    }
                }else{
                    List<Map<Object, Object>> previousYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(previousYear));
                    for (int i = 0; i < previousYearList.size(); i++) {
                        list.get(i).put("ONEYEARZGNUMBER",previousYearList.get(i).get("ZGNUMBER"));
                    }
                    if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                        List<Map<Object, Object>> twoYearsList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(twoYearsAgo));
                        for (int i = 0; i < twoYearsList.size(); i++) {
                            list.get(i).put("TWOYEARZGNUMBER",twoYearsList.get(i).get("ZGNUMBER"));
                        }
                        if (dataDimension.equals("5年数据对比")){
                            List<Map<Object, Object>> threeYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(threeYearAgo));
                            for (int i = 0; i < threeYearList.size(); i++) {
                                list.get(i).put("THREEYEARZGNUMBER",threeYearList.get(i).get("ZGNUMBER"));
                            }
                            List<Map<Object, Object>> fourYearList = messageMaintenanceDao.getSfWqj("按部门",yearToYearCode(fourYearAgo));
                            for (int i = 0; i < fourYearList.size(); i++) {
                                list.get(i).put("FOURYEARZGNUMBER",fourYearList.get(i).get("ZGNUMBER"));
                            }
                        }
                    }
                }
            }else {
                List<Map<String, Object>> previousYearList = new ArrayList<Map<String, Object>>();
                if (type.equals("年龄")){
                    previousYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(previousYear));
                }else if (type.equals("学历")){
                    previousYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(previousYear));
                }else if (type.equals("职称")){
                    previousYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(previousYear));
                }else if (type.equals("专业")){
                    previousYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(previousYear));
                }else if (type.equals("性别")){
                    previousYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(previousYear));
                }
                for (int i = 0; i < previousYearList.size(); i++) {
                    list.get(i).put("ONEYEARZGNUMBER",previousYearList.get(i).get("COUNT"));
                }
                if (dataDimension.equals("3年数据对比") || dataDimension.equals("5年数据对比")){
                    List<Map<String, Object>> twoYearsList = new ArrayList<Map<String, Object>>();
                    if (type.equals("年龄")){
                        twoYearsList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(twoYearsAgo));
                    }else if (type.equals("学历")){
                        twoYearsList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(twoYearsAgo));
                    }else if (type.equals("职称")){
                        twoYearsList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(twoYearsAgo));
                    }else if (type.equals("专业")){
                        twoYearsList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(twoYearsAgo));
                    }else if (type.equals("性别")){
                        twoYearsList = messageMaintenanceDao.getGenderByYear(yearToYearCode(twoYearsAgo));
                    }
                    for (int i = 0; i < twoYearsList.size(); i++) {
                        list.get(i).put("TWOYEARZGNUMBER",twoYearsList.get(i).get("COUNT"));
                    }
                    if (dataDimension.equals("5年数据对比")){
                        List<Map<String, Object>> threeYearList = new ArrayList<Map<String, Object>>();
                        if (type.equals("年龄")){
                            threeYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(threeYearAgo));
                        }else if (type.equals("学历")){
                            threeYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(threeYearAgo));
                        }else if (type.equals("职称")){
                            threeYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(threeYearAgo));
                        }else if (type.equals("专业")){
                            threeYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(threeYearAgo));
                        }else if (type.equals("性别")){
                            threeYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(threeYearAgo));
                        }
                        for (int i = 0; i < threeYearList.size(); i++) {
                            list.get(i).put("THREEYEARZGNUMBER",threeYearList.get(i).get("COUNT"));
                        }
                        List<Map<String, Object>> fourYearList = new ArrayList<Map<String, Object>>();
                        if (type.equals("年龄")){
                            fourYearList = messageMaintenanceDao.getChiefEngineerDetailsByYear(yearToYearCode(fourYearAgo));
                        }else if (type.equals("学历")){
                            fourYearList = messageMaintenanceDao.getXueLiByYear(yearToYearCode(fourYearAgo));
                        }else if (type.equals("职称")){
                            fourYearList = messageMaintenanceDao.getTechnicalTitleByYear(yearToYearCode(fourYearAgo));
                        }else if (type.equals("专业")){
                            fourYearList = messageMaintenanceDao.getProfessionalFieldByYear(yearToYearCode(fourYearAgo));
                        }else if (type.equals("性别")){
                            fourYearList = messageMaintenanceDao.getGenderByYear(yearToYearCode(fourYearAgo));
                        }
                        for (int i = 0; i < fourYearList.size(); i++) {
                            list.get(i).put("FOURYEARZGNUMBER",fourYearList.get(i).get("COUNT"));
                        }
                    }
                }
            }
        }catch (Exception exception){
            exception.printStackTrace();
            return list;
        }
        return list;
    }

    public String sedimentData(Map<String, Object> formMap, Long processId, String staffAccount, String staffName) {
        //个人基本信息
        ChiefEngineerDetails chiefEngineerDetails = chiefEngineerDetailsService.getChiefEngineerDetailsByCode(staffAccount);
        if (chiefEngineerDetails == null){
            chiefEngineerDetails = new ChiefEngineerDetails();
            chiefEngineerDetails.setCreateTime(new Date());
        }
        chiefEngineerDetails.setChiefEngineerName(staffName);
        chiefEngineerDetails.setChiefEngineerCode(staffAccount);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String staffCode = (String) formMap.get("staffCode");
        chiefEngineerDetails.setEmployeeCode(staffCode);
        String researchAndDeUnit = (String) formMap.get("researchAndDeUnit");
        chiefEngineerDetails.setUnitId(Long.valueOf(researchAndDeUnit));
        ResearchDeUnit researchDeUnit = researchDeUnitService.get(Long.valueOf(researchAndDeUnit));
        if (researchDeUnit != null){
            chiefEngineerDetails.setUnitName(researchDeUnit.getUnitName());
        }
        String entryTime = (String) formMap.get("entryTime");

        String politicalStatus = (String) formMap.get("politicalStatus");
        chiefEngineerDetails.setPoliticalStatus(politicalStatus);
        String gender = (String) formMap.get("gender");
        chiefEngineerDetails.setGender(gender);
        String educationalBackground = (String) formMap.get("educationalBackground");
        chiefEngineerDetails.setEducationalBackground(educationalBackground);
        String dateOfBirth = (String) formMap.get("dateOfBirth");
        try {
            Date parse = sdf.parse(entryTime);
            Date date = sdf.parse(dateOfBirth);
            chiefEngineerDetails.setEntryTime(parse);
            chiefEngineerDetails.setDateOfBirth(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String technicalTitle = (String) formMap.get("technicalTitle");
        chiefEngineerDetails.setTechnicalTitle(technicalTitle);
        Object titleName = formMap.get("titleName");
        if (titleName != null){
            chiefEngineerDetails.setTitleName(titleName.toString());
        }else {
            chiefEngineerDetails.setTitleName("");
        }
        String professionalField = (String) formMap.get("professionalField");
        chiefEngineerDetails.setProfessionalField(professionalField);
        Long id1 = chiefEngineerDetails.getId();
        if (id1 == null){
            chiefEngineerDetails.setStates("生效");
        }
        //入选专家信息
        List<ProcessSelectedExpert> expertsList = processSelectedExpertService.findProcessSelectedExpertByProcess(processId);
        sedimentSelectedExpertDao.deleteSedimentSelectedExpertByStaffCode(staffAccount);
        if (expertsList != null && expertsList.size()>0){
            for (ProcessSelectedExpert processSelectedExpert : expertsList) {
                SedimentSelectedExpert expert = new SedimentSelectedExpert();
                expert.setStaffCode(staffAccount);
                expert.setSelectedExpertId(processSelectedExpert.getSelectedExpertId());
                expert.setNumOrder(processSelectedExpert.getNumOrder());
                sedimentSelectedExpertDao.save(expert);
            }
        }
        //项目信息
        List<ZgkProjectInformation> projectInformationList = zgkProjectInformationService.findZgkProjectInformationByProcess(processId);
        sedimentProjectInformationDao.deleteSedimentProjectInformation(staffAccount);
        if (projectInformationList != null && projectInformationList.size()>0){
            List<Date> dateList = new ArrayList<Date>();
            for (ZgkProjectInformation zgkProjectInformation : projectInformationList) {
                SedimentProjectInformation information = new SedimentProjectInformation();
                information.setStaffCode(staffAccount);
                information.setProjectKey(zgkProjectInformation.getProjectKey());
                information.setProjectName(zgkProjectInformation.getProjectName());
                information.setCompanyProject(zgkProjectInformation.getCompanyProject());
                information.setResearchUnitId(zgkProjectInformation.getResearchUnitId());
                information.setProjectPlanDate(zgkProjectInformation.getProjectPlanDate());
                dateList.add(zgkProjectInformation.getProjectCompleteDate());
                information.setProjectCompleteDate(zgkProjectInformation.getProjectCompleteDate());
                information.setConclusionPlanDate(zgkProjectInformation.getConclusionPlanDate());
                information.setConclusionCompleteDate(zgkProjectInformation.getConclusionCompleteDate());
                information.setProjectLeader(zgkProjectInformation.getProjectLeader());
                information.setSubProjectLeader(zgkProjectInformation.getSubProjectLeader());
                information.setKeyAreas(zgkProjectInformation.getKeyAreas());
                information.setProjectType(zgkProjectInformation.getProjectType());
                information.setProjectBusiness(zgkProjectInformation.getProjectBusiness());
                information.setFileLinkId(zgkProjectInformation.getFileLinkId());
                information.setSortOrder(zgkProjectInformation.getSortOrder());
                sedimentProjectInformationDao.save(information);
                Long zgkProjectInformationId = zgkProjectInformation.getId();
                List<SubTopicInformation> topicInformationList = subTopicInformationService.getByProjectInformationId(zgkProjectInformationId);
                if (topicInformationList != null && topicInformationList.size()>0){
                    Long id = information.getId();
                    for (SubTopicInformation subTopicInformation : topicInformationList) {
                        SedimentSubtopicInformation sedimentSubtopicInformation = new SedimentSubtopicInformation();
                        sedimentSubtopicInformation.setProjectInformationId(id);
                        sedimentSubtopicInformation.setSubProjectCode(subTopicInformation.getSubProjectCode());
                        sedimentSubtopicInformation.setSubProjectName(subTopicInformation.getSubProjectName());
                        sedimentSubtopicInformation.setTopicName(subTopicInformation.getTopicName());
                        sedimentSubtopicInformation.setNumber(subTopicInformation.getNumber());
                        sedimentTopicInformationDaoService.save(sedimentSubtopicInformation);
                    }
                }
            }
            Collections.sort(dateList);
            Date firstDate = dateList.get(0);
            chiefEngineerDetails.setFirstProjectComplete(firstDate);
        }
        //授权发明专利信息
        List<ZgkInventionPatent> inventionPatentList = zgkInventionPatentService.findZgkInventionPatentByProcess(processId);
        sedimentInventionPatentDao.deleteSedimentInventionPatent(staffAccount);
        if (inventionPatentList != null && inventionPatentList.size()>0){
            chiefEngineerDetails.setInventionPatentNumber((long) inventionPatentList.size());
            for (ZgkInventionPatent inventionPatent : inventionPatentList) {
                SedimentInventionPatent patent = new SedimentInventionPatent();
                patent.setStaffCode(staffAccount);
                patent.setApplicationNumber(inventionPatent.getApplicationNumber());
                patent.setProjectTitle(inventionPatent.getProjectTitle());
                patent.setOriginalApplicant(inventionPatent.getOriginalApplicant());
                patent.setFilingDate(inventionPatent.getFilingDate());
                patent.setFirstApplicant(inventionPatent.getFirstApplicant());
                patent.setInventor(inventionPatent.getInventor());
                patent.setInventorRanking(inventionPatent.getInventorRanking());
                patent.setGrantDate(inventionPatent.getGrantDate());
                patent.setSimpleLegalStatus(inventionPatent.getSimpleLegalStatus());
                patent.setFileLinkId(inventionPatent.getFileLinkId());
                patent.setSortOrder(inventionPatent.getSortOrder());
                sedimentInventionPatentDao.save(patent);
            }
        }
        //获奖信息
        List<ZgkAwardInformation> awardInformationList = zgkAwardInformationService.findZgkAwardInformationByProcess(processId);
        sedimentAwardInformationDao.deleteSedimentAwardInformation(staffAccount);
        if (awardInformationList != null && awardInformationList.size()>0){
            chiefEngineerDetails.setAwardNumber((long) awardInformationList.size());
            for (ZgkAwardInformation awardInformation : awardInformationList) {
                SedimentAwardInformation information = new SedimentAwardInformation();
                information.setStaffCode(staffAccount);
                information.setUnitName(awardInformation.getUnitName());
                information.setResearchUnitId(awardInformation.getResearchUnitId());
                information.setCategorys(awardInformation.getCategorys());
                information.setProjectName(awardInformation.getProjectName());
                information.setAwardLevel(awardInformation.getAwardLevel());
                information.setAwardDepartment(awardInformation.getAwardDepartment());
                information.setAwardTime(awardInformation.getAwardTime());
                information.setAwardName(awardInformation.getAwardName());
                information.setAwardGrade(awardInformation.getAwardGrade());
                information.setAdditionalRemarks(awardInformation.getAdditionalRemarks());
                information.setAwardee(awardInformation.getAwardee());
                information.setRemark(awardInformation.getRemark());
                information.setFileLinkId(awardInformation.getFileLinkId());
                information.setSortOrder(awardInformation.getSortOrder());
                information.setAwardeeSort(awardInformation.getAwardeeSort());
                sedimentAwardInformationDao.save(information);
            }
        }
        chiefEngineerDetails.setProcessId(processId);
        chiefEngineerDetails.setChangeTime(new Date());
        chiefEngineerDetailsService.save(chiefEngineerDetails);
        return null;
    }

    public List<Map<String, Object>> submitCheck(String staffCode) {
        List<Map<String, Object>> list = messageMaintenanceDao.submitCheck(staffCode);
        return list;
    }

    public Page queryInnovateProject(int pageNo, int pageSize, Map<String, String> params) {
        Page<HashMap<String, Object>> workloadReport = messageMaintenanceDao.queryInnovateProject(params, pageNo, pageSize);
        List<HashMap<String, Object>> list = workloadReport.getData();
        if (list.size() > 0) {
            for (Map<String, Object> map : list) {
                String researchanddeunitData = (String) map.get("RESEARCHANDDEUNIT");
                String formtemplate_ = (String) map.get("FORMTEMPLATE_");
                String projectManagerCode = (String) map.get("PROJECTMANAGERCODE");
                String processId = map.get("PROCESS_ID") + "";
                String researchAndDeUnit = null;
                /*if (researchanddeunitData == null) {
                    if ("否".equals(formtemplate_)) {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit1");
                    } else {
                        researchAndDeUnit = (String) formDataService.getProcessFieldValue(Long.valueOf(processId), "researchAndDeUnit");
                    }
                } else {
                    //判断是否可以转换为数字类型
                    researchAndDeUnit = researchanddeunitData;
                    if (pattern.matcher(researchAndDeUnit).matches()) {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    } else {
                        List<String> unit = innovateBudgetSearchservice.getUnit(researchAndDeUnit);
                        if (unit.size() > 0) {
                            researchAndDeUnit = unit.get(0);
                        }
                    }
                }
                map.put("YFDW", researchAndDeUnit);*/
                try {
                    String currentStaffAccount = userCenterService.getCurrentStaffAccount();
                    if (!currentStaffAccount.equals(projectManagerCode)) {
                        map.put("STATUS", "0");
                    }
                } catch (NotLoginException e) {
                    e.printStackTrace();
                }
            }
        }
        return workloadReport;
    }

    /**
     * 查询出一定时间范围内的，正常关闭的创新项目，给项目负责人和子课题负责人发送待办
     * @param beginTime
     * @param endTime
     * @return
     */
    public String createByTimeRange(String beginTime,String endTime) {
        List<Map<String, String>> mapList = messageMaintenanceDao.createByTimeRange(beginTime, endTime);
        if (mapList.size()>0){
            HashSet hashSet = new HashSet();
            for (Map<String, String> stringObjectMap : mapList) {
                Object id = stringObjectMap.get("ID_");//查询出来的流程id
                String budgetLeader = (String) formDataService.getProcessFieldValue(Long.valueOf(id.toString()), "budgetLeader");//项目负责人
                hashSet.add(budgetLeader);
                List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(Long.valueOf(id.toString()));
                if (workloadInfos != null && workloadInfos.size()>0) {
                    //说明有子课题负责人
                    for (InnovateProblem workloadInfo : workloadInfos) {
                        String staffAccount = workloadInfo.getStaffAccount();
                        hashSet.add(staffAccount);
                    }
                }
            }
            if (hashSet.size()>0){
                for (Object o : hashSet) {
                    String staffAccount = o.toString();
                    this.createFlowByAccount(staffAccount);
                }
            }
        }
        return "success";
    }

    public String createFlowByAccount(String staffAccount){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        List<Map<Object, Object>> list = messageMaintenanceConfirmDao.haveInTransitDocuments(staffAccount);
        if (list.size()==0) {
            String format = dateFormat.format(new Date());//时间戳
            String staffName = userCenterService.getStaff(staffAccount).getName();
            String processTitle=format+"总工信息维护-"+staffName;

            //说明不存在在途单
            HashMap<String, Object> formData = new HashMap<String, Object>();
            formData.put("systemCreate","是");
            formData.put("staffAccount",staffAccount);
            formData.put("&title",processTitle);
            Long newProcessId = null;
            try {
                newProcessId = processService.create("总工信息维护流程", -1L, formData);
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
            ProcessInfo processInfo = processService.get(newProcessId);
            String serial = this.nextSerial("ZG-");

            processInfo.setKey(serial);
            processInfo.setTitle(processTitle);
            processService.update(processInfo);
            //修改流转日志
            List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(processInfo.getId());
            ProcessLog processLog=null;
            if (logList.size() > 0) {
                processLog = logList.get(logList.size() - 1);
            }
            processLog.setOperator("系统");
            processLog.setOptMsg("发起工单，工单编号："+serial);
            processLogService.update(processLog);
            return newProcessId.toString();
        }else {
            return staffAccount+"账号下存在在途单，不能发起总工信息维护流程";
        }
    }

    public InnovateConfigRole getInnovateConfigRoleByFlow(String province, String city, String account,String roleName, String flowName) {
        return messageMaintenanceDao.getInnovateConfigRoleByAccount(province, city, account,roleName, flowName);
    }
    public List<Map<String, String>> checkProjectName(String projectName) {
        return messageMaintenanceDao.checkProjectName(projectName);
    }



    /**
     * 将数字转换为对应的字母组合
     * @param number 输入的数字（如 2024）
     * @return 对应的字母（如 "CACE"）
     */
    public static String yearToYearCode(int number) {
        // 数字到字母的映射表（0→a, 1→b, ..., 9→j）
        char[] DIGIT_TO_LETTER = { 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J'};

        String numStr = String.valueOf(number);
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < numStr.length(); i++) {
            char digitChar = numStr.charAt(i);
            int digit = Character.getNumericValue(digitChar);

            if (digit >= 0 && digit <= 9) {
                result.append(DIGIT_TO_LETTER[digit]);
            } else {
                throw new IllegalArgumentException("输入必须为纯数字！");
            }
        }

        return result.toString();
    }

    public Map<String, Object> sedimentData(String processId,String fileLinkId) {
        Map<String,Object> resMap = new HashMap<String,Object>();
        List<Attach> attachList = fileService.getAttachList(processId);
        try {
            if (attachList != null){
                for (Attach attach : attachList) {
                    DataCompareAttach dataCompareAttach = new DataCompareAttach();
                    dataCompareAttach.setAttachId_(attach.getAttachId());
                    dataCompareAttach.setCreateTime_(new Date());
                    dataCompareAttach.setFileName_(fileLinkId);
                    dataCompareAttach.setStates_("1");
                    dataCompareAttachDao.save(dataCompareAttach);
                }
            }
            List<InnovateProblem> workloadInfos = innovateProblemDao.getDataByProcessId(Long.valueOf(processId));
            if (workloadInfos != null && workloadInfos.size()>0){
                List<Map<String, Object>> result1 = new ArrayList<Map<String, Object>>();
                StringBuilder subProjectLeaderBuilder = new StringBuilder();
                for (InnovateProblem workloadInfo : workloadInfos) {
                    Map<String, Object> map1 = new HashMap<String, Object>();
                    map1.put("personInChargeCode", workloadInfo.getStaffAccount());
                    map1.put("personInCharge", workloadInfo.getStaffName());
                    map1.put("topicName", workloadInfo.getProblemName());
                    result1.add(map1);
                    // 拼接 staffAccount
                    if (subProjectLeaderBuilder.length() > 0) {
                        subProjectLeaderBuilder.append(",");
                    }
                    subProjectLeaderBuilder.append(workloadInfo.getStaffAccount());
                }
                String subProjectLeader = subProjectLeaderBuilder.toString();
                resMap.put("subProjectLeader", subProjectLeader);
                resMap.put("subtopicNameValue",result1);
            }
            resMap.put("result","success");
        }catch (Exception e){
            e.printStackTrace();
            resMap.put("result","fail");
        }
        return resMap;
    }

    public void sedimentActualEndTime(Long processId) {
        try {
            ProjectScheduleManage projectScheduleManage = projectScheduleManagementService.findByProcessId(processId);
            if (projectScheduleManage != null){
                Date antualEndDate = projectScheduleManage.getAntualEndDate();
                String cxProcessId = projectScheduleManage.getCxProcessId();
                if (StringUtils.isNotEmpty(cxProcessId)){
                    ProcessInfo processInfo = processService.get(Long.valueOf(cxProcessId));
                    if (processInfo != null){
                        String title = processInfo.getTitle();
                        List<ZgkProjectInformation> list = zgkProjectInformationService.findZgkProjectInformationByTitle(title);
                        if (list != null && list.size()>0){
                            for (ZgkProjectInformation zgkProjectInformation : list) {
                                zgkProjectInformation.setConclusionCompleteDate(antualEndDate);
                                zgkProjectInformationService.update(zgkProjectInformation);
                            }
                        }
                        List<SedimentProjectInformation> sedimentProjectInformationList = sedimentProjectInformationDao.findSedimentProjectInformationByTitle(title);
                        if (sedimentProjectInformationList != null && sedimentProjectInformationList.size()>0){
                            for (SedimentProjectInformation sedimentProjectInformation : sedimentProjectInformationList) {
                                sedimentProjectInformation.setConclusionCompleteDate(antualEndDate);
                                sedimentProjectInformationDao.update(sedimentProjectInformation);
                            }
                        }
                    }
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public List<Map<String, String>> checkProjectNameKey(String projectName,String projectKey) {
        List<Map<String, String>> list = messageMaintenanceDao.checkProjectNameKey(projectName, projectKey);
        return list;
    }
}
