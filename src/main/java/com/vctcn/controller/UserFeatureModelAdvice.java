package com.vctcn.controller;

import com.vctcn.entity.User;
import com.vctcn.service.FavoriteService;
import com.vctcn.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * 用户侧新增功能的全局 Model 补充：
 * 让所有 /user/** 页面都能在导航中显示未读消息数，并提供收藏状态键。
 * 不改动原有 UserController 的选手战绩逻辑。
 */
@ControllerAdvice
public class UserFeatureModelAdvice {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private FavoriteService favoriteService;

    @ModelAttribute
    public void addFeatureAttributes(HttpServletRequest request, HttpSession session, org.springframework.ui.Model model) {
        String uri = request.getRequestURI();
        // 所有页面共用当前路径，导航栏据此高亮
        model.addAttribute("currentUri", uri == null ? "" : uri);
        if (uri == null || !uri.startsWith("/user/")) {
            return;
        }
        Object attribute = session.getAttribute("loginUser");
        if (!(attribute instanceof User user)) {
            return;
        }
        model.addAttribute("unreadNoticeCount", notificationService.countUnread(user.getId()));
        model.addAttribute("favoriteTargetKeys", favoriteService.favoriteKeys(user.getId()));
    }
}
