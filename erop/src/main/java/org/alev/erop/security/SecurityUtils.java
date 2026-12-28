package org.alev.erop.security;

import org.alev.erop.utils.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || !(auth.getPrincipal() instanceof LoginUser u)) {
            throw new BusinessException(401, "未登录或登录已失效");
        }
        return u;
    }

    public static Long currentUserId() {
        return currentUser().userId();
    }

    public static boolean isAdmin() {
        return currentUser().isAdmin();
    }
}