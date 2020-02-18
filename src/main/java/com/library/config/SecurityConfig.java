package com.library.config;

import com.library.security.CustomUserDetailsService;
import com.library.security.JwtAuthenticationEntryPoint;
import com.library.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration for the Library Management System.
 * 
 * Configures JWT-based stateless authentication with role-based access control.
 * Uses Spring Security 5.3 patterns (2020 era).
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
        securedEnabled = true,
        jsr250Enabled = true,
        prePostEnabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    public SecurityConfig(CustomUserDetailsService userDetailsService,
                         JwtAuthenticationEntryPoint unauthorizedHandler,
                         JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Override
    public void configure(AuthenticationManagerBuilder authenticationManagerBuilder) throws Exception {
        authenticationManagerBuilder
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring()
                .antMatchers("/resources/**")
                .antMatchers("/static/**")
                .antMatchers("/css/**")
                .antMatchers("/js/**")
                .antMatchers("/images/**")
                .antMatchers("/webjars/**");
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for stateless JWT authentication
            .csrf()
                .disable()
            
            // Enable CORS
            .cors()
                .and()
            
            // Exception handling
            .exceptionHandling()
                .authenticationEntryPoint(unauthorizedHandler)
                .and()
            
            // Stateless session management
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
            
            // Frame options for H2 console
            .headers()
                .frameOptions()
                .sameOrigin()
                .and()
            
            // Authorization rules
            .authorizeRequests()
                // Public endpoints
                .antMatchers("/").permitAll()
                .antMatchers("/api/v1/auth/**").permitAll()
                .antMatchers("/h2-console/**").permitAll()
                .antMatchers("/actuator/health").permitAll()
                .antMatchers("/actuator/info").permitAll()
                
                // Swagger UI
                .antMatchers("/swagger-ui.html").permitAll()
                .antMatchers("/swagger-ui/**").permitAll()
                .antMatchers("/swagger-resources/**").permitAll()
                .antMatchers("/v3/api-docs/**").permitAll()
                .antMatchers("/webjars/**").permitAll()
                
                // Public read access to books, authors, categories, publishers
                .antMatchers(HttpMethod.GET, "/api/v1/books/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/v1/authors/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll()
                .antMatchers(HttpMethod.GET, "/api/v1/publishers/**").permitAll()
                
                // Authenticated access for modifications
                .antMatchers(HttpMethod.POST, "/api/v1/books/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/v1/books/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/v1/books/**").hasAnyRole("LIBRARIAN", "ADMIN")
                
                .antMatchers(HttpMethod.POST, "/api/v1/authors/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/v1/authors/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/v1/authors/**").hasAnyRole("LIBRARIAN", "ADMIN")
                
                .antMatchers(HttpMethod.POST, "/api/v1/categories/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/v1/categories/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/v1/categories/**").hasAnyRole("LIBRARIAN", "ADMIN")
                
                .antMatchers(HttpMethod.POST, "/api/v1/publishers/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.PUT, "/api/v1/publishers/**").hasAnyRole("LIBRARIAN", "ADMIN")
                .antMatchers(HttpMethod.DELETE, "/api/v1/publishers/**").hasAnyRole("LIBRARIAN", "ADMIN")
                
                // User management - Admin only
                .antMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .antMatchers("/api/v1/users/**").hasAnyRole("LIBRARIAN", "ADMIN")
                
                // All other requests require authentication
                .anyRequest().authenticated();

        // Add JWT filter before UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
