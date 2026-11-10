package com.fitness.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminName") != null) {
            return true;
        }
        if (session != null && session.getAttribute("memberId") != null) {
            String path = request.getRequestURI().substring(request.getContextPath().length());
            if (path.equals("/my") || path.equals("/logout")) {
                return true;
            }
            response.sendRedirect(request.getContextPath() + "/my");
            return false;
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
