package com.devHub.util;

import jakarta.servlet.http.HttpSession; // Ensure this is javax.servlet.http.HttpSession for standard Java EE
import java.util.logging.Level;
import java.util.logging.Logger;

import com.devHub.model.User;

public class SessionUtil {
    private static final Logger LOGGER = Logger.getLogger(SessionUtil.class.getName());
    private static final String USER_SESSION_KEY = "loggedInUser";

    /**
     * Stores the logged-in user object in the session.
     *
     * @param session The current HttpSession.
     * @param user The User object to store.
     */
    public static void setUserInSession(HttpSession session, User user) {
        if (session != null && user != null) {
            session.setAttribute(USER_SESSION_KEY, user);
            LOGGER.log(Level.INFO, "User {0} (ID: {1}) set in session.", new Object[]{user.getEmail(), user.getId()});
        } else {
            LOGGER.warning("Attempted to set null user or session.");
        }
    }

    /**
     * Retrieves the logged-in user object from the session.
     *
     * @param session The current HttpSession.
     * @return The User object if found, null otherwise.
     */
    public static User getUserFromSession(HttpSession session) {
        if (session != null) {
            User user = (User) session.getAttribute(USER_SESSION_KEY);
            if (user != null) {
                LOGGER.log(Level.FINE, "User {0} retrieved from session.", user.getEmail());
            } else {
                LOGGER.fine("No user found in session.");
            }
            return user;
        }
        LOGGER.warning("Attempted to get user from null session.");
        return null;
    }

    /**
     * **NEW METHOD**
     * Retrieves the email of the logged-in user from the session.
     *
     * @param session The current HttpSession.
     * @return The email string of the logged-in user, or "unknown" if not found or session is null.
     */
    public static String getUserEmail(HttpSession session) {
        User user = getUserFromSession(session);
        if (user != null) {
            return user.getEmail();
        }
        return "unknown"; // Or null, depending on desired behavior. "unknown" is good for logging.
    }


    /**
     * Checks if a user is currently logged in (i.e., a User object exists in session).
     *
     * @param session The current HttpSession.
     * @return true if a user is logged in, false otherwise.
     */
    public static boolean isLoggedIn(HttpSession session) {
        return getUserFromSession(session) != null;
    }

    /**
     * Invalidates the current session, effectively logging out the user.
     *
     * @param session The current HttpSession.
     */
    public static void invalidateSession(HttpSession session) {
        if (session != null) {
            User user = getUserFromSession(session);
            if (user != null) {
                LOGGER.log(Level.INFO, "Invalidating session for user: {0}", user.getEmail());
            } else {
                LOGGER.info("Invalidating session for an anonymous user.");
            }
            session.invalidate();
        } else {
            LOGGER.warning("Attempted to invalidate null session.");
        }
    }

    /**
     * Checks if the logged-in user has a specific role.
     *
     * @param session The current HttpSession.
     * @param role The role to check against (e.g., "admin", "user").
     * @return true if the user is logged in and has the specified role, false otherwise.
     */
    public static boolean hasRole(HttpSession session, String role) {
        User user = getUserFromSession(session);
        return user != null && user.getRole() != null && user.getRole().equalsIgnoreCase(role);
    }
}