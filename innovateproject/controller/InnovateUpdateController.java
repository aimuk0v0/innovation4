package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.common.model.Page;
import com.ultra.uflow.core.form.service.FormDataService;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.core.process.service.ProcessService;
import com.ultra.uflow.extend.innovatev4.innovateproject.model.*;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.*;
import com.ultra.uflow.module.file.model.Attach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lsl
 */
@Controller
@RequestMapping("/innovateUpdate.do")
public class InnovateUpdateController {

	@Autowired
	private InnovateUpdateFileService innovateUpdateFileService;
	@Autowired
	private InnovateUpdateService innovateUpdateService;
	@Autowired
	private PublicLibraryInterfaceService publicLibraryInterfaceService;
	@Autowired
	private ProcessService processService;
	@Autowired
	private FormDataService formDataService;
	@Autowired
	private InnovateBudgetInfoService innovateBudgetInfoService;

	/**
	 * 附件和流程ID绑定关系
	 */
	@ResponseBody
	@RequestMapping(params = "method=addToContractFile")
	public void addToContractFile(HttpServletRequest request, HttpServletResponse response) {
		String fileId = request.getParameter("fileId");
		String fileName = request.getParameter("fileName");
		String cxProcessId = request.getParameter("cxProcessId");
		String processId = request.getParameter("processId");
		innovateUpdateFileService.addToExtProcessAttach(fileId,fileName,cxProcessId,processId);
	}

	/**
	 * 将创新附件的流程ID移动到临时文件
	 */
	@ResponseBody
	@RequestMapping(params = "method=moveFileToNewUpdate")
	public void moveFileToNewUpdate(HttpServletRequest request, HttpServletResponse response) {
		String cxProcessId = request.getParameter("cxProcessId");
		String processId = request.getParameter("processId");
		innovateUpdateFileService.moveFileToNewUpdate(Long.valueOf(processId),Long.valueOf(cxProcessId));
	}


	/**
	 * 查询项目附件
	 */
	@ResponseBody
	@RequestMapping(params = "method=getAttachList")
	public List<Attach> getAttachList(HttpServletRequest request, HttpServletResponse response) {
		String cxProcessId = request.getParameter("cxProcessId");
		String processId = request.getParameter("processId");
		List<Attach> attachList = innovateUpdateFileService.getAttachByProcessInfo(cxProcessId,processId);
		return attachList;
	}


	/**
	 * 删除附件
	 */
	@ResponseBody
	@RequestMapping(params = "method=deleteUpdateFile")
	public void deleteUpdateFile(HttpServletRequest request, HttpServletResponse response) {
		String fileId = request.getParameter("fileId");
		String processId = request.getParameter("processId");
		innovateUpdateFileService.deleteUpdateFile(fileId,Long.valueOf(processId));
	}

	/***
	 * 查询创新项目变更流程
	 *
	 */
	@ResponseBody
	@RequestMapping(params = "method=projectUpdateQuery")
	public Map<String, Object> projectUpdateQuery(HttpServletRequest request, int pageNo, int pageSize) throws NotLoginException {

		Map<String, String> params = new LinkedHashMap<String, String>();
		String projectName = request.getParameter("projectName");//研发项目名称
		String projectKey = request.getParameter("projectKey");//研发项目编号
		String budgetCoding = request.getParameter("budgetCoding");//预算项目编号
		String dept = request.getParameter("dept");//研发单位
		String updateNumber = request.getParameter("updateNumber");//变更编码
		String taskName = request.getParameter("taskName");//当前任务
		params.put("projectName",projectName);
		params.put("projectKey",projectKey);
		params.put("budgetCoding",budgetCoding);
		params.put("dept",dept);
		params.put("updateNumber",updateNumber);
		params.put("taskName",taskName);

		Page page = innovateUpdateService.projectUpdateQuery(pageNo, pageSize, params);
		Map<String, Object> map = new LinkedHashMap<String, Object>();
		map.put("total", page.getTotalLength());
		map.put("page", page.getPageNo());
		map.put("rows", page.getData());
		return map;
	}

	@ResponseBody
	@RequestMapping(params = "method=testPublic")
	public String projectUpdateQuery() throws NotLoginException {
		return publicLibraryInterfaceService.getProjectAcceptanceStatus1111();

	}

