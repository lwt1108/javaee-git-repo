package com.vctcn.config;

import com.vctcn.filter.AdminFilter;
import com.vctcn.filter.UserFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 4 过滤器注册配置。
 * 角色隔离逻辑仍由 AdminFilter / UserFilter 实现，此处只负责声明拦截路径与顺序。
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<AdminFilter> adminFilter() {
        FilterRegistrationBean<AdminFilter> bean = new FilterRegistrationBean<>(new AdminFilter());
        bean.addUrlPatterns("/admin/*");
        bean.setOrder(1);
        return bean;
    }

    @Bean
    public FilterRegistrationBean<UserFilter> userFilter() {
        FilterRegistrationBean<UserFilter> bean = new FilterRegistrationBean<>(new UserFilter());
        bean.addUrlPatterns("/user/*");
        bean.setOrder(2);
        return bean;
    }
}
