package com.student.management.controller;

import com.student.management.common.ApiResponse;
import com.student.management.dto.ScoreUpsertRequest;
import com.student.management.model.ClassInfo;
import com.student.management.model.Course;
import com.student.management.model.Score;
import com.student.management.model.Student;
import com.student.management.model.Teacher;
import com.student.management.service.AcademicService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AcademicController {

    private final AcademicService academicService;

    public AcademicController(AcademicService academicService) {
        this.academicService = academicService;
    }

    @GetMapping("/classes")
    public ApiResponse<List<ClassInfo>> classes() {
        return ApiResponse.success(academicService.listClasses());
    }

    @GetMapping("/teachers")
    public ApiResponse<List<Teacher>> teachers() {
        return ApiResponse.success(academicService.listTeachers());
    }

    @GetMapping("/courses")
    public ApiResponse<List<Course>> courses() {
        return ApiResponse.success(academicService.listCourses());
    }

    @GetMapping("/students/options")
    public ApiResponse<List<Student>> studentOptions() {
        return ApiResponse.success(academicService.studentOptions());
    }

    @GetMapping("/scores")
    public ApiResponse<List<Score>> scores(
        @RequestParam(required = false) String studentName,
        @RequestParam(required = false) Long courseId
    ) {
        return ApiResponse.success(academicService.listScores(studentName, courseId));
    }

    @GetMapping("/scores/statistics")
    public ApiResponse<Map<String, Object>> scoreStatistics() {
        return ApiResponse.success(academicService.scoreStatistics());
    }

    @PostMapping("/scores")
    public ApiResponse<Score> addScore(@Valid @RequestBody ScoreUpsertRequest request) {
        return ApiResponse.success("成绩录入成功", academicService.addScore(request));
    }

    @PutMapping("/scores/{id}")
    public ApiResponse<Score> updateScore(@PathVariable Long id, @Valid @RequestBody ScoreUpsertRequest request) {
        return ApiResponse.success("成绩更新成功", academicService.updateScore(id, request));
    }
}
