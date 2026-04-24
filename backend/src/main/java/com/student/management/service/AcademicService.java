package com.student.management.service;

import com.student.management.dto.ScoreUpsertRequest;
import com.student.management.model.ClassInfo;
import com.student.management.model.Course;
import com.student.management.model.Score;
import com.student.management.model.SessionUser;
import com.student.management.model.Student;
import com.student.management.model.Teacher;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
public class AcademicService {

    private final DataStoreService dataStoreService;
    private final AuthService authService;
    private final StudentService studentService;

    public AcademicService(DataStoreService dataStoreService, AuthService authService, StudentService studentService) {
        this.dataStoreService = dataStoreService;
        this.authService = authService;
        this.studentService = studentService;
    }

    public List<ClassInfo> listClasses() {
        SessionUser currentUser = authService.currentUser();
        Stream<ClassInfo> stream = dataStoreService.listClasses().stream();
        if ("STUDENT".equals(currentUser.role())) {
            Student student = dataStoreService.findStudent(currentUser.studentId())
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "学生不存在"));
            stream = stream.filter(classInfo -> Objects.equals(classInfo.id(), student.classId()));
        } else if ("TEACHER".equals(currentUser.role())) {
            Teacher teacher = dataStoreService.findTeacher(currentUser.teacherId())
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "教师不存在"));
            stream = stream.filter(classInfo -> teacher.classIds().contains(classInfo.id()));
        }
        return stream.sorted(Comparator.comparing(ClassInfo::id)).toList();
    }

    public List<Teacher> listTeachers() {
        SessionUser currentUser = authService.currentUser();
        Stream<Teacher> stream = dataStoreService.listTeachers().stream();
        if ("TEACHER".equals(currentUser.role())) {
            stream = stream.filter(teacher -> Objects.equals(teacher.id(), currentUser.teacherId()));
        }
        return stream.sorted(Comparator.comparing(Teacher::id)).toList();
    }

    public List<Course> listCourses() {
        SessionUser currentUser = authService.currentUser();
        Stream<Course> stream = dataStoreService.listCourses().stream();
        if ("TEACHER".equals(currentUser.role())) {
            stream = stream.filter(course -> Objects.equals(course.teacherId(), currentUser.teacherId()));
        } else if ("STUDENT".equals(currentUser.role())) {
            List<Long> courseIds = visibleScores().map(Score::courseId).distinct().toList();
            stream = stream.filter(course -> courseIds.contains(course.id()));
        }
        return stream.sorted(Comparator.comparing(Course::id)).toList();
    }

    public List<Score> listScores(String studentName, Long courseId) {
        Stream<Score> stream = visibleScores();
        if (studentName != null && !studentName.isBlank()) {
            stream = stream.filter(score -> score.studentName().contains(studentName.trim()));
        }
        if (courseId != null) {
            stream = stream.filter(score -> Objects.equals(score.courseId(), courseId));
        }
        return stream.sorted(Comparator.comparing(Score::id)).toList();
    }

    public Map<String, Object> scoreStatistics() {
        List<Score> visibleScores = visibleScores().toList();
        Map<Long, List<Score>> groupedByCourse = visibleScores.stream().collect(Collectors.groupingBy(Score::courseId));
        List<Map<String, Object>> courseStats = groupedByCourse.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                List<Score> values = entry.getValue();
                BigDecimal average = values.stream()
                    .map(Score::score)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
                long passCount = values.stream()
                    .filter(score -> score.score().compareTo(BigDecimal.valueOf(60)) >= 0)
                    .count();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("courseId", entry.getKey());
                item.put("courseName", values.getFirst().courseName());
                item.put("averageScore", average);
                item.put("passRate", values.isEmpty() ? 0 : BigDecimal.valueOf(passCount * 100.0 / values.size()).setScale(2, RoundingMode.HALF_UP));
                item.put("studentCount", values.size());
                return item;
            })
            .toList();

        Map<String, Long> ratingDistribution = visibleScores.stream()
            .collect(Collectors.groupingBy(Score::rating, LinkedHashMap::new, Collectors.counting()));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courseStats", courseStats);
        result.put("ratingDistribution", ratingDistribution);
        return result;
    }

    public Score addScore(ScoreUpsertRequest request) {
        ensureScoreEditable(request.courseId());
        return dataStoreService.addScore(request);
    }

    public Score updateScore(Long id, ScoreUpsertRequest request) {
        ensureScoreEditable(request.courseId());
        return dataStoreService.updateScore(id, request);
    }

    public List<Student> studentOptions() {
        return studentService.visibleStudentOptions();
    }

    private Stream<Score> visibleScores() {
        SessionUser currentUser = authService.currentUser();
        Stream<Score> stream = dataStoreService.listScores().stream();
        return switch (currentUser.role()) {
            case "STUDENT" -> stream.filter(score -> Objects.equals(score.studentId(), currentUser.studentId()));
            case "TEACHER" -> stream.filter(score -> {
                Course course = dataStoreService.findCourse(score.courseId()).orElse(null);
                return course != null && Objects.equals(course.teacherId(), currentUser.teacherId());
            });
            default -> stream;
        };
    }

    private void ensureScoreEditable(Long courseId) {
        SessionUser currentUser = authService.currentUser();
        if (!currentUser.hasPermission("score:edit")) {
            throw new ResponseStatusException(FORBIDDEN, "当前角色没有成绩维护权限");
        }
        if ("TEACHER".equals(currentUser.role())) {
            Course course = dataStoreService.findCourse(courseId)
                .orElseThrow(() -> new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "课程不存在"));
            if (!Objects.equals(course.teacherId(), currentUser.teacherId())) {
                throw new ResponseStatusException(FORBIDDEN, "只能维护自己任教课程的成绩");
            }
        }
    }
}
