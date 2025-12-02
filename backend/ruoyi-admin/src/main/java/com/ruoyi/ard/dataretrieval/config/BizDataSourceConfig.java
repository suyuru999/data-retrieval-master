package com.ruoyi.ard.dataretrieval.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import com.ruoyi.ard.dataretrieval.mapper.marker.BizDataSourceMapper;

import javax.sql.DataSource;

/*
 * 业务库（biz）数据源配置
 * - 面向模块：com.ruoyi.web.controller.dps、com.ruoyi.ard.dataretrieval
 * - Mapper 包：com.ruoyi.ard.dataretrieval.mapper
 * - XML 路径：mapper/ard/dataretrieval（递归加载）
 */
@Configuration
@MapperScan(
        basePackages = {
                "com.ruoyi.ard.dataretrieval.mapper",
                "com.ruoyi.web.mapper.dps"
        },
        markerInterface = BizDataSourceMapper.class,
        sqlSessionFactoryRef = "bizSqlSessionFactory"
)
public class BizDataSourceConfig {

    /**
     * 绑定到 spring.datasource.biz.* 的 Druid 数据ruoyi-admin\src\main\java\com\ruoyi\web\controller\dps\DataSearchController.java源
     */
    @Bean(name = "bizDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.biz")
    public DataSource bizDataSource() {
        return new DruidDataSource();
    }

    /**
     * 业务库专用 JdbcTemplate
     */
    @Bean(name = "bizJdbcTemplate")
    public JdbcTemplate bizJdbcTemplate(@Qualifier("bizDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    /**
     * 业务库专用事务管理器
     */
    @Bean(name = "bizTransactionManager")
    public DataSourceTransactionManager bizTransactionManager(@Qualifier("bizDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * 业务库专用 SqlSessionFactory（加载 dataretrieval 和 web.dps 的 Mapper XML）
     */
    @Bean(name = "bizSqlSessionFactory")
    public SqlSessionFactory bizSqlSessionFactory(@Qualifier("bizDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        
        // 合并两个路径的XML文件
        org.springframework.core.io.Resource[] resources1 = resolver.getResources("classpath*:mapper/ard/dataretrieval/**/*.xml");
        org.springframework.core.io.Resource[] resources2 = resolver.getResources("classpath*:mapper/web/dps/*Mapper.xml");
        org.springframework.core.io.Resource[] allResources = new org.springframework.core.io.Resource[resources1.length + resources2.length];
        System.arraycopy(resources1, 0, allResources, 0, resources1.length);
        System.arraycopy(resources2, 0, allResources, resources1.length, resources2.length);
        
        factoryBean.setMapperLocations(allResources);
        factoryBean.setTypeAliasesPackage("com.ruoyi.ard.dataretrieval.domain,com.ruoyi.web.domain.dps");
        return factoryBean.getObject();
    }
}


