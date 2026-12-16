package com.catdefender.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Moi session co 1 token; moi POST phai gui lai qua field "_csrf" hoac header X-CSRF-Token. */
@WebFilter("/*")
public class CsrfFilter implements Filter {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute("csrf", token);
        }
        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = req.getHeader("X-CSRF-Token");
            if (sent == null) sent = req.getParameter("_csrf");
            if (sent == null || !MessageDigest.isEqual(sent.getBytes(), token.getBytes())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token khong hop le");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
