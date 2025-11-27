package lt.ld.calendar.holiday.infrastructure.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import lt.ld.calendar.holiday.domain.Holiday;
import lt.ld.calendar.holiday.dto.NagerHolidayDto;
import lt.ld.calendar.holiday.infrastructure.config.HolidayApiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class NagerHolidayGatewayTest {

    @Mock
    private RestTemplate restTemplate;

    private HolidayApiProperties properties;

    @InjectMocks
    private NagerHolidayGateway gateway;

    @BeforeEach
    void setUp() {
        properties = new HolidayApiProperties();
        properties.setBaseUrl("https://example.com");
        properties.setEndpoint("next");
        properties.setCountryCode("LT");
        gateway = new NagerHolidayGateway(properties, restTemplate);
    }

    @Test
    void fetchNextPublicHolidaysShouldMapResponse() {
        String expectedUrl = "https://example.com/next/LT";
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class)).thenReturn(new NagerHolidayDto[]{
                new NagerHolidayDto(LocalDate.of(2025, 3, 11), "Mock Holiday", "Mock", "LT")
        });

        List<Holiday> holidays = gateway.fetchNextPublicHolidays();

        assertThat(holidays)
                .hasSize(1)
                .first()
                .satisfies(holiday -> {
                    assertThat(holiday.date()).isEqualTo(LocalDate.of(2025, 3, 11));
                    assertThat(holiday.localName()).isEqualTo("Mock Holiday");
                });
        verify(restTemplate).getForObject(expectedUrl, NagerHolidayDto[].class);
    }

    @Test
    void fetchNextPublicHolidaysShouldCacheSuccessfulResponse() {
        String expectedUrl = "https://example.com/next/LT";
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class)).thenReturn(new NagerHolidayDto[]{
                new NagerHolidayDto(LocalDate.of(2025, 3, 11), "Mock Holiday", "Mock", "LT")
        });

        gateway.fetchNextPublicHolidays();
        List<Holiday> cached = gateway.fallbackHolidays(new RuntimeException("test"));

        assertThat(cached).hasSize(1);
    }

    @Test
    void fetchNextPublicHolidaysReturnsEmptyWhenNullResponse() {
        String expectedUrl = "https://example.com/next/LT";
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class)).thenReturn(null);

        assertThat(gateway.fetchNextPublicHolidays()).isEmpty();
    }

    @Test
    void fetchNextPublicHolidaysThrowsOnError() {
        // Note: In production with Spring context, Resilience4j @Retry and @CircuitBreaker
        // handle this exception and invoke fallbackHolidays() returning cached data.
        // This unit test verifies the raw behavior without AOP proxies.
        String expectedUrl = "https://example.com/next/LT";
        when(restTemplate.getForObject(expectedUrl, NagerHolidayDto[].class))
                .thenThrow(new RestClientException("API down"));

        assertThatThrownBy(() -> gateway.fetchNextPublicHolidays())
                .isInstanceOf(RestClientException.class);
    }

    @Test
    void fallbackHolidaysReturnsEmptyWhenNoCachedData() {
        List<Holiday> result = gateway.fallbackHolidays(new RuntimeException("test"));

        assertThat(result).isEmpty();
    }
}
