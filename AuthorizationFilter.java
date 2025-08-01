package com.devHub.filter;

import com.devHub.model.User;
import com.devHub.util.SessionUtil;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebFilter("/admin/*") // Apply only to paths starting with /admin/
public class AuthorizationFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(AuthorizationFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOGGER.info("AuthorizationFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false); // Do not create a new session

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        LOGGER.log(Level.INFO, "AuthorizationFilter: Intercepting request for URI: {0}", requestURI);

        User user = SessionUtil.getUserFromSession(session);

        if (user == null) {
            // If user is not logged in, AuthenticationFilter should have already redirected.
            // But as a fallback, redirect to login if it somehow reaches here without a user.
            LOGGER.log(Level.WARNING, "AuthorizationFilter: User not logged in, redirecting to login. URI: {0}", requestURI);
            session.setAttribute("redirectAfterLogin", requestURI); // Save for post-login redirect
            httpResponse.sendRedirect(contextPath + "/login");
            return;
        }

        // Check if the user has the 'admin' role
        if (!"admin".equals(user.getRole())) {
            LOGGER.log(Level.WARNING, "AuthorizationFilter: Unauthorized access attempt by user {0} (role: {1}) to admin resource: {2}",
                    new Object[]{user.getEmail(), user.getRole(), requestURI});
            // Redirect to a generic access denied page or home page
            httpResponse.sendRedirect(contextPath + "/home?accessDenied=true");
            return;
        }

        LOGGER.log(Level.INFO, "AuthorizationFilter: User {0} (role: {1}) is authorized. Proceeding with chain.",
                new Object[]{user.getEmail(), user.getRole()});
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        LOGGER.info("AuthorizationFilter destroyed.");
    }
}