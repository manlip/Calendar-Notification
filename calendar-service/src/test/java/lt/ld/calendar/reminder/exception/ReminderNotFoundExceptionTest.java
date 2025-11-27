package lt.ld.calendar.reminder.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ReminderNotFoundExceptionTest {

    @Test
    void messageIncludesIdentifier() {
        ReminderNotFoundException exception = new ReminderNotFoundException(99L);

        assertThat(exception.getMessage()).contains("99");
    }
}
