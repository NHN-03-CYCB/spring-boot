package com.example.ecommerce.config;

import com.example.ecommerce.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger; // THÊM IMPORT NÀY
import org.slf4j.LoggerFactory; // THÊM IMPORT NÀY
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // ✅ THÊM LOGGER ĐỂ THEO DÕI
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        log.info("Processing request to: {}", request.getRequestURI());

        if (request.getServletPath().contains("/api/auth")) {
            log.info("Bỏ qua JWT filter cho đường dẫn xác thực.");
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Không tìm thấy Authorization header hoặc không phải Bearer token. Bỏ qua.");
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        final String username;

        try {
            username = jwtUtil.extractUsername(jwt);
            log.info("Đã trích xuất username từ token: {}", username);
        } catch (Exception e) {
            log.error("Lỗi khi trích xuất username từ token: {}", e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("Security context rỗng, bắt đầu quá trình xác thực...");
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            boolean isTokenValid = jwtUtil.validateToken(jwt, userDetails);
            log.info("Kết quả kiểm tra token hợp lệ: {}", isTokenValid);

            if (isTokenValid) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info("Xác thực thành công và đã set SecurityContext cho user: {}", username);
            }
        } else {
            log.info("Username rỗng hoặc SecurityContext đã có thông tin xác thực.");
        }

        filterChain.doFilter(request, response);
    }
}