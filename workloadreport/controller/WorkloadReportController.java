package com.ultra.uflow.extend.innovatev4.workloadreport.controller;

import java.math.BigDecimal;
import java.util.*;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ultra.uflow.core.flow.service.FlowService;
import com.ultra.uflow.core.process.model.ProcessLog;
import com.ultra.uflow.core.process.service.ProcessLogService;
import com.ultra.uflow.extend.innovate.orginnovate.service.InnovateMainInfoService;
import com.ultra.uflow.extend.innovatev4.workloadReport2.service.WorkloadReportThresholdValueService;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.InnovateWorkloadReport;
import com.ultra.uflow.extend.innovatev4.workloadreport.model.WorkloadChildInfo;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.WorkloadChildService;
import com.ultra.uflow.util.DemandUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.InnovativeInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.InnovateWorkloadReportService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;

@Controller
@RequestMapping(value = "innovate/workload.do")
public class WorkloadReportController {

    @Autowired
    private ProcessLogService logService;
    
    @Autowired
    private InnovateBudgetInfoService innovateBudgetInfoService;
    
    @Autowired
	private ProcessService processService;
    
    @Autowired
	private UserCenterService userCenterService;

    @Autowired
	private WorkloadChildService workloadChildService;

	@Autowired
	private InnovateMainInfoService innovateMainInfoService;

	@Autowired
	private WorkloadReportThresholdValueService workloadReportThresholdValueService;

	@Autowired
	private FlowService flowService;

	@Autowired
	private InnovateWorkloadReportService innovateWorkloadReportService;
    
    @ResponseBody
    @RequestMapping(params = "method=workloadReport")
    public String workloadReport(HttpServletRequest request) {
    	String processIds=request.getParameter("processIds");
    	System.out.println("=========processIds:"+processIds);
    	if(processIds!=null && !"".equals(processIds)) {
    		String[] pids=processIds.split(",");
    		for(String processId:pids) {
				Date date = new Date();
				Calendar calendar = Calendar.getInstance();//得到日历的实例
				calendar.setTime(date);//将现在的时间赋值给Calendar对象
				int c_year = calendar.get(Calendar.YEAR);//取得年份
				int c_month = calendar.get(Calendar.MONTH)+1;//取得月份
    			InnovativeInfo info = innovateBudgetInfoService.findMainInfoByProcessId(Long.parseLong(processId));
    			ProcessInfo processInfo = processService.get(Long.parseLong(processId));
    			
    			Map<String, Object> formData=new HashMap<String, Object>();
    			formData.put("projectProcssId", processId);
    			if(info.getProjectname()!=null) {
    				formData.put("&title", info.getProjectname()+"-工作量上报");
    			}
    			if(info.getProjectname()!=null) {
    				formData.put("projectName", info.getProjectname());
    			}
    			if(processInfo.getKey()!=null) {
    				formData.put("projectCode", info.getKey());
    			}
    				//代办发送
    				formData.put("reqUser", info.getCreator());

    			Staff satff = userCenterService.getStaff(info.getCreator());
    			if(satff!=null) {
    				if(satff.getUserOrgs()!=null) {
        				formData.put("reqDept", satff.getUserOrgs());
        			}
        			if(satff.getMobilePhone()!=null) {
        				formData.put("reqPhone", satff.getMobilePhone());
        			}
        			if(satff.getEmail()!=null) {
        				formData.put("reqMail", satff.getEmail());
        			}
    			}
    			if(info.getProfessionalline()!=null) {
    				formData.put("businessLine", info.getProfessionalline());
    			}
    			if(info.getProfession()!=null) {
    				formData.put("major", info.getProfession());
    			}
    			if(info.getExpendtype()!=null) {
    				formData.put("expendType", info.getExpendtype());
    			}
    			if(info.getProvince()!=null) {
    				formData.put("province", info.getProvince());
    			}
				if (c_month<10){
					String month="0"+""+String.valueOf(c_month);
					formData.put("reportMonth", c_year+"年"+month+"月");
				}else {
					formData.put("reportMonth", c_year+"年"+c_month+"月");
				}

				InnovativeInfo innovativeInfo=info;
				String laborCost = null;
				Double projectCostNumber = 0.0;
				Double laborCostNum = 0.0;
				if (StringUtils.isNotEmpty(innovativeInfo.getCostbudget())) {
					String costbudget = innovativeInfo.getCostbudget();
					Map<String, String> codeMap = new Gson().fromJson(costbudget, new TypeToken<HashMap<String, String>>() {
					}.getType());
					laborCost = codeMap.get("laborCost");
					if (laborCost == null || laborCost.length() == 0) {
						laborCost = "0";
					}
				}
				String key = innovativeInfo.getKey();//创新项目编码
				List<Map<Object, Object>> maps = workloadReportThresholdValueService.queryWorkLoadManCostByKey(key);
				if (maps.size() > 0) {
					for (Map<Object, Object> map : maps) {
						String projectCost = map.get("PROJECT_COST").toString();
						float numberNew = Float.parseFloat(projectCost);
						BigDecimal bigDecimal = new BigDecimal(numberNew);
						double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
						projectCostNumber = projectCostNumber + value;
					}
				}
				if (StringUtils.isNotEmpty(laborCost)) {
					float aFloat = Float.parseFloat(laborCost);
					BigDecimal bigDecimal = new BigDecimal(aFloat);
					laborCostNum = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
				}
				double last = laborCostNum - projectCostNumber;
				float aFloat = Float.parseFloat(String.valueOf(last));
				BigDecimal bigDecimal = new BigDecimal(aFloat);
				double value = bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).doubleValue();
				formData.put("manCostTotal", laborCost);
				formData.put("manCostResidue", String.valueOf(value));
				Long flowId = flowService.getProcessDefinitionDTO("工作量上报流程").getId();
    			try {
					processService.create(flowId, -1L, formData, processInfo.getCreator());
				} catch (NotLoginException e) {
					e.printStackTrace();
				}
    		}
    	}
        
