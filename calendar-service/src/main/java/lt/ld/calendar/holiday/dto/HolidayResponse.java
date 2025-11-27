package lt.ld.calendar.holiday.dto;

import java.time.LocalDate;

public record HolidayResponse(LocalDate date, String localName) {
}
