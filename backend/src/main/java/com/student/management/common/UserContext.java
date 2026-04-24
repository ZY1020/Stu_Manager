package com.student.management.common;

import com.student.management.model.SessionUser;

public final class UserContext {

    private static final ThreadLocal<SessionUser> CURRENT_USER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(SessionUser sessionUser) {
        CURRENT_USER.set(sessionUser);
    }

    public static SessionUser get() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
