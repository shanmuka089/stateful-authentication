package com.example.stateful_authentication.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig
{
    @Bean
    public PasswordEncoder passwordEncoder() 
    {
        return new BCryptPasswordEncoder(11);
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity)
    {

        try
        {
            httpSecurity.csrf(httpSecurityCsrfConfigurer -> httpSecurityCsrfConfigurer.disable())
                    .authorizeHttpRequests(authorizeHttpRequests -> authorizeHttpRequests
                            .requestMatchers("/register", "/user-login", "/error")
                            .permitAll()
                            .anyRequest()
                            .authenticated()
                    )
                    .sessionManagement(sessionManagement -> sessionManagement
                            .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                    )
                    .formLogin(formLoginConfigurer -> formLoginConfigurer
                            .disable()
                    )
                    .logout(logoutConfigurer -> logoutConfigurer
                            .logoutUrl("/logout")
                            .logoutSuccessUrl("/user-login?logout")
                            .invalidateHttpSession(true)
                    );
            return httpSecurity.build();
        } catch(Exception e)
        {
            throw new RuntimeException(e);
        }
    }
    
    @Bean
    public SecurityContextRepository contextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
    
}
