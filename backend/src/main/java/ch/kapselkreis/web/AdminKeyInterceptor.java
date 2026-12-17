package ch.kapselkreis.web;

import ch.kapselkreis.service.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AdminKeyInterceptor implements HandlerInterceptor, WebMvcConfigurer {
    private static final Set<String> READ_ONLY = Set.of("GET", "HEAD", "OPTIONS");
    private final byte[] adminKey;

    public AdminKeyInterceptor(@Value("${app.admin-key}") String adminKey) {
        if (adminKey.isBlank()) throw new IllegalStateException("app.admin-key darf nicht leer sein");
        this.adminKey = adminKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Admin-Bereich: jede Methode braucht den Schlüssel
        registry.addInterceptor(this).addPathPatterns("/api/admin/**");
        // Katalog: Lesen ist frei, Schreiben braucht den Schlüssel
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                return READ_ONLY.contains(request.getMethod())
                        || AdminKeyInterceptor.this.preHandle(request, response, handler);
            }
        }).addPathPatterns("/api/plans/**", "/api/coffees/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String given = request.getHeader("X-Admin-Key");
        if (given == null || !MessageDigest.isEqual(adminKey, given.getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Admin-Schlüssel fehlt oder ist falsch.");
        }
        return true;
    }
}
