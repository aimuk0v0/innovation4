package com.ultra.uflow.extend.innovatev4.importExcel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * @description:自定义注解类
 * @author: minghui
 * @date: 2022/9/7 9:28
 **/
@Retention(value = RetentionPolicy.RUNTIME)
@Target(value = ElementType.METHOD)
public @interface SelectValueCheck {
    String selectValue(); //下拉框值输入检查
}
