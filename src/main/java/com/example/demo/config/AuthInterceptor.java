package com.example.demo.config;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.demo.AuthUser;
import com.example.demo.Controller.LoginController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        AuthUser currentUser = (session != null) ? (AuthUser) session.getAttribute(LoginController.SESSIONKEY) : null;
        String uri = request.getRequestURI();
        if (uri.startsWith("/admin")) {
            if (currentUser == null) {
                response.sendRedirect("/login");
                return false;
            }
            if (!"admin".equalsIgnoreCase(currentUser.getRole())) {
                response.sendRedirect("/feeds");
                return false;
            }
        }
        if (uri.startsWith("/user") || uri.startsWith("/posts")
                || uri.equals("/profile") || uri.equals("/upload")
                || (uri.startsWith("/images/") && uri.endsWith("/edit"))) {
            if (currentUser == null) {
                response.sendRedirect("/login");
                return false;
            }
        }
        return true;
    }
}
