package com.ultra.uflow.extend.innovatev4.assignmenthandler;

import org.jbpm.graph.exe.ExecutionContext;
import org.jbpm.jpdl.el.impl.JbpmExpressionEvaluator;
import org.jbpm.taskmgmt.def.AssignmentHandler;
import org.jbpm.taskmgmt.exe.Assignable;

public class CxProjectManage implements AssignmentHandler {


    private static final long serialVersionUID = -4000919837689712634L;
    private transient ExecutionContext executionContext;

    @Override
    public void assign(Assignable assignable, ExecutionContext executionContext) throws Exception {
        this.executionContext = executionContext;
        Object technicianManage = this.evaluate("#{form$technicianManage}");
        Object technicianManage2 = this.evaluate("#{form$technicianManage2}");
       
        if (technicianManage!=null && !"".equals(technicianManage)) {
            assignable.setActorId(technicianManage.toString());
        } else {
            assignable.setActorId(technicianManage2.toString());
        }

    }

    Object evaluate(String expression) {
        if (expression == null) {
            return null;
        }
        return JbpmExpressionEvaluator.evaluate(expression, executionContext);
    }

}
