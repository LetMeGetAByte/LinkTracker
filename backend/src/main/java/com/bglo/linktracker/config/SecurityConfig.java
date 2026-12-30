package com.bglo.linktracker.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class SecurityConfig {
    
    // Used in two places: AuthService hashes with it at registration, and
	// Spring Security checks passwords with it at login.
	// BCrypt is deliberately slow, which makes stolen hashes hard to crack.
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Remembers which sessions belong to which user, so we can end them all
    @Bean
    SessionRegistry sessionRegistry(){
        return new SessionRegistryImpl();
    }

    // Tells the registry when a session ends, so it can forget it
    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher(){
        return new HttpSessionEventPublisher();
    }

    // Every request passes through this chain before reaching a controller
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessionRegistry) throws Exception {
        return http
            // PROTECTED ROUTES: list what is public, lock everything else.
			// New endpoints are then protected by default.   
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                .anyRequest().authenticated())

            // LOGIN: Spring reads "username" and "password", checks them,
			// creates a session with a fresh id, and sends it back as the
			// JSESSIONID cookie. By default it redirects to HTML pages.
			// React only needs a status code, so we replace that behaviour.
            .formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .successHandler((req, res, auth) -> res.setStatus(204))
                .failureHandler((req, res, ex) -> res.setStatus(401))
                .permitAll()
            )

            // LOGOUT: destroys the session on the server
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
            )

            // SESSIONS: -1 means unlimited logins per user. We only turn this on
            // so logins are recorded in the registry and sessions we expire
            // are rejected with 401.
            .sessionManagement(session -> session
                .maximumSessions(-1)
                .sessionRegistry(sessionRegistry)
                .expiredSessionStrategy(event -> event.getResponse().setStatus(401))   
            )

            // CSRF: browsers attach cookies automatically, so another site
			// could try to make requests as our user. Spring puts a token in
			// a readable XSRF-TOKEN cookie, and our React code must copy it
			// into a header. Other sites can't read the cookie to do that.
            .csrf(csrf -> csrf.spa())

            // Not logged in? Answer 401 rather than redirecting to a page
            .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .requestCache(cache -> cache.disable())
            .build();
        
    }
}
