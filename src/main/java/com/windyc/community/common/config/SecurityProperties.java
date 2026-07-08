package com.windyc.community.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

@Getter
@Setter
@ConfigurationProperties(prefix = "auth")
public class SecurityProperties {

    private ShouldNotFilter shouldNotFilter = new ShouldNotFilter();
    private PermitAll permitAll = new PermitAll();
    private HasRole hasRole = new HasRole();

    @Getter
    @Setter
    public static abstract class HttpMethodMatcher {
        private List<String> post = new ArrayList<>();
        private List<String> get = new ArrayList<>();
        private List<String> put = new ArrayList<>();
        private List<String> delete = new ArrayList<>();

        public List<String> getUrisByMethod(String method) {
            if (HttpMethod.GET.matches(method)) return get;
            if (HttpMethod.POST.matches(method)) return post;
            if (HttpMethod.PUT.matches(method)) return put;
            if (HttpMethod.DELETE.matches(method)) return delete;
            return Collections.emptyList();
        }

        public void forEach(BiConsumer<HttpMethod, String> action) {
            get.forEach(url -> action.accept(HttpMethod.GET, url));
            post.forEach(url -> action.accept(HttpMethod.POST, url));
            put.forEach(url -> action.accept(HttpMethod.PUT, url));
            delete.forEach(url -> action.accept(HttpMethod.DELETE, url));
        }
    }

    public static class ShouldNotFilter extends HttpMethodMatcher {
    }

    public static class PermitAll extends HttpMethodMatcher {
    }

    @Getter
    @Setter
    public static class HasRole {
        private Admin admin = new Admin();

        @Getter
        @Setter
        public static class Admin extends HttpMethodMatcher {
        }
    }
}
