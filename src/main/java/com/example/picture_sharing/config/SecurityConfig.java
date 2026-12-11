package com.example.picture_sharing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                // bisa dibuka tanpa login: homepage, login, register, cek username,
                                                // css, js, gambar
                                                .requestMatchers("/", "/login", "/register", "/register/check-username",
                                                                "/css/**", "/js/**", "/images/**", "/uploads/**")
                                                .permitAll()

                                                // khusus admin
                                                .requestMatchers("/admin/**").hasRole("ADMIN")

                                                // form upload dan edit wajib login
                                                .requestMatchers("/pictures/new", "/pictures/*/edit").authenticated()

                                                // gallery dan detail gambar boleh dilihat siapa aja (guest juga)
                                                .requestMatchers(HttpMethod.GET, "/gallery", "/pictures/*").permitAll()

                                                // sisanya (upload, simpan, edit, hapus, my-pictures) wajib login
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                // habis login langsung ke homepage
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error")
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/login?logout")
                                                .permitAll());
                return http.build();
        }

        // hash password pakai bcrypt. password asli ga pernah disimpan di database
        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}