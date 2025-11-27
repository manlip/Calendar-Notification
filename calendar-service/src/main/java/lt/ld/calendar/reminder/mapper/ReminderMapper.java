package lt.ld.calendar.reminder.mapper;

import lt.ld.calendar.reminder.dto.ReminderResponse;
import lt.ld.calendar.reminder.domain.Reminder;
import org.springframework.stereotype.Component;

@Component
public class ReminderMapper {

    public ReminderResponse toResponse(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getReminderDate(),
                reminder.getReminderTime(),
                reminder.getNote()
        );
    }
}
