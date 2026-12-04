package com.vctcn.controller;

import com.vctcn.entity.Favorite;
import com.vctcn.entity.News;
import com.vctcn.entity.NewsComment;
import com.vctcn.entity.Notification;
import com.vctcn.entity.Player;
import com.vctcn.entity.Team;
import com.vctcn.entity.User;
import com.vctcn.service.FavoriteService;
import com.vctcn.service.NewsCommentService;
import com.vctcn.service.NewsService;
import com.vctcn.service.NotificationService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 用户侧新增功能控制器：资讯、收藏夹、评论、消息通知。
 * 所有路径在 /user 下，由现有 UserFilter 做权限隔离。
 */
@Controller
@RequestMapping("/user")
public class UserFeatureController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private NewsCommentService newsCommentService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    /**
     * 为新增页面统一注入登录用户、收藏键、未读消息数
     */
    private void common(Model model, User loginUser) {
        model.addAttribute("loginUser", loginUser);
        model.addAttribute("favoriteTargetKeys", favoriteService.favoriteKeys(loginUser.getId()));
        model.addAttribute("unreadNoticeCount", notificationService.countUnread(loginUser.getId()));
        model.addAttribute("focusNewsIds", newsService.focusNewsIds(loginUser.getId()));
    }

    private String normalizeType(String type) {
        return type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
    }

    private String safeRedirect(String redirect) {
        if (redirect != null && redirect.startsWith("/user/")) {
            return "redirect:" + redirect;
        }
        return "redirect:/user/home";
    }

    // ==================== 资讯 ====================

    /** 资讯列表：特别关心相关资讯优先，收藏不参与排序 */
    @GetMapping("/news")
    public String newsList(Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("newsList", newsService.listPriorityForUser(loginUser.getId()));
        return "user/news-list";
    }

    /** 资讯详情：浏览量 +1，只展示审核通过的评论 */
    @GetMapping("/news/{id}")
    public String newsDetail(@PathVariable Long id,
                             Model model,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        News news = newsService.findByIdAndIncreaseView(id);
        if (news == null) {
            return "redirect:/user/news";
        }
        model.addAttribute("news", news);
        model.addAttribute("comments", newsCommentService.listApprovedByNews(id));
        return "user/news-detail";
    }

    /** 提交评论：状态固定为 PENDING，等待管理员审核 */
    @PostMapping("/news/{id}/comment")
    public String submitComment(@PathVariable Long id,
                                @RequestParam("content") String content,
                                @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsCommentService.submit(id, loginUser.getId(), content);
        return "redirect:/user/news/" + id + "?submitted=1";
    }

    // ==================== 收藏夹 ====================

    /** 收藏夹：只展示收藏，不参与优先排序 */
    @GetMapping("/favorites")
    public String favorites(Model model,
                            @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<FavoriteView> views = new ArrayList<>();
        for (Favorite favorite : favoriteService.listByUser(loginUser.getId())) {
            views.add(toFavoriteView(favorite));
        }
        model.addAttribute("favorites", views);
        model.addAttribute("teamFavorites", filterByType(views, "TEAM"));
        model.addAttribute("playerFavorites", filterByType(views, "PLAYER"));
        model.addAttribute("newsFavorites", filterByType(views, "NEWS"));
        return "user/favorites";
    }

    /** 收藏夹按选手 / 战队 / 资讯分类 */
    private List<FavoriteView> filterByType(List<FavoriteView> views, String type) {
        List<FavoriteView> result = new ArrayList<>();
        for (FavoriteView view : views) {
            if (type.equals(view.getFavorite().getTargetType())) {
                result.add(view);
            }
        }
        return result;
    }

    /** 收藏：NEWS / TEAM / PLAYER */
    @GetMapping("/favorite/{type}/{id}")
    public String favorite(@PathVariable String type,
                           @PathVariable Long id,
                           @RequestParam(value = "redirect", required = false) String redirect,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        favoriteService.add(loginUser.getId(), normalizeType(type), id);
        return safeRedirect(redirect);
    }

    @GetMapping("/unfavorite/{type}/{id}")
    public String unfavorite(@PathVariable String type,
                             @PathVariable Long id,
                             @RequestParam(value = "redirect", required = false) String redirect,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        favoriteService.remove(loginUser.getId(), normalizeType(type), id);
        return safeRedirect(redirect);
    }

    /** 把收藏记录转换为页面显示项 */
    private FavoriteView toFavoriteView(Favorite favorite) {
        String type = favorite.getTargetType();
        String displayName = "已收藏对象";
        String link = "/user/home";
        String imageUrl = "/images/players/default.svg";
        if ("NEWS".equals(type)) {
            News news = newsService.findById(favorite.getTargetId());
            displayName = news == null ? "资讯已下架" : news.getTitle();
            imageUrl = news == null || news.getCover() == null ? imageUrl : news.getCover();
            link = "/user/news/" + favorite.getTargetId();
        } else if ("TEAM".equals(type)) {
            Team team = teamService.findById(favorite.getTargetId());
            displayName = team == null ? "战队不存在" : team.getName();
            imageUrl = team == null || team.getLogo() == null ? imageUrl : team.getLogo();
            link = "/user/teams/" + favorite.getTargetId();
        } else if ("PLAYER".equals(type)) {
            Player player = playerService.findById(favorite.getTargetId());
            displayName = player == null ? "选手不存在" : player.getName();
            imageUrl = player == null || player.getAvatar() == null ? imageUrl : player.getAvatar();
            link = "/user/players/" + favorite.getTargetId();
        }
        return new FavoriteView(favorite, displayName, link, imageUrl);
    }

    /** 收藏夹页面展示模型 */
    public static class FavoriteView {
        private final Favorite favorite;
        private final String displayName;
        private final String link;
        private final String imageUrl;

        public FavoriteView(Favorite favorite, String displayName, String link, String imageUrl) {
            this.favorite = favorite;
            this.displayName = displayName;
            this.link = link;
            this.imageUrl = imageUrl;
        }

        public Favorite getFavorite() {
            return favorite;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getLink() {
            return link;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }

    /** 个人主页：删除自己发出的评论，越权 id 由 SQL 条件拦截 */
    @PostMapping("/comments/delete/{id}")
    public String deleteMyComment(@PathVariable Long id,
                                  @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsCommentService.deleteMine(id, loginUser.getId());
        return "redirect:/user/profile?deleted=1";
    }

    // ==================== 消息通知 ====================

    @GetMapping("/notifications")
    public String notifications(Model model,
                                @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("notifications", notificationService.listByUser(loginUser.getId()));
        return "user/notifications";
    }

    @GetMapping("/notifications/read/{id}")
    public String readNotification(@PathVariable Long id,
                                   @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        notificationService.markRead(id, loginUser.getId());
        return "redirect:/user/notifications";
    }

    @GetMapping("/notifications/read-all")
    public String readAllNotifications(@SessionAttribute(name = "loginUser", required = false) User loginUser) {
        notificationService.markAllRead(loginUser.getId());
        return "redirect:/user/notifications";
    }
}
