/*
 * FileName: PjUserSelectController.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.controller;

import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TmUserDefined;
import com.ultra.uflow.extend.innovatev4.awardCeremony.service.PjUserSelectService;
import com.ultra.uflow.integration.pasm.dto.Organization;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import edu.emory.mathcs.backport.java.util.Collections;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author Özil
 * @version 4.1

 * <p>
 * History:
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2019年9月9日 上午11:57:02          Özil        4.1         To create
 * </p>
 *
 * @since
 * @see
 */
@Controller
@RequestMapping(value = "/pjUserSelect.do")
public class PjUserSelectController {

    private final Logger logger = Logger.getLogger(PjUserSelectController.class);

    @Autowired
    private PjUserSelectService pjUserSelectService;
    @Autowired
    private UserCenterService userCenterService;

    /**
     * 本部门树组织
     * @param id
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getDeptLeader")
    public List<Map<String, Object>> getDeptLeader(String id) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        //获取用户信息
        TmUserDefined userDefined = pjUserSelectService.userDefined(null);

        if (StringUtils.isEmpty(id)) {//顶层
            List<Organization> orgs =null;
            if (StringUtils.isNotEmpty(userDefined.getCity())){
                orgs= pjUserSelectService.getOrgTreesProvinceDept(userDefined);
            }else {
                orgs = pjUserSelectService.getOrgTreesForLeader(userDefined);
            }

            if (CollectionUtils.isNotEmpty(orgs)) {

                //根据Collections.sort重载方法来实现
                Collections.sort(orgs, new Comparator<Organization>() {
                    @Override
                    public int compare(Organization o1, Organization o2) {
                        if (o1.getOrder_by() != null && o2.getOrder_by() != null) {
                            return new Long(o1.getOrder_by()).compareTo(new Long(o2.getOrder_by()));
                        }
                        return 0;
                    }

                });

                for (Organization child : orgs) {
                    if (CollectionUtils.isNotEmpty(child.getChildren()) || CollectionUtils.isNotEmpty(child.getStaffs())) {
                        result.add(pjUserSelectService.tranOrg(child));
                    }

                }
            }

        } else {
            return pjUserSelectService.getOrgsByCodes(id, "");
        }
        return result;
    }

    /**
     * 数组织   总部,省分(包含地市)
     * @param id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getDeptLeaderCityContain")
    public List<Map<String, Object>> getDeptLeaderCityContain(String id) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        //获取用户信息
        TmUserDefined userDefined = pjUserSelectService.userDefined(null);

        if (StringUtils.isEmpty(id)) {//顶层
            List<Organization> orgs =null;
            if (StringUtils.isNotEmpty(userDefined.getCity())){
                orgs= pjUserSelectService.getOrgTreesProvinceDeptCityContain(userDefined);
            }else {
                orgs = pjUserSelectService.getOrgTreesForLeaderCityContain(userDefined);
            }

            if (CollectionUtils.isNotEmpty(orgs)) {

                //根据Collections.sort重载方法来实现
                Collections.sort(orgs, new Comparator<Organization>() {
                    @Override
                    public int compare(Organization o1, Organization o2) {
                        if (o1.getOrder_by() != null && o2.getOrder_by() != null) {
                            return new Long(o1.getOrder_by()).compareTo(new Long(o2.getOrder_by()));
                        }
                        return 0;
                    }

                });

                for (Organization child : orgs) {
                    if (CollectionUtils.isNotEmpty(child.getChildren()) || CollectionUtils.isNotEmpty(child.getStaffs())) {
                        result.add(pjUserSelectService.tranOrg(child));
                    }

                }
            }

        } else {
            return pjUserSelectService.getOrgsByCodes(id, "");
        }
        return result;
    }


    /**
     * 模糊查询
     * @param text
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=searchUserLeader")
    public HashMap<String, Object> searchUserLeader(String code, String text, String havingInvalidUser, int pageNo, int pageSize) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<Map<String, Object>> userList = new ArrayList<Map<String, Object>>();
        List<Staff> list = null;
        if (StringUtils.isBlank(code)) {
            list = pjUserSelectService.queryUserLeader(null, text, new String[] { "code", "name" }, havingInvalidUser);
        } else {
            //获取当前需要查询的所有的组织
            list = userCenterService.getUserByRoleOrOrg(code, 2L, null, 0L, 0L, havingInvalidUser);
            Iterator<Staff> it = list.iterator();
            while (it.hasNext()) {
                Staff staff = it.next();
                if (!StringUtils.startsWith(staff.getCode(), text) && !StringUtils.startsWith(staff.getName(), text)) {
                    it.remove();
                }
            }
        }

        for (int i = (pageNo * pageSize - pageSize); i < pageNo * pageSize && i < list.size(); i++) {
            userList.add(pjUserSelectService.tranStaff(list.get(i)));
        }

        result.put("rows", userList);
        result.put("page", pageNo);
        result.put("total", list.size());

        return result;
    }

    /**
     * 模糊查询
     * @param text
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=searchUserLeaderCityContain")
    public HashMap<String, Object> searchUserLeaderCityContain(String code, String text, String havingInvalidUser, int pageNo, int pageSize) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<Map<String, Object>> userList = new ArrayList<Map<String, Object>>();
        List<Staff> list = null;
        if (StringUtils.isBlank(code)) {
            list = pjUserSelectService.queryUserLeaderCityContain(null, text, new String[] { "code", "name" }, havingInvalidUser);
        } else {
            //获取当前需要查询的所有的组织
            list = userCenterService.getUserByRoleOrOrg(code, 2L, null, 0L, 0L, havingInvalidUser);
            Iterator<Staff> it = list.iterator();
            while (it.hasNext()) {
                Staff staff = it.next();
                if (!StringUtils.startsWith(staff.getCode(), text) && !StringUtils.startsWith(staff.getName(), text)) {
                    it.remove();
                }
            }
        }

        for (int i = (pageNo * pageSize - pageSize); i < pageNo * pageSize && i < list.size(); i++) {
            userList.add(pjUserSelectService.tranStaff(list.get(i)));
        }

        result.put("rows", userList);
        result.put("page", pageNo);
        result.put("total", list.size());

        return result;
    }

    /**
     * 本部门树组织(到地市)
     * @param id
     * @param
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getDeptLeaderHaveCity")
    public List<Map<String, Object>> getDeptLeaderHaveCity(String id) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        //获取用户信息
        TmUserDefined userDefined = pjUserSelectService.userDefined(null);

        if (StringUtils.isEmpty(id)) {//顶层
            List<Organization>  orgs = pjUserSelectService.getOrgTreesForLeaderHaveCity(userDefined);;


            if (CollectionUtils.isNotEmpty(orgs)) {

                //根据Collections.sort重载方法来实现
                Collections.sort(orgs, new Comparator<Organization>() {
                    @Override
                    public int compare(Organization o1, Organization o2) {
                        if (o1.getOrder_by() != null && o2.getOrder_by() != null) {
                            return new Long(o1.getOrder_by()).compareTo(new Long(o2.getOrder_by()));
                        }
                        return 0;
                    }

                });

                for (Organization child : orgs) {
                    if (CollectionUtils.isNotEmpty(child.getChildren()) || CollectionUtils.isNotEmpty(child.getStaffs())) {
                        result.add(pjUserSelectService.tranOrg(child));
                    }

                }
            }

        } else {
            return pjUserSelectService.getOrgsByCodes(id, "");
        }
        return result;
    }

    /**
     * 模糊查询
     * @param text
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=searchUserLeaderHaveCity")
    public HashMap<String, Object> searchUserLeaderHaveCity(String code, String text, String havingInvalidUser, int pageNo, int pageSize) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<Map<String, Object>> userList = new ArrayList<Map<String, Object>>();
        List<Staff> list = null;
        if (StringUtils.isBlank(code)) {
            list = pjUserSelectService.queryUserLeaderHaveCity(null, text, new String[] { "code", "name" }, havingInvalidUser);
        } else {
            //获取当前需要查询的所有的组织
            list = userCenterService.getUserByRoleOrOrg(code, 2L, null, 0L, 0L, havingInvalidUser);
            Iterator<Staff> it = list.iterator();
            while (it.hasNext()) {
                Staff staff = it.next();
                if (!StringUtils.startsWith(staff.getCode(), text) && !StringUtils.startsWith(staff.getName(), text)) {
                    it.remove();
                }
            }
        }

        for (int i = (pageNo * pageSize - pageSize); i < pageNo * pageSize && i < list.size(); i++) {
            userList.add(pjUserSelectService.tranStaff(list.get(i)));
        }

        result.put("rows", userList);
        result.put("page", pageNo);
        result.put("total", list.size());

        return result;
    }

    /**
     * 查询所有省分-总部
     * @param id
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=getAllProvince")
    public List<Map<String, Object>> getAllProvince(String id,String awardType) {
        Organization rootOrg = userCenterService.getOrgByID("000000");

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        List<Organization> orgList = null;
        List<Staff> staffList = null;
        if (StringUtils.isEmpty(id)) {//顶层

            orgList = pjUserSelectService.getOrgTrees(rootOrg);//多个选择范围时，code为以逗号","分隔的多个组织机构或者角色的备注

        } else {
            Organization org = userCenterService.getOrgByID(id);
            if (org == null) {
                logger.warn("没有取到组织机构，id = " + id);
                return result;
            }

            orgList = org.getChildren();
            if (orgList.size()>0){

                Iterator<Organization> it = orgList.iterator();
                while (it.hasNext()) {
                    Organization organization = it.next();
                    String name = organization.getOrgDnname();
                    String[] split = name.split("\\.");
                    String orgId = organization.getId();
                    String orgIdNew = orgId.substring(orgId.length() - 4);
                    if (split.length==4 && !(org.getName().equals("总部"))){
                        if (!"0001".equals(orgIdNew)){
                            it.remove();
                        }
                    }
                }
            }
            //筛选出去总部
            if ("创新组织奖".equals(awardType)){
                if (orgList.size()>0){
                    for (int i = 0; i < orgList.size(); i++) {
                        if (orgList.get(i).getName().equals("总部")){
                            orgList.remove(i);
                        }
                    }
                }
            }
            staffList = org.getStaffs();

        }

        if (CollectionUtils.isNotEmpty(orgList)) {

            Collections.sort(orgList, new Comparator<Organization>() {
                @Override
                public int compare(Organization o1, Organization o2) {
                    if (o1.getOrder_by() != null && o2.getOrder_by() != null) {
                        return new Long(o1.getOrder_by()).compareTo(new Long(o2.getOrder_by()));
                    }
                    return 0;
                }

            });

            for (Organization child : orgList) {
                if (CollectionUtils.isNotEmpty(child.getChildren()) || CollectionUtils.isNotEmpty(child.getStaffs())) {
                    result.add(pjUserSelectService.tranOrg(child));
                }

            }
        }

        if (CollectionUtils.isNotEmpty(staffList)) {

            Collections.sort(staffList, new Comparator<Staff>() {
                @Override
                public int compare(Staff s1, Staff s2) {
                    if (s1.getOrder_by() != null && s2.getOrder_by() != null && !s1.getOrder_by().equals(s2.getOrder_by())) {
                        return s1.getOrder_by().compareTo(s2.getOrder_by());
                    } else {
                        return s1.getCode().compareTo(s2.getCode());
                    }
                }

            });
            for (Staff staff : staffList) {
                result.add(pjUserSelectService.tranStaff(staff));
            }
        }

        return result;
    }

    @ResponseBody
    @RequestMapping(params = "method=searchProvince")
    public HashMap<String, Object> searchProvince(String code, String text, String havingInvalidUser, int pageNo, int pageSize,String awardType) {
        HashMap<String, Object> result = new HashMap<String, Object>();
        List<Map<String, Object>> userList = new ArrayList<Map<String, Object>>();
        List<Staff> list = null;
        if (StringUtils.isBlank(code)) {
            list = pjUserSelectService.queryUserProvince(null, text, new String[] { "code", "name" }, havingInvalidUser,awardType);
        } else {
            //获取当前需要查询的所有的组织
            list = userCenterService.getUserByRoleOrOrg(code, 2L, null, 0L, 0L, havingInvalidUser);
            Iterator<Staff> it = list.iterator();
            while (it.hasNext()) {
                Staff staff = it.next();
                if (!StringUtils.startsWith(staff.getCode(), text) && !StringUtils.startsWith(staff.getName(), text)) {
                    it.remove();
                }
            }
        }

        for (int i = (pageNo * pageSize - pageSize); i < pageNo * pageSize && i < list.size(); i++) {
            userList.add(pjUserSelectService.tranStaff(list.get(i)));
        }

        result.put("rows", userList);
        result.put("page", pageNo);
        result.put("total", list.size());

        return result;
    }



}
