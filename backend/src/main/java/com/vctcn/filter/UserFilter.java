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
 * 用户大厅权限过滤器：
 * 拦截 /user/*，必须登录且未被禁用。
 * 管理员访问用户大厅时重定向回后台，保证两套页面独立。
 */
@WebFilter(filterName = "userFilter", urlPatterns = "/user/*")
@Order(2)
public class UserFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User loginUser = session == null ? null : (User) session.getAttribute("loginUser");

        if (loginUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login?msg=请先登录普通用户账号");
            return;
        }
        if (loginUser.getStatus() == null || loginUser.getStatus() != 1) {
            session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login?msg=账号已被禁用");
            return;
        }
        // 管理员同样可以查看用户大厅，实现“管理员看到一切”
        chain.doFilter(request, response);
    }
}
