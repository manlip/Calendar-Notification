package lt.ld.calendar.reminder.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class ReminderTest {

    @Test
    void scheduleCreatesReminderWithGivenValues() {
        LocalDate date = LocalDate.now().plusDays(1);
        LocalTime time = LocalTime.of(10, 30);

        Reminder reminder = Reminder.schedule(date, time, "Check email");

        assertThat(reminder.getReminderDate()).isEqualTo(date);
        assertThat(reminder.getReminderTime()).isEqualTo(time);
        assertThat(reminder.getNote()).isEqualTo("Check email");
    }

    @Test
    void scheduleRejectsInvalidInput() {
        assertThatThrownBy(() -> Reminder.schedule(LocalDate.now().minusDays(1), LocalTime.NOON, "Past"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("today or in the future");
        assertThatThrownBy(() -> Reminder.schedule(LocalDate.now().plusDays(1), null, "No time"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("time");
        assertThatThrownBy(() -> Reminder.schedule(LocalDate.now().plusDays(1), LocalTime.NOON, " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("note");
    }

    @Test
    void rescheduleUpdatesValues() {
        Reminder reminder = Reminder.schedule(LocalDate.now().plusDays(1), LocalTime.NOON, "Initial");
        LocalDate newDate = LocalDate.now().plusDays(3);
        LocalTime newTime = LocalTime.of(18, 0);

        reminder.reschedule(newDate, newTime, "Updated");

        assertThat(reminder.getReminderDate()).isEqualTo(newDate);
        assertThat(reminder.getReminderTime()).isEqualTo(newTime);
        assertThat(reminder.getNote()).isEqualTo("Updated");
    }

    @Test
    void validateStatePreventsPersistingInvalidEntity() throws Exception {
        Reminder reminder = Reminder.schedule(LocalDate.now().plusDays(1), LocalTime.NOON, "Original");
        setField(reminder, "reminderDate", LocalDate.now().minusDays(2));

        assertThatThrownBy(reminder::validateState)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("today or in the future");
    }

    private void setField(Reminder reminder, String fieldName, Object value) throws Exception {
        Field field = Reminder.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(reminder, value);
    }
}
