package lt.ld.calendar.reminder.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FutureDateValidatorTest {

    private final FutureDateValidator validator = new FutureDateValidator();

    @Test
    void nullValuesAreConsideredValid() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void pastDatesAreInvalid() {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        assertThat(validator.isValid(yesterday, null)).isFalse();
    }

    @Test
    void todayAndFutureDatesAreValid() {
        assertThat(validator.isValid(LocalDate.now(), null)).isTrue();
        assertThat(validator.isValid(LocalDate.now().plusDays(3), null)).isTrue();
    }
}
