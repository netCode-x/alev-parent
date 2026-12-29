package org.alev.erop.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PostDetailVO extends PostCardVO {
    private String content;
    private Long categoryId;
    private List<Long> tagIds;
}