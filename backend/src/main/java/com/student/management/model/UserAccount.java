package com.student.management.model;

import java.util.List;

public record UserAccount(
    Long id,
    String username,
    String password,
    String displayName,
    String role,
    List<String> permissions,
    Long teacherId,
    Long studentId
) {
}
