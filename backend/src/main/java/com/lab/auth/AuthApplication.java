package com.lab.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lab.auth.mapper")
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
        System.out.println();
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║              Startup Success!                             ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.println("║  实验四：用户登录与权限管理系统                              ║");
        System.out.println("║  Lab4 Auth System - Spring Boot + Shiro + JWT             ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.println("║  Access URLs:                                             ║");
        System.out.println("║  - Frontend:  http://localhost:8084                       ║");
        System.out.println("║  - Backend:   http://localhost:8082                       ║");
        System.out.println("║  - Health:    http://localhost:8082/actuator/health       ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.println("║  Test Accounts:                                           ║");
        System.out.println("║  - Admin: admin / admin123                                ║");
        System.out.println("║  - User:  user  / user123                                 ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
    }
}
