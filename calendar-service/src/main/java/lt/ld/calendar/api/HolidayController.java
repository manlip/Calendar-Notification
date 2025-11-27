package lt.ld.calendar.api;

import java.util.List;
import lt.ld.calendar.api.dto.ApiResponse;
import lt.ld.calendar.holiday.application.HolidayApplicationService;
import lt.ld.calendar.holiday.dto.HolidayResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/holidays")
public class HolidayController {

    private final HolidayApplicationService holidayService;

    public HolidayController(HolidayApplicationService holidayService) {
        this.holidayService = holidayService;
    }

    @GetMapping
    public ApiResponse<List<HolidayResponse>> getNextPublicHolidays() {
        List<HolidayResponse> holidays = holidayService.getNextPublicHolidays();
        return ApiResponse.success("Holidays retrieved", holidays);
    }
}
