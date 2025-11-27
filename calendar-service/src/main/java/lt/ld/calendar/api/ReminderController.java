package lt.ld.calendar.api;

import java.time.LocalDate;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lt.ld.calendar.api.dto.ApiResponse;
import lt.ld.calendar.reminder.application.ReminderApplicationService;
import lt.ld.calendar.reminder.dto.ReminderRequest;
import lt.ld.calendar.reminder.dto.ReminderResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reminders")
@Validated
public class ReminderController {

    private final ReminderApplicationService reminderService;

    public ReminderController(ReminderApplicationService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    public ApiResponse<List<ReminderResponse>> listReminders(
            @RequestParam(value = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "sort", required = false) String sort) {
        List<ReminderResponse> reminders = reminderService.getReminders(date, sort);
        return ApiResponse.success("Reminders retrieved", reminders);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReminderResponse> createReminder(@RequestBody @Valid ReminderRequest request) {
        ReminderResponse saved = reminderService.createReminder(request);
        return ApiResponse.success("Reminder created", saved);
    }

    @PutMapping("/{id}")
    public ApiResponse<ReminderResponse> updateReminder(
            @PathVariable("id") @NotNull Long id,
            @RequestBody @Valid ReminderRequest request) {
        ReminderResponse updated = reminderService.updateReminder(id, request);
        return ApiResponse.success("Reminder updated", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteReminder(
            @PathVariable("id") @NotNull Long id) {
        reminderService.deleteReminder(id);
        return ApiResponse.success("Reminder deleted", null);
    }
}
