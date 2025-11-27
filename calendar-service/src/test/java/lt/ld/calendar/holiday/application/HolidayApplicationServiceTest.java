package lt.ld.calendar.holiday.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import lt.ld.calendar.holiday.domain.Holiday;
import lt.ld.calendar.holiday.domain.HolidayGateway;
import lt.ld.calendar.holiday.dto.HolidayResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HolidayApplicationServiceTest {

    @Mock
    private HolidayGateway holidayGateway;

    @InjectMocks
    private HolidayApplicationService service;

    @Test
    void getNextPublicHolidaysMapsDomainObjectsToResponses() {
        when(holidayGateway.fetchNextPublicHolidays()).thenReturn(List.of(
                new Holiday(LocalDate.of(2025, 1, 1), "New Year")));

        List<HolidayResponse> responses = service.getNextPublicHolidays();

        assertThat(responses)
                .hasSize(1)
                .first()
                .satisfies(response -> {
                    assertThat(response.date()).isEqualTo(LocalDate.of(2025, 1, 1));
                    assertThat(response.localName()).isEqualTo("New Year");
                });
    }
}
