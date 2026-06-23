package com.competition.common.annotation;

import java.lang.annotation.*;

/**
 * 要求登录注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireLogin {
}
