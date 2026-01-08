package com.app.authentication.session.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {
    private AuthenticationProvider authenticationProvider;

    public SecurityConfiguration(AuthenticationProvider authenticationProvider) {
        this.authenticationProvider = authenticationProvider;
    }

    //    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//                .csrf(AbstractHttpConfigurer::disable)
//                .sessionManagement(httpSecuritySessionManagementConfigurer -> httpSecuritySessionManagementConfigurer.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
//                        .sessionFixation(fix -> fix.migrateSession()))
//                .logout(l -> l.logoutUrl("/auth/logout").invalidateHttpSession(true))
//                .authorizeHttpRequests(authorization -> authorization
//                        .requestMatchers("/auth/**", "/static/**", "/testing/**","/users/**")
//                        .permitAll()
//                        .anyRequest().authenticated()
//                )
//                .authenticationProvider(authenticationProvider);
//
//            return http.build();
//    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // هنا تركت CSRF معطّل كما عندك، لكن إن أردت اختبار CSRF فعّلها
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation(SessionManagementConfigurer.SessionFixationConfigurer::migrateSession))
                .logout(l -> l.logoutUrl("/auth/logout").invalidateHttpSession(true))
                .authorizeHttpRequests(authorization -> authorization
                        // IMPORTANT: match "paths within application" — DO NOT include the context-path (/api/v1)
                        .requestMatchers("/auth/**", "/static/**", "/testing/**", "/users/**")
                        .permitAll()
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider);

        return http.build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // الأصول الصحيحة بدون سلاش
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://127.0.0.1:3000",
                "http://10.113.217.135:3000",
                "http://127.0.0.1:8080",
                "http://localhost:8080",
                "http://10.113.217.135:8080"
        ));

        // لو تحتاج تقبل Origins متغيرة، استخدم:
        // config.setAllowedOriginPatterns(List.of("*"));

        // إن كنت لا تستخدم كوكيز HttpOnly، خليه false
        config.setAllowCredentials(true);

        // اسمح بكل الطرق والهيدرز لتفادي preflight مشاكل
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");

        // لو بدك تعرض الهيدرز (اختياري)
        config.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

}
