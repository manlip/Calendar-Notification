package lt.ld.calendar.reminder.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import lt.ld.calendar.reminder.domain.Reminder;
import org.junit.jupiter.api.Test;

class ReminderSortOptionTest {

    @Test
    void fromParamHandlesCaseAndWhitespace() {
        assertThat(ReminderSortOption.fromParam(" DATE ")).isEqualTo(ReminderSortOption.DATE);
        assertThat(ReminderSortOption.fromParam("time")).isEqualTo(ReminderSortOption.TIME);
        assertThat(ReminderSortOption.fromParam("ID")).isEqualTo(ReminderSortOption.ID);
    }

    @Test
    void fromParamThrowsForUnknownValues() {
        assertThatThrownBy(() -> ReminderSortOption.fromParam("priority"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("priority");
    }

    @Test
    void fromParamsParsesCommaSeparatedList() {
        List<ReminderSortOption> options = ReminderSortOption.fromParams("date, time,,id ");

        assertThat(options).containsExactly(
                ReminderSortOption.DATE,
                ReminderSortOption.TIME,
                ReminderSortOption.ID);
    }

    @Test
    void comparatorOrdersReminders() {
        Reminder first = Reminder.schedule(
                java.time.LocalDate.now().plusDays(1), java.time.LocalTime.NOON, "First");
        Reminder second = Reminder.schedule(
                java.time.LocalDate.now().plusDays(2), java.time.LocalTime.NOON, "Second");
        List<Reminder> reminders = new ArrayList<>(List.of(second, first));

        reminders.sort(ReminderSortOption.DATE.comparator());

        assertThat(reminders).containsExactly(first, second);
    }
}
