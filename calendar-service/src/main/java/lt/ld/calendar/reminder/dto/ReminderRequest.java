package lt.ld.calendar.reminder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import lt.ld.calendar.reminder.validation.FutureOrToday;

public record ReminderRequest(
        @NotNull @FutureOrToday @JsonFormat(pattern = "yyyy-MM-dd") LocalDate date,
        @NotNull @JsonFormat(pattern = "HH:mm") LocalTime time,
        @NotBlank String note) {
}

