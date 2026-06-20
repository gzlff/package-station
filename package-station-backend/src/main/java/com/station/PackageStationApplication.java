package com.station;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.station.mapper")
public class PackageStationApplication {

    public static void main(String[] args) {
        SpringApplication.run(PackageStationApplication.class, args);
    }
}
