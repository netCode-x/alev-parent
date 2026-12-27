package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "profile_skills")
@Getter
@Setter
@NoArgsConstructor
public class ProfileSkillEntity {

    /** 技能主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 所属作者资料 ID，默认 1 */
    @Column(name = "profile_id", nullable = false)
    private Long profileId = 1L;

    /** 技能名称，如 React */
    @Column(nullable = false, length = 60)
    private String skill;

    /** 排序号 */
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;
}