package lt.ld.calendar.holiday.domain;

import java.util.List;

public interface HolidayGateway {

    List<Holiday> fetchNextPublicHolidays();
}
