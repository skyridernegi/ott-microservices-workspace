package com.ott.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * PURPOSE: Configure Spring Security for user-service.
 * - BCrypt password encoder for secure password hashing
 * - All /auth/** endpoints are public (no JWT needed to login)
 * - Stateless sessions — we use JWT, no server-side sessions
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Value("${app.security.public-urls:/auth/**,/actuator/**}")
	private String[] publicUrls;
	
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12); // strength 12 = secure
    }

    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
   	public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthFilter) throws Exception {	
    	//Register JwtAuthenticationFilter in SecurityConfig.java
    	//Add JwtAuthenticationFilter back into filterChain(...) and call .addFilterBefore(...) so Spring Security validates incoming Authorization: Bearer <token> headers:
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(publicUrls).permitAll()
                .anyRequest().authenticated()
            )
            .addFilterAt(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);//Spring Security validates incoming Authorization: Bearer <token> headers:
        return http.build();
    }
}