package com.whatsapp.filter;

import java.io.IOException;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

 @Override
 protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
         FilterChain filterChain) throws ServletException, IOException {
     
     try {
         String jwt = getJwtFromRequest(request);
         if (StringUtils.hasText(jwt) && jwtUtil.validateToken(jwt)) {
             String username = jwtUtil.getUsernameFromToken(jwt);
             UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
             
             UsernamePasswordAuthenticationToken authentication = 
                 new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
             authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
             
             SecurityContextHolder.getContext().setAuthentication(authentication);
             
             // Add user info to request for downstream services
             request.setAttribute("userId", jwtUtil.getUserIdFromToken(jwt));
             request.setAttribute("sessionId", jwtUtil.getSessionIdFromToken(jwt));
             request.setAttribute("userIp", getClientIP(request));
         }
     } catch (Exception ex) {
         logger.error("Could not set user authentication in security context", ex);
     }
     
     filterChain.doFilter(request, response);
 }
}