package com.student.management.service;

import com.student.management.dto.ScoreUpsertRequest;
import com.student.management.dto.StudentUpsertRequest;
import com.student.management.model.ClassInfo;
import com.student.management.model.Course;
import com.student.management.model.Score;
import com.student.management.model.Student;
import com.student.management.model.Teacher;
import com.student.management.model.UserAccount;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class DataStoreService {

    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();
    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final Map<Long, ClassInfo> classes = new ConcurrentHashMap<>();
    private final Map<Long, Teacher> teachers = new ConcurrentHashMap<>();
    private final Map<Long, Course> courses = new ConcurrentHashMap<>();
    private final Map<Long, Score> scores = new ConcurrentHashMap<>();

    private final AtomicLong studentIdGenerator = new AtomicLong(1007);
    private final AtomicLong scoreIdGenerator = new AtomicLong(5012);

    @PostConstruct
    public void init() {
        seedTeachers();
        seedClasses();
        seedCourses();
        seedStudents();
        seedScores();
        seedUsers();
        refreshClassStudentCounts();
    }

    public Optional<UserAccount> findUserByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public List<Student> listStudents() {
        return students.values().stream()
            .sorted(Comparator.comparing(Student::id))
            .toList();
    }

    public Optional<Student> findStudent(Long id) {
        return Optional.ofNullable(students.get(id));
    }

    public List<ClassInfo> listClasses() {
        refreshClassStudentCounts();
        return classes.values().stream()
            .sorted(Comparator.comparing(ClassInfo::id))
            .toList();
    }

    public Optional<ClassInfo> findClassInfo(Long id) {
        return Optional.ofNullable(classes.get(id));
    }

    public List<Teacher> listTeachers() {
        return teachers.values().stream()
            .sorted(Comparator.comparing(Teacher::id))
            .toList();
    }

    public Optional<Teacher> findTeacher(Long id) {
        return Optional.ofNullable(teachers.get(id));
    }

    public List<Course> listCourses() {
        return courses.values().stream()
            .sorted(Comparator.comparing(Course::id))
            .toList();
    }

    public Optional<Course> findCourse(Long id) {
        return Optional.ofNullable(courses.get(id));
    }

    public List<Score> listScores() {
        return scores.values().stream()
            .sorted(Comparator.comparing(Score::id))
            .toList();
    }

    public Student addStudent(StudentUpsertRequest request) {
        ensureStudentNoUnique(request.studentNo(), null);
        ClassInfo classInfo = requireClassInfo(request.classId());
        long id = studentIdGenerator.incrementAndGet();
        Student student = new Student(
            id,
            request.studentNo(),
            request.name(),
            request.gender(),
            request.phone(),
            request.grade(),
            request.major(),
            request.classId(),
            classInfo.className(),
            request.status(),
            request.enrollDate()
        );
        students.put(student.id(), student);
        refreshClassStudentCounts();
        return student;
    }

    public Student updateStudent(Long id, StudentUpsertRequest request) {
        Student current = students.get(id);
        if (current == null) {
            throw new ResponseStatusException(NOT_FOUND, "学生不存在");
        }
        ensureStudentNoUnique(request.studentNo(), id);
        ClassInfo classInfo = requireClassInfo(request.classId());
        Student updated = new Student(
            id,
            request.studentNo(),
            request.name(),
            request.gender(),
            request.phone(),
            request.grade(),
            request.major(),
            request.classId(),
            classInfo.className(),
            request.status(),
            request.enrollDate()
        );
        students.put(id, updated);
        refreshClassStudentCounts();
        return updated;
    }

    public void deleteStudent(Long id) {
        Student removed = students.remove(id);
        if (removed == null) {
            throw new ResponseStatusException(NOT_FOUND, "学生不存在");
        }
        scores.entrySet().removeIf(entry -> Objects.equals(entry.getValue().studentId(), id));
        refreshClassStudentCounts();
    }

    public Score addScore(ScoreUpsertRequest request) {
        Student student = requireStudent(request.studentId());
        Course course = requireCourse(request.courseId());
        long id = scoreIdGenerator.incrementAndGet();
        Score score = new Score(
            id,
            student.id(),
            student.name(),
            course.id(),
            course.courseName(),
            request.score(),
            request.semester(),
            resolveRating(request.score())
        );
        scores.put(score.id(), score);
        return score;
    }

    public Score updateScore(Long id, ScoreUpsertRequest request) {
        if (!scores.containsKey(id)) {
            throw new ResponseStatusException(NOT_FOUND, "成绩记录不存在");
        }
        Student student = requireStudent(request.studentId());
        Course course = requireCourse(request.courseId());
        Score updated = new Score(
            id,
            student.id(),
            student.name(),
            course.id(),
            course.courseName(),
            request.score(),
            request.semester(),
            resolveRating(request.score())
        );
        scores.put(id, updated);
        return updated;
    }

    public Optional<Score> findScore(Long id) {
        return Optional.ofNullable(scores.get(id));
    }

    public String resolveClassName(Long classId) {
        return requireClassInfo(classId).className();
    }

    public int countStudentsByClass(Long classId) {
        return (int) students.values().stream()
            .filter(student -> Objects.equals(student.classId(), classId))
            .count();
    }

    private void ensureStudentNoUnique(String studentNo, Long currentId) {
        boolean exists = students.values().stream().anyMatch(student ->
            student.studentNo().equals(studentNo) && !Objects.equals(student.id(), currentId));
        if (exists) {
            throw new ResponseStatusException(BAD_REQUEST, "学号已存在");
        }
    }

    private Student requireStudent(Long studentId) {
        return findStudent(studentId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "学生不存在"));
    }

    private ClassInfo requireClassInfo(Long classId) {
        return findClassInfo(classId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "班级不存在"));
    }

    private Course requireCourse(Long courseId) {
        return findCourse(courseId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "课程不存在"));
    }

    private String resolveRating(BigDecimal score) {
        if (score.compareTo(BigDecimal.valueOf(90)) >= 0) {
            return "优秀";
        }
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) {
            return "良好";
        }
        if (score.compareTo(BigDecimal.valueOf(60)) >= 0) {
            return "及格";
        }
        return "预警";
    }

    private void refreshClassStudentCounts() {
        List<ClassInfo> updatedClasses = new ArrayList<>();
        for (ClassInfo classInfo : classes.values()) {
            updatedClasses.add(new ClassInfo(
                classInfo.id(),
                classInfo.className(),
                classInfo.grade(),
                classInfo.major(),
                classInfo.teacherId(),
                classInfo.teacherName(),
                countStudentsByClass(classInfo.id())
            ));
        }
        updatedClasses.forEach(classInfo -> classes.put(classInfo.id(), classInfo));
    }

    private void seedTeachers() {
        teachers.put(1L, new Teacher(1L, "T2024001", "王丽", "教授", "13900001001", List.of(101L), List.of(201L, 202L)));
        teachers.put(2L, new Teacher(2L, "T2024002", "陈凯", "副教授", "13900001002", List.of(102L), List.of(203L)));
        teachers.put(3L, new Teacher(3L, "T2024003", "周敏", "讲师", "13900001003", List.of(103L), List.of(204L)));
    }

    private void seedClasses() {
        classes.put(101L, new ClassInfo(101L, "软件工程 2301", "2023", "软件工程", 1L, "王丽", 0));
        classes.put(102L, new ClassInfo(102L, "计算机科学 2301", "2023", "计算机科学", 2L, "陈凯", 0));
        classes.put(103L, new ClassInfo(103L, "数据科学 2301", "2023", "数据科学", 3L, "周敏", 0));
    }

    private void seedCourses() {
        courses.put(201L, new Course(201L, "C001", "Java 程序设计", "2024-2025-2", 1L, "王丽", 4));
        courses.put(202L, new Course(202L, "C002", "Web 前端开发", "2024-2025-2", 1L, "王丽", 3));
        courses.put(203L, new Course(203L, "C003", "数据库原理", "2024-2025-2", 2L, "陈凯", 3));
        courses.put(204L, new Course(204L, "C004", "数据分析基础", "2024-2025-2", 3L, "周敏", 3));
    }

    private void seedStudents() {
        students.put(1001L, new Student(1001L, "20230001", "李晨", "男", "13800000001", "2023", "软件工程", 101L, "软件工程 2301", "在读", "2023-09-01"));
        students.put(1002L, new Student(1002L, "20230002", "张婷", "女", "13800000002", "2023", "软件工程", 101L, "软件工程 2301", "在读", "2023-09-01"));
        students.put(1003L, new Student(1003L, "20230003", "刘洋", "男", "13800000003", "2023", "计算机科学", 102L, "计算机科学 2301", "在读", "2023-09-01"));
        students.put(1004L, new Student(1004L, "20230004", "孙悦", "女", "13800000004", "2023", "计算机科学", 102L, "计算机科学 2301", "在读", "2023-09-01"));
        students.put(1005L, new Student(1005L, "20230005", "赵磊", "男", "13800000005", "2023", "数据科学", 103L, "数据科学 2301", "在读", "2023-09-01"));
        students.put(1006L, new Student(1006L, "20230006", "何静", "女", "13800000006", "2023", "数据科学", 103L, "数据科学 2301", "在读", "2023-09-01"));
    }

    private void seedScores() {
        Map<Long, Score> seededScores = new LinkedHashMap<>();
        seededScores.put(5001L, new Score(5001L, 1001L, "李晨", 201L, "Java 程序设计", BigDecimal.valueOf(91), "2024-2025-2", "优秀"));
        seededScores.put(5002L, new Score(5002L, 1001L, "李晨", 202L, "Web 前端开发", BigDecimal.valueOf(87), "2024-2025-2", "良好"));
        seededScores.put(5003L, new Score(5003L, 1002L, "张婷", 201L, "Java 程序设计", BigDecimal.valueOf(95), "2024-2025-2", "优秀"));
        seededScores.put(5004L, new Score(5004L, 1002L, "张婷", 202L, "Web 前端开发", BigDecimal.valueOf(92), "2024-2025-2", "优秀"));
        seededScores.put(5005L, new Score(5005L, 1003L, "刘洋", 203L, "数据库原理", BigDecimal.valueOf(84), "2024-2025-2", "良好"));
        seededScores.put(5006L, new Score(5006L, 1003L, "刘洋", 201L, "Java 程序设计", BigDecimal.valueOf(76), "2024-2025-2", "及格"));
        seededScores.put(5007L, new Score(5007L, 1004L, "孙悦", 203L, "数据库原理", BigDecimal.valueOf(89), "2024-2025-2", "良好"));
        seededScores.put(5008L, new Score(5008L, 1004L, "孙悦", 202L, "Web 前端开发", BigDecimal.valueOf(93), "2024-2025-2", "优秀"));
        seededScores.put(5009L, new Score(5009L, 1005L, "赵磊", 204L, "数据分析基础", BigDecimal.valueOf(81), "2024-2025-2", "良好"));
        seededScores.put(5010L, new Score(5010L, 1005L, "赵磊", 203L, "数据库原理", BigDecimal.valueOf(67), "2024-2025-2", "及格"));
        seededScores.put(5011L, new Score(5011L, 1006L, "何静", 204L, "数据分析基础", BigDecimal.valueOf(96), "2024-2025-2", "优秀"));
        seededScores.put(5012L, new Score(5012L, 1006L, "何静", 202L, "Web 前端开发", BigDecimal.valueOf(88), "2024-2025-2", "良好"));
        scores.putAll(seededScores);
    }

    private void seedUsers() {
        users.put("admin", new UserAccount(1L, "admin", "admin123", "系统管理员", "ADMIN", List.of(
            "dashboard:view", "student:view", "student:edit", "class:view", "teacher:view",
            "course:view", "score:view", "score:edit", "system:manage"
        ), null, null));
        users.put("staff", new UserAccount(2L, "staff", "staff123", "教务老师", "STAFF", List.of(
            "dashboard:view", "student:view", "student:edit", "class:view",
            "teacher:view", "course:view", "score:view", "score:edit"
        ), null, null));
        users.put("teacher", new UserAccount(3L, "teacher", "teacher123", "王丽", "TEACHER", List.of(
            "dashboard:view", "student:view", "class:view", "course:view", "score:view", "score:edit"
        ), 1L, null));
        users.put("student", new UserAccount(4L, "student", "student123", "李晨", "STUDENT", List.of(
            "dashboard:view", "score:view"
        ), null, 1001L));
    }
}
