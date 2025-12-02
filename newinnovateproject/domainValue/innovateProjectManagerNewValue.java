/*
 * FileName: SelectSystemValue.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.newinnovateproject.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesTree;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.Innovatev4Project;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目项目经理审批人下拉框(搜索框)
 * </p>
 *
 * @author lsl
 * @version 4.1

 * <p>
 * History: 
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2024年5月24日 下午7:42:12          lsl       4.1         To create
 * </p>
 *
 * @since 
 * @see     
 */
public class innovateProjectManagerNewValue implements IFilterDomainValuesTree {
    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");
    private final ProcessService processService = (ProcessService) Constants.WEB_APPLICATION_CONTEXT.getBean("processService");

    @Override
    public List<DomainValue> filter(long processId, long taskId, Map<String, Object> formDataMap, String id) {
        ProcessInfo pi = processService.get(processId);
        Staff currentStaff=null;
        if(pi == null){
            try {
                currentStaff = userCenterService.getCurrentStaff();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
        }else{
            currentStaff = userCenterService.getStaff(pi.getCreator());
        }
        String province = currentStaff.getProvince();
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                DomainValue domainValue = new DomainValue();
                domainValue.setValue(staffCodeSum[i]);
                domainValue.setWay(staffCodeName[i]);
                domainValue.setValueMeaning(staffCodeName[i]);
                result.add(domainValue);
            }
            return result;
        }
        return result;
    }

    @Override
    public List<DomainValue> search(long processId, long taskId, Map<String, Object> formDataMap, String searchStr) {
        ProcessInfo pi = processService.get(processId);
        Staff currentStaff=null;
        if(pi == null){
            try {
                currentStaff = userCenterService.getCurrentStaff();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
        }else{
            currentStaff = userCenterService.getStaff(pi.getCreator());
        }
        String province = currentStaff.getProvince();
        List<DomainValue> result = new ArrayList<DomainValue>();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                if (StringUtils.isNotEmpty(searchStr)){
                    if (staffCodeName[i].contains(searchStr)){
                        DomainValue domainValue = new DomainValue();
                        domainValue.setValue(staffCodeSum[i]);
                        domainValue.setWay(staffCodeName[i]);
                        domainValue.setValueMeaning(staffCodeName[i]);
                        result.add(domainValue);
                    }
                }else {
                    DomainValue domainValue = new DomainValue();
                    domainValue.setValue(staffCodeSum[i]);
                    domainValue.setWay(staffCodeName[i]);
                    domainValue.setValueMeaning(staffCodeName[i]);
                    result.add(domainValue);
                }

            }
            return result;
        }
        return result;
    }

    @Override
    public List<DomainValue> find(long processId, long taskId, Map<String, Object> formDataMap, String selectId) {
        List<DomainValue> users = new ArrayList<DomainValue>();

        ProcessInfo pi = processService.get(processId);
        Staff currentStaff=null;
        if(pi == null){
            try {
                currentStaff = userCenterService.getCurrentStaff();
            } catch (NotLoginException e) {
                e.printStackTrace();
            }
        }else{
            currentStaff = userCenterService.getStaff(pi.getCreator());
        }
        String province = currentStaff.getProvince();
        List<InnovateConfigRole> innovateConfigRoleList = innovateConfigRoleService.getInnovateConfigRoleByDept(province, "项目经理");
        if (innovateConfigRoleList.size()>0){
            String[] staffCodeSum = innovateConfigRoleList.get(0).getAccount().split(",");
            String[] staffCodeName = innovateConfigRoleList.get(0).getAccountName().split(",");
            for(int i=0;i<staffCodeSum.length;i++){
                if (StringUtils.isNotEmpty(selectId)){
                    if (staffCodeSum[i].equals(selectId)){
                        DomainValue domainValue = new DomainValue();
                        domainValue.setValue(selectId);
                        domainValue.setValueMeaning(staffCodeName[i]);
                        domainValue.setWay(staffCodeName[i]);
                        users.add(domainValue);
                        return users;
                    }
                }

            }
            return users;
        }

        return users;
    }
}
