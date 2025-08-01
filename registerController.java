package com.devHub.controller;

import com.devHub.model.User;
import com.devHub.service.RegisterService;
import com.devHub.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/register")
public class registerController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(registerController.class.getName());
    private RegisterService registerService;

    @Override
    public void init() throws ServletException {
        super.init();
        registerService = new RegisterService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("RegisterServlet: Handling GET request (display registration form).");
        request.getRequestDispatcher("/page/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("RegisterServlet: Handling POST request (process registration).");

        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Server-side validation
        if (ValidationUtil.isInputEmpty(username)) {
            request.setAttribute("errorMessage", "Username cannot be empty.");
            request.getRequestDispatcher("/page/register.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            request.setAttribute("errorMessage", "Invalid email format.");
            request.getRequestDispatcher("/page/register.jsp").forward(request, response);
            return;
        }
        if (!ValidationUtil.isValidPassword(password, 8)) {
            request.setAttribute("errorMessage", "Password must be at least 8 characters long, include an uppercase letter, a lowercase letter, a number, and a special character.");
            request.getRequestDispatcher("/page/register.jsp").forward(request, response);
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match.");
            request.getRequestDispatcher("/page/register.jsp").forward(request, response);
            return;
        }

        try {
            User newUser = new User(0, username, email, password, "user"); // Default role 'user'
            boolean registrationSuccess = registerService.registerUser(newUser);

            if (registrationSuccess) {
                LOGGER.log(Level.INFO, "User {0} registered successfully.", email);
                request.setAttribute("successMessage", "Registration successful! Please login.");
                response.sendRedirect(request.getContextPath() + "/login?success=true"); // Redirect to login with success message
            } else {
                LOGGER.log(Level.WARNING, "Registration failed for email: {0}", email);
                request.setAttribute("errorMessage", "Registration failed. Email might already be in use.");
                request.getRequestDispatcher("/page/register.jsp").forward(request, response);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Registration error for email: " + email + " - " + e.getMessage(), e);
            request.setAttribute("errorMessage", "An unexpected error occurred during registration. Please try again later.");
            request.getRequestDispatcher("/page/register.jsp").forward(request, response);
        }
    }
}