	@ResponseBody
	@RequestMapping(params = "method=getProjectAcceptanceStatus")
	public String getProjectAcceptanceStatus() throws NotLoginException {
		return publicLibraryInterfaceService.getProjectAcceptanceStatus("CHNTZCP202508071316251");

	}

	/**
	 * 强制关单-创新项目变更
	 * @param processId
	 * @return
	 */
	@ResponseBody
	@RequestMapping(params = "method=closeProjectUpdate")
	public String closeProjectUpdate(Long processId) {

		try {
			//关闭流程,推送办结
			processService.closeProcess(processId);
			//删除业务表数据
			processService.delete(processId);
			//删除底层数据
			InnovateUpdate innovateUpdate = innovateUpdateService.getData(processId);
			if (innovateUpdate!=null){
				innovateUpdateService.delete(innovateUpdate.getId_());
			}
			//需要给pms推送解冻
			//todo
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}

	/**
	 * 将创新站址移动到项目变更站址中
	 */
	@ResponseBody
	@RequestMapping(params = "method=moveSiteToNewUpdate")
	public void moveSiteToNewUpdate(HttpServletRequest request, HttpServletResponse response) {
		String cxProcessId = request.getParameter("cxProcessId");
		String processId = request.getParameter("processId");
		innovateUpdateFileService.moveSiteToNewUpdate(Long.valueOf(processId),Long.valueOf(cxProcessId));
	}
	/**
	 * 删除当前流程站址
	 */
	@ResponseBody
	@RequestMapping(params = "method=deleteSiteToNewUpdate")
	public void deleteSiteToNewUpdate(HttpServletRequest request, HttpServletResponse response) {
		String processId = request.getParameter("processId");
		innovateUpdateFileService.deleteSiteToNewUpdate(Long.valueOf(processId));
	}

	/**
	 * 查询站址,包含站址对应需求单编号的状态
	 */
	@ResponseBody
	@RequestMapping(params = "method=getSiteUpdate")
	public List<InnovateSiteUpdate> getSiteUpdate(HttpServletRequest request){
		String processId = request.getParameter("processId");
		return innovateUpdateFileService.getSiteUpdate(Long.valueOf(processId.toString()));
	}
	/**
	 * 查询站址
	 */
	@ResponseBody
	@RequestMapping(params = "method=getSiteInnovate")
	public List<InnovateSite> getSiteInnovate(HttpServletRequest request){
		String processId = request.getParameter("processId");
		return innovateUpdateFileService.getSiteInnovate(Long.valueOf(processId.toString()));
	}

	/***
	 * 查询数据是否进行修改
	 *
	 */
	@ResponseBody
	@RequestMapping(params = "method=checkDataIsUpdate")
	public List<String> checkDataIsUpdate(HttpServletRequest request) throws NotLoginException {
		ArrayList<String> list = new ArrayList<String>();
		//旧的数据流程ID
		String oldProcessId = request.getParameter("oldProcessId");
		ProcessInfo processInfo = processService.get(Long.valueOf(oldProcessId));
		//新的数据流程ID
		String newProcessId = request.getParameter("newProcessId");
		//字段字符串,使用逗号隔开
		String fields = request.getParameter("fields");
		String[] fieldArray = fields.split(",");
		for (String field : fieldArray) {
			Object processFieldValue = formDataService.getProcessFieldValue(Long.valueOf(oldProcessId), field);
			Object processFieldValueNew = formDataService.getProcessFieldValue(Long.valueOf(newProcessId), field);
			if (!"".equals(processFieldValue) && "".equals(processFieldValueNew)){
				list.add("#field_"+field);
				continue;
			}
			if ("".equals(processFieldValue) && !"".equals(processFieldValueNew)){
				list.add("#field_"+field);
				continue;
			}

			if (!"".equals(processFieldValue) && !"".equals(processFieldValueNew)){
				if (!processFieldValue.toString().equals(processFieldValueNew.toString())){
					//变更了
					list.add("#field_"+field);
				}
			}
		}
		if ("创新项目".equals(processInfo.getPdName())){
			InnovativeInfo innovativeInfo = innovateBudgetInfoService.findMainInfoByProcessId(Long.valueOf(oldProcessId));
			InnovateUpdate innovateUpdateServiceData = innovateUpdateService.getData(Long.valueOf(newProcessId));
			if (!innovateUpdateServiceData.getResearchUnit().equals(innovativeInfo.getResearchanddeunit())){
				list.add("#field_researchAndDeUnit1");
			}
		}

		return list;
	}

}
