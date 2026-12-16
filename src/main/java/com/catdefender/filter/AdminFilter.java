package com.catdefender.filter;

import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter("/admin/*")
public class AdminFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        User u = Web.currentUser(req);
        if (u == null) { resp.sendRedirect(req.getContextPath() + "/login?next=/admin/products"); return; }
        if (!u.isAdmin()) { resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chi danh cho quan tri vien"); return; }
        chain.doFilter(request, response);
    }
}
