package com.vctcn.entity;

/**
 * 通用统计图数据项：name 为分类名，value 为数值。
 * 管理员 ECharts 看板中的热度排行、用户统计、资讯浏览量均复用该结构。
 */
public class StatItem {

    private String name;
    private Integer value;

    public StatItem() {
    }

    public StatItem(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }
}
