package com.devHub.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Logger;

import com.devHub.util.SessionUtil;

@WebServlet("/logout")
public class logoutController extends HttpServlet {
    private static final long serialVersionUID = 1L;
	private static final Logger LOGGER = Logger.getLogger(logoutController.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOGGER.info("LogoutServlet: Handling GET request (processing logout).");
        HttpSession session = request.getSession(false); // Do not create a new session if one doesn't exist
        if (session != null) {
            String userEmail = SessionUtil.getUserEmail(session);
            SessionUtil.invalidateSession(session);
            LOGGER.info("User " + userEmail + " logged out successfully.");
        } else {
            LOGGER.warning("Logout attempt on an invalid or expired session.");
        }
        response.sendRedirect(request.getContextPath() + "/home"); // Redirect to home page after logout
    }
}