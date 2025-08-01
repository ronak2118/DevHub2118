package com.devHub.controller;

import com.devHub.model.User;
import com.devHub.service.LoginService;
import com.devHub.util.CookieUtil;
import com.devHub.util.SessionUtil;
import com.devHub.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/login")
public class loginController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(loginController.class.getName());
    private LoginService loginService;

    @Override
    public void init() throws ServletException {
        super.init();
        loginService = new LoginService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("LoginServlet: Handling GET request (display login form).");
        // Check if user is already logged in
        if (SessionUtil.isLoggedIn(request.getSession())) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        // Assuming your login JSP is at /WEB-INF/views/public/login.jsp
        request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("LoginServlet: Handling POST request (process login).");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Basic server-side validation
        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format.");
            // Assuming your login JSP is at /WEB-INF/views/public/login.jsp
            request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
            return;
        }
        // Note: ValidationUtil.isInputEmpty(String... inputs) takes varargs
        if (ValidationUtil.isInputEmpty(password)) { // Pass password as a single argument to varargs
            request.setAttribute("errorMessage", "Password cannot be empty.");
            // Assuming your login JSP is at /WEB-INF/views/public/login.jsp
            request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
            return;
        }

        try {
            User user = loginService.authenticateUser(email, password);

            if (user != null) {
                // Authentication successful
                // FIX 1: Corrected method name to setUserInSession
                SessionUtil.setUserInSession(request.getSession(), user);

                // FIX 2: Using the simplified addPersistentCookie method
                // Or use the verbose addCookie method:
                // CookieUtil.addCookie(response, "userEmail", user.getEmail(), 3600, "/", request.isSecure(), true);
                CookieUtil.addPersistentCookie(response, "userEmail", user.getEmail(), 3600); // Expires in 1 hour (3600 seconds)

                LOGGER.log(Level.INFO, "User {0} logged in successfully. Role: {1}", new Object[]{user.getEmail(), user.getRole()});

                // Redirect based on user role
                if ("admin".equals(user.getRole())) {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                } else {
                    response.sendRedirect(request.getContextPath() + "/home");
                }
            } else {
                // Authentication failed
                LOGGER.log(Level.WARNING, "Login failed for email: {0}", email);
                request.setAttribute("errorMessage", "Invalid email or password.");
                // Assuming your login JSP is at /WEB-INF/views/public/login.jsp
                request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Login error for email: " + email + " - " + e.getMessage(), e);
            request.setAttribute("errorMessage", "An unexpected error occurred during login. Please try again later.");
            // Assuming your login JSP is at /WEB-INF/views/public/login.jsp
            request.getRequestDispatcher("/WEB-INF/views/public/login.jsp").forward(request, response);
        }
    }
}