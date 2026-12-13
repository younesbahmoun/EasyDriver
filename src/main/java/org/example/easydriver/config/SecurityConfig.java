package org.example.easydriver.config;

import lombok.RequiredArgsConstructor;
import org.example.easydriver.security.CustomUserDetailsService;
import org.example.easydriver.security.JwtAccessDeniedHandler;
import org.example.easydriver.security.JwtAuthenticationEntryPoint;
import org.example.easydriver.security.JwtAuthenticationFilter;
import org.example.easydriver.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth

                        // Public endpoints (no authentication required)
                        .requestMatchers("/api/auth/**").permitAll()

                        // Admin only
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // Driver
                        .requestMatchers("/api/drivers/**").hasRole("DRIVER")

                        // Passenger
                        .requestMatchers("/api/passengers/**").hasRole("PASSENGER")

                        // Vehicle
                        .requestMatchers("/api/vehicles/**").hasRole("DRIVER")

                        // Trip
                        .requestMatchers(HttpMethod.GET, "/api/trips/search").hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.GET, "/api/trips/**").hasRole("DRIVER")
                        .requestMatchers(HttpMethod.POST, "/api/trips/**").hasRole("DRIVER")
                        .requestMatchers(HttpMethod.PATCH, "/api/trips/**").hasRole("DRIVER")

                        // Reservation
                        .requestMatchers(HttpMethod.POST, "/api/reservations/**").hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.GET, "/api/reservations/**").hasRole("PASSENGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/reservations/**").hasRole("PASSENGER")

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtService, customUserDetailsService);
    }
}
