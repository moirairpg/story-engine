package me.moirai.storyengine.infrastructure.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import me.moirai.storyengine.common.security.authentication.MoiraiUserDetailsService;
import me.moirai.storyengine.common.security.authentication.SessionRenewalService;
import me.moirai.storyengine.common.security.authentication.SessionTerminationService;
import me.moirai.storyengine.common.security.authentication.filter.AuthenticationFilter;
import me.moirai.storyengine.common.security.authentication.filter.CrossSiteRequestFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class AuthenticationSecurityConfig {

    private final String[] unsecuredPaths;
    private final String[] allowedOrigins;
    private final String[] allowedHeaders;
    private final String authenticationFailedPath;
    private final String logoutPath;
    private final MoiraiUserDetailsService userDetailsService;
    private final SessionRenewalService sessionRenewalService;
    private final SessionTerminationService sessionTerminationService;

    public AuthenticationSecurityConfig(
            @Value("${moirai.security.unsecured-paths}") String[] unsecuredPaths,
            @Value("${moirai.security.allowed-origins}") String[] allowedOrigins,
            @Value("${moirai.security.allowed-headers}") String[] allowedHeaders,
            @Value("${moirai.security.redirect-path.fail}") String authenticationFailedPath,
            @Value("${moirai.security.redirect-path.logout}") String logoutPath,
            MoiraiUserDetailsService userDetailsService,
            SessionRenewalService sessionRenewalService,
            SessionTerminationService sessionTerminationService) {

        this.unsecuredPaths = unsecuredPaths;
        this.allowedOrigins = allowedOrigins;
        this.allowedHeaders = allowedHeaders;
        this.authenticationFailedPath = authenticationFailedPath;
        this.logoutPath = logoutPath;
        this.userDetailsService = userDetailsService;
        this.sessionRenewalService = sessionRenewalService;
        this.sessionTerminationService = sessionTerminationService;
    }

    @Bean
    SecurityFilterChain configure(HttpSecurity http) throws Exception {

        return http
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .addFilterAfter(new CrossSiteRequestFilter(allowedOrigins), CorsFilter.class)
                .addFilterBefore(new AuthenticationFilter(
                        unsecuredPaths, authenticationFailedPath, logoutPath,
                        userDetailsService, sessionRenewalService, sessionTerminationService),
                        UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(unsecuredPaths).permitAll()
                        .anyRequest().authenticated())
                .anonymous(anonymous -> anonymous.disable())
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    private CorsConfigurationSource corsConfigurationSource() {

        var configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(allowedOrigins));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(allowedHeaders));
        configuration.setExposedHeaders(List.of(
                AuthenticationFilter.SESSION_RENEWED_HEADER,
                AuthenticationFilter.ACCOUNT_DEACTIVATED_HEADER));
        configuration.setAllowCredentials(true);

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
