package org.alev.erop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "admin_users")
@Getter
@Setter
@NoArgsConstructor
public class AdminUserEntity {

    /** 管理员主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录用户名，唯一 */
    @Column(nullable = false, unique = true, length = 80)
    private String username;

    /** BCrypt 加密后的密码 */
    @Column(name = "password_hash", nullable = false, length = 200)
    private String passwordHash;

    /** 昵称/展示名 */
    @Column(nullable = false, length = 80)
    private String nickname = "";

    /** 邮箱 */
    @Column(length = 120)
    private String email;

    /** 头像地址或 emoji */
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    /** 角色标识，默认 ADMIN */
    @Column(nullable = false, length = 30)
    private String role = "ADMIN";

    /** 是否启用 */
    @Column(nullable = false)
    private Boolean enabled = true;

    /** 创建时间 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}