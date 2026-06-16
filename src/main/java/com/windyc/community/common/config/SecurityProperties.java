package com.windyc.community.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "auth")
public class SecurityProperties {

    private PermitAll permitAll = new PermitAll();
    private HasRole hasRole = new HasRole();

    @Getter
    @Setter
    public static class PermitAll {
        private List<String> post = new ArrayList<>();
        private List<String> get = new ArrayList<>();
        private List<String> put = new ArrayList<>();
        private List<String> delete = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class HasRole {
        private Admin admin = new Admin();

        @Getter
        @Setter
        public static class Admin {
            private List<String> post = new ArrayList<>();
            private List<String> get = new ArrayList<>();
            private List<String> put = new ArrayList<>();
            private List<String> delete = new ArrayList<>();
        }
    }
}
