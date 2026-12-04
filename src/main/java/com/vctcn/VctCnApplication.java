package com.vctcn;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

/**
 * 无畏契约 VCT CN 国内赛区赛事战队数据管理系统 启动类
 */
@SpringBootApplication
@MapperScan("com.vctcn.mapper")
@ServletComponentScan(basePackages = "com.vctcn.filter")
public class VctCnApplication {

    public static void main(String[] args) {
        SpringApplication.run(VctCnApplication.class, args);
    }
}
