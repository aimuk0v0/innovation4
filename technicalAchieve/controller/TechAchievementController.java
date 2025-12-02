package com.ultra.uflow.extend.innovatev4.technicalAchieve.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovate.achievementexhibition.model.AchiveInfoDTO;
import com.ultra.uflow.extend.innovate.achievementexhibition.model.InnovateAchiveComment;
import com.ultra.uflow.extend.innovate.achievementexhibition.model.InnovateAchiveExtension;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.dto.TechAchievementDto;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievement;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementChild;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.model.TechAchievementConfig;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.service.TechAchievementChildService;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.service.TechAchievementConfigService;
import com.ultra.uflow.extend.innovatev4.technicalAchieve.service.TechAchievementService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 * @date 2024-04-16
 * 科技成果清单接口
 */
@Controller
@RequestMapping(value = "techAchievement.do")
public class TechAchievementController {
    Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm").create();
    @Autowired
    private TechAchievementService techAchievementService;
    @Autowired
    private TechAchievementChildService techAchievementChildService;
    @Autowired
    private TechAchievementConfigService techAchievementConfigService;
    @Autowired
    private UserCenterService userCenterService;

    /**
     * 创新成果-----查询接口
     *
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getTechAchievementList")
    public Map<String, Object> getTechAchievementList(HttpServletRequest request) throws NotLoginException {
        int pageNo = Integer.parseInt(request.getParameter("pageNo"));
        int pageSize = Integer.parseInt(request.getParameter("pageSize"));
        String type = request.getParameter("type");
        //页面类型,首页,查询页面,详情页面
        String pageType = request.getParameter("pageType");
        Page page = null;
        HashMap<String, Object> param = new HashMap<String, Object>();
        if ("1".equals(pageType)) {
            String year = request.getParameter("year");
            String company = request.getParameter("company");
            String big = request.getParameter("big");
            String small = request.getParameter("small");
            String land = request.getParameter("land");
            String techName = request.getParameter("techName");
            String projectName = request.getParameter("projectName");
            param.put("year", year);
            param.put("company", company);
            param.put("big",big);
            param.put("small",small);
            param.put("land",land);
            param.put("techName",techName);
            param.put("projectName",projectName);
            page=techAchievementService.getTechAchievementList(param, pageNo, pageSize, pageType);
        }else {
            param.put("year", "");
            param.put("company", "");
            param.put("big",type);
            param.put("small","");
            param.put("land","");
            param.put("techName","");
            param.put("projectName","");
            page=techAchievementService.getTechAchievementList(param, pageNo, pageSize, pageType);
        }

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("total", page.getTotalLength());
        map.put("page", page.getPageNo());
        map.put("rows", page.getData());
        return map;
    }

    /**
     * 创新成果-----操作接口
     *
     * @param request
     * @param response
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=update")
    public Map<String, Object> update(HttpServletRequest request, HttpServletResponse response) {
        //数据json
        String param = request.getParameter("param");
        String replace = param.replace("\\", "");
        //页面返回的数据对象
        TechAchievementDto techAchievementDto = gson.fromJson(replace, new TypeToken<TechAchievementDto>() {
        }.getType());
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            //查询出主表业务数据
            TechAchievement techAchievement = techAchievementService.get(techAchievementDto.getId());
            if (techAchievement != null) {
                techAchievement.setYear(techAchievementDto.getYear());
                techAchievement.setResDeveUnit(techAchievementDto.getResDeveUnit());
                techAchievement.setResDeveProjectName(techAchievementDto.getResDeveProjectName());
                techAchievement.setAchiBroadHeading(techAchievementDto.getAchiBroadHeading());
                techAchievement.setAchiSubHeading(techAchievementDto.getAchiSubHeading());
                techAchievement.setAchiName(techAchievementDto.getAchiName());
                techAchievement.setResDeveProjectFeild(techAchievementDto.getResDeveProjectFeild());
                techAchievement.setResSynopsis(techAchievementDto.getResSynopsis());
                techAchievement.setCreateTime(techAchievementDto.getCreateTime());
                //修改主表数据
                techAchievementService.update(techAchievement);
            }
            //页面传过来的子数据
            List<TechAchievementChild> child = techAchievementDto.getChild();
            if (child.size() > 0) {
                for (TechAchievementChild achievementChild : child) {
                    //新增子数据
                    //主键id是空,就是新增加
                    if (achievementChild.getId() == null) {
                        achievementChild.setTecId(techAchievementDto.getId());
                        achievementChild.setCreateTime(new  Date());
                        achievementChild.setDeleteStatus(1L);
                        techAchievementChildService.save(achievementChild);
                    } else {
                        //进行编辑操作与删除操作
                        achievementChild.setCreateTime(new  Date());
                        techAchievementChildService.update(achievementChild);
                    }

                }
            }
            TechAchievement techAchievementUpdate = techAchievementService.get(Long.valueOf(techAchievementDto.getId()));
            TechAchievementDto techAchievementDtoUpdate=new  TechAchievementDto();
            if (techAchievement != null){
                techAchievementDtoUpdate.setId(techAchievementUpdate.getId());
                techAchievementDtoUpdate.setYear(techAchievementUpdate.getYear());
                techAchievementDtoUpdate.setResDeveUnit(techAchievementUpdate.getResDeveUnit());
                techAchievementDtoUpdate.setResDeveProjectName(techAchievementUpdate.getResDeveProjectName());
                techAchievementDtoUpdate.setAchiBroadHeading(techAchievementUpdate.getAchiBroadHeading());
                techAchievementDtoUpdate.setAchiSubHeading(techAchievementUpdate.getAchiSubHeading());
                techAchievementDtoUpdate.setAchiName(techAchievementUpdate.getAchiName());
                techAchievementDtoUpdate.setResDeveProjectFeild(techAchievementUpdate.getResDeveProjectFeild());
                techAchievementDtoUpdate.setResSynopsis(techAchievementUpdate.getResSynopsis());
                techAchievementDtoUpdate.setCreateTime(techAchievementUpdate.getCreateTime());
                List<TechAchievementChild> childList = techAchievementChildService.findChild(Long.valueOf(techAchievementDto.getId() + ""));
                techAchievementDtoUpdate.setChild(childList);
            }
            result.put("code", "200");
            result.put("techData", techAchievementDtoUpdate);
        } catch (Exception e) {
            //失败
            result.put("code", "500");
        }
        return result;
    }

    /**
     * 权限查询
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=permissionQuery")
    public String permissionQuery(HttpServletRequest request) throws NotLoginException {
        //当前登录人
        Staff currentStaff = userCenterService.getCurrentStaff();
        List<TechAchievementConfig> configPerson = techAchievementConfigService.getConfigPerson("创新成果管理员");
        //创新成果管理员权限(1)
        if (configPerson.size()>0){
            for (TechAchievementConfig person : configPerson) {
                if (currentStaff.getCode().equals(person.getCode())){
                    //最高权限
                    return "1";
                }
            }
        }
        //联系人权限(2)
        //主数据id
        String id = request.getParameter("ID")+"";
        List<TechAchievementChild> childByCondition = techAchievementChildService.findChildByCondition(Long.valueOf(id), currentStaff.getEmail());
        if (childByCondition.size()>0){
            return "2";
        }
        //普通权限(查看权限3)
        return "3";
    }

    //查看成果
    @RequestMapping(params = "method=view")
    public ModelAndView view(HttpServletRequest request, HttpServletResponse response) throws JsonMappingException, IOException {
        String achieveId = request.getParameter("achieveId");

        if (StringUtils.isBlank(achieveId)) {
            return new ModelAndView("404.jsp");
        }
        TechAchievement techAchievement = techAchievementService.get(Long.valueOf(achieveId));
        TechAchievementDto techAchievementDto=new  TechAchievementDto();
        if (techAchievement != null){
            techAchievementDto.setId(techAchievement.getId());
            techAchievementDto.setYear(techAchievement.getYear());
            techAchievementDto.setResDeveUnit(techAchievement.getResDeveUnit());
            String resDeveProjectName = techAchievement.getResDeveProjectName();
            String resDeveProjectNameNew = new String();
            if (StringUtils.isNotEmpty(resDeveProjectName)){
                resDeveProjectNameNew=resDeveProjectName.replace("\"","");
            }
            techAchievementDto.setResDeveProjectName(resDeveProjectNameNew);
            techAchievementDto.setAchiBroadHeading(techAchievement.getAchiBroadHeading());
            techAchievementDto.setAchiSubHeading(techAchievement.getAchiSubHeading());
            String achiName = techAchievement.getAchiName();
            String achiNameNew = new String();
            if (StringUtils.isNotEmpty(achiName)){
                achiNameNew=achiName.replace("\"","");
            }
            techAchievementDto.setAchiName(achiNameNew);
            techAchievementDto.setResDeveProjectFeild(techAchievement.getResDeveProjectFeild());
            String resSynopsis = techAchievement.getResSynopsis();
            String resSynopsisNew = new String();
            if (StringUtils.isNotEmpty(resSynopsis)){
                resSynopsisNew=resSynopsis.replace("\"","");
            }
            techAchievementDto.setResSynopsis(resSynopsisNew);
            techAchievementDto.setCreateTime(new Date());
            List<TechAchievementChild> childList = techAchievementChildService.findChild(Long.valueOf(techAchievement.getId() + ""));
            techAchievementDto.setChild(childList);
        }
        ObjectMapper objectMapper = new ObjectMapper();
        request.setAttribute("techData", objectMapper.writeValueAsString(techAchievementDto));
        return new ModelAndView("/innovate/jsp/tech/techAchieve.jsp");
    }

    //查看成果
    @RequestMapping(params = "method=view4A")
    public ModelAndView view4A(HttpServletRequest request, HttpServletResponse response) throws JsonMappingException, IOException {
        String achieveId = request.getParameter("achieveId");

        if (StringUtils.isBlank(achieveId)) {
            return new ModelAndView("404.jsp");
        }
        TechAchievement techAchievement = techAchievementService.get(Long.valueOf(achieveId));
        TechAchievementDto techAchievementDto=new  TechAchievementDto();
        if (techAchievement != null){
            techAchievementDto.setId(techAchievement.getId());
            techAchievementDto.setYear(techAchievement.getYear());
            techAchievementDto.setResDeveUnit(techAchievement.getResDeveUnit());
            String resDeveProjectName = techAchievement.getResDeveProjectName();
            String resDeveProjectNameNew = new String();
            if (StringUtils.isNotEmpty(resDeveProjectName)){
                resDeveProjectNameNew=resDeveProjectName.replace("\"","");
            }
            techAchievementDto.setResDeveProjectName(resDeveProjectNameNew);
            techAchievementDto.setAchiBroadHeading(techAchievement.getAchiBroadHeading());
            techAchievementDto.setAchiSubHeading(techAchievement.getAchiSubHeading());
            String achiName = techAchievement.getAchiName();
            String achiNameNew = new String();
            if (StringUtils.isNotEmpty(achiName)){
                achiNameNew=achiName.replace("\"","");
            }
            techAchievementDto.setAchiName(achiNameNew);
            techAchievementDto.setResDeveProjectFeild(techAchievement.getResDeveProjectFeild());
            String resSynopsis = techAchievement.getResSynopsis();
            String resSynopsisNew = new String();
            if (StringUtils.isNotEmpty(resSynopsis)){
                resSynopsisNew=resSynopsis.replace("\"","");
            }
            techAchievementDto.setResSynopsis(resSynopsisNew);
            techAchievementDto.setCreateTime(new Date());
            List<TechAchievementChild> childList = techAchievementChildService.findChild(Long.valueOf(techAchievement.getId() + ""));
            techAchievementDto.setChild(childList);
        }
        ObjectMapper objectMapper = new ObjectMapper();
        request.setAttribute("techData", objectMapper.writeValueAsString(techAchievementDto));
        return new ModelAndView("/newinnovate/jsp/tech/techAchieve.jsp");
    }

    /**
     * 下拉框数据集合
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=getDataGroup")
    public Map<String, Object> getDataGroup(HttpServletRequest request) throws NotLoginException {
        return techAchievementService.getDataGroup();
    }
}
