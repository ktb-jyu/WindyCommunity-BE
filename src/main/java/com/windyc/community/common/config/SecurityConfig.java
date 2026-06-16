package com.windyc.community.common.config;

import com.windyc.community.auth.jwt.JwtAuthenticationFilter;
import com.windyc.community.auth.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.windyc.community.user.domain.Role.ADMIN;

@RequiredArgsConstructor
@Configuration
public class SecurityConfig {

    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityProperties securityProperties;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 로컬 서버이므로 CSRF 보호 기능은 일단 비활성화
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    SecurityProperties.PermitAll permitAll = securityProperties.getPermitAll();
                    permitAll.getGet().forEach(request -> auth.requestMatchers(HttpMethod.GET, request).permitAll());
                    permitAll.getPost().forEach(request -> auth.requestMatchers(HttpMethod.POST, request).permitAll());
                    permitAll.getPut().forEach(request -> auth.requestMatchers(HttpMethod.PUT, request).permitAll());
                    permitAll.getDelete().forEach(request -> auth.requestMatchers(HttpMethod.DELETE, request).permitAll());

                    SecurityProperties.HasRole.Admin admin = securityProperties.getHasRole().getAdmin();
                    admin.getGet().forEach(request -> auth.requestMatchers(HttpMethod.GET, request).hasRole(ADMIN.name()));
                    admin.getPost().forEach(request -> auth.requestMatchers(HttpMethod.POST, request).hasRole(ADMIN.name()));
                    admin.getPut().forEach(request -> auth.requestMatchers(HttpMethod.PUT, request).hasRole(ADMIN.name()));
                    admin.getDelete().forEach(request -> auth.requestMatchers(HttpMethod.DELETE, request).hasRole(ADMIN.name()));
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
