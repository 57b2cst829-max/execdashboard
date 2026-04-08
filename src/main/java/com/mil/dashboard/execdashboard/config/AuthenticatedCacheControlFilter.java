package com.mil.dashboard.execdashboard.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Prevents authenticated HTML responses from being cached in a way that allows
 * stale dashboard/admin views after logout (back/forward navigation).
 */
public class AuthenticatedCacheControlFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (shouldApplyNoStore(request, auth)) {
            response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate, max-age=0");
            response.setHeader(HttpHeaders.PRAGMA, "no-cache");
            response.setHeader(HttpHeaders.EXPIRES, "0");
        }

        filterChain.doFilter(request, response);
    }

    private static boolean shouldApplyNoStore(HttpServletRequest request, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return false;
        }
        String path = request.getRequestURI();
        String ctx = request.getContextPath();
        String prefix = ctx == null ? "" : ctx;
        if (path.startsWith(prefix + "/css/")
                || path.startsWith(prefix + "/images/")
                || path.startsWith(prefix + "/error")) {
            return false;
        }
        return true;
    }
}
