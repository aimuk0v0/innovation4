package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetSearchservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * Description: 创新项目研发预算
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
 * 2022年 05 月 26日   10:32         liuSL        4.1         To create
 * </p>
 * @see
 * @since
 */
@Controller
@RequestMapping(value = "orgInnovateBudget.do")
public class InnovateBudgetController {
    @Autowired
    private ProcessService processService;
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    @Autowired
    private InnovateBudgetSearchservice innovateBudgetSearchservice;
    @ResponseBody
    @RequestMapping(params = "method=loadTableData")
    public Map<String, Object> loadTableData(HttpServletRequest request) {
        String processId = request.getParameter("processId");
        String memberId = request.getParameter("memberId");
        return null;
    }

    /**
     * 强制关单
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=closeProcess")
    public String closeProcess(Long processId) {

        try {
            processService.closeProcess(processId);
            processService.delete(processId);//删除process表里面数据
            InnovativeInfo mainInfoByProcessId = innovateBudgetInfoService.findMainInfoByProcessId(processId);
            innovateBudgetInfoService.delete(mainInfoByProcessId.getId_());//删除业务表保存数据
            innovateBudgetInfoService.deleteByProcessId(processId);//删除表单表里数据
        } catch (NotLoginException e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * 查询是否有工作量上报流程
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=checkIsHaveWorkLoad")
    public HashMap<String,Object> checkIsHaveWorkLoad(Long processId) {
        List<String> list = innovateBudgetInfoService.queryWorkLoadData(processId);
        HashMap<String, Object> hashMap = new HashMap<String, Object>();
        hashMap.put("NUM","0");
        StringBuffer keys = new StringBuffer();
        if (list.size()>0){
            hashMap.put("NUM","1");
            for (int i = 0; i < list.size(); i++) {
                ProcessInfo processInfo = processService.get(Long.valueOf(list.get(i)));
                if (list.size()-1==i){
                    keys.append(processInfo.getKey());
                }else {
                    keys.append(processInfo.getKey()+",");
                }

            }
        }
        hashMap.put("KEYS",keys);
        return hashMap;
    }

    /**
     * 重推pms数据
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=pushToPmsFail")
    public Map<String,Object> pushToPmsFail(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        Map<String,Object> map = new HashMap<String,Object>();
        try {
            Integer num = innovateBudgetSearchservice.getPushToPmsFailByProcessId(Long.valueOf(processId));
            if (1==num){
                map.put("code", 200);
                map.put("message", "success");
            }else if (2==num){
                map.put("code", 200);
                map.put("message", "success-无数据");
            }else {
                map.put("code", 500);
                map.put("message", "fail");
            }
        }catch(Exception e){
            e.printStackTrace();
            map.put("code", 500);
            map.put("message", "fail");
        }
        return map;
    }

    /**
     * 重推财务数据
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=pushToFinanceFail")
    public Map<String,Object> pushToFinanceFail(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        Map<String,Object> map = new HashMap<String,Object>();
        try {
            Integer num = innovateBudgetInfoService.pushFinanceFailByProcessId(Long.valueOf(processId));
            if (1==num){
                map.put("code", 200);
                map.put("message", "success");
            }else if (2==num){
                map.put("code", 200);
                map.put("message", "success-NOTDATA");
            }else {
                map.put("code", 500);
                map.put("message", "fail");
            }
        }catch(Exception e){
            e.printStackTrace();
            map.put("code", 500);
            map.put("message", "fail");
        }
        return map;
    }

    /**
     * 重推pms数据点击事件
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=pushToPmsFailClick")
    public Map<String,Object> pushToPmsFailClick(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        Map<String,Object> map = new HashMap<String,Object>();
        try {
            Integer num = innovateBudgetSearchservice.pushToPmsFailByProcessIdClick(Long.valueOf(processId));
            if (1==num){
                map.put("code", 200);
                map.put("message", "success");
            }else if (2==num){
                map.put("code", 500);
                map.put("message", "fail");
            }else if (3==num){
                //不进行推送
                map.put("code", 500);
                map.put("message", "NO");
            }else {
                map.put("code", 500);
                map.put("message", "fail");
            }
        }catch(Exception e){
            e.printStackTrace();
            map.put("code", 500);
            map.put("message", "fail");
        }
        return map;
    }

    /**
     * 重推财务数据点击事件
     * @param request
     * @return
     * @throws NotLoginException
     */
    @ResponseBody
    @RequestMapping(params = "method=pushToFinanceFailClick")
    public Map<String,Object> pushToFinanceFailClick(HttpServletRequest request) throws NotLoginException {
        String processId = request.getParameter("processId");
        Map<String,Object> map = new HashMap<String,Object>();
        try {
            Integer num = innovateBudgetInfoService.pushFinanceFailByProcessIdClick(Long.valueOf(processId));
            if (1==num){
                map.put("code", 200);
                map.put("message", "success");
            }else if (2==num){
                map.put("code", 500);
                map.put("message", "fail");
            }else {
                map.put("code", 500);
                map.put("message", "fail");
            }
        }catch(Exception e){
            e.printStackTrace();
            map.put("code", 500);
            map.put("message", "fail");
        }
        return map;
    }

    /**
     * 强制关单-创新项目草稿
     * @param processId
     * @return
     */
    @ResponseBody
    @RequestMapping(params = "method=closeProcessDraft")
    public String closeProcessDraft(Long processId) {

        try {
            processService.delete(processId);//删除process表里面数据
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }
}

