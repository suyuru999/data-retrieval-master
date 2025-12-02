package com.ruoyi.ard.dataretrieval.mapper.annotation;

import java.lang.annotation.*;

/**
 * 标记需要使用主数据源（spring.datasource.*）的 Mapper。
 * 这些 Mapper 将由应用启动类上的全局 @MapperScan 扫描，
 * 同时会被 Biz/Vs 专用数据源的扫描器排除。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MainDataSourceMapper {
}

