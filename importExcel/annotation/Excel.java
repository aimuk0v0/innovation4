package com.ultra.uflow.extend.innovatev4.importExcel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * @description:自定义注解类,excel首行标题校验
 * @author: minghui
 * @date: 2022/9/4 19:29
 **/
@Retention(value = RetentionPolicy.RUNTIME)
@Target(value = ElementType.FIELD)
public @interface Excel {
    String columnName();//列的名字

    int columnIndex() default -1;//决定生成的顺序

    boolean isMust() default true; // 是否为必须值,默认是必须的
}
