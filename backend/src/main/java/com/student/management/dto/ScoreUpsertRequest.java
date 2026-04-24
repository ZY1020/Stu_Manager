package com.student.management.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ScoreUpsertRequest(
    @NotNull(message = "学生不能为空") Long studentId,
    @NotNull(message = "课程不能为空") Long courseId,
    @NotNull(message = "成绩不能为空")
    @DecimalMin(value = "0.0", message = "成绩不能小于 0")
    @DecimalMax(value = "100.0", message = "成绩不能大于 100")
    BigDecimal score,
    @NotBlank(message = "学期不能为空") String semester
) {
}
