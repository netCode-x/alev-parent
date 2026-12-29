package org.alev.erop.dto;

import lombok.Data;

import java.util.List;

@Data
public class PostCardVO {
    private Long id;
    private String slug;
    private String title;
    private String summary;
    private String cover;
    private String date;
    private String category;
    private List<String> tags;
    private Long views;
    private Integer readingTime;
    private Integer commentCount;
    private Boolean featured;
    private Boolean pinned;
    private String authorName;   // 新增
    private String status;
}