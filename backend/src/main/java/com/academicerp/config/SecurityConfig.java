package com.academicerp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Central security rules: who may call which URL (RBAC), Google login, logout and CSRF.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2LoginSuccessHandler loginSuccessHandler;
    private final OAuth2LoginFailureHandler loginFailureHandler;
    private final SecurityErrorHandler securityErrorHandler;

    public SecurityConfig(CustomOAuth2UserService customOAuth2UserService,
                          OAuth2LoginSuccessHandler loginSuccessHandler,
                          OAuth2LoginFailureHandler loginFailureHandler,
                          SecurityErrorHandler securityErrorHandler) {
        this.customOAuth2UserService = customOAuth2UserService;
        this.loginSuccessHandler = loginSuccessHandler;
        this.loginFailureHandler = loginFailureHandler;
        this.securityErrorHandler = securityErrorHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // CSRF protection for POST requests:
        // Spring puts a random token in the "XSRF-TOKEN" cookie, Axios copies it into the
        // "X-XSRF-TOKEN" header automatically, and Spring compares both values.
        // setCsrfRequestAttributeName(null) makes Spring create the cookie on every request.
        CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();
        csrfRequestHandler.setCsrfRequestAttributeName(null);

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfRequestHandler))

            // ----- RBAC: URL rules are checked from top to bottom -----
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/error", "/oauth2/**", "/login/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/students/**", "/api/bills/**", "/api/receipts/**").hasRole("STUDENT")
                .anyRequest().authenticated())

            // ----- Google OAuth 2.0 login -----
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                .successHandler(loginSuccessHandler)
                .failureHandler(loginFailureHandler))

            // ----- JSON 401 / 403 instead of HTML pages or redirects -----
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler))

            // ----- Logout: POST /api/auth/logout destroys the session -----
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(200)));

        return http.build();
    }
}
