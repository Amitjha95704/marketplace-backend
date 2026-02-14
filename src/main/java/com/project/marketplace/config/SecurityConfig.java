//
//
//package com.project.marketplace.config;
//
//import com.project.marketplace.security.jwt.AuthEntryPointJwt;
//import com.project.marketplace.security.jwt.AuthTokenFilter;
//import com.project.marketplace.security.services.UserDetailsServiceImpl;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod; 
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.web.servlet.config.annotation.CorsRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//@EnableMethodSecurity
//public class SecurityConfig {
//    
//    @Autowired
//    UserDetailsServiceImpl userDetailsService;
//
//    @Autowired
//    private AuthEntryPointJwt unauthorizedHandler;
//
//    // Inject the AuthTokenFilter bean instead of creating a new one
//    @Autowired
//    private AuthTokenFilter authTokenFilter;
//
//    @Bean
//    public DaoAuthenticationProvider authenticationProvider() {
//        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//        authProvider.setUserDetailsService(userDetailsService);
//        authProvider.setPasswordEncoder(passwordEncoder());
//        return authProvider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
//        return authConfig.getAuthenticationManager();
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http.csrf(csrf -> csrf.disable())
//                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth ->
//                        auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow all OPTIONS requests
//                                .requestMatchers("/api/auth/**").permitAll() 
//                                .requestMatchers("/api/public/**").authenticated() // For viewing public profiles
//                                .requestMatchers("/api/admin/**").hasRole("ADMIN") // <-- Admin only routes
//                                .requestMatchers("/api/projects/all").authenticated()
//                                .requestMatchers("/api/org/**").hasRole("ORGANIZATION") 
//                                .requestMatchers("/api/dev/**").hasRole("DEVELOPER") 
//                                .requestMatchers("/api/files/**").authenticated() 
//                                .requestMatchers("/api/notifications/**").authenticated()
//                                .anyRequest().authenticated() 
//                );
//
//        http.authenticationProvider(authenticationProvider());
//        
//        // Use the injected authTokenFilter
//        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
//        
//        return http.build();
//    }
//
//    @Bean
//    public WebMvcConfigurer corsConfigurer() {
//        return new WebMvcConfigurer() {
//            @Override
//            public void addCorsMappings(CorsRegistry registry) {
//                registry.addMapping("/api/**") // Allow all API routes
//                        .allowedOrigins("http://localhost:5173") // Your Vite frontend URL (Update for production)
//                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
//                        .allowedHeaders("*")
//                        .allowCredentials(true);
//            }
//        };
//    }
//}

package com.project.marketplace.config;

import com.project.marketplace.security.jwt.AuthEntryPointJwt;
import com.project.marketplace.security.jwt.AuthTokenFilter;
import com.project.marketplace.security.services.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod; 
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    
    @Autowired
    UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    // Inject the AuthTokenFilter bean instead of creating a new one
    @Autowired
    private AuthTokenFilter authTokenFilter;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http.csrf(csrf -> csrf.disable())
//                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth ->
//                        auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // Allow all OPTIONS requests
//                                .requestMatchers("/api/auth/**").permitAll() 
//                                // --- FIX IS HERE ---
//                                // Public APIs (Verify Certificate, View Public Profile) sabke liye khuli honi chahiye
//                                .requestMatchers("/api/public/**").permitAll() 
//                                // -------------------
//                                .requestMatchers("/api/admin/**").hasRole("ADMIN") 
//                                .requestMatchers("/api/projects/all").authenticated()
//                                .requestMatchers("/api/org/**").hasRole("ORGANIZATION") 
//                                .requestMatchers("/api/dev/**").hasRole("DEVELOPER") 
//                                .requestMatchers("/api/files/**").authenticated() 
//                                .requestMatchers("/api/notifications/**").authenticated()
//                                .anyRequest().authenticated() 
//                );
//
//        http.authenticationProvider(authenticationProvider());
//        
//        // Use the injected authTokenFilter
//        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
//        
//        return http.build();
//    }

    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth ->
                auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/api/public/**").permitAll()

                    // ✅ ADD THIS LINE
                    .requestMatchers("/api/institution/**").hasRole("INSTITUTION")

                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/org/**").hasRole("ORGANIZATION")
                    .requestMatchers("/api/dev/**").hasRole("DEVELOPER")
                    .requestMatchers("/api/files/**").authenticated()
                    .requestMatchers("/api/notifications/**").authenticated()
                    .anyRequest().authenticated()
            );

        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    
    
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**") // Allow all API routes
                        .allowedOrigins("http://localhost:5173") // Your Vite frontend URL (Update for production)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
