package com.cfs.demo.filter;

import com.cfs.demo.Config.CustomUserDetailService;
import com.cfs.demo.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private CustomUserDetailService customUserDetailService;

    // Implement the doFilterInternal method to validate JWT tokens
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Get the Authorization header from the request
        String header = request.getHeader("Authorization");

        if(header != null && header.startsWith("Bearer ")) {

            // Extract the token
            String token = header.substring(7); // Remove "Bearer " prefix

            // Validate the token
            if(jwtUtil.validateToken(token)) {
                String username  = jwtUtil.getUsernameFromToken(token);
                var userDetails = customUserDetailService.loadUserByUsername(username);

                // Create authentication token
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // Set the authentication in the security context
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        // Continue the filter chain
        filterChain.doFilter(request, response);
    }
}
