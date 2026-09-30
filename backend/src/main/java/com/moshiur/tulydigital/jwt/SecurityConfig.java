package com.moshiur.tulydigital.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moshiur.tulydigital.abac.CustomPermissionEvaluator;
import com.moshiur.tulydigital.config.properties.CorsProperties;
import com.moshiur.tulydigital.config.properties.SecurityProperties;
import com.moshiur.tulydigital.model.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper; // For JSON serialization
    private final CustomPermissionEvaluator customPermissionEvaluator;
    private final SecurityProperties securityProperties;
    private final CorsProperties corsProperties;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper,
                          CustomPermissionEvaluator customPermissionEvaluator,
                          SecurityProperties securityProperties, CorsProperties corsProperties) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
        this.customPermissionEvaluator = customPermissionEvaluator;
        this.securityProperties = securityProperties;
        this.corsProperties = corsProperties;
    }

    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "anonymous";
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        if (securityProperties.isEnabled()) {
            // Enable security
            http.csrf(csrf -> csrf.disable())
                    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                    .authorizeHttpRequests(authz -> authz
                            .requestMatchers(
                                    "/",// root page (index)
                                    "/index.html",          // main html page
                                    "/favicon.ico",         // favicon
                                    "/static/**",           // static assets folder (often used in React apps)
                                    "/css/**",              // css files
                                    "/js/**",               // js files
                                    "/images/**",           // images
                                    "/_next/**",            // Next.js static chunks and assets
                                    "/public/**",           // any public folder you might use
                                    "/manifest.json",       // PWA manifest file if you have one
                                    "/robots.txt",          // robots file
                                    "/api/auth/**",         // your auth APIs, usually open for login/signup
                                    "/health/**",           // health checks, if public
                                    "/error",
                                    "/img/**"
                            ).permitAll()
                            .requestMatchers("/api/auth/**", "/public/**", "/status", "/error").permitAll()
                            .requestMatchers("/admin/**", "/health/**").hasRole("ADMIN")
                            .anyRequest().authenticated()
                    )
                    .sessionManagement(session -> session
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Stateless session
                    )
                    .exceptionHandling(exceptions -> exceptions
                            .authenticationEntryPoint((request, response, authException) -> {
                                response.setContentType("application/json");
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                ApiResponse apiResponse = new ApiResponse("","Unauthorized: Authentication required");
                                response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
                            })
                            .accessDeniedHandler((request, response, accessDeniedException) -> {
                                response.setContentType("application/json");
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                ApiResponse apiResponse = new ApiResponse("","Forbidden: You do not have permission to access this resource");
                                response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
                            })
                    )
                    .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        } else {
            // Disable security
            http.csrf(csrf -> csrf.disable())
                    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                    .authorizeHttpRequests(authz -> authz
                            .anyRequest().permitAll() // Allow all requests without authentication
                    );
        }

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PermissionEvaluator permissionEvaluator() {
        return customPermissionEvaluator;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        configuration.setAllowedMethods(corsProperties.getAllowedMethods());
        configuration.setAllowedHeaders(corsProperties.getAllowedHeaders());
        configuration.setAllowCredentials(corsProperties.isAllowCredentials());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}