package com.yiyuankeyan.security;

import java.lang.annotation.*;

/**
 * Restrict a controller method or class to one or more role codes.
 * The RequireRoleAspect enforces this before method execution.
 * Admin role implicitly passes all checks.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /** One or more role codes permitted to access the annotated element. */
    String[] value() default {};
}
