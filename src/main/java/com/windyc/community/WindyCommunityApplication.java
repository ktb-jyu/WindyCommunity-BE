package com.windyc.community;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class WindyCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(WindyCommunityApplication.class, args);
    }

}
