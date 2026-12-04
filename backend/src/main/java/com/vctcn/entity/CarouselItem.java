package com.vctcn.entity;

/**
 * 首页轮播统一展示模型。
 * 热门资讯与后台配置的轮播海报会合并成同一结构，使用同一套轮播样式。
 */
public class CarouselItem {

    private String imagePath;
    private String title;
    private String subtitle;
    private String linkUrl;
    private boolean news;

    public CarouselItem() {
    }

    public CarouselItem(String imagePath, String title, String subtitle, String linkUrl, boolean news) {
        this.imagePath = imagePath;
        this.title = title;
        this.subtitle = subtitle;
        this.linkUrl = linkUrl;
        this.news = news;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public boolean isNews() {
        return news;
    }

    public void setNews(boolean news) {
        this.news = news;
    }
}
