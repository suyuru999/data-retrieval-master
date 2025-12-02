
package com.ruoyi.ard.dataretrieval.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.ruoyi.ard.dataretrieval.mapper.marker.VsDataSourceMapper;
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

import javax.sql.DataSource;

/*
 * 业务库（vs）数据源配置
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
        markerInterface = VsDataSourceMapper.class,
        sqlSessionFactoryRef = "vsSqlSessionFactory"
)
public class VsDataSourceConfig {

    /**
     * 绑定到 spring.datasource.vs.* 的 Druid 数据源
     */
    @Bean(name = "vsDataSource")
    @ConfigurationProperties(prefix = "spring.datasource.vs")
    public DataSource vsDataSource() {
        return new DruidDataSource();
    }
    
    /**
     * 业务库专用 JdbcTemplate
     */
    @Bean(name = "vsJdbcTemplate")
    public JdbcTemplate vsJdbcTemplate(@Qualifier("vsDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
    
    /**
     * 业务库专用事务管理器
     */
    @Bean(name = "vsTransactionManager")
    public DataSourceTransactionManager vsTransactionManager(@Qualifier("vsDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
    
    /**
     * 业务库专用 SqlSessionFactory（仅加载 dataretrieval 的 Mapper XML）
     */
    @Bean(name = "vsSqlSessionFactory")
    public SqlSessionFactory vsSqlSessionFactory(@Qualifier("vsDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        org.springframework.core.io.Resource[] resources1 = resolver.getResources("classpath*:mapper/ard/dataretrieval/**/*.xml");
        org.springframework.core.io.Resource[] resources2 = resolver.getResources("classpath*:mapper/web/dps/**/*.xml");
        org.springframework.core.io.Resource[] all = concat(resources1, resources2);
        factoryBean.setMapperLocations(all);
        factoryBean.setTypeAliasesPackage("com.ruoyi.ard.dataretrieval.domain");
        return factoryBean.getObject();
    }
    
    private org.springframework.core.io.Resource[] concat(org.springframework.core.io.Resource[] a, org.springframework.core.io.Resource[] b) {
        org.springframework.core.io.Resource[] merged = new org.springframework.core.io.Resource[a.length + b.length];
        System.arraycopy(a, 0, merged, 0, a.length);
        System.arraycopy(b, 0, merged, a.length, b.length);
        return merged;
    }
}


