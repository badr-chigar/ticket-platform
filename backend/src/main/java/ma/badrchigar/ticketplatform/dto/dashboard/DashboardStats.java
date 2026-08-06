package ma.badrchigar.ticketplatform.dto.dashboard;

import java.util.Map;

public record DashboardStats(
        long total,
        Map<String, Long> byStatus,
        Map<String, Long> byPriority
) {
}
