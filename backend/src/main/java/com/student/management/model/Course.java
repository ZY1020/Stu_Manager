package com.student.management.model;

public record Course(
    Long id,
    String courseCode,
    String courseName,
    String semester,
    Long teacherId,
    String teacherName,
    Integer credit
) {
}
