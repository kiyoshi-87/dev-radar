package org.kiyoshi87.devradar.notification;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record NotificationResult(
        List<Long> succeededIds,
        Map<Long, String> failures
) {
    public NotificationResult {
        succeededIds = succeededIds == null ? List.of() : List.copyOf(succeededIds);
        failures = failures == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(failures));
    }

    public static NotificationResult empty() {
        return new NotificationResult(List.of(), Map.of());
    }
}
