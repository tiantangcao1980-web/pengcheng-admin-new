package com.pengcheng.common.annotation;

import java.lang.annotation.*;

/**
 * 数据权限过滤注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {
    /**
     * 部门表的别名
     */
    String deptAlias() default "";

    /**
     * 用户表的别名
     */
    String userAlias() default "";

    /**
     * 联盟商表的别名（房产业务数据权限）
     */
    String allianceAlias() default "";

    /**
     * 客户表 ID 字段名（房产业务数据权限：通过客户-项目关系过滤驻场负责项目的客户）
     */
    String projectAlias() default "";

    /**
     * 项目表驻场负责人字段名（房产业务数据权限：直接过滤驻场负责的项目）
     */
    String projectContactAlias() default "";

    /**
     * 成交记录 ID 字段名（房产业务数据权限：通过成交记录关联客户/项目/联盟商过滤）
     */
    String dealAlias() default "";
}
