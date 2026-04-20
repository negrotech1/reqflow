package com.COFREM.reqflow.config;

import com.COFREM.reqflow.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()

                        .requestMatchers("/api/requirements/*/document/html").hasAnyRole("COORDINATOR", "MANAGER", "ANALYST", "DEVELOPER")
                        .requestMatchers("/api/requirements/*/document/pdf").hasAnyRole("COORDINATOR", "MANAGER", "ANALYST", "DEVELOPER")

                        .requestMatchers("/api/glpi/**").hasAnyRole("COORDINATOR", "DEVELOPER")
                        .requestMatchers("/api/requirements/*/formalization/prefill").hasAnyRole("COORDINATOR", "DEVELOPER")
                        .requestMatchers("/api/requirements/*/formalization").hasAnyRole("COORDINATOR", "DEVELOPER")

                        .requestMatchers("/api/requirements/*/signatures/requester").hasRole("REQUESTER")
                        .requestMatchers("/api/requirements/*/signatures/manager").hasRole("MANAGER")

                        .requestMatchers("/api/requirements/*/committee/**").hasAnyRole("COORDINATOR", "MANAGER", "ANALYST")
                        .requestMatchers("/api/requirements/*/prioritization/**").hasRole("COORDINATOR")
                        .requestMatchers("/api/requirements/*/assign-developer").hasRole("COORDINATOR")

                        .requestMatchers("/api/requirements/**").authenticated()
                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .httpBasic(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails coordinator = User.builder()
                .username("coordinador1")
                .password(passwordEncoder.encode("123456"))
                .roles("COORDINATOR")
                .build();

        UserDetails manager = User.builder()
                .username("jefe_tecnologia")
                .password(passwordEncoder.encode("123456"))
                .roles("MANAGER")
                .build();

        UserDetails analyst = User.builder()
                .username("analista_funcional")
                .password(passwordEncoder.encode("123456"))
                .roles("ANALYST")
                .build();

        UserDetails developer = User.builder()
                .username("desarrollador1")
                .password(passwordEncoder.encode("123456"))
                .roles("DEVELOPER")
                .build();

        UserDetails requester = User.builder()
                .username("usuario_solicitante")
                .password(passwordEncoder.encode("123456"))
                .roles("REQUESTER")
                .build();

        return new InMemoryUserDetailsManager(
                coordinator,
                manager,
                analyst,
                developer,
                requester
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}