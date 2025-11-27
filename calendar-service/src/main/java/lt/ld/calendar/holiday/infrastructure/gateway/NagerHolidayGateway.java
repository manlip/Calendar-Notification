package lt.ld.calendar.holiday.infrastructure.gateway;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lt.ld.calendar.holiday.domain.Holiday;
import lt.ld.calendar.holiday.domain.HolidayGateway;
import lt.ld.calendar.holiday.dto.NagerHolidayDto;
import lt.ld.calendar.holiday.infrastructure.config.HolidayApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class NagerHolidayGateway implements HolidayGateway {

    private static final String HOLIDAY_API = "holidayApi";

    private final HolidayApiProperties properties;
    private final RestTemplate restTemplate;

    private volatile List<Holiday> cachedHolidays = Collections.emptyList();

    @Override
    @Retry(name = HOLIDAY_API)
    @CircuitBreaker(name = HOLIDAY_API, fallbackMethod = "fallbackHolidays")
    public List<Holiday> fetchNextPublicHolidays() {
        String url = String.format("%s/%s/%s",
                properties.getBaseUrl(),
                properties.getEndpoint(),
                properties.getCountryCode());

        log.info("Fetching holidays from external API: {}", url);
        NagerHolidayDto[] holidays = restTemplate.getForObject(url, NagerHolidayDto[].class);

        if (holidays == null) {
            log.warn("Received null response from holiday API");
            return List.of();
        }

        log.info("Successfully fetched {} holidays", holidays.length);
        List<Holiday> result = Arrays.stream(holidays)
                .map(dto -> new Holiday(dto.date(), dto.localName()))
                .toList();

        cachedHolidays = result;
        return result;
    }

    List<Holiday> fallbackHolidays(Exception e) {
        log.warn("Circuit breaker triggered, returning cached holidays. Cause: {}", e.getMessage());
        return cachedHolidays;
    }

    /**
     * Clears the internal fallback cache. Intended for testing purposes.
     */
    public void clearCache() {
        cachedHolidays = Collections.emptyList();
    }
}
