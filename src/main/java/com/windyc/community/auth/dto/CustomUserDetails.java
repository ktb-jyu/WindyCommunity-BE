package com.windyc.community.auth.dto;

import com.windyc.community.user.domain.Role;
import com.windyc.community.user.domain.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Getter
public class CustomUserDetails implements UserDetails, CredentialsContainer {
    private final Long userId;
    private final String email;
    private String password;
    private final Role role;

    public CustomUserDetails(User user) {
        userId = user.getId();
        email = user.getEmail();
        password = user.getPassword();
        role = user.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority(role.name()));
    }

    // 인증 전에는 비밀번호 해시값, 후에는 null 반환
    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    /* 인증 완료 후 Spring Security가 자동 호출
     * 인증 성공 후 본 객체를 SecurityContextHolder에 보관(세션 만료 or 작업 종료)
     * 메모리 덤프 공격, 세션 탈취, 코드 취약점 등으로 비밀번호 해시값 노출 방지
     */
    @Override
    public void eraseCredentials() {
        password = null;
    }

    // 휴면 계정 정책을 도입할 경우, 휴면 계정으로 false를 반환하면 AccountExpiredException 발생
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // 비밀번호 5회 오류 등 계정 잠금 정책을 도입할 경우, false를 반환하면 LockedException 발생
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /* 90일마다 비밀번호 변경 등 비밀번호 유효기간 정책을 도입할 경우, false를 반환하면 CredentialsExpiredException 발생
     * 비밀번호 검사 후 호출
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    // 계정 SNS 비인증이나 강제 비활성화 등 계정 비활성화 정책을 도입할 경우, false를 반환하면 AccountExpiredException 발생
    @Override
    public boolean isEnabled() {
        return true;
    }
}
