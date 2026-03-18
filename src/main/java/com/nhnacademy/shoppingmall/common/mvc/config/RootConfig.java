package com.nhnacademy.shoppingmall.common.mvc.config;

import com.nhnacademy.shoppingmall.RootBase;
import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;


@EnableAsync
@EnableTransactionManagement
@ComponentScan(
        basePackageClasses = {
                RootBase.class
        },
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ANNOTATION,
                classes = {Controller.class}
        ) // 컨트롤러는 제외하겠다는것
)
public class RootConfig {

    @Bean(name = "dataSource")
    public DataSource dataSource() {
        BasicDataSource dataSource = new BasicDataSource();

        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl("jdbc:mysql://s4.java21.net:13306/nhn_academy_46");
        dataSource.setUsername("nhn_academy_46");
        dataSource.setPassword("s193!UhKNBc3X9(8");

        dataSource.setInitialSize(5);
        dataSource.setMaxTotal(5);
        dataSource.setMaxIdle(5);
        dataSource.setMinIdle(5);

        dataSource.setValidationQuery("select 1");
        dataSource.setTestOnBorrow(true);
        dataSource.setTestOnReturn(true); // 반납할 때 커넥션에 대해 유효성 체크함

        return dataSource;
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
