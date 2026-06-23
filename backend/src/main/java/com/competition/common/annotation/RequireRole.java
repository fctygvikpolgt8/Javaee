package com.competition.common.annotation;

import java.lang.annotation.*;

/**
 * 要求特定角色注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {
    String value();
}
