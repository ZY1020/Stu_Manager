package com.student.management.model;

import java.util.List;
import java.util.Map;

public record DashboardOverview(
    List<DashboardMetric> metrics,
    List<PendingTask> tasks,
    List<Announcement> announcements,
    List<Map<String, Object>> scoreDistribution,
    List<Map<String, Object>> enrollmentFlow
) {
}
