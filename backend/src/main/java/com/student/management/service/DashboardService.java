package com.student.management.service;

import com.student.management.model.Announcement;
import com.student.management.model.DashboardMetric;
import com.student.management.model.DashboardOverview;
import com.student.management.model.PendingTask;
import com.student.management.model.Score;
import com.student.management.model.SessionUser;
import com.student.management.model.Student;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final AuthService authService;
    private final DataStoreService dataStoreService;
    private final AcademicService academicService;

    public DashboardService(AuthService authService, DataStoreService dataStoreService, AcademicService academicService) {
        this.authService = authService;
        this.dataStoreService = dataStoreService;
        this.academicService = academicService;
    }

    public DashboardOverview overview() {
        SessionUser currentUser = authService.currentUser();
        List<Student> visibleStudents = switch (currentUser.role()) {
            case "STUDENT" -> dataStoreService.listStudents().stream()
                .filter(student -> Objects.equals(student.id(), currentUser.studentId()))
                .toList();
            case "TEACHER" -> {
                List<Long> classIds = dataStoreService.findTeacher(currentUser.teacherId())
                    .map(teacher -> teacher.classIds())
                    .orElse(List.of());
                yield dataStoreService.listStudents().stream()
                    .filter(student -> classIds.contains(student.classId()))
                    .toList();
            }
            default -> dataStoreService.listStudents();
        };
        List<Score> visibleScores = academicService.listScores(null, null);

        BigDecimal avgScore = visibleScores.isEmpty()
            ? BigDecimal.ZERO
            : visibleScores.stream()
                .map(Score::score)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(visibleScores.size()), 2, RoundingMode.HALF_UP);

        long warningCount = visibleScores.stream()
            .filter(score -> score.score().compareTo(BigDecimal.valueOf(60)) < 0)
            .count();

        List<DashboardMetric> metrics = List.of(
            new DashboardMetric("学生总数", String.valueOf(visibleStudents.size()), "覆盖当前登录角色可见范围", "+12%"),
            new DashboardMetric("班级数量", String.valueOf(academicService.listClasses().size()), "支持按班级沉淀学生归属", "+3%"),
            new DashboardMetric("课程数量", String.valueOf(academicService.listCourses().size()), "课程与教师已完成绑定", "+1%"),
            new DashboardMetric("平均成绩", avgScore.toPlainString(), warningCount == 0 ? "暂无预警学生" : "当前有 " + warningCount + " 条成绩预警", "-1.6%")
        );

        List<PendingTask> tasks = new ArrayList<>();
        tasks.add(new PendingTask("补录 2024-2025-2 学期成绩", "教务处", "2026-04-30", "进行中"));
        tasks.add(new PendingTask("核对毕业班联系方式", "班主任", "2026-05-07", "待处理"));
        if (!"STUDENT".equals(currentUser.role())) {
            tasks.add(new PendingTask("更新软件工程 2301 班级名单", "系统管理员", "2026-05-12", "待分配"));
        }

        List<Announcement> announcements = List.of(
            new Announcement("期末归档提醒", "请在 5 月 10 日前完成成绩复核与归档。", "high", "2026-04-20"),
            new Announcement("班级信息巡检", "本周完成班主任、课程归属、联系方式三项巡检。", "medium", "2026-04-18"),
            new Announcement("系统演示环境说明", "当前环境使用内存数据，适合课程设计、演示和前后端联调。", "low", "2026-04-15")
        );

        Map<String, Long> distribution = visibleScores.stream()
            .collect(Collectors.groupingBy(Score::rating, LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> scoreDistribution = distribution.entrySet().stream().map(entry -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", entry.getKey());
            item.put("value", entry.getValue());
            return item;
        }).toList();

        Map<String, Long> enrollmentGroups = visibleStudents.stream()
            .collect(Collectors.groupingBy(Student::major, LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> enrollmentFlow = enrollmentGroups.entrySet().stream().map(entry -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("label", entry.getKey());
            item.put("value", entry.getValue());
            return item;
        }).toList();

        return new DashboardOverview(metrics, tasks, announcements, scoreDistribution, enrollmentFlow);
    }
}
