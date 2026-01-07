package com.fotonhanh.configuration;

import com.fotonhanh.util.RedisKeyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisKeyUtil redisKeyUtil;
//    @Bean
//    CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration configuration = new CorsConfiguration();
//        configuration.setAllowedOrigins(Collections.singletonList("*"));
//        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        configuration.setAllowedHeaders(Collections.singletonList("*"));
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", configuration);
//        return source;
//    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/terms", "/contact").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/photographer/**").permitAll()
                        .requestMatchers(("/api/business-profile/search-photographer")).permitAll()
                        .requestMatchers("/api/business-profile/search-studio").permitAll()
                        .requestMatchers("/api/service-package/public/all").permitAll()
                        .requestMatchers("/api/service-package/business/**").permitAll()
                        .requestMatchers("/api/notifications/test/run-booking-reminder").permitAll()
                        .requestMatchers("/api/reviews/public/service-package/{packageId}").permitAll()
                        .requestMatchers("/api/business-profile/top-10-photographers").permitAll()
                        .requestMatchers("/api/business-profile/top-10-studios").permitAll()
                        .requestMatchers("/api/business-profile/{id}").permitAll()
                        .requestMatchers("/api/projects").permitAll()
                        .requestMatchers("/api/test/**").permitAll()
                        .requestMatchers("/api/schedule/get-all-by-provider/**").permitAll()
                        .requestMatchers("/api/schedule/get-all/**").permitAll()
                        .requestMatchers("/api/chatbot/**").permitAll()
                        .requestMatchers("/api/category-service").permitAll()
                        .requestMatchers("/api/admin/banners/**").permitAll()
                        .requestMatchers("/ws/**").permitAll()
                        .requestMatchers("/ws-sockjs/**").permitAll()
                        .requestMatchers("/api/reviews/public/business/**").permitAll()
                        .requestMatchers("/api/business-profile/get-information-for-studio/**").permitAll()
                        .requestMatchers("/api/type-service-package/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/payment/confirm-withdraw").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/service-package/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/business-location/user/{userId}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/news/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/favorite-photographer/check/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin/banners").permitAll()
                        .requestMatchers("/api/auth/validate").permitAll()

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoder())
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
                        )
                )
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        SecretKeySpec secretKey = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey).build();

        // Custom validator để chặn token đã logout
        OAuth2TokenValidator<Jwt> logoutValidator = jwt -> {
            String token = jwt.getTokenValue();
            String logoutKey = redisKeyUtil.getLogoutKey(token);

            if (Boolean.TRUE.equals(redisTemplate.hasKey(logoutKey))) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Token has been revoked (logout)", null)
                );
            }
            return OAuth2TokenValidatorResult.success();
        };

        decoder.setJwtValidator(logoutValidator);
        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Object rolesObj = jwt.getClaims().get("roles");

            if (rolesObj instanceof Collection<?>) {
                @SuppressWarnings("unchecked")
                Collection<String> roles = (Collection<String>) rolesObj;
                return roles.stream()
                        .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
            }
            return Collections.emptyList();
        });
        return converter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:5173",
                "http://localhost:5174",
                "https://fotonhanh.com/",
                "https://react-app:8080",
                "http://react-app:8080"
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true); // cho phép cookie/auth

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
