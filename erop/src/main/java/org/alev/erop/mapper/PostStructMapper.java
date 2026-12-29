package org.alev.erop.mapper;

import org.alev.erop.dto.PostCardVO;
import org.alev.erop.dto.PostDetailVO;
import org.alev.erop.entity.PostEntity;
import org.alev.erop.entity.TagEntity;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 把 xxxEntity 转成 xxxCardVO
 */
@Mapper(componentModel = "spring")
public interface PostStructMapper {

    DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Named("toCard")
    @Mapping(target = "date", source = ".", qualifiedByName = "formatDate")
    @Mapping(target = "cover", source = "coverUrl")
    @Mapping(target = "category", source = "category.name")
    @Mapping(target = "tags", source = "tags", qualifiedByName = "tagNames")
    @Mapping(target = "authorName", source = "author.nickname")
    @Mapping(target = "views", expression = "java(entity.getViews() == null ? 0L : entity.getViews())")
    PostCardVO toCard(PostEntity entity);

    @Mapping(target = "date", source = ".", qualifiedByName = "formatDate")
    @Mapping(target = "cover", source = "coverUrl")
    @Mapping(target = "category", source = "category.name")
    @Mapping(target = "tags", source = "tags", qualifiedByName = "tagNames")
    @Mapping(target = "authorName", source = "author.nickname")
    @Mapping(target = "views", expression = "java(entity.getViews() == null ? 0L : entity.getViews())")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "tagIds", source = "tags", qualifiedByName = "tagIds")
    PostDetailVO toDetail(PostEntity entity);

    @IterableMapping(qualifiedByName = "toCard")
    List<PostCardVO> toCards(List<PostEntity> entities);

    @Named("formatDate")
    default String formatDate(PostEntity entity) {
        LocalDateTime dt = entity.getPublishedAt() != null
                ? entity.getPublishedAt()
                : entity.getCreatedAt();
        return dt == null ? "" : dt.format(DATE_FMT);
    }

    @Named("tagNames")
    default List<String> tagNames(List<TagEntity> tags) {
        return tags == null
                ? List.of()
                : tags.stream().map(TagEntity::getName).toList();
    }




    @Named("tagIds")
    default List<Long> tagIds(List<TagEntity> tags) {
        return tags == null ? List.of() : tags.stream().map(TagEntity::getId).toList();
    }
}