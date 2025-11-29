package com.odintsov.hibernate;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/students/delete").hasRole("ADMIN")
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((req, res, exc) -> {
                            res.sendRedirect("/login");
                        })
                )
                .logout(LogoutConfigurer::permitAll);

        return http.build();
    }


    @Bean
    UserDetailsService userDetailsService() {
        UserDetails alex = User.builder().username("Alex").password(passwordEncoder().encode("1234")).roles("ADMIN")
                .build();

        UserDetails oleg = User.builder().username("Oleg").password(passwordEncoder().encode("oleg")).roles("USER")
                .build();

        return new InMemoryUserDetailsManager(alex, oleg);

        // в реальному додатку можна використовувати UserDetailsService, який отримує дані з бази даних
    }

    @Bean
    PasswordEncoder passwordEncoder() { // створює бін для кодування паролів користувачів, буде використовуватися під час аутентифікації, потрібен для UserDetailsService
        return new BCryptPasswordEncoder();
    }
}

