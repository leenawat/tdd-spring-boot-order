package io.jay.tddspringbootorderinsideout.authentication.filter;

import io.jay.tddspringbootorderinsideout.share.token.JwtSecretKey;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class JwtRequestFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtRequestFilter.class);
    
    private final UserDetailsService userDetailsService;
    private final JwtSecretKey jwtSecretKey;

    public JwtRequestFilter(UserDetailsService userDetailsService, JwtSecretKey jwtSecretKey) {
        this.userDetailsService = userDetailsService;
        this.jwtSecretKey = jwtSecretKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        
        // Skip JWT processing for public endpoints
        if (requestURI.equals("/login") || requestURI.equals("/signup") || requestURI.equals("/api/signup")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.length() > 0) {
            String token;
            if (bearerToken.startsWith("Bearer ")) {
                token = bearerToken.substring(7);
            } else {
                token = bearerToken;
            }

            try {
                String extractedEmail = Jwts.parser()
                        .setSigningKey(jwtSecretKey.getSecretKeyAsBytes())
                        .parseClaimsJws(token)
                        .getBody()
                        .getSubject();

                logger.debug("JWT Filter: Extracted email from token: {}", extractedEmail);
                logger.debug("JWT Filter: Calling UserDetailsService.loadUserByUsername()");
                
                UserDetails user = userDetailsService.loadUserByUsername(extractedEmail);
                
                logger.debug("JWT Filter: Successfully loaded user details for: {}", extractedEmail);

                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                logger.debug("JWT Filter: Authentication set for user: {}", extractedEmail);
            } catch (Exception e) {
                // Log the error for debugging
                logger.error("JWT Token validation failed: {}", e.getMessage(), e);
                // If token is invalid, don't set authentication and let Spring Security handle it
                // Do not set authentication, spring security will return 401/403
            }
        }
        // Continue with filter chain - spring security will handle unauthenticated requests
        filterChain.doFilter(request, response);
    }
}
