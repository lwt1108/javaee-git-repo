package com.vctcn.entity;

/**
 * VCT CN 选手实体，对应数据表 player
 * teamId 为 null 表示已离队、暂未归属国内战队
 */
public class Player {

    private Long id;
    private String name;
    private String realName;
    private String position;
    private String agents;
    private Long teamId;
    private String avatar;
    private java.sql.Date birthday;
    private String description;
    private String transferNote;
    private String matchKda;
    private String matchAcs;
    private String agentStats;
    private String statsSource;
    private java.util.Date createTime;

    /** 页面展示用：所属战队名称（联表查询填充） */
    private String teamName;

    public Player() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getAgents() {
        return agents;
    }

    public void setAgents(String agents) {
        this.agents = agents;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public java.sql.Date getBirthday() {
        return birthday;
    }

    public void setBirthday(java.sql.Date birthday) {
        this.birthday = birthday;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTransferNote() {
        return transferNote;
    }

    public void setTransferNote(String transferNote) {
        this.transferNote = transferNote;
    }

    public String getMatchKda() {
        return matchKda;
    }

    public void setMatchKda(String matchKda) {
        this.matchKda = matchKda;
    }

    public String getMatchAcs() {
        return matchAcs;
    }

    public void setMatchAcs(String matchAcs) {
        this.matchAcs = matchAcs;
    }

    public String getAgentStats() {
        return agentStats;
    }

    public void setAgentStats(String agentStats) {
        this.agentStats = agentStats;
    }

    public String getStatsSource() {
        return statsSource;
    }

    public void setStatsSource(String statsSource) {
        this.statsSource = statsSource;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    /**
     * 页面展示用战队名
     */
    public String getTeamNameDisplay() {
        return teamName == null ? "自由选手（暂未归属 CN 战队）" : teamName;
    }
}
