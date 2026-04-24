package com.student.management.model;

public record Student(
    Long id,
    String studentNo,
    String name,
    String gender,
    String phone,
    String grade,
    String major,
    Long classId,
    String className,
    String status,
    String enrollDate
) {
}
