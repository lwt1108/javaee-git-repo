package com.vctcn;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 无畏契约 VCT CN 国内赛区赛事战队数据管理系统 启动类
 * Spring Boot 4 通过 FilterConfig 注册过滤器，不再使用 @ServletComponentScan。
 */
@SpringBootApplication
@MapperScan("com.vctcn.mapper")
public class VctCnApplication {

    public static void main(String[] args) {
        SpringApplication.run(VctCnApplication.class, args);
    }
}
