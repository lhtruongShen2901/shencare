package com.petcare.shen.config;

import com.petcare.shen.service.CustomOAuth2UserService;
import com.petcare.shen.service.CustomUserDetailsService;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 1. KHAI BÁO BIẾN (FINAL) ĐỂ DÙNG CHUNG TOÀN CLASS
    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService oauth2UserService;

    // 2. CONSTRUCTOR INJECTION (BẮT BUỘC ĐỂ KHÔNG BỊ LỖI ĐỎ)
    // Spring sẽ tự động tiêm 2 service này vào khi khởi chạy
    public SecurityConfig(CustomUserDetailsService userDetailsService,
            CustomOAuth2UserService oauth2UserService) {
        this.userDetailsService = userDetailsService;
        this.oauth2UserService = oauth2UserService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(userDetailsService); // Dùng biến từ Constructor
        auth.setPasswordEncoder(passwordEncoder());
        return auth;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        // Tài nguyên tĩnh
                        .requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
                        .requestMatchers("/pet-photos/**", "/service-photos/**", "/uploads/**", "/medical-records/**")
                        .permitAll()
                        // Public
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/register", "/login", "/error",
                                "/forgot-password", "/", "/portal/dashboard", "/about", "/contact")
                        .permitAll()
                        .requestMatchers("/admin/inventory/**", "/admin/suppliers/**")
                        .hasAnyAuthority("ADMIN", "DOCTOR").requestMatchers("/profile/**", "/api/**").authenticated()
                        // Phân quyền
                        .requestMatchers("/profile/**", "/api/**").authenticated()
                        .requestMatchers("/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/doctor/**").hasAuthority("DOCTOR")
                        .requestMatchers("/receptionist/customers/**").hasAnyAuthority("RECEPTIONIST", "DOCTOR")
                        .requestMatchers("/receptionist/**").hasAuthority("RECEPTIONIST")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/perform_login")
                        .successHandler(mySuccessHandler())
                        .failureUrl("/login?error")
                        .permitAll())
                // --- GOOGLE LOGIN ---
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo
                                // Lỗi cũ đã được sửa: biến oauth2UserService giờ đã được lấy từ Constructor
                                .userService(oauth2UserService))
                        .successHandler(mySuccessHandler()))
                // --------------------
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                .rememberMe(remember -> remember
                        .key("uniqueAndSecretKey")
                        .tokenValiditySeconds(86400 * 7)
                        // Lỗi cũ đã được sửa: biến userDetailsService giờ đã được lấy từ Constructor
                        .userDetailsService(userDetailsService))
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied"))
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler mySuccessHandler() {
        return (request, response, authentication) -> {
            SavedRequest savedRequest = new HttpSessionRequestCache().getRequest(request, response);
            if (savedRequest != null) {
                response.sendRedirect(savedRequest.getRedirectUrl());
                return;
            }

            var authorities = authentication.getAuthorities();
            String role = authorities.isEmpty() ? "" : authorities.iterator().next().getAuthority();

            if (role.equals("ADMIN")) {
                response.sendRedirect("/admin/dashboard");
            } else if (role.equals("DOCTOR")) {
                response.sendRedirect("/doctor/dashboard");
            } else if (role.equals("RECEPTIONIST")) {
                response.sendRedirect("/receptionist/dashboard");
            } else if (role.equals("CUSTOMER")) {
                response.sendRedirect("/");
            } else {
                response.sendRedirect("/");
            }
        };
    }
}
