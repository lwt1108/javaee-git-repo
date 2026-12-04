package com.vctcn.controller;

import com.vctcn.entity.News;
import com.vctcn.entity.NewsComment;
import com.vctcn.entity.Player;
import com.vctcn.entity.StatItem;
import com.vctcn.entity.User;
import com.vctcn.service.NewsCommentService;
import com.vctcn.service.NewsService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.StatsService;
import com.vctcn.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.beans.PropertyEditorSupport;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 管理员侧新增功能控制器：资讯管理、评论审核（含 AI 筛查与批量操作）、ECharts 统计看板。
 * 所有路径在 /admin 下，由现有 AdminFilter 保证普通用户无法访问。
 */
@Controller
@RequestMapping("/admin")
public class AdminFeatureController {

    @Autowired
    private NewsCommentService newsCommentService;

    @Autowired
    private StatsService statsService;

    @Autowired
    private NewsService newsService;

    @Autowired
    private TeamService teamService;

    @Autowired
    private PlayerService playerService;

    /** 表单中的 datetime-local 字符串转为 Date */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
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
                        try {
                            setValue(new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(text.trim()));
                        } catch (ParseException e3) {
                            setValue(null);
                        }
                    }
                }
            }
        });
    }

    private void common(Model model, User loginUser) {
        model.addAttribute("loginUser", loginUser);
    }

    // ==================== 资讯管理 ====================

    /** 资讯列表，可按战队与关键词筛选 */
    @GetMapping("/news")
    public String news(@RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "teamId", required = false) Long teamId,
                       Model model,
                       @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<News> newsList = newsService.listAll();
        if (teamId != null) {
            newsList.removeIf(n -> !teamId.equals(n.getTeamId()));
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase(Locale.ROOT);
            newsList.removeIf(n -> !((n.getTitle() != null && n.getTitle().toLowerCase(Locale.ROOT).contains(kw))
                    || (n.getSummary() != null && n.getSummary().toLowerCase(Locale.ROOT).contains(kw))));
        }
        model.addAttribute("newsList", newsList);
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("teamId", teamId);
        return "admin/news-list";
    }

    @GetMapping("/news/new")
    public String newsNew(Model model,
                          @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("news", new News());
        addNewsFormOptions(model);
        return "admin/news-form";
    }

    @GetMapping("/news/edit/{id}")
    public String newsEdit(@PathVariable Long id,
                           Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        News news = newsService.findById(id);
        if (news == null) {
            return "redirect:/admin/news";
        }
        model.addAttribute("news", news);
        addNewsFormOptions(model);
        return "admin/news-form";
    }

    /** 表单选项：全部战队 + 综合热度前十的选手 */
    private void addNewsFormOptions(Model model) {
        model.addAttribute("teams", teamService.listAll());
        model.addAttribute("hotPlayers", hotPlayers());
    }

    private List<Player> hotPlayers() {
        List<Player> all = playerService.listAll();
        List<Player> result = new ArrayList<>();
        for (StatItem item : statsService.playerFollowHeat()) {
            for (Player player : all) {
                if (player.getName().equals(item.getName())) {
                    result.add(player);
                    break;
                }
            }
        }
        return result;
    }

    @PostMapping("/news/save")
    public String newsSave(@ModelAttribute News news,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsService.save(news);
        return "redirect:/admin/news";
    }

    @PostMapping("/news/delete/{id}")
    public String newsDelete(@PathVariable Long id) {
        newsService.delete(id);
        return "redirect:/admin/news";
    }

    // ==================== 评论审核 ====================

    /** 评论审核列表，支持按状态 + 资讯筛选 */
    @GetMapping("/comments")
    public String comments(@RequestParam(value = "status", required = false) String status,
                           @RequestParam(value = "newsId", required = false) Long newsId,
                           Model model,
                           @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        model.addAttribute("status", status);
        model.addAttribute("newsId", newsId);
        model.addAttribute("newsList", newsService.listAll());
        model.addAttribute("comments", newsCommentService.listByStatus(status, newsId));
        model.addAttribute("pendingCount", newsCommentService.countByStatus("PENDING"));
        model.addAttribute("approvedCount", newsCommentService.countByStatus("APPROVED"));
        model.addAttribute("rejectedCount", newsCommentService.countByStatus("REJECTED"));
        return "admin/comments";
    }

    /** 审核操作：通过 / 驳回；没有筛选状态时不主动跳到待审核 */
    @PostMapping("/comments/review/{id}")
    public String review(@PathVariable Long id,
                         @RequestParam("status") String status,
                         @RequestParam(value = "returnStatus", required = false) String returnStatus,
                         @RequestParam(value = "newsId", required = false) Long newsId,
                         @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsCommentService.review(id, status, loginUser.getId());
        return commentsRedirect(returnStatus, newsId);
    }

    /** 管理员纠正误操作：把评论改为通过或驳回 */
    @PostMapping("/comments/edit/{id}")
    public String editStatus(@PathVariable Long id,
                             @RequestParam("status") String status,
                             @RequestParam(value = "returnStatus", required = false) String returnStatus,
                             @RequestParam(value = "newsId", required = false) Long newsId,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsCommentService.review(id, status, loginUser.getId());
        return commentsRedirect(returnStatus, newsId);
    }

    /** 批量审核 */
    @PostMapping("/comments/batch")
    public String batchReview(@RequestParam(value = "ids", required = false) List<Long> ids,
                              @RequestParam("status") String status,
                              @RequestParam(value = "returnStatus", required = false) String returnStatus,
                              @RequestParam(value = "newsId", required = false) Long newsId,
                              @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        newsCommentService.batchReview(ids, status, loginUser.getId());
        return commentsRedirect(returnStatus, newsId);
    }

    /** 保留当前筛选条件跳回评论审核页；无筛选时回到全部评论 */
    private String commentsRedirect(String status, Long newsId) {
        StringBuilder url = new StringBuilder("redirect:/admin/comments");
        boolean first = true;
        if (status != null && !status.isEmpty()) {
            url.append("?status=").append(status);
            first = false;
        }
        if (newsId != null) {
            url.append(first ? "?" : "&").append("newsId=").append(newsId);
        }
        return url.toString();
    }

    // ==================== ECharts 统计看板 ====================

    @GetMapping("/statistics")
    public String statistics(Model model,
                             @SessionAttribute(name = "loginUser", required = false) User loginUser) {
        common(model, loginUser);
        List<StatItem> teamHeat = statsService.teamFollowHeat();
        List<StatItem> playerHeat = statsService.playerFollowHeat();
        List<StatItem> newsViews = statsService.newsViewStats();

        model.addAttribute("teamHeat", teamHeat);
        model.addAttribute("playerHeat", playerHeat);
        model.addAttribute("newsViews", newsViews);

        // 直接传 List，由 Thymeleaf 内联 JS 负责转义，避免手工拼接出错
        model.addAttribute("teamHeatLabels", namesOf(teamHeat));
        model.addAttribute("teamHeatValues", numbersOf(teamHeat));
        model.addAttribute("playerHeatLabels", namesOf(playerHeat));
        model.addAttribute("playerHeatValues", numbersOf(playerHeat));
        model.addAttribute("newsViewLabels", namesOf(newsViews));
        model.addAttribute("newsViewValues", numbersOf(newsViews));
        return "admin/statistics";
    }

    /**
     * 一键导出统计表格：生成 UTF-8 BOM 的 CSV 文件，Excel 可直接双击打开。
     * 包含战队综合热度、选手综合热度、资讯浏览量三张表。
     */
    @GetMapping("/statistics/export")
    public ResponseEntity<byte[]> exportStatistics() {
        StringBuilder csv = new StringBuilder();
        csv.append("VCT CN 统计看板导出,生成日期,").append(LocalDate.now()).append("\n\n");
        appendCsvTable(csv, "战队综合热度 TOP10（特别关心+收藏）", "排名", "战队", "热度");
        appendCsvTable(csv, "选手综合热度 TOP10（特别关心+收藏）", "排名", "选手", "热度");
        appendCsvTable(csv, "资讯浏览量 TOP10", "排名", "资讯标题", "浏览量");

        // BOM 让 Excel 正确识别中文
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] body = csv.toString().getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(body, 0, result, bom.length, body.length);

        String fileName = "VCT_CN统计看板_" + LocalDate.now() + ".csv";
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(result);
    }

    private void appendCsvTable(StringBuilder csv, String title, String rankHeader,
                                String nameHeader, String valueHeader) {
        List<StatItem> items;
        if (title.startsWith("战队")) {
            items = statsService.teamFollowHeat();
        } else if (title.startsWith("选手")) {
            items = statsService.playerFollowHeat();
        } else {
            items = statsService.newsViewStats();
        }
        csv.append(escapeCsv(title)).append("\n");
        csv.append(rankHeader).append(",").append(nameHeader).append(",").append(valueHeader).append("\n");
        for (int i = 0; i < items.size(); i++) {
            StatItem item = items.get(i);
            csv.append(i + 1).append(",")
               .append(escapeCsv(item.getName())).append(",")
               .append(item.getValue() == null ? 0 : item.getValue()).append("\n");
        }
        csv.append("\n");
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        String text = value.replace("\"", "\"\"");
        return text.contains(",") || text.contains("\"") || text.contains("\n")
                ? "\"" + text + "\"" : text;
    }

    private List<String> namesOf(List<StatItem> items) {
        List<String> result = new ArrayList<>();
        for (StatItem item : items) {
            result.add(item.getName());
        }
        return result;
    }

    private List<Integer> numbersOf(List<StatItem> items) {
        List<Integer> result = new ArrayList<>();
        for (StatItem item : items) {
            result.add(item.getValue() == null ? 0 : item.getValue());
        }
        return result;
    }
}
