package com.student.management.controller;

import com.student.management.common.ApiResponse;
import com.student.management.common.PageResponse;
import com.student.management.dto.StudentUpsertRequest;
import com.student.management.model.Student;
import com.student.management.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/list")
    public ApiResponse<PageResponse<Student>> list(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Long classId,
        @RequestParam(required = false) Integer pageNum,
        @RequestParam(required = false) Integer pageSize
    ) {
        return ApiResponse.success(studentService.listStudents(name, classId, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public ApiResponse<Student> getById(@PathVariable Long id) {
        return ApiResponse.success(studentService.getStudent(id));
    }

    @PostMapping("/add")
    public ApiResponse<Student> add(@Valid @RequestBody StudentUpsertRequest request) {
        return ApiResponse.success("学生新增成功", studentService.addStudent(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Student> update(@PathVariable Long id, @Valid @RequestBody StudentUpsertRequest request) {
        return ApiResponse.success("学生更新成功", studentService.updateStudent(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ApiResponse.success("学生删除成功", null);
    }
}
