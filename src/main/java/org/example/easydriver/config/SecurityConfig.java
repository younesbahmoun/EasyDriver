package org.example.easydriver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
//        10 default Cost Factor (BCrypt)
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth

//                        driver
                        .requestMatchers(HttpMethod.GET, "/api/drivers/*").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/drivers/*").hasAnyRole("ADMIN", "DRIVER")
                        .requestMatchers("/api/drivers/**").hasRole("ADMIN")

//                        passenger
                        .requestMatchers(HttpMethod.GET, "/api/passengers/search").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/passengers/*").hasAnyRole("ADMIN", "PASSENGER")
                        .requestMatchers(HttpMethod.PUT, "/api/passengers/*").hasAnyRole("ADMIN", "PASSENGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/passengers/*").hasAnyRole("ADMIN", "PASSENGER")
                        .requestMatchers("/api/passengers/**").hasRole("ADMIN")

//                        vehicles
                        .requestMatchers(HttpMethod.GET, "/api/vehicles").hasRole("ADMIN")
                        .requestMatchers("/api/vehicles/**").hasAnyRole("ADMIN", "DRIVER")

//                        Trip
                        .requestMatchers(HttpMethod.GET, "/api/trips/search").hasRole("PASSENGER")
                        .requestMatchers("/api/trips/**").hasRole("DRIVER")

//                        auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .httpBasic(Customizer.withDefaults()); // add addFilterBefore(jwtAuthFilter, ...)

        return http.build();
    }
}