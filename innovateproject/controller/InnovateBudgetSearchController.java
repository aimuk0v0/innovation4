package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.Innovatev4Projectservice;
import com.ultra.uflow.integration.pasm.dto.Staff;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * <p>
 * Description: 创新预算查询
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
 * 2022年 05 月 30日   16:12         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@SuppressWarnings({"squid:S1192", "squid:S2293"})
@Controller
@RequestMapping("/innovate/BudgetQuery")
public class InnovateBudgetSearchController {
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private Innovatev4Projectservice innovatev4Projectservice;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;

    /**
     * @param pageNo   -->当前页数
     * @param pageSize -->一页展示的条数
     * @throws NotLoginException
     * @author liusl
     * <p>
     * 创新预算查询
     */
    @ResponseBody
    @RequestMapping("/SearchBudgetQuery.do")
    public Map<String, Object> orgInnovateQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {
        String researchName = request.getParameter("projectName");//研发项目名称
        String key = request.getParameter("key");//研发项目编码
        String researchNumber = request.getParameter("processKey");//预算编号
        String province = request.getParameter("province");//省份
        String city = request.getParameter("city");//地市
        String professionLine = request.getParameter("professionLine");//专业条线
        String lineValues = innovatev4Projectservice.getMajorValues("专业条线", professionLine);
        String major = request.getParameter("major");//专业
        String activityType = request.getParameter("activityType");//研发活动类型
        String activityCostType = request.getParameter("costType");//研发项目支出类型
        String costType = innovatev4Projectservice.getMajorValues("项目支出类型", activityCostType);
        String projectStatus = request.getParameter("status");//项目状态
        String taskName = request.getParameter("taskName");//当前任务
        String createTime = request.getParameter("createStart");//查询开始日期
        String createEnd = "";
        if (StringUtils.isNotBlank(createTime)) {
            String[] temp = createTime.split("至");
            createTime = temp[0];
            createEnd = temp[1];
        }
        String projectForm = request.getParameter("form");//研发项目形式
        Map<String, String> params = new LinkedHashMap<String, String>();
        params.put("projectName", researchName);
        params.put("key", key);
        params.put("processKey", researchNumber);
        params.put("province", province);
        params.put("city", city);
        params.put("professionLine", lineValues);
        params.put("major", major);
        params.put("activityType", activityType);
        params.put("costType", costType);
        params.put("status", projectStatus);
        params.put("taskName", taskName);
        params.put("createStart", createTime);
        params.put("createEnd", createEnd);
        params.put("form", projectForm);
        Page<HashMap<String, Object>> Page = innovateBudgetInfoService.InnovateBudget(params, pageNo, pageSize);
        List<HashMap<String, Object>> ListData = Page.getData();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("total", Page.getTotalLength());
        map.put("page", Page.getPageNo());
        map.put("rows", ListData);
        return map;
    }

    /**
     * @param domainCode
     * @author lsl
     * <p>
     * 获取数字字典list
     */
    @ResponseBody
    @RequestMapping("/getDomainValueList.do")
    public List<String> getDomainValueList(String domainCode) {
        return innovateBudgetInfoService.getDomainValueList(domainCode);
    }

    /**
     * @throws NotLoginException
     * @author wjp
     * <p>
     * 判断当前用户是什么角色
     * 1.普通用户
     * 2.通信院
     * 3.总部科技岗
     */
    @ResponseBody
    @RequestMapping("/queryRole.do")
    public String queryRole() throws NotLoginException {
        return innovateBudgetInfoService.queryRole();
    }

    @ResponseBody
    @RequestMapping("/getMajorDomainValueList.do")
    public List<String> getMajorDomainValueList() {
        return innovatev4Projectservice.getMajor();
    }

    /**
     * 生成预算编码
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("/createBudgetCode.do")
    public String createBudgetCode() {

        String budgetCode = innovateBudgetInfoService.createBudgetCode();
        System.out.println(budgetCode);
        return budgetCode;
    }

    /**
     * 查询当前登录人的信息
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("/getNowStaff.do")
    public Staff getNowStaff() {
        Staff nowStaff = null;
        try {
            nowStaff = innovateBudgetInfoService.getNowStaff();
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return nowStaff;
    }

    /**
     * 查询发起人
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("/getCreator.do")
    public Staff getNowcreator(Long processId) throws NotLoginException {
        return innovateBudgetInfoService.getCreator(processId);
    }

    @ResponseBody
    @RequestMapping("/getUnit.do")
    public Integer checkUnit(String unit) throws NotLoginException {
        List<String> creatUnitCode = innovateBudgetSearchservice.getCreatUnitCode(unit);//查询到所有数据
        boolean flag = false;
        if (creatUnitCode.size() > 0) {
            for (int i = 0; i < creatUnitCode.size(); i++) {
                String code = creatUnitCode.get(i);
                if (code.length() == 6) {
                    if (code.length() == 6 && code.substring(code.length() - 1, code.length()).equals("1")) {
                        flag = true;
                        break;
                    }else {
                        flag=false;
                    }
                }else {
                    flag=false;
                }
            }
        } else {
            flag = false;
        }
        if (flag == true) {
            return 1;
        } else {
            return 0;
        }
    }
}
