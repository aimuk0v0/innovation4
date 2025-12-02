package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.alibaba.fastjson.JSON;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AuditSummaryDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationCityNumDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationIncomeDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.dao.AwardConfigurationPatentDao;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AuditSummary;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardConfigurationCityNum;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardConfigurationIncome;
import com.ultra.uflow.extend.innovatev4.awardCeremony.model.AwardConfigurationPatent;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.transform.Transformers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * Description:评奖配置
 * </p>
 *
 * @author lsl
 */
@Service
@Transactional
public class AuditConfigurationService extends BaseService<Serializable> {
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Autowired
    private AwardConfigurationCityNumDao awardConfigurationCityNumDao;
    @Autowired
    private AwardConfigurationPatentDao awardConfigurationPatentDao;

    @Autowired
    private AwardConfigurationIncomeDao awardConfigurationIncomeDao;
    @Override
    protected BaseDao<Serializable> getDao() {
        return null;
    }


    public List<Map<String, Object>> getAwardConfigurationCity(String province) {
        List<Map<String, Object>> awardConfigurationCity = awardConfigurationCityNumDao.getAwardConfigurationCity(province);
        List<String> provinces = awardConfigurationCityNumDao.loadProvinces();
        if (awardConfigurationCity.size()>0){
            for (Map<String, Object> map : awardConfigurationCity) {
                map.put("caozuo","1");
                map.put("cityList",provinces);
            }
        }

        return awardConfigurationCity;
    }
    public List<Map<String, Object>> getAwardConfigurationIncome(String province) {
        List<Map<String, Object>> awardConfigurationIncome = awardConfigurationCityNumDao.getAwardConfigurationIncome(province);
        List<String> provinces = awardConfigurationCityNumDao.loadProvinces();
        if (awardConfigurationIncome.size()>0){
            for (Map<String, Object> map : awardConfigurationIncome) {
                map.put("caozuo","1");
                map.put("cityList",provinces);
            }
        }
        return awardConfigurationIncome;
    }
    public List<Map<String, Object>> getAwardConfigurationPatent(String year) {
        List<Map<String, Object>> awardConfigurationPatent = awardConfigurationCityNumDao.getAwardConfigurationPatent(year);
        List<String> year1 = this.getYear();
        if (awardConfigurationPatent.size()>0){
            for (Map<String, Object> map : awardConfigurationPatent) {
                map.put("caozuo","1");
                map.put("cityList",year1);
            }
        }
        return awardConfigurationPatent;
    }

