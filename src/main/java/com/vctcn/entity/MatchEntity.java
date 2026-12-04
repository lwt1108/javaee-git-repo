package com.vctcn.entity;

/**
 * VCT CN 国内联赛赛程实体，对应数据表 `match`
 * 为了避开 Java / MySQL 关键字，Java 类名使用 MatchEntity
 */
public class MatchEntity {

    private Long id;
    private Long teamAId;
    private Long teamBId;
    private java.util.Date matchTime;
    private String stage;
    private String location;
    private Integer status;
    private Integer scoreA;
    private Integer scoreB;
    private java.util.Date createTime;

    /** 页面展示用：A/B 队名称（联表查询填充） */
    private String teamAName;
    private String teamBName;
    private String teamALogo;
    private String teamBLogo;

    public MatchEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeamAId() {
        return teamAId;
    }

    public void setTeamAId(Long teamAId) {
        this.teamAId = teamAId;
    }

    public Long getTeamBId() {
        return teamBId;
    }

    public void setTeamBId(Long teamBId) {
        this.teamBId = teamBId;
    }

    public java.util.Date getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(java.util.Date matchTime) {
        this.matchTime = matchTime;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getScoreA() {
        return scoreA;
    }

    public void setScoreA(Integer scoreA) {
        this.scoreA = scoreA;
    }

    public Integer getScoreB() {
        return scoreB;
    }

    public void setScoreB(Integer scoreB) {
        this.scoreB = scoreB;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public String getTeamAName() {
        return teamAName;
    }

    public void setTeamAName(String teamAName) {
        this.teamAName = teamAName;
    }

    public String getTeamBName() {
        return teamBName;
    }

    public void setTeamBName(String teamBName) {
        this.teamBName = teamBName;
    }

    public String getTeamALogo() {
        return teamALogo;
    }

    public void setTeamALogo(String teamALogo) {
        this.teamALogo = teamALogo;
    }

    public String getTeamBLogo() {
        return teamBLogo;
    }

    public void setTeamBLogo(String teamBLogo) {
        this.teamBLogo = teamBLogo;
    }

    /**
     * 页面展示用：比分或“未开赛”
     */
    public String getScoreDisplay() {
        if (scoreA == null || scoreB == null) {
            return "VS";
        }
        return scoreA + " : " + scoreB;
    }

    /**
     * 页面展示用：状态中文名
     */
    public String getStatusText() {
        if (status == null) {
            return "未开始";
        }
        switch (status) {
            case 1:
                return "进行中";
            case 2:
                return "已结束";
            default:
                return "未开始";
        }
    }
}
