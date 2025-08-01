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

@WebFilter(urlPatterns = {"/user/*", "/checkout", "/cart", "/admin/*"}) // Apply to user dashboard, checkout, cart, and all admin pages
public class AuthenticationFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(AuthenticationFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        LOGGER.info("AuthenticationFilter initialized.");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false); // Do not create a new session

        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        LOGGER.log(Level.INFO, "AuthenticationFilter: Intercepting request for URI: {0}", requestURI);

        boolean isLoggedIn = SessionUtil.isLoggedIn(session);
        User user = SessionUtil.getUserFromSession(session);

        // Define paths that require authentication
        boolean requiresAuth = requestURI.startsWith(contextPath + "/user/") ||
                               requestURI.equals(contextPath + "/checkout") ||
                               requestURI.equals(contextPath + "/cart"); // "/cart" may be accessed by guest, but actions might require login

        // Define paths that require admin authentication (handled by AuthorizationFilter too, but good to check early)
        boolean requiresAdminAuth = requestURI.startsWith(contextPath + "/admin/");

        if (requiresAuth || requiresAdminAuth) {
            if (!isLoggedIn) {
                LOGGER.log(Level.WARNING, "AuthenticationFilter: Unauthenticated access attempt to protected resource: {0}", requestURI);
                // Store the original request URI in session for redirection after login
                session.setAttribute("redirectAfterLogin", requestURI);
                httpResponse.sendRedirect(contextPath + "/login"); // Redirect to login page
                return;
            }

            // If it requires admin auth, and user is not admin, deny access immediately
            if (requiresAdminAuth && (user == null || !"admin".equals(user.getRole()))) {
                LOGGER.log(Level.WARNING, "AuthenticationFilter: Unauthorized (non-admin) access attempt to admin resource: {0} by user: {1}",
                        new Object[]{requestURI, (user != null ? user.getEmail() : "UNKNOWN")});
                // Redirect to home or a generic access denied page
                httpResponse.sendRedirect(contextPath + "/home?accessDenied=true");
                return;
            }
        }

        // For /cart, if it's a POST request (add/update/delete) and user is not logged in,
        // we might want to prevent the action or tell them to log in.
        // For now, CartService handles guest cart in session, so only actual checkout requires login.
        // However, if we want specific cart *actions* to require login, add more logic here.
        if (requestURI.equals(contextPath + "/cart") && httpRequest.getMethod().equalsIgnoreCase("POST") && !isLoggedIn) {
             // For now, cart operations can be done by guests, this is a placeholder
             // If you want to enforce login for cart actions, uncomment and modify:
             // LOGGER.log(Level.WARNING, "AuthenticationFilter: Unauthenticated POST request to /cart. Preventing.");
             // httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
             // httpResponse.getWriter().write("{\"status\":\"error\",\"message\":\"Please log in to perform cart actions.\"}");
             // return;
        }


        LOGGER.log(Level.INFO, "AuthenticationFilter: User is authenticated or resource is public. Proceeding with chain.");
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        LOGGER.info("AuthenticationFilter destroyed.");
    }
}