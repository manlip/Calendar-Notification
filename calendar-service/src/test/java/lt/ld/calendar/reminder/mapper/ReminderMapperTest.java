package lt.ld.calendar.reminder.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import lt.ld.calendar.reminder.domain.Reminder;
import lt.ld.calendar.reminder.dto.ReminderResponse;
import org.junit.jupiter.api.Test;

class ReminderMapperTest {

    private final ReminderMapper mapper = new ReminderMapper();

    @Test
    void toResponseShouldCopyFields() throws Exception {
        Reminder reminder = Reminder.schedule(LocalDate.now().plusDays(2), LocalTime.NOON, "Lunch");
        setId(reminder, 42L);

        ReminderResponse response = mapper.toResponse(reminder);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.date()).isEqualTo(reminder.getReminderDate());
        assertThat(response.time()).isEqualTo(reminder.getReminderTime());
        assertThat(response.note()).isEqualTo("Lunch");
    }

    private void setId(Reminder reminder, long id) throws Exception {
        Field field = Reminder.class.getDeclaredField("id");
        field.setAccessible(true);
        field.set(reminder, id);
    }
}
