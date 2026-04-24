package com.student.management.model;

import java.util.List;

public record Teacher(
    Long id,
    String teacherNo,
    String name,
    String title,
    String phone,
    List<Long> classIds,
    List<Long> courseIds
) {
}
