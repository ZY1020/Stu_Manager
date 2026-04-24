package com.student.management.model;

import java.util.List;

public record SessionUser(
    Long id,
    String username,
    String displayName,
    String role,
    List<String> permissions,
    Long teacherId,
    Long studentId
) {
    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }
}
