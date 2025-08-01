package com.devHub.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import java.io.IOException;
import java.util.logging.Logger;

@WebFilter("/*") // Apply to all requests
public class EncodingFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(EncodingFilter.class.getName());
    private String encoding;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // You can get encoding from web.xml if you want it configurable
        // this.encoding = filterConfig.getInitParameter("encoding");
        // if (this.encoding == null) {
        //     this.encoding = "UTF-8";
        // }
        this.encoding = "UTF-8"; // Hardcode UTF-8 for simplicity
        LOGGER.info("EncodingFilter initialized with encoding: " + this.encoding);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Set request encoding if it's not already set
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding(encoding);
            // LOGGER.fine("Request character encoding set to: " + encoding);
        }

        // Set response encoding
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html; charset=" + encoding); // Ensure browser interprets correctly

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        LOGGER.info("EncodingFilter destroyed.");
    }
}