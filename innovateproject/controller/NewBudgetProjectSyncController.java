package com.ultra.uflow.extend.innovatev4.innovateproject.controller;

import com.alibaba.fastjson.JSONObject;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.NewBudgetProjectSyncService;
import com.ultra.uflow.extend.innovatev4.workloadreport.service.RevieveProjectCostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * @author lsl
 */
@Controller
@RequestMapping(value = "/api/budgetProjectSync")
public class NewBudgetProjectSyncController {

	@Autowired
	private NewBudgetProjectSyncService newBudgetProjectSyncService;

	@ResponseBody
	@RequestMapping("/budgetSearchBudgetProjectSync.do")
	public JSONObject budgetSearchBudgetProjectSync(@RequestBody JSONObject param){
		return newBudgetProjectSyncService.budgetSearchBudgetProjectSync(param);
	}

	
}
