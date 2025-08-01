package com.devHub.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CookieUtil {
    private static final Logger LOGGER = Logger.getLogger(CookieUtil.class.getName());

    /**
     * Retrieves a specific cookie by name from the HttpServletRequest.
     *
     * @param request The HttpServletRequest containing the cookies.
     * @param name The name of the cookie to retrieve.
     * @return The Cookie object if found, null otherwise.
     */
    public static Cookie getCookie(HttpServletRequest request, String name) {
        if (request == null || name == null || name.isEmpty()) {
            LOGGER.log(Level.WARNING, "Attempted to get cookie with null request or empty name.");
            return null;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    LOGGER.log(Level.FINE, "Cookie ''{0}'' found.", name);
                    return cookie;
                }
            }
        }
        LOGGER.log(Level.FINE, "Cookie ''{0}'' not found.", name);
        return null;
    }

    /**
     * Retrieves the value of a specific cookie by name.
     * The value is URL decoded.
     *
     * @param request The HttpServletRequest containing the cookies.
     * @param name The name of the cookie whose value to retrieve.
     * @return The decoded value of the cookie if found, null otherwise.
     */
    public static String getCookieValue(HttpServletRequest request, String name) {
        Cookie cookie = getCookie(request, name);
        if (cookie != null) {
            try {
                String decodedValue = URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8.toString());
                LOGGER.log(Level.FINE, "Retrieved and decoded cookie ''{0}'' with value ''{1}''.", new Object[]{name, decodedValue});
                return decodedValue;
            } catch (UnsupportedEncodingException e) {
                // Should not happen with StandardCharsets.UTF_8
                LOGGER.log(Level.SEVERE, "UTF-8 encoding not supported for URL decoding!", e);
            }
        }
        return null;
    }

    /**
     * Adds a new cookie to the HttpServletResponse. The value is URL encoded.
     *
     * @param response The HttpServletResponse to add the cookie to.
     * @param name The name of the cookie.
     * @param value The value of the cookie.
     * @param maxAge The maximum age of the cookie in seconds (e.g., -1 for session, 0 to delete, >0 for persistent).
     * @param path The path for which the cookie is valid (e.g., "/", "/app").
     * @param secure True if the cookie should only be sent over HTTPS.
     * @param httpOnly True if the cookie should only be accessed by HTTP requests, not JavaScript.
     */
    public static void addCookie(HttpServletResponse response, String name, String value, int maxAge, String path, boolean secure, boolean httpOnly) {
        if (response == null || name == null || name.isEmpty()) {
            LOGGER.log(Level.WARNING, "Attempted to add cookie with null response or empty name.");
            return;
        }
        try {
            String encodedValue = URLEncoder.encode(value, StandardCharsets.UTF_8.toString());
            Cookie cookie = new Cookie(name, encodedValue);
            cookie.setMaxAge(maxAge);
            cookie.setPath(path);
            cookie.setSecure(secure); // Restrict to HTTPS
            cookie.setHttpOnly(httpOnly); // Prevent JavaScript access

            response.addCookie(cookie);
            LOGGER.log(Level.INFO, "Added cookie ''{0}'' with maxAge {1}.", new Object[]{name, maxAge});
        } catch (UnsupportedEncodingException e) {
            LOGGER.log(Level.SEVERE, "UTF-8 encoding not supported for URL encoding!", e);
        }
    }

    /**
     * Simplified method to add a persistent cookie for the entire application path.
     *
     * @param response The HttpServletResponse.
     * @param name The name of the cookie.
     * @param value The value of the cookie.
     * @param maxAge The maximum age in seconds.
     */
    public static void addPersistentCookie(HttpServletResponse response, String name, String value, int maxAge) {
        addCookie(response, name, value, maxAge, "/", false, true); // Not secure, httpOnly true
    }

    /**
     * Simplified method to add a session cookie for the entire application path.
     *
     * @param response The HttpServletResponse.
     * @param name The name of the cookie.
     * @param value The value of the cookie.
     */
    public static void addSessionCookie(HttpServletResponse response, String name, String value) {
        addCookie(response, name, value, -1, "/", false, true); // Session cookie, httpOnly true
    }

    /**
     * Deletes a cookie by setting its maxAge to 0.
     *
     * @param response The HttpServletResponse to delete the cookie from.
     * @param name The name of the cookie to delete.
     * @param path The path of the cookie to delete (must match the path it was set with).
     */
    public static void deleteCookie(HttpServletResponse response, String name, String path) {
        if (response == null || name == null || name.isEmpty()) {
            LOGGER.log(Level.WARNING, "Attempted to delete cookie with null response or empty name.");
            return;
        }
        addCookie(response, name, "", 0, path, false, true); // Set value to empty, maxAge to 0
        LOGGER.log(Level.INFO, "Cookie ''{0}'' deleted (maxAge=0).", name);
    }
}