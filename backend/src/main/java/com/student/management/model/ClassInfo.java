package com.student.management.model;

public record ClassInfo(
    Long id,
    String className,
    String grade,
    String major,
    Long teacherId,
    String teacherName,
    Integer studentCount
) {
}
