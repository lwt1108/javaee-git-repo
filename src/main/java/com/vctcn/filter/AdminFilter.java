package com.vctcn.filter;

import com.vctcn.entity.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.annotation.Order;

import java.io.IOException;

/**
 * 管理员页面权限过滤器：
 * 拦截 /admin/*，只有已登录且 role=1 且 status=1 的管理员可以访问。
 * 普通用户访问会被拦截并跳转到 403 页面。
 */
@WebFilter(filterName = "adminFilter", urlPatterns = "/admin/*")
@Order(1)
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?msg=请先登录管理员账号");
            return;
        }
        if (loginUser.getStatus() == null || loginUser.getStatus() != 1) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login?msg=账号已被禁用");
            return;
        }
        if (loginUser.getRole() == null || loginUser.getRole() != 1) {
            resp.sendRedirect(req.getContextPath() + "/403");
            return;
        }
        chain.doFilter(request, response);
    }
}
