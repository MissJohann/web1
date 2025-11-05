package com.example.managementsystem.model;

public class Item {
    private int id;
    private String title;
    private String description;
    private int publisherId;
    private String publisherName;
    private String publisherPhone;
    private String publisherEmail;
    private String category;
    private String tags;
    private String publishTime;
    private String location;
    private double amount;
    private String status;
    private String createTime;
    private String updateTime;
    private String auditStatus; // 审核状态

    public Item() {}

    public Item(int id, String title, String description, int publisherId, String publisherName, String publisherPhone, String publisherEmail, String category, String tags, String publishTime, String location, double amount, String status, String createTime, String updateTime, String auditStatus) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.publisherId = publisherId;
        this.publisherName = publisherName;
        this.publisherPhone = publisherPhone;
        this.publisherEmail = publisherEmail;
        this.category = category;
        this.tags = tags;
        this.publishTime = publishTime;
        this.location = location;
        this.amount = amount;
        this.status = status;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.auditStatus = auditStatus;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getPublisherId() {
        return publisherId;
    }

    public void setPublisherId(int publisherId) {
        this.publisherId = publisherId;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public String getPublisherPhone() {
        return publisherPhone;
    }

    public void setPublisherPhone(String publisherPhone) {
        this.publisherPhone = publisherPhone;
    }

    public String getPublisherEmail() {
        return publisherEmail;
    }

    public void setPublisherEmail(String publisherEmail) {
        this.publisherEmail = publisherEmail;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(String publishTime) {
        this.publishTime = publishTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }
}