package com.ultra.uflow.extend.innovatev4.innovateproject.service;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.ultra.uflow.common.dao.BaseDao;
import com.ultra.uflow.common.service.BaseService;
import com.ultra.uflow.core.form.model.ProcessFormData;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.extend.innovatev4.innovateproject.dao.InnovateSiteDao;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovateSite;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
 * 2025年 08 月 06日   22:17         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InnovateSiteService extends BaseService<InnovateSite> {
    @Autowired
    private InnovateSiteDao innovateSiteDao;
    @Autowired
    private UserCenterService userCenterService;
    @Autowired
    private FormDataService formDataService;

    @Override
    protected BaseDao<InnovateSite> getDao() {
        return innovateSiteDao;
    }


    public Object getInnovateSiteJsons(Long processId) {
        List<InnovateSite> workloadInfos = innovateSiteDao.getDataByProcessId(processId);
        if (workloadInfos != null) {
            return JSON.toJSONString(workloadInfos);
        }
        return null;
    }

    public List<InnovateSite> getDataByProcessId(Long processId,String type) {
        if ("1".equals(type)){
            //未删除的
            List<InnovateSite> list = innovateSiteDao.getDataByProcessId(processId);
            return list;
        }else {
            //所有的数据,创新项目变更用到
            List<InnovateSite> list = innovateSiteDao.getDataByProcessIdAll(processId);
            return list;
        }

    }

    public void addInnovateSiteTable(Long processId,  String value) {
            boolean datas = StringUtils.contains(value, "datas");
            boolean flag=false;
            if (datas) {
                Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
                if (valueMap != null && !valueMap.isEmpty()) {
                    List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                    InnovateSite innovateSite = null;
                    if (valueList != null && !valueList.isEmpty()) {
                        if (valueList.get(0) != null) {
                            for (Map<String, Object> values : valueList) {

                                Object Id = values.get("id");
                                Object involveSite = values.get("involveSite");
                                Object siteType = values.get("siteType");
                                Object siteNumber = values.get("siteNumber");
                                Object del = values.get("del");

                                if (!"".equals(involveSite)){
                                    if ("否".equals(involveSite)){
                                        //批量修改为删除状态
                                        List<InnovateSite> innovateSiteList = innovateSiteDao.getDataByProcessId(processId);
                                        if (innovateSiteList.size()>0){
                                            for (InnovateSite innovateSiteAll : innovateSiteList) {
                                                innovateSiteAll.setDelStatus("2");
                                            }
                                        }
                                        this.batchUpdate(innovateSiteList);
                                        break;
                                    }
                                }



                                //删除状态是空
                                if ("".equals(del)) {

                                    //主键ID是空
                                    if ("".equals(Id)) {
                                        innovateSite = new InnovateSite();
                                    } else {
                                        //主键ID不是空
                                        innovateSite = innovateSiteDao.get(Long.valueOf(Id.toString()));
                                    }
                                    innovateSite.setDelStatus("1");
                                    if (!"".equals(siteType)) {
                                        innovateSite.setSiteType(siteType.toString());
                                    }
                                    if (!"".equals(siteNumber)) {
                                        innovateSite.setSiteNumber(siteNumber.toString());
                                    }
                                } else {
                                    if (!"".equals(Id)) {
                                        innovateSite = innovateSiteDao.get(Long.valueOf(Id.toString()));
                                        innovateSite.setDelStatus("2");
                                    }
                                }
                                innovateSite.setProcessId(processId);
                                innovateSiteDao.saveOrUpdate(innovateSite);

                            }
                        }
                    }else {
                        //批量修改为删除状态
                        List<InnovateSite> innovateSiteList = innovateSiteDao.getDataByProcessId(processId);
                        if (innovateSiteList.size()>0){
                            for (InnovateSite innovateSiteAll : innovateSiteList) {
                                innovateSiteAll.setDelStatus("2");
                            }
                        }
                        this.batchUpdate(innovateSiteList);
                    }
                }
            }



    }

    public void addInnovateSiteTableUpdate(Long processId,  String value) {

            boolean datas = StringUtils.contains(value, "datas");
            boolean flag = false;
            if (datas) {
                Map<String, Object> valueMap = JSONArray.parseObject(value, Map.class);
                if (valueMap != null && !valueMap.isEmpty()) {
                    List<Map<String, Object>> valueList = (List<Map<String, Object>>) valueMap.get("datas");
                    InnovateSite innovateSite = null;
                    if (valueList != null && !valueList.isEmpty()) {
                        if (valueList.get(0) != null) {
                            for (Map<String, Object> values : valueList) {

                                Object Id = values.get("id");
                                Object siteType = values.get("siteType");
                                Object siteNumber = values.get("siteNumber");
                                Object del = values.get("del");
                                Object involveSite = values.get("involveSite");
                                Object firstStatus = values.get("firstStatus");

                                if (!"".equals(involveSite)){
                                    if ("否".equals(involveSite)){
                                        //批量修改为删除状态
                                        List<InnovateSite> innovateSiteList = innovateSiteDao.getDataByProcessId(processId);
                                        if (innovateSiteList.size()>0){
                                            for (InnovateSite innovateSiteAll : innovateSiteList) {
                                                innovateSiteAll.setDelStatus("2");
                                            }
                                        }
                                        this.batchUpdate(innovateSiteList);
                                        break;
                                    }
                                }



                                //删除状态是空
                                if ("".equals(del)) {
                                    //主键ID是空
                                    if ("".equals(Id)) {
                                        innovateSite = new InnovateSite();
                                    } else {
                                        //主键ID不是空
                                        innovateSite = innovateSiteDao.get(Long.valueOf(Id.toString()));
                                    }
                                    if (!"".equals(siteType)) {
                                        innovateSite.setSiteType(siteType.toString());
                                    }
                                    if (!"".equals(siteNumber)) {
                                        innovateSite.setSiteNumber(siteNumber.toString());
                                    }
                                    if (!"".equals(firstStatus)){
                                        innovateSite.setFirstStatus(firstStatus.toString());
                                    }
                                    innovateSite.setDelStatus("1");
                                } else {
                                    if (!"".equals(Id)) {
                                        innovateSite = innovateSiteDao.get(Long.valueOf(Id.toString()));
                                        innovateSite.setDelStatus("2");
                                    }
                                }
                                innovateSite.setProcessId(processId);
                                innovateSiteDao.saveOrUpdate(innovateSite);

                            }
                        }
                    }else {
                        //批量修改为删除状态
                        List<InnovateSite> innovateSiteList = innovateSiteDao.getDataByProcessId(processId);
                        if (innovateSiteList.size()>0){
                            for (InnovateSite innovateSiteAll : innovateSiteList) {
                                innovateSiteAll.setDelStatus("2");
                            }
                        }
                        this.batchUpdate(innovateSiteList);
                    }
                }
            }


    }

    public InnovateSite getDataByProcessId(Long processId,Long cxProcessId,Long siteId) {
        return innovateSiteDao.getDataByProcessId(processId,cxProcessId, siteId);
    }
    }