    /**
     * 修改地市
     * @param data
     * @return
     */
    public Map<String, Object> updateAwardConfigurationCity(String data) {
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID_").toString();
        String province = (String) da.get("PROVINCE");
        String cityNumber =  da.get("CITY_NUMBER").toString();
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> awardConfigurationCity = awardConfigurationCityNumDao.getAwardConfigurationCity(province);
        if (awardConfigurationCity.size()>0){
            for (Map<String, Object> map : awardConfigurationCity) {
                String id_1 = map.get("ID_").toString();
                if (!id_.equalsIgnoreCase(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","省分["+province+"]已经存在,请确认!!");
                    return hashMap;
                }
            }

        }
        AwardConfigurationCityNum awardConfigurationCityNum;
        try {
            if (id_.contains("news")){
                 awardConfigurationCityNum = new AwardConfigurationCityNum();
                awardConfigurationCityNum.setCityNumber(Long.valueOf(cityNumber));
                awardConfigurationCityNum.setProvince(province);
            }else {
                awardConfigurationCityNum=awardConfigurationCityNumDao.get(Long.valueOf(id_));
                awardConfigurationCityNum.setCityNumber(Long.valueOf(cityNumber));
                awardConfigurationCityNum.setProvince(province);
            }
            awardConfigurationCityNumDao.saveOrUpdate(awardConfigurationCityNum);
            hashMap.put("code","200");
            hashMap.put("message","保存成功!!");
        } catch (NumberFormatException e) {
            hashMap.put("code","500");
            hashMap.put("message","保存失败,请联系管理员!!");
            e.printStackTrace();
        }


        return hashMap;
    }

    /**
     * 修改专利
     * @param data
     * @return
     */
    public Map<String, Object> updateAwardConfigurationPatent(String data) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID_").toString();
        String patentYear = (String) da.get("PATENT_YEAR");
        String patentDate =  da.get("PATENT_DATE").toString();
        Date parsedDate = dateFormat.parse(patentDate);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> awardConfigurationCity = awardConfigurationCityNumDao.getAwardConfigurationPatent(patentYear);
        if (awardConfigurationCity.size()>0){
            for (Map<String, Object> map : awardConfigurationCity) {
                String id_1 = map.get("ID_").toString();
                if (!id_.equalsIgnoreCase(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","年份["+patentYear+"]已经存在,请确认!!");
                    return hashMap;
                }
            }

        }
        AwardConfigurationPatent awardConfigurationPatent;
        try {
            if (id_.contains("news")){
                awardConfigurationPatent = new AwardConfigurationPatent();
                awardConfigurationPatent.setPatentYear(patentYear);
                awardConfigurationPatent.setPatentDate(parsedDate);
            }else {
                awardConfigurationPatent= awardConfigurationPatentDao.get(Long.valueOf(id_));
                awardConfigurationPatent.setPatentYear(patentYear);
                awardConfigurationPatent.setPatentDate(parsedDate);
            }
            awardConfigurationPatentDao.saveOrUpdate(awardConfigurationPatent);
            hashMap.put("code","200");
            hashMap.put("message","保存成功!!");
        } catch (NumberFormatException e) {
            hashMap.put("code","500");
            hashMap.put("message","保存失败,请联系管理员!!");
            e.printStackTrace();
        }


        return hashMap;
    }

    /**
     * 修改营业
     * @param data
     * @return
     * @throws ParseException
     */
    public Map<String, Object> updateAwardConfigurationIncome(String data) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        com.alibaba.fastjson.JSONObject da= JSON.parseObject(data);
        String id_ = da.get("ID_").toString();
        String province = (String) da.get("PROVINCE");
        String jobNumber =  da.get("JOB_NUMBER").toString();
        String yesteryearTurnover =  da.get("YESTERYEAR_TURNOVER").toString();
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        List<Map<String, Object>> awardConfigurationIncomeList = awardConfigurationCityNumDao.getAwardConfigurationIncome(province);
        if (awardConfigurationIncomeList.size()>0){
            for (Map<String, Object> map : awardConfigurationIncomeList) {
                String id_1 = map.get("ID_").toString();
                if (!id_.equalsIgnoreCase(id_1)){
                    hashMap.put("code","500");
                    hashMap.put("message","省分["+province+"]已经存在,请确认!!");
                    return hashMap;
                }
            }

        }
        AwardConfigurationIncome awardConfigurationIncome;
        try {
            if (id_.contains("news")){
                awardConfigurationIncome = new AwardConfigurationIncome();
                awardConfigurationIncome.setJobNumber(Long.valueOf(jobNumber));
                awardConfigurationIncome.setProvince(province);
                BigDecimal bigDecimal = new BigDecimal(yesteryearTurnover);
                BigDecimal bigDecimal1 = bigDecimal.setScale(2);
                awardConfigurationIncome.setYesteryearTurnover(bigDecimal1);
            }else {
                awardConfigurationIncome= awardConfigurationIncomeDao.get(Long.valueOf(id_));
                awardConfigurationIncome.setJobNumber(Long.valueOf(jobNumber));
                awardConfigurationIncome.setProvince(province);
                BigDecimal bigDecimal = new BigDecimal(yesteryearTurnover);
                BigDecimal bigDecimal1 = bigDecimal.setScale(2);
                awardConfigurationIncome.setYesteryearTurnover(bigDecimal1);
            }
            awardConfigurationIncomeDao.saveOrUpdate(awardConfigurationIncome);
            hashMap.put("code","200");
            hashMap.put("message","保存成功!!");
        } catch (NumberFormatException e) {
            hashMap.put("code","500");
            hashMap.put("message","保存失败,请联系管理员!!");
            e.printStackTrace();
        }


        return hashMap;
    }

    public List<Map<String, Object>> loadProvince(String  type) {
        List<Map<String, Object>> provinces =  awardConfigurationCityNumDao.getProvinces();
        if ("1".equals(type)){
            List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

            if (provinces != null) {
                for (Map<String, Object> map : provinces) {
                    Map<String, Object> dv = new HashMap<String, Object>();
                    String province = (String) map.get("PROVINCE_");
                    dv.put("id", province);
                    dv.put("name", province);
                    result.add(dv);
                }
            }
            return result;
        }else {
            return provinces;
        }

    }

    public List<String> loadProvinces(String  type) {
        List<String> list = awardConfigurationCityNumDao.loadProvinces();

        if ("1".equals(type)) {
            List<Map<String, Object>> awardConfigurationCity = this.getAwardConfigurationIncome(null);
            Set<String> provincesSet = new HashSet<String>();
            for (Map<String, Object> map : awardConfigurationCity) {
                String province = (String) map.get("PROVINCE");
                if (province != null && !"".equals(province.trim())) {
                    provincesSet.add(province.trim());
                }
            }

            Iterator<String> iterator = list.iterator();
            while (iterator.hasNext()) {
                String province = iterator.next();
                if (provincesSet.contains(province)) {
                    iterator.remove(); // 使用迭代器的remove方法
                }
            }
        }else {
            //地市分公司数量

            List<Map<String, Object>> awardConfigurationCity = this.getAwardConfigurationCity(null);
            Set<String> provincesSet = new HashSet<String>();
            for (Map<String, Object> map : awardConfigurationCity) {
                String province = (String) map.get("PROVINCE");
                if (province != null && !"".equals(province.trim())) {
                    provincesSet.add(province.trim());
                }
            }

            Iterator<String> iterator = list.iterator();
            while (iterator.hasNext()) {
                String province = iterator.next();
                if (provincesSet.contains(province)) {
                    iterator.remove(); // 使用迭代器的remove方法
                }
            }
        }
        return list;

    }

    public List<String> getYear(){
        Calendar cal = Calendar.getInstance();
        ArrayList<String> list = new ArrayList<String>();
        int year = cal.get(Calendar.YEAR);
        for (int i = -5; i <= 5; i++) {
            list.add((year+i)+"年");
        }
        return list;
    }




}
