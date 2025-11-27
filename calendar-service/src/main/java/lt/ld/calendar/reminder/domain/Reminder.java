package lt.ld.calendar.reminder.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reminders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate reminderDate;

    @Column(nullable = false)
    private LocalTime reminderTime;

    @Column(nullable = false, length = 1_000)
    private String note;

    private Reminder(LocalDate reminderDate, LocalTime reminderTime, String note) {
        this.reminderDate = reminderDate;
        this.reminderTime = reminderTime;
        this.note = note;
    }

    public static Reminder schedule(LocalDate date, LocalTime time, String note) {
        validate(date, time, note);
        return new Reminder(date, time, note);
    }

    public void reschedule(LocalDate date, LocalTime time, String note) {
        validate(date, time, note);
        this.reminderDate = date;
        this.reminderTime = time;
        this.note = note;
    }

    @PrePersist
    @PreUpdate
    void validateState() {
        validate(this.reminderDate, this.reminderTime, this.note);
    }

    private static void validate(LocalDate date, LocalTime time, String note) {
        if (date == null || date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Reminder date must be today or in the future");
        }
        if (time == null) {
            throw new IllegalArgumentException("Reminder time must be provided");
        }
        if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("Reminder note must be provided");
        }
    }
}
