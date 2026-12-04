package com.vctcn.controller;

import com.vctcn.entity.Banner;
import com.vctcn.entity.MatchEntity;
import com.vctcn.entity.Player;
import com.vctcn.entity.Team;
import com.vctcn.entity.User;
import com.vctcn.entity.UserFollow;
import com.vctcn.service.BannerService;
import com.vctcn.service.MatchService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.TeamService;
import com.vctcn.service.UserFollowService;
import com.vctcn.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.beans.PropertyEditorSupport;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 管理员后台控制器，所有路径均在 /admin 下，由 AdminFilter 做权限拦截
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserFollowService userFollowService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private BannerService bannerService;

    /**
     * 处理表单中的日期字符串：
     * - java.util.Date 接受 datetime-local 的 yyyy-MM-dd'T'HH:mm
     * - java.sql.Date 接受 yyyy-MM-dd
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(java.sql.Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(java.sql.Date.valueOf(text.trim()));
                } catch (Exception e) {
                    setValue(null);
                }
            }
        });

        binder.registerCustomEditor(java.util.Date.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm").parse(text.trim()));
                } catch (ParseException e1) {
                    try {
                        setValue(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(text.trim()));
                    } catch (ParseException e2) {
                        setValue(null);
                    }
                }
            }
        });
    }

    private void common(Model model, User loginUser) {
        model.addAttribute("loginUser", loginUser);
    }

    private boolean hit(String text, String keyword) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    private <T> List<T> filterList(List<T> source, String keyword, Predicate<T> predicate) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return source;
        }
        return source.stream().filter(predicate).collect(Collectors.toList());
    }

    // ==================== 后台首页 ====================

    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("userCount", userService.listAll().size());
        model.addAttribute("teamCount", teamService.listAll().size());
        model.addAttribute("playerCount", playerService.listAll().size());
        model.addAttribute("matchCount", matchService.listAll().size());
        model.addAttribute("bannerCount", bannerService.listAll().size());
        model.addAttribute("recentMatches", matchService.listAll());
        return "admin/dashboard";
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public String users(@RequestParam(value = "status", required = false) String status,
                        Model model,
                        @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<User> users = userService.listAll();
        if ("1".equals(status) || "0".equals(status)) {
            int expected = Integer.parseInt(status);
            users = users.stream().filter(u -> expected == (u.getStatus() == null ? 0 : u.getStatus()))
                    .collect(Collectors.toList());
        }
        model.addAttribute("status", status);
        model.addAttribute("users", users);
        return "admin/users";
    }

    @GetMapping("/users/view/{id}")
    public String viewUser(@PathVariable Long id,
                           Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        User user = userService.findById(id);
        if (user == null) {
            return "redirect:/admin/users";
        }
        List<Team> followedTeams = new ArrayList<>();
        List<Player> followedPlayers = new ArrayList<>();
        for (UserFollow follow : userFollowService.listByUserId(id)) {
            if ("TEAM".equals(follow.getTargetType())) {
                Team team = teamService.findById(follow.getTargetId());
                if (team != null) followedTeams.add(team);
            } else if ("PLAYER".equals(follow.getTargetType())) {
                Player player = playerService.findById(follow.getTargetId());
                if (player != null) followedPlayers.add(player);
            }
        }
        model.addAttribute("viewUser", user);
        model.addAttribute("followedTeams", followedTeams);
        model.addAttribute("followedPlayers", followedPlayers);
        return "admin/user-detail";
    }

    @GetMapping("/users/disable/{id}")
    public String disableUser(@PathVariable Long id) {
        userService.disable(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/enable/{id}")
    public String enableUser(@PathVariable Long id) {
        userService.enable(id);
        return "redirect:/admin/users";
    }

    // ==================== 战队管理 ====================

    @GetMapping("/teams")
    public String teams(@RequestParam(value = "keyword", required = false) String keyword,
                        Model model,
                        @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("keyword", keyword);
        List<Team> teams = teamService.listAll().stream()
                .sorted(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        model.addAttribute("teams", filterList(teams, keyword,
                t -> hit(t.getName(), keyword) || hit(t.getFullName(), keyword) || hit(t.getRegion(), keyword)));
        return "admin/team-list";
    }

    @GetMapping("/teams/new")
    public String newTeam(Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        Team team = new Team();
        team.setRegion("VCT CN联赛");
        team.setLogo("/images/teams/default.svg");
        model.addAttribute("team", team);
        model.addAttribute("formTitle", "新增 VCT CN 战队");
        return "admin/team-form";
    }

    @GetMapping("/teams/edit/{id}")
    public String editTeam(@PathVariable Long id,
                           Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("team", teamService.findById(id));
        model.addAttribute("formTitle", "编辑战队");
        return "admin/team-form";
    }

    @PostMapping("/teams/save")
    public String saveTeam(@ModelAttribute Team team) {
        teamService.save(team);
        return "redirect:/admin/teams";
    }

    @PostMapping("/teams/delete/{id}")
    public String deleteTeam(@PathVariable Long id) {
        teamService.delete(id);
        return "redirect:/admin/teams";
    }

    // ==================== 选手管理 ====================

    @GetMapping("/players")
    public String players(@RequestParam(value = "keyword", required = false) String keyword,
                          @RequestParam(value = "teamId", required = false) String teamId,
                          @RequestParam(value = "position", required = false) String position,
                          Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("keyword", keyword);
        model.addAttribute("teamId", teamId);
        model.addAttribute("position", position);
        model.addAttribute("teams", teamService.listAll());
        List<Player> list = playerService.listAll().stream()
                .sorted(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        list = filterList(list, keyword,
                p -> hit(p.getName(), keyword) || hit(p.getRealName(), keyword)
                        || hit(p.getPosition(), keyword) || hit(p.getAgents(), keyword)
                        || hit(p.getTeamName(), keyword) || hit(p.getTransferNote(), keyword));
        if (teamId != null && !teamId.trim().isEmpty()) {
            if ("free".equalsIgnoreCase(teamId)) {
                list = list.stream().filter(p -> p.getTeamId() == null).collect(Collectors.toList());
            } else {
                try {
                    Long id = Long.valueOf(teamId.trim());
                    list = list.stream().filter(p -> id.equals(p.getTeamId())).collect(Collectors.toList());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (position != null && !position.trim().isEmpty()) {
            list = list.stream().filter(p -> position.equals(p.getPosition())).collect(Collectors.toList());
        }
        model.addAttribute("players", list);
        return "admin/player-list";
    }

    @GetMapping("/players/new")
    public String newPlayer(Model model,
                            @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        Player player = new Player();
        player.setAvatar("/images/players/default.svg");
        model.addAttribute("player", player);
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("formTitle", "新增 CN 选手");
        return "admin/player-form";
    }

    @GetMapping("/players/edit/{id}")
    public String editPlayer(@PathVariable Long id,
                             Model model,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("player", playerService.findById(id));
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("formTitle", "编辑选手");
        return "admin/player-form";
    }

    @PostMapping("/players/save")
    public String savePlayer(@ModelAttribute Player player) {
        playerService.save(player);
        return "redirect:/admin/players";
    }

    @PostMapping("/players/delete/{id}")
    public String deletePlayer(@PathVariable Long id) {
        playerService.delete(id);
        return "redirect:/admin/players";
    }

    // ==================== 赛程管理 ====================

    @GetMapping("/matches")
    public String matches(@RequestParam(value = "keyword", required = false) String keyword,
                          @RequestParam(value = "stage", required = false) String stage,
                          @RequestParam(value = "teamId", required = false) Long teamId,
                          Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("keyword", keyword);
        model.addAttribute("stage", stage);
        model.addAttribute("teamId", teamId);
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("stages", new String[]{"启点赛", "常规赛", "季后赛"});
        List<MatchEntity> list = matchService.listAll();
        list = filterList(list, keyword,
                m -> hit(m.getTeamAName(), keyword == null ? "" : keyword)
                        || hit(m.getTeamBName(), keyword == null ? "" : keyword)
                        || hit(m.getStage(), keyword == null ? "" : keyword)
                        || hit(m.getLocation(), keyword == null ? "" : keyword)
                        || hit(m.getStatusText(), keyword == null ? "" : keyword));
        if (stage != null && !stage.trim().isEmpty()) {
            final String s = stage.trim();
            list = list.stream().filter(m -> m.getStage() != null && m.getStage().contains(s))
                    .collect(Collectors.toList());
        }
        if (teamId != null) {
            list = list.stream().filter(m -> (teamId.equals(m.getTeamAId()) || teamId.equals(m.getTeamBId())))
                    .collect(Collectors.toList());
        }
        model.addAttribute("matches", list);
        return "admin/match-list";
    }

    @GetMapping("/matches/new")
    public String newMatch(Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        MatchEntity match = new MatchEntity();
        match.setStatus(0);
        model.addAttribute("match", match);
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("formTitle", "新增 CN 联赛赛程");
        return "admin/match-form";
    }

    @GetMapping("/matches/edit/{id}")
    public String editMatch(@PathVariable Long id,
                            Model model,
                            @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("match", matchService.findById(id));
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("formTitle", "编辑赛程");
        return "admin/match-form";
    }

    @PostMapping("/matches/save")
    public String saveMatch(@ModelAttribute MatchEntity match) {
        matchService.save(match);
        return "redirect:/admin/matches";
    }

    @PostMapping("/matches/delete/{id}")
    public String deleteMatch(@PathVariable Long id) {
        matchService.delete(id);
        return "redirect:/admin/matches";
    }

    // ==================== 轮播海报管理 ====================

    @GetMapping("/banners")
    public String banners(@RequestParam(value = "keyword", required = false) String keyword,
                          Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("keyword", keyword);
        model.addAttribute("banners", filterList(bannerService.listAll(), keyword,
                b -> hit(b.getTitle(), keyword) || hit(b.getSubtitle(), keyword) || hit(b.getStatusText(), keyword)));
        return "admin/banner-list";
    }

    @GetMapping("/banners/new")
    public String newBanner(Model model,
                            @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        Banner banner = new Banner();
        banner.setStatus(1);
        banner.setSortOrder(0);
        banner.setImagePath("/images/banners/default.svg");
        model.addAttribute("banner", banner);
        model.addAttribute("formTitle", "新增轮播海报");
        return "admin/banner-form";
    }

    @GetMapping("/banners/edit/{id}")
    public String editBanner(@PathVariable Long id,
                             Model model,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("banner", bannerService.findById(id));
        model.addAttribute("formTitle", "编辑轮播海报");
        return "admin/banner-form";
    }

    @PostMapping("/banners/save")
    public String saveBanner(@ModelAttribute Banner banner) {
        bannerService.save(banner);
        return "redirect:/admin/banners";
    }

    @PostMapping("/banners/delete/{id}")
    public String deleteBanner(@PathVariable Long id) {
        bannerService.delete(id);
        return "redirect:/admin/banners";
    }
}
