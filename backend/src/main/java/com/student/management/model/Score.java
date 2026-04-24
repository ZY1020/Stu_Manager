package com.student.management.model;

import java.math.BigDecimal;

public record Score(
    Long id,
    Long studentId,
    String studentName,
    Long courseId,
    String courseName,
    BigDecimal score,
    String semester,
    String rating
) {
}
