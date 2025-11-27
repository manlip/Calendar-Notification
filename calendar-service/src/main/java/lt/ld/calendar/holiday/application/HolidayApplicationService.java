package lt.ld.calendar.holiday.application;

import java.util.List;
import lt.ld.calendar.holiday.domain.HolidayGateway;
import lt.ld.calendar.holiday.dto.HolidayResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HolidayApplicationService {

    private final HolidayGateway holidayGateway;

    @Cacheable(value = "holidays", key = "#root.methodName")
    public List<HolidayResponse> getNextPublicHolidays() {
        return holidayGateway.fetchNextPublicHolidays()
                .stream()
                .map(holiday -> new HolidayResponse(holiday.date(), holiday.localName()))
                .toList();
    }
}
