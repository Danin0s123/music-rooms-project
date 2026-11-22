package com.example.project.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * שכבת האבטחה: HTTP Basic, סיסמאות מוצפנות ב-BCrypt, הרשאות לפי תפקיד ו-CORS לצד הלקוח.
 * הטבלה המלאה נמצאת ב-docs/permissions.md
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // הרשמה פתוחה לכולם, התחברות דורשת שם משתמש וסיסמה
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers("/api/auth/login").authenticated()
                        // צפייה בחדרים, בזמינות ובציוד פתוחה גם לאורחים
                        .requestMatchers(HttpMethod.GET, "/api/rooms/**", "/api/equipment/**").permitAll()
                        // עדכון חדרים וציוד: מנהל מערכת בלבד
                        .requestMatchers("/api/rooms/**", "/api/equipment/**").hasRole("ADMIN")
                        // הזמנת חדר: סטודנטים ומורים
                        .requestMatchers(HttpMethod.POST, "/api/reservations").hasAnyRole("STUDENT", "TEACHER")
                        // כל ההזמנות במערכת: מנהל מערכת בלבד
                        .requestMatchers(HttpMethod.GET, "/api/reservations").hasRole("ADMIN")
                        // ההזמנות שלי, צפייה וביטול: כל משתמש מחובר (בעלות נבדקת בשירות)
                        .requestMatchers("/api/reservations/**").authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(jsonEntryPoint()))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jsonEntryPoint())
                        .accessDeniedHandler(jsonAccessDenied()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * 401: לא מזוהה (אין פרטי התחברות או שהם שגויים).
     * בלי כותרת WWW-Authenticate, כדי שהדפדפן לא יקפיץ חלון התחברות משלו.
     */
    private AuthenticationEntryPoint jsonEntryPoint() {
        return (request, response, ex) -> writeJson(response, 401, "Unauthorized",
                "יש להתחבר עם אימייל וסיסמה נכונים", request.getRequestURI());
    }

    /** 403: מזוהה, אבל לתפקיד שלו אין הרשאה לפעולה */
    private AccessDeniedHandler jsonAccessDenied() {
        return (request, response, ex) -> writeJson(response, 403, "Forbidden",
                "אין לך הרשאה לבצע את הפעולה הזו", request.getRequestURI());
    }

    private static void writeJson(HttpServletResponse response, int status, String error, String message,
                                  String path) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status
                + ",\"error\":\"" + error + "\",\"message\":\"" + message + "\",\"path\":\"" + path
                + "\",\"fieldErrors\":null}");
    }
}
