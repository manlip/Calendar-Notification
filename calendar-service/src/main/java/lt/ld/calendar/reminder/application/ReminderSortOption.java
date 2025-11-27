package lt.ld.calendar.reminder.application;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lt.ld.calendar.reminder.domain.Reminder;

public enum ReminderSortOption {
    DATE(Comparator.comparing(Reminder::getReminderDate)),
    TIME(Comparator.comparing(Reminder::getReminderTime)),
    ID(Comparator.comparing(Reminder::getId));

    private final Comparator<Reminder> comparator;

    ReminderSortOption(Comparator<Reminder> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Reminder> comparator() {
        return comparator;
    }

    public static ReminderSortOption fromParam(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "date" -> DATE;
            case "time" -> TIME;
            case "id" -> ID;
            default -> throw new IllegalArgumentException("Unsupported sort parameter: " + value);
        };
    }

    public static List<ReminderSortOption> fromParams(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .map(ReminderSortOption::fromParam)
                .toList();
    }
}
