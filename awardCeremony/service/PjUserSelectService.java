/*
 * FileName: TmUserSelectService.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.awardCeremony.service;

import com.ultra.uflow.extend.innovatev4.awardCeremony.model.TmUserDefined;
import com.ultra.uflow.integration.pasm.dto.Organization;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import edu.emory.mathcs.backport.java.util.Collections;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
 * 2019年9月9日 下午1:47:50          Özil        4.1         To create
 * </p>
 *
 * @since 
 * @see     
 */
@Service
@Transactional
public class PjUserSelectService {

    private final Logger logger = Logger.getLogger(PjUserSelectService.class);
    @Autowired
    private UserCenterService ucs;


    public List<Organization> getOrgTreesForLeader(TmUserDefined userDefined) {
        String account = userDefined.getAccount();
        if (StringUtils.isNotBlank(account)) {
            logger.info("当前获取领导组织树结构的账号是" + userDefined.getAccount());
        }
        /***
         * 获取上一层组织的节点
         * 1、如果是总部：取到上级节点的总部为止。
         * 2、如果是省分：取到省分公司为止
         * 3、如果是地市：取到省分公司为止
         */
        if (StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();
        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        if (StringUtils.equals(userDefined.getProvince(), "总部")) {
            //总部
            orgs.add(superOrg(org, "总部"));
        } else {
            if (StringUtils.isNotEmpty(userDefined.getCity())) {
            } else {
                //省分
                Organization thisOrg = superOrgProvince(org, "分公司", userDefined);
                List<Organization> children = thisOrg.getChildren();;
                if (children.size()>0){
                    Iterator<Organization> it = children.iterator();
                    while (it.hasNext()) {
                        Organization organization=it.next();
                        String number = organization.getId().substring(organization.getId().length() - 4, organization.getId().length());
                        if ("0001".equals(number)) {
                            Organization orgByID = ucs.getOrgByID(organization.getId());
                            orgs.add(orgByID);
                            return orgs;
                        }
                    }
                }
                if (orgs.size()==0){
                    orgs.add(thisOrg);
                }
            }
        }
        return orgs;
    }
    public List<Organization> getOrgTreesForLeaderCityContain(TmUserDefined userDefined) {
        String account = userDefined.getAccount();
        if (StringUtils.isNotBlank(account)) {
            logger.info("当前获取领导组织树结构的账号是" + userDefined.getAccount());
        }
        /***
         * 获取上一层组织的节点
         * 1、如果是总部：取到上级节点的总部为止。
         * 2、如果是省分：取到省分公司为止-包含地市

         */
        if (StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();
        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        if (StringUtils.equals(userDefined.getProvince(), "总部")) {
            //总部
            orgs.add(superOrg(org, "总部"));
        } else {
            if (StringUtils.isNotEmpty(userDefined.getCity())) {
            } else {
                //省分
                Organization thisOrg = superOrgProvince(org, "分公司", userDefined);
                String number1 = thisOrg.getId().substring(thisOrg.getId().length() - 4, thisOrg.getId().length());
                if ("0001".equals(number1)){
                    thisOrg= thisOrg.getParent();
                }
                List<Organization> children = thisOrg.getChildren();;
                if (children.size()>0){
                    Iterator<Organization> it = children.iterator();
                    while (it.hasNext()) {
                        Organization organization=it.next();
                        orgs.add(organization);

                    }
                }
                if (orgs.size()==0){
                    orgs.add(thisOrg);
                }
            }
        }
        return orgs;
    }
    public List<Organization> getOrgTreesForLeaderHaveCity(TmUserDefined userDefined) {
        String account = userDefined.getAccount();
        if (StringUtils.isNotBlank(account)) {
            logger.info("当前获取领导组织树结构的账号是" + userDefined.getAccount());
        }
        /***
         * 获取上一层组织的节点
         * 1、如果是总部：取到上级节点的总部为止。
         * 2、如果是省分：取到省分公司为止
         * 3、如果是地市：取到省分公司为止
         */
        if (StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();
        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        if (StringUtils.equals(userDefined.getProvince(), "总部")) {
            //总部
            orgs.add(superOrg(org, "总部"));
        } else {
            if (StringUtils.isNotEmpty(userDefined.getCity())) {
                //地市
                orgs.add(superOrg(org, "分公司"));
            } else {
                //省分
                Organization thisOrg = superOrgProvince(org, "省分公司", userDefined);
                orgs.add(thisOrg);
            }
        }
        return orgs;
    }

    /***
     * 获取用户的属性
     * @author kakufumisakai
     */
    public TmUserDefined userDefined(String account)
    {
        Staff staff = null;
        try {
            if (StringUtils.isNotEmpty(account)) {
                staff = ucs.getStaff(account);
            } else {
                staff = ucs.getCurrentStaff();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        TmUserDefined tud = new TmUserDefined();
        if (staff != null) {
            tud.setAccount(staff.getCode());
            tud.setName(staff.getName());
            tud.setDeptId(staff.getDeptId());
            Organization org = ucs.getOrg(staff.getDeptId());
            tud.setIsFact(false);
            if (org != null && StringUtils.isNotEmpty(org.getOrgDnname()) && org.getOrgDnname().indexOf("服务商") > -1) {
                tud.setIsFact(true);
            }
            tud.setProvince(staff.getProvince());
            tud.setCity(staff.getRegion());
        }
        return tud;
    }

    /**
     * 将组织机构转换成map对象
     * @return
     */
    public Map<String, Object> tranOrg(Organization org) {
        Map<String, Object> map = new HashMap<String, Object>();

        map.put("id", org.getId());
        map.put("text", org.getName());
        map.put("order", org.getOrder_by());
        //        map.put("parentId", StringUtils.isEmpty(id) ? "0" : id);

        map.put("state", "closed");
        map.put("iconCls", "icon_department");
        map.put("type", "department");

        if (org.getChildren().size() > 0) {
            for (Organization grandson : org.getChildren()) {
                if (grandson.getChildren().size() > 0 || grandson.getStaffs().size() > 0) {
                    map.put("hasDepartment", true);
                    map.put("checkbox", "false");
                    break;
                }
            }
        }
        return map;
    }

    /**
     * 获取用户树
     * @param id 上层id
     * @param code 用户选择范围，可以是角色、组织机构或扩展类，多个范围时以逗号","分隔
     *
     * @return
     */
    public List<Map<String, Object>> getOrgsByCodes(String id, String code) {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();

        List<Organization> orgList = null;
        List<Staff> staffList = null;
        if (StringUtils.isEmpty(id)) {//顶层

            orgList = ucs.getOrgTrees(code);//多个选择范围时，code为以逗号","分隔的多个组织机构或者角色的备注

            if (CollectionUtils.isEmpty(orgList)) {
                logger.warn("加载顶层用户树失败，code = " + code);
            }

            if (orgList.size() == 1 && orgList.get(0) != null && "1".equals(orgList.get(0).getId())) {
                staffList = orgList.get(0).getStaffs();
                orgList = orgList.get(0).getChildren();
            }

        } else {
            Organization org = ucs.getOrgByID(id);
            if (org == null) {
                logger.warn("没有取到组织机构，id = " + id);
                return result;
            }

            orgList = org.getChildren();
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
                    result.add(tranOrg(child));
                }

            }
        }

        if (CollectionUtils.isNotEmpty(staffList)) {

            Collections.sort(staffList, new Comparator<Staff>() {
                @Override
                public int compare(Staff s1, Staff s2) {
                    return -1;
                }

            });
            for (Staff staff : staffList) {
                result.add(tranStaff(staff));
            }
        }

        return result;
    }

    /**
     * 自定义查询
     * @param text
     * @param
     * @param havingInvalidUser
     * @return
     */
    public List<Staff> queryUserLeader(String account, String text, String[] properties, String havingInvalidUser) {
        List<Staff> listStaff = ucs.queryUser(text, properties, havingInvalidUser);
        Map<String, Object> orgMap = listOrgsLeader(account);
        List<Staff> result = new ArrayList<Staff>();
        for (int i = 0; i < listStaff.size(); i++) {
            Staff ele = listStaff.get(i);
            if (orgMap.get(ele.getDeptId()) != null) {
                result.add(ele);
            }
        }
        return result;
    }

    /**
     * 自定义查询
     * @param text
     * @param
     * @param havingInvalidUser
     * @return
     */
    public List<Staff> queryUserLeaderCityContain(String account, String text, String[] properties, String havingInvalidUser) {
        List<Staff> listStaff = ucs.queryUser(text, properties, havingInvalidUser);
        Map<String, Object> orgMap = listOrgsLeaderCityContain(account);
        List<Staff> result = new ArrayList<Staff>();
        for (int i = 0; i < listStaff.size(); i++) {
            Staff ele = listStaff.get(i);
            if (orgMap.get(ele.getDeptId()) != null) {
                result.add(ele);
            }
        }
        return result;
    }

    public List<Staff> queryUserLeaderHaveCity(String account, String text, String[] properties, String havingInvalidUser) {
        List<Staff> listStaff = ucs.queryUser(text, properties, havingInvalidUser);
        Map<String, Object> orgMap = listOrgsLeaderHaveCity(account);
        List<Staff> result = new ArrayList<Staff>();
        for (int i = 0; i < listStaff.size(); i++) {
            Staff ele = listStaff.get(i);
            if (orgMap.get(ele.getDeptId()) != null) {
                result.add(ele);
            }
        }
        return result;
    }

    public List<Staff> queryUserProvince(String account, String text, String[] properties, String havingInvalidUser, String awardType) {
        List<Staff> listStaff = ucs.queryUser(text, properties, havingInvalidUser);
        Map<String, Object> orgMap = listOrgsProvince(account,awardType);
        List<Staff> result = new ArrayList<Staff>();
        for (int i = 0; i < listStaff.size(); i++) {
            Staff ele = listStaff.get(i);
            if (orgMap.get(ele.getDeptId()) != null) {
                result.add(ele);
            }
        }
        return result;
    }


    /**
     * 将用户转换成map对象
     * @param staff
     * @return
     */
    public Map<String, Object> tranStaff(Staff staff) {
        Map<String, Object> map = new HashMap<String, Object>();

        map.put("id", staff.getCode());

        String text = staff.getName();
        map.put("text", text);
        map.put("iconCls", "icon_account");
        map.put("type", "account");

        map.put("mobilePhone", staff.getMobilePhone());
        map.put("email", staff.getEmail());
        map.put("userOrgs", staff.getUserOrgs());
        map.put("duty_id", staff.getDuty_id());
        map.put("province", staff.getProvince());
        StringBuilder tip = new StringBuilder();
        tip.append(staff.getCode());
        if (StringUtils.isNotEmpty(staff.getEmail())) {
            tip.append(";").append("邮箱：").append(staff.getEmail());
        }
        if (StringUtils.isNotEmpty(staff.getMobilePhone())) {
            tip.append(";").append("电话：").append(staff.getMobilePhone());
        }

        map.put("tip", tip.toString());

        return map;
    }

    /**
     * 递归获取上一级的组织信息
     * @author kakufumisakai
     */
    public Organization superOrg(Organization org, String flag) {
        Organization superOrg = org.getParent();
        if (org.getParentId() == null || org.getParentId().equals("0") || org.getId().equals("0") || superOrg == null || StringUtils.equals(org.getName(), flag) || org.getName().indexOf(flag) > -1) {
            return org;
        }
        return superOrg(superOrg, flag);
    }

    /**
     * 递归获取上一级的组织信息
     * @author kakufumisakai
     * @param userDefined
     */
    public Organization superOrgProvince(Organization org, String flag, TmUserDefined userDefined) {
        Organization superOrg = org.getParent();
        if (org.getParentId() == null || org.getParentId().equals("0") || org.getId().equals("0") || superOrg == null) {
            return org;
        }
        if (org.getName().indexOf(userDefined.getProvince()) > -1 && org.getName().indexOf(userDefined.getProvince()) > -1) {
            return org;
        }
        return superOrgProvince(superOrg, flag, userDefined);
    }

    /**
     * 获取当前登录人可以选择到的所有的组织机构
     * @param account
     */
    public Map<String, Object> listOrgsLeader(String account) {
        Map<String, Object> orgMap = new HashMap<String, Object>();
        TmUserDefined ud = userDefined(account);
        List<Organization> topOrgs =null;
        if (StringUtils.isNotEmpty(ud.getCity())){
            topOrgs=getOrgTreesProvinceDept(ud);
        }else{
             topOrgs = getOrgTreesForLeader(ud);
        }

        for (Organization o : topOrgs) {
            orgMap.put(o.getId(), o.getName());
            Organization org = ucs.getOrgByID(o.getId());
            loopOrg(org, ud, orgMap);
        }
        return orgMap;
    }

    /**
     * 获取当前登录人可以选择到的所有的组织机构
     * @param account
     */
    public Map<String, Object> listOrgsLeaderCityContain(String account) {
        Map<String, Object> orgMap = new HashMap<String, Object>();
        TmUserDefined ud = userDefined(account);
        List<Organization> topOrgs =null;
        if (StringUtils.isNotEmpty(ud.getCity())){
            topOrgs=getOrgTreesProvinceDeptCityContain(ud);
        }else{
            topOrgs = getOrgTreesForLeaderCityContain(ud);
        }

        for (Organization o : topOrgs) {
            orgMap.put(o.getId(), o.getName());
            Organization org = ucs.getOrgByID(o.getId());
            loopOrg(org, ud, orgMap);
        }
        return orgMap;
    }

    public Map<String, Object> listOrgsLeaderHaveCity(String account) {
        Map<String, Object> orgMap = new HashMap<String, Object>();
        TmUserDefined ud = userDefined(account);
        List<Organization> topOrgs =getOrgTreesForLeaderHaveCity(ud);


        for (Organization o : topOrgs) {
            orgMap.put(o.getId(), o.getName());
            Organization org = ucs.getOrgByID(o.getId());
            loopOrg(org, ud, orgMap);
        }
        return orgMap;
    }
    public Map<String, Object> listOrgsProvince(String account,String awardType) {
        Map<String, Object> orgMap = new HashMap<String, Object>();
        TmUserDefined ud = userDefined(account);
        Organization rootOrg = ucs.getOrgByID("000000");
        //中国铁塔
        List<Organization> topOrgs =getOrgTrees(rootOrg);
        for (Organization o : topOrgs) {
            orgMap.put(o.getId(), o.getName());
            Organization org = ucs.getOrgByID(o.getId());
            loopOrgProvince(org, orgMap,awardType);
        }
        return orgMap;
    }

    /**
     * 通过当前登录人获取顶级节点id
     * @param userDefined
     * @return
     */
    public List<Organization> getOrgTreesForLeaderExtend(TmUserDefined userDefined) {
        /***
         * 获取上一层组织的节点
         * 1、如果是总部：取到上级节点的总部为止。
         * 2、如果是省分：取到省分公司为止
         * 3、如果是地市：取到地市公司为止
         */
        if (!userDefined.getIsFact() && StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();

        //获取服务商顶级节点
        if (userDefined.getIsFact()) {
            return orgs;
        }

        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        if (StringUtils.equals(userDefined.getProvince(), "总部")) {
            //总部
            Organization topOrg = superOrg(org, "总部");
            orgs.add(topOrg.getParent());

        } else {
            if (StringUtils.isNotEmpty(userDefined.getCity())) {
                ////地市
                //orgs.add(superOrg(org, "分公司"));
            } else {
                //省分
                Organization topOrg = superOrgProvince(org, "省分公司", userDefined);
                orgs.add(topOrg.getParent());
            }
        }
        return orgs;
    }


    /***
     * 递归查询所有的组织信息
     */
    public void loopOrg(Organization org, TmUserDefined ud, Map<String, Object> orgMap) {
        List<Organization> orgList = null;
        if (org == null) {
            return;
        }
        if (org.getOrgDnname().indexOf("服务商") > -1) {
            orgList = this.filterFactory(org.getChildren(), ud);
        } else {
            orgList = this.filter(org.getChildren(), ud);
        }
        if (orgList == null || orgList.isEmpty()) {
            return;
        }
        for (Organization o : orgList) {
            orgMap.put(o.getId(), o.getName());
            loopOrg(o, ud, orgMap);
        }
    }

    public void loopOrgProvince(Organization org, Map<String, Object> orgMap, String awardType) {
        List<Organization> orgList = null;
        if (org == null) {
            return;
        }
        orgList = org.getChildren();
        if (orgList == null || orgList.isEmpty()) {
            return;
        }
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
        for (int i = 0; i < orgList.size(); i++) {
            Organization o = orgList.get(i);
            //筛选出去总部
            if ("创新组织奖".equals(awardType) && !(o.getOrgDnname().contains("总部"))){
                orgMap.put(o.getId(), o.getName());
                loopOrgProvince(o,orgMap,awardType);
            }
            if ("科学技术进步奖".equals(awardType) || "优秀专利奖".equals(awardType)){
                orgMap.put(o.getId(), o.getName());
                loopOrgProvince(o,orgMap,awardType);
            }
        }

    }


    /**
     * 过滤跟节点组织（服务商）
     * @param childrens
     * @param userDefined
     * @return
     */
    public List<Organization> filterFactory(List<Organization> childrens, TmUserDefined userDefined) {
        List<Organization> result = new ArrayList<Organization>();
        if (childrens != null) {
            for (Organization org : childrens) {

                if (userDefined.getIsFact()) {
                    //服务商
                    result.add(org);
                } else {
                    if (StringUtils.equals(userDefined.getProvince(), "总部")) {
                        //总部
                        result.add(org);
                    } else {
                        //if (StringUtils.isEmpty(userDefined.getCity())) {
                        if ("服务商及业务账号".equals(org.getParent().getName())) {
                            if (org.getName().startsWith(userDefined.getProvince())) {
                                result.add(org);
                            }
                        } else {
                            result.add(org);
                        }
                        //}
                    }
                }
            }
        }
        return result;
    }



    /**
     * 过滤跟节点组织（自有人员）
     * @param childrens
     * @param userDefined
     * @return
     */
    public List<Organization> filter(List<Organization> childrens, TmUserDefined userDefined) {
        List<Organization> result = new ArrayList<Organization>();
        if (childrens != null) {
            for (Organization org : childrens) {
                if (StringUtils.equals(userDefined.getProvince(), "总部")) {
                    //判断是否为地市分公司
                    //上一级为中国铁塔的不过滤，
                    if ("中国铁塔".equals(org.getParent().getName())) {
                        result.add(org);
                    } else {
                        if (org.getName().indexOf("分公司") > -1) {
                            String orgName = org.getName().substring(0, 2);
                            String supOrgName = org.getParent().getName().substring(0, 2);

                            boolean isJl = org.getName().indexOf("吉林市") > -1;
                            boolean isXa = org.getName().indexOf("河北雄安") > -1;

                            if (StringUtils.isNotBlank(orgName) && orgName.equals(supOrgName) && !isJl && !isXa) {
                                result.add(org);
                            }
                        } else {
                            result.add(org);
                        }
                    }
                } else {
                    result.add(org);
                }
            }
        }
        return result;
    }

    /**
     * 省份公司
     * @param userDefined
     * @return
     */
    public List<Organization> getOrgTreesProvinceDept(TmUserDefined userDefined) {
        if (StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();
        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        Organization parent = null;
        parent = ucs.getOrgByID(org.getParentId());
        Organization superOrgProvince = superOrgProvincePj(parent, "分公司");
        List<Organization> children = superOrgProvince.getChildren();
        if (children.size()>0){
            Iterator<Organization> it = children.iterator();
            while (it.hasNext()) {
                Organization organization=it.next();
                String number = organization.getId().substring(organization.getId().length() - 4, organization.getId().length());
                if ("0001".equals(number)) {
                    Organization orgByID = ucs.getOrgByID(organization.getId());
                    orgs.add(orgByID);
                    return orgs;
                }
            }
        }
        if (orgs.size()==0){
            orgs.add(parent);
        }
        return orgs;
    }

    /**
     * 省份公司
     * @param userDefined
     * @return
     */
    public List<Organization> getOrgTreesProvinceDeptCityContain(TmUserDefined userDefined) {
        if (StringUtils.isEmpty(userDefined.getProvince())) {
            return new ArrayList<Organization>();
        }

        List<Organization> orgs = new ArrayList<Organization>();
        Organization org = ucs.getOrgByID(userDefined.getDeptId());
        Organization parent = null;
        parent = ucs.getOrgByID(org.getParentId());
        Organization superOrgProvince = superOrgProvincePj(parent, "分公司");
        List<Organization> children = superOrgProvince.getChildren();
        if (children.size()>0){
            Iterator<Organization> it = children.iterator();
            while (it.hasNext()) {
                Organization organization=it.next();
                String number = organization.getId().substring(organization.getId().length() - 4, organization.getId().length());
                if ("0001".equals(number)) {
                    Organization orgByID = ucs.getOrgByID(organization.getId());
                    orgs.add(orgByID);
                    return orgs;
                }
            }
        }
        if (orgs.size()==0){
            orgs.add(parent);
        }
        return orgs;
    }

    public Organization superOrgProvincePj(Organization org, String flag) {

        String orgDnname = org.getOrgDnname();
        String[] split = orgDnname.split("\\.");
        if (split.length==3){
            return org;
        }
        org=ucs.getOrgByID(org.getParentId());
        if (org.getParentId() == null || org.getParentId().equals("0") || org.getId().equals("0") || org == null || StringUtils.equals(org.getName(), flag) || org.getName().indexOf(flag) > -1) {
            return org;
        }



        return superOrgProvincePj(org, flag);
    }

    public Organization child(Organization org) {
        List<Organization> children = org.getChildren();
        for (Organization child : children) {
            if ("100000".equals(child.getId())) {
                return child;
            }
        }
        return child(org);
    }

    public List<Organization> getOrgTrees(Organization org) {
        List<Organization> result = new ArrayList<Organization>();
        Organization child = child(org);
        if (child!=null){
            result.add(child);
        }
        return result;
    }





}