package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)

public @interface AutoFill {

    //指定操作类型: UPDATE INSERT
    OperationType value();
    //自定义切面类，同意拦截加入了AutoFill注解的方法，通过反射为公共字段赋值
}