        return "success";
    }


	/**
	 * 查询当前登录人的信息
	 * @return
	 */
	@ResponseBody
	@RequestMapping(params = "method=getNowStaff")
	public String getNowStaff() throws NotLoginException {
		//String man1 = DemandUtil.getAppUrl("ManCostAndWorkUp");
		List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("创新项目");
		int num=0;
		for (int i = 0; i < manCostCanShow.size(); i++) {
			Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
			if (nowStaff!=null){
				if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
					num++;
				}
			}
		}
		System.out.println("num:"+num);
		if (num>0){
			return "是";
		}else {
			return "不是";
		}
	}
	/**
	 * 查询当前登录人的信息
	 * @return
	 */
	@ResponseBody
	@RequestMapping(params = "method=findCanAllWorkLoad")
	public String findCanAllWorkLoad() throws NotLoginException {
		List<String> manCostCanShow = innovateBudgetInfoService.getManCostCanShow("批量发起工作量上报");
		int num=0;
		for (int i = 0; i < manCostCanShow.size(); i++) {
			Staff nowStaff =  innovateBudgetInfoService.getNowStaff();//当前登录人
			if (nowStaff!=null){
				if (manCostCanShow.get(i).equals(nowStaff.getCode().trim())){
					num++;
				}
			}
		}
		if (num>0){
			return "true";
		}else {
			return "false";
		}
	}

	/**
	 * 强制关单
	 * @param processId
	 */
	@ResponseBody
	@RequestMapping(params = "method=closeProcess")
	public String closeProcess(Long processId) {

		try {
			processService.closeProcess(processId);
			WorkloadChildInfo currentMember = workloadChildService.findInnovateInfoByProcessId(processId);
			currentMember.setStatus("1"); //已完成
			workloadChildService.update(currentMember);
			Long mainProcessId = currentMember.getPrimaryProcessId();//主流程id
			List<WorkloadChildInfo> members = workloadChildService.getGroupMemberInfoByProcess(mainProcessId);//所有子流程
			Boolean isSignal = true;
			if (members != null && !members.isEmpty()) {
				for (int i = 0; i < members.size(); i++) {
					WorkloadChildInfo member = members.get(i);
					//对本子流程不做判断
					if (member.getProcessId().longValue() == processId) {
						continue;
					}
					//如果有一个子流程没有完成，则不推主流程
					if ("0".equals(member.getStatus())) {
						isSignal = false;
					}
				}
			}
			//主流程添加日志
			List<ProcessLog> logList = innovateMainInfoService.findProcessesLogs(mainProcessId);
			ProcessInfo processInfo1 = new ProcessInfo();
			processInfo1.setId(mainProcessId);
			ProcessLog log = new ProcessLog();
			log.setProcessInfo(processInfo1);
			log.setTime(new Date());
			//当前处理人
			Staff currentStaff = userCenterService.getCurrentStaff();
			if (currentStaff!=null){
				log.setOperator(currentStaff.getCode());
			}
			log.setOpt(logList.get(1).getOpt());
			log.setTaskName("工作量上报项目经理填写");
			log.setOptMsg("进行了关单处理");
			logService.save(log);
			if (isSignal){
				//推送主流程
				processService.signal(mainProcessId, "项目经理整理");
			}
		} catch (NotLoginException e) {
			e.printStackTrace();
		}
		return "";
	}
	/**
	 * 查询本项目最近一次上报月团队信息。
	 * @param processId 流程id
	 * @param flowName   表单(主流程和子流程)
	 */
	@ResponseBody
	@RequestMapping(params = "method=getLastMessage")
	public List<InnovateWorkloadReport> getLastMessage(Long  processId,String flowName) {
		return workloadChildService.getLastMessage(processId,flowName);
	}


	/**
	 * 强制关单(工作量上报主流程)
	 * @param processId
	 */
	@ResponseBody
	@RequestMapping(params = "method=closeProcessMain")
	public String closeProcessMain(Long processId) {

		try {
			//关闭流程,推送办结
			processService.closeProcess(processId);

			//所有子流程
			List<WorkloadChildInfo> members = workloadChildService.getGroupMemberInfoByProcess(processId);
			if (members != null) {
				//有子流程
				for (int i = 0; i < members.size(); i++) {
                   //删除子流程业务数据
					processService.delete(members.get(i).getProcessId());
					workloadChildService.delete(members.get(i).getId_());
				}
			}
			//删除主流程填写数据
			List<InnovateWorkloadReport> list = innovateWorkloadReportService.getGroupMemberInfoByProcess(processId);
			if (list!=null){
				for (InnovateWorkloadReport report : list){
					innovateWorkloadReportService.delete(report.getId());
				}
			}

			//删除主流程业务数据
			processService.delete(processId);
			innovateWorkloadReportService.deleteByProcessId(processId);
		} catch (NotLoginException e) {
			e.printStackTrace();
		}
		return "";
	}

	/**
	 * 查询人工费用权限
	 * @param type
	 * @return
	 */
	@ResponseBody
	@RequestMapping(params = "method=queryRole")
	public String queryRole(String type) throws NotLoginException {
		return innovateWorkloadReportService.queryRole(type);
	}

	/**
	 * 重推人力数据
	 * @param request
	 * @return
	 * @throws NotLoginException
	 */
	@ResponseBody
	@RequestMapping(params = "method=pushManpowerAgain")
	public HashMap<String,Object> pushManpowerAgain(HttpServletRequest request) throws NotLoginException {
		String month = request.getParameter("month");
		String projectCode = request.getParameter("projectCode");
		return innovateWorkloadReportService.pushManpowerAgain(month,projectCode);
	}
	
}
