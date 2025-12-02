/*
 * FileName: InnovateKnotEndActionHandler.java
 *
 * Company: 北京神州泰岳软件股份有限公司
 * Copyright 2011-2012 (C) Ultrapower Software CO., LTD. All Rights Reserved.
 */
package com.ultra.uflow.extend.innovatev4.innovateproject.actionhandler;

import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.core.process.model.ProcessInfo;
import com.ultra.uflow.extend.innovatev4.innovateproject.service.InnovateBudgetInfoService;
import org.jbpm.graph.def.ActionHandler;
import org.jbpm.graph.exe.ExecutionContext;

/**
 * <p>
 * Description: 创新项目流程结束事件
 * </p>
 *
 * @author lsl
 * @version 4.1

 * <p>
 * History: 
 *
 * Date                     Author         Version     Description
 * ---------------------------------------------------------------------------------
 * 2022-6 下午06:56:13          lsl        4.1         To create
 * </p>
 *
 * @since 
 * @see     
 */
public class InnovateMainKnotEndActionHandler implements ActionHandler {

    private static final long serialVersionUID = 1L;
    private final InnovateBudgetInfoService infoService = Constants.WEB_APPLICATION_CONTEXT.getBean(InnovateBudgetInfoService.class);

    @Override
    public void execute(ExecutionContext executionContext) throws Exception {
        /**
         * 创新项目流程结单
         * 推所有的子流程到关单
         * */
        ProcessInfo mainProcess = executionContext.getProcessInstance().getProcessInfo();
        infoService.complateMainProcess(mainProcess);
    }

}
