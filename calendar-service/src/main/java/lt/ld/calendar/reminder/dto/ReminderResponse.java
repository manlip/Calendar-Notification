package lt.ld.calendar.reminder.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReminderResponse(Long id, LocalDate date, LocalTime time, String note) {
}
