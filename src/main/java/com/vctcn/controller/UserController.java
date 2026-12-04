package com.vctcn.controller;

import com.vctcn.entity.Banner;
import com.vctcn.entity.CarouselItem;
import com.vctcn.entity.Favorite;
import com.vctcn.entity.MatchEntity;
import com.vctcn.entity.News;
import com.vctcn.entity.Player;
import com.vctcn.entity.Team;
import com.vctcn.entity.User;
import com.vctcn.entity.UserFollow;
import com.vctcn.service.BannerService;
import com.vctcn.service.FavoriteService;
import com.vctcn.service.MatchService;
import com.vctcn.service.NewsCommentService;
import com.vctcn.service.NewsService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.TeamService;
import com.vctcn.service.UserFollowService;
import com.vctcn.service.UserService;
import jakarta.servlet.http.HttpSession;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 普通用户大厅控制器，所有路径均在 /user 下，由 UserFilter 做权限拦截
 * 普通用户只有查看和关注权限，没有任何修改数据的接口
 */
@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private BannerService bannerService;

    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private NewsService newsService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private NewsCommentService newsCommentService;

    @Autowired
    private UserService userService;

    private void common(Model model, User loginUser) {
        model.addAttribute("loginUser", loginUser);
    }

    /**
     * 把当前用户的关注情况放入 Model，供页面显示“已关注/取消关注”
     */
    private void addFollowInfo(Model model, Long userId) {
        Set<Long> teamIds = new HashSet<>();
        Set<Long> playerIds = new HashSet<>();
        Set<Long> focusTeamIds = new HashSet<>();
        for (UserFollow follow : userFollowService.listByUserId(userId)) {
            if ("TEAM".equals(follow.getTargetType())) {
                teamIds.add(follow.getTargetId());
                focusTeamIds.add(follow.getTargetId());
            } else if ("PLAYER".equals(follow.getTargetType())) {
                playerIds.add(follow.getTargetId());
                Player player = playerService.findById(follow.getTargetId());
                if (player != null && player.getTeamId() != null) {
                    focusTeamIds.add(player.getTeamId());
                }
            }
        }
        model.addAttribute("followedTeamIds", teamIds);
        model.addAttribute("followedPlayerIds", playerIds);
        model.addAttribute("focusTeamIds", focusTeamIds);
    }

    private String safeRedirect(String redirect) {
        if (redirect != null && redirect.startsWith("/user/")) {
            return "redirect:" + redirect;
        }
        return "redirect:/user/home";
    }

    // ==================== 大厅首页 ====================

    @GetMapping("/home")
    public String home(Model model,
                       @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("banners", bannerService.listActive());

        // 首页轮播只读取管理员在“轮播海报”中设置的内容，不自动注入资讯
        List<CarouselItem> carouselItems = new ArrayList<>();
        for (Banner banner : bannerService.listActive()) {
            carouselItems.add(new CarouselItem(
                    banner.getImagePath(), banner.getTitle(), banner.getSubtitle(),
                    banner.getLinkUrl(), false));
        }
        model.addAttribute("carouselItems", carouselItems);

        // 特别关心的战队/选手相关赛程优先展示
        model.addAttribute("matches", matchService.listPriorityForUser(loginUser.getId()));
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("players", playerService.listAll());
        model.addAttribute("followCount", userFollowService.listByUserId(loginUser.getId()).size());
        // 特别关心的战队/选手相关资讯优先展示（收藏不参与）
        model.addAttribute("priorityNews", newsService.listPriorityForUser(loginUser.getId()));
        model.addAttribute("focusNewsIds", newsService.focusNewsIds(loginUser.getId()));
        addFollowInfo(model, loginUser.getId());
        return "user/home";
    }

    // ==================== 战队浏览 ====================

    @GetMapping("/teams")
    public String teams(Model model,
                        @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("teams", teamService.listAll());
        addFollowInfo(model, loginUser.getId());
        return "user/teams";
    }

    @GetMapping("/teams/{id}")
    public String teamDetail(@PathVariable Long id,
                             Model model,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        Team team = teamService.findById(id);
        if (team == null) {
            return "redirect:/user/teams";
        }
        model.addAttribute("team", team);
        model.addAttribute("players", playerService.listByTeamId(id));
        model.addAttribute("upcomingMatches", matchService.listPriorityForUser(loginUser.getId()));
        addFollowInfo(model, loginUser.getId());
        return "user/team-detail";
    }

    // ==================== 选手浏览 ====================

    @GetMapping("/players")
    public String players(@RequestParam(value = "teamId", required = false) String teamId,
                          Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<Player> players = playerService.listAll();
        if (teamId != null && !teamId.trim().isEmpty()) {
            if ("free".equalsIgnoreCase(teamId)) {
                players = players.stream().filter(p -> p.getTeamId() == null)
                        .collect(java.util.stream.Collectors.toList());
            } else {
                try {
                    Long id = Long.valueOf(teamId.trim());
                    players = players.stream().filter(p -> id.equals(p.getTeamId()))
                            .collect(java.util.stream.Collectors.toList());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        model.addAttribute("players", players);
        model.addAttribute("teamId", teamId);
        model.addAttribute("teams", teamService.listAll());
        addFollowInfo(model, loginUser.getId());
        return "user/players";
    }

    @GetMapping("/players/{id}")
    public String playerDetail(@PathVariable Long id,
                               Model model,
                               @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        Player player = playerService.findById(id);
        if (player == null) {
            return "redirect:/user/players";
        }
        model.addAttribute("player", player);
        model.addAttribute("agentStats", parseAgentStats(player.getAgentStats()));
        addFollowInfo(model, loginUser.getId());
        return "user/player-detail";
    }

    // ==================== 赛程浏览 ====================

    @GetMapping("/matches")
    public String matches(@RequestParam(value = "keyword", required = false) String keyword,
                          @RequestParam(value = "stage", required = false) String stage,
                          @RequestParam(value = "teamId", required = false) Long teamId,
                          @RequestParam(value = "status", required = false) String status,
                          Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<MatchEntity> list = matchService.listPriorityForUser(loginUser.getId());
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            list = list.stream().filter(m ->
                    (m.getTeamAName() != null && m.getTeamAName().toLowerCase().contains(kw))
                            || (m.getTeamBName() != null && m.getTeamBName().toLowerCase().contains(kw))
                            || (m.getLocation() != null && m.getLocation().toLowerCase().contains(kw))
                            || (m.getStage() != null && m.getStage().toLowerCase().contains(kw))
            ).collect(java.util.stream.Collectors.toList());
        }
        if (stage != null && !stage.trim().isEmpty()) {
            final String s = stage.trim();
            list = list.stream().filter(m -> m.getStage() != null && m.getStage().contains(s))
                    .collect(java.util.stream.Collectors.toList());
        }
        if (teamId != null) {
            list = list.stream().filter(m -> teamId.equals(m.getTeamAId()) || teamId.equals(m.getTeamBId()))
                    .collect(java.util.stream.Collectors.toList());
        }
        if (status != null && !status.trim().isEmpty()) {
            try {
                final int expected = Integer.parseInt(status.trim());
                list = list.stream().filter(m -> expected == (m.getStatus() == null ? 0 : m.getStatus()))
                        .collect(java.util.stream.Collectors.toList());
            } catch (NumberFormatException ignored) {
            }
        }
        model.addAttribute("matches", list);
        model.addAttribute("keyword", keyword);
        model.addAttribute("stage", stage);
        model.addAttribute("teamId", teamId);
        model.addAttribute("status", status);
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("stages", new String[]{"启点赛", "常规赛", "季后赛"});
        addFollowInfo(model, loginUser.getId());
        return "user/matches";
    }

    // ==================== 我的特别关心 ====================

    @GetMapping("/follows")
    public String follows(Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<Team> followedTeams = new ArrayList<>();
        List<Player> followedPlayers = new ArrayList<>();
        for (UserFollow follow : userFollowService.listByUserId(loginUser.getId())) {
            if ("TEAM".equals(follow.getTargetType())) {
                Team team = teamService.findById(follow.getTargetId());
                if (team != null) {
                    followedTeams.add(team);
                }
            } else if ("PLAYER".equals(follow.getTargetType())) {
                Player player = playerService.findById(follow.getTargetId());
                if (player != null) {
                    followedPlayers.add(player);
                }
            }
        }
        model.addAttribute("followedTeams", followedTeams);
        model.addAttribute("followedPlayers", followedPlayers);
        addFollowInfo(model, loginUser.getId());
        return "user/follows";
    }

    // ==================== 个人主页 ====================

    /** 可选头像：部分默认头像 + 更多真实选手图片头像 */
    private static final List<String> AVATAR_OPTIONS = java.util.Arrays.asList(
            "/images/players/default.svg",
            "/images/players/zmjjkk.png",
            "/images/players/chichoo.png",
            "/images/players/nobody.png",
            "/images/players/smoggy.png",
            "/images/players/whzy.png",
            "/images/players/nicc.png",
            "/images/players/happywei.png",
            "/images/players/jieni7.png",
            "/images/players/stew.png",
            "/images/players/rushia.png",
            "/images/players/zhe.png"
    );

    /** 个人主页：资料、特别关心、收藏与我发出的评论集中展示 */
    @GetMapping("/profile")
    public String profile(Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<Team> followedTeams = new ArrayList<>();
        List<Player> followedPlayers = new ArrayList<>();
        for (UserFollow follow : userFollowService.listByUserId(loginUser.getId())) {
            if ("TEAM".equals(follow.getTargetType())) {
                Team team = teamService.findById(follow.getTargetId());
                if (team != null) followedTeams.add(team);
            } else if ("PLAYER".equals(follow.getTargetType())) {
                Player player = playerService.findById(follow.getTargetId());
                if (player != null) followedPlayers.add(player);
            }
        }
        List<ProfileFavorite> favorites = new ArrayList<>();
        for (Favorite favorite : favoriteService.listByUser(loginUser.getId())) {
            String name = "已收藏对象";
            String link = "/user/home";
            if ("NEWS".equals(favorite.getTargetType())) {
                com.vctcn.entity.News news = newsService.findById(favorite.getTargetId());
                name = news == null ? "资讯已下架" : news.getTitle();
                link = "/user/news/" + favorite.getTargetId();
            } else if ("TEAM".equals(favorite.getTargetType())) {
                Team team = teamService.findById(favorite.getTargetId());
                name = team == null ? "战队不存在" : team.getName();
                link = "/user/teams/" + favorite.getTargetId();
            } else if ("PLAYER".equals(favorite.getTargetType())) {
                Player player = playerService.findById(favorite.getTargetId());
                name = player == null ? "选手不存在" : player.getName();
                link = "/user/players/" + favorite.getTargetId();
            }
            favorites.add(new ProfileFavorite(favorite.getTargetType(), name, link));
        }
        model.addAttribute("followedTeams", followedTeams);
        model.addAttribute("followedPlayers", followedPlayers);
        model.addAttribute("favorites", favorites);
        model.addAttribute("myComments", newsCommentService.listByUser(loginUser.getId()));
        model.addAttribute("avatarOptions", AVATAR_OPTIONS);
        addFollowInfo(model, loginUser.getId());
        return "user/profile";
    }

    /** 个人主页：修改昵称与头像，并同步刷新 session */
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam("nickname") String nickname,
                                @RequestParam("avatar") String avatar,
                                HttpSession session,
                                @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        userService.updateProfile(loginUser.getId(), nickname, avatar);
        User refreshed = userService.findById(loginUser.getId());
        if (refreshed != null) {
            session.setAttribute("loginUser", refreshed);
        }
        return "redirect:/user/profile?updated=1";
    }

    /** 个人主页：注销账号，清理关联数据并退出登录 */
    @PostMapping("/profile/delete")
    public String deleteAccount(HttpSession session,
                                @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        userService.deleteAccount(loginUser.getId());
        session.invalidate();
        return "redirect:/login?msg=" + java.net.URLEncoder.encode("账号已注销", java.nio.charset.StandardCharsets.UTF_8);
    }

    /** 个人主页收藏项的展示模型 */
    public static class ProfileFavorite {
        private final String type;
        private final String name;
        private final String link;

        public ProfileFavorite(String type, String name, String link) {
            this.type = type;
            this.name = name;
            this.link = link;
        }

        public String getType() {
            return type;
        }

        public String getName() {
            return name;
        }

        public String getLink() {
            return link;
        }
    }

    // ==================== 关注 / 取消关注 ====================

    @GetMapping("/follow/{type}/{id}")
    public String follow(@PathVariable String type,
                         @PathVariable Long id,
                         @RequestParam(value = "redirect", required = false) String redirect,
                         @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        String targetType = "player".equalsIgnoreCase(type) ? "PLAYER" : "TEAM";
        userFollowService.follow(loginUser.getId(), targetType, id);
        return safeRedirect(redirect);
    }

    @GetMapping("/unfollow/{type}/{id}")
    public String unfollow(@PathVariable String type,
                           @PathVariable Long id,
                           @RequestParam(value = "redirect", required = false) String redirect,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        String targetType = "player".equalsIgnoreCase(type) ? "PLAYER" : "TEAM";
        userFollowService.unfollow(loginUser.getId(), targetType, id);
        return safeRedirect(redirect);
    }

    private List<AgentStat> parseAgentStats(String raw) {
        List<AgentStat> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return result;
        }
        for (String part : raw.split(",")) {
            String[] fields = part.trim().split("\\|");
            if (fields.length == 3) {
                result.add(new AgentStat(fields[0].trim(), fields[1].trim(), fields[2].trim()));
            }
        }
        return result;
    }

    public static class AgentStat {
        private final String name;
        private final String kda;
        private final String acs;

        public AgentStat(String name, String kda, String acs) {
            this.name = name;
            this.kda = kda;
            this.acs = acs;
        }

        public String getName() {
            return name;
        }

        public String getKda() {
            return kda;
        }

        public String getAcs() {
            return acs;
        }
    }
}
