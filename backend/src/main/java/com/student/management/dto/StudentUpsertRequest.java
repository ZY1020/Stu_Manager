package com.student.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentUpsertRequest(
    @NotBlank(message = "学号不能为空") String studentNo,
    @NotBlank(message = "姓名不能为空") String name,
    @NotBlank(message = "性别不能为空") String gender,
    @NotBlank(message = "手机号不能为空") String phone,
    @NotBlank(message = "年级不能为空") String grade,
    @NotBlank(message = "专业不能为空") String major,
    @NotNull(message = "班级不能为空") Long classId,
    @NotBlank(message = "状态不能为空") String status,
    @NotBlank(message = "入学时间不能为空") String enrollDate
) {
}
