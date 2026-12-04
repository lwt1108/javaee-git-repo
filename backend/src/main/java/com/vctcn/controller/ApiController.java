package com.vctcn.controller;

import com.vctcn.entity.Banner;
import com.vctcn.entity.MatchEntity;
import com.vctcn.entity.News;
import com.vctcn.entity.Player;
import com.vctcn.entity.StatItem;
import com.vctcn.entity.Team;
import com.vctcn.service.BannerService;
import com.vctcn.service.MatchService;
import com.vctcn.service.NewsService;
import com.vctcn.service.PlayerService;
import com.vctcn.service.StatsService;
import com.vctcn.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前后端分离架构的 REST 接口层。
 * Vue 3 前端通过 /api/** 获取 JSON 数据，与 Thymeleaf 后台页面互不影响。
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired private TeamService teamService;
    @Autowired private PlayerService playerService;
    @Autowired private MatchService matchService;
    @Autowired private NewsService newsService;
    @Autowired private BannerService bannerService;
    @Autowired private StatsService statsService;

    @GetMapping("/teams")
    public List<Team> teams() {
        return teamService.listAll();
    }

    @GetMapping("/players")
    public List<Player> players() {
        return playerService.listAll();
    }

    @GetMapping("/matches")
    public List<MatchEntity> matches() {
        return matchService.listAll();
    }

    @GetMapping("/news")
    public List<News> news() {
        return newsService.listAll();
    }

    @GetMapping("/banners")
    public List<Banner> banners() {
        return bannerService.listActive();
    }

    @GetMapping("/statistics")
    public Map<String, List<StatItem>> statistics() {
        Map<String, List<StatItem>> result = new HashMap<>();
        result.put("teamHeat", statsService.teamFollowHeat());
        result.put("playerHeat", statsService.playerFollowHeat());
        result.put("newsViews", statsService.newsViewStats());
        return result;
    }
}
