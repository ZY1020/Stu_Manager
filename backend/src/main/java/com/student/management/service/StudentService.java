package com.student.management.service;

import com.student.management.common.PageResponse;
import com.student.management.dto.StudentUpsertRequest;
import com.student.management.model.SessionUser;
import com.student.management.model.Student;
import com.student.management.model.Teacher;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class StudentService {

    private final DataStoreService dataStoreService;
    private final AuthService authService;

    public StudentService(DataStoreService dataStoreService, AuthService authService) {
        this.dataStoreService = dataStoreService;
        this.authService = authService;
    }

    public PageResponse<Student> listStudents(String name, Long classId, Integer pageNum, Integer pageSize) {
        SessionUser currentUser = authService.currentUser();
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        Stream<Student> studentStream = visibleStudents(currentUser);
        if (name != null && !name.isBlank()) {
            studentStream = studentStream.filter(student -> student.name().contains(name.trim()));
        }
        if (classId != null) {
            studentStream = studentStream.filter(student -> Objects.equals(student.classId(), classId));
        }

        List<Student> all = studentStream
            .sorted(Comparator.comparing(Student::id))
            .toList();

        int fromIndex = Math.min((safePageNum - 1) * safePageSize, all.size());
        int toIndex = Math.min(fromIndex + safePageSize, all.size());
        return new PageResponse<>(all.subList(fromIndex, toIndex), all.size(), safePageNum, safePageSize);
    }

    public Student addStudent(StudentUpsertRequest request) {
        ensurePermission("student:edit");
        return dataStoreService.addStudent(request);
    }

    public Student updateStudent(Long id, StudentUpsertRequest request) {
        ensurePermission("student:edit");
        return dataStoreService.updateStudent(id, request);
    }

    public void deleteStudent(Long id) {
        ensurePermission("student:edit");
        dataStoreService.deleteStudent(id);
    }

    public Student getStudent(Long id) {
        SessionUser currentUser = authService.currentUser();
        Student student = dataStoreService.findStudent(id)
            .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "学生不存在"));
        if ("STUDENT".equals(currentUser.role()) && !Objects.equals(currentUser.studentId(), id)) {
            throw new ResponseStatusException(FORBIDDEN, "无权查看该学生信息");
        }
        if ("TEACHER".equals(currentUser.role())) {
            Teacher teacher = dataStoreService.findTeacher(currentUser.teacherId())
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "教师不存在"));
            if (!teacher.classIds().contains(student.classId())) {
                throw new ResponseStatusException(FORBIDDEN, "无权查看该学生信息");
            }
        }
        return student;
    }

    public List<Student> visibleStudentOptions() {
        return visibleStudents(authService.currentUser())
            .sorted(Comparator.comparing(Student::id))
            .toList();
    }

    private Stream<Student> visibleStudents(SessionUser currentUser) {
        Stream<Student> stream = dataStoreService.listStudents().stream();
        return switch (currentUser.role()) {
            case "STUDENT" -> stream.filter(student -> Objects.equals(student.id(), currentUser.studentId()));
            case "TEACHER" -> {
                Teacher teacher = dataStoreService.findTeacher(currentUser.teacherId())
                    .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "教师不存在"));
                yield stream.filter(student -> teacher.classIds().contains(student.classId()));
            }
            default -> stream;
        };
    }

    private void ensurePermission(String permission) {
        SessionUser currentUser = authService.currentUser();
        if (!currentUser.hasPermission(permission)) {
            throw new ResponseStatusException(FORBIDDEN, "当前角色没有操作权限");
        }
    }
}
