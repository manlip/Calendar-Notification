package lt.ld.calendar.holiday.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NagerHolidayDto(LocalDate date, String localName, String name, String countryCode) {
}